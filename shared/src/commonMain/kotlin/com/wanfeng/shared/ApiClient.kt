package com.wanfeng.shared

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.post
import io.ktor.client.request.get
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/** 晚风来信后端地址（与安卓端 ApiClient.BASE_URL 一致） */
const val BASE_URL = "http://193.112.172.39/dating"

@Serializable
data class LoginReq(val username: String, val password: String)

@Serializable
data class RegisterReq(
    val username: String,
    val password: String,
    val deviceId: String,
    val nickname: String,
    val gender: String,
    val age: Int,
    val city: String = "",
    val orientation: String = "normal"
)

/**
 * 两端共用的 API 客户端。网络引擎由平台提供（expect/actual 的 httpClient engine）。
 * 所有方法都是 suspend，iOS 端用 Swift Concurrency 调用。
 */
class ApiClient(private val enginePlatform: HttpClientPlatform = HttpClientPlatform()) {

    val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        coerceInputValues = true
    }

    val client: HttpClient = HttpClient(enginePlatform.engine) {
        install(ContentNegotiation) {
            json(this@ApiClient.json)
        }
    }

    /** 登录成功后的会话（内存态，App 层负责持久化） */
    var session: AuthResponse? = null
        private set

    private suspend fun parseError(response: HttpResponse): ApiResult.Failure {
        val code = response.status.value
        val msg = try {
            response.body<ErrorBody>().detail
        } catch (e: Exception) {
            "请求失败（$code）"
        }
        return ApiResult.Failure(msg, code)
    }

    suspend fun login(username: String, password: String): ApiResult<AuthResponse> = try {
        val response: HttpResponse = client.post("$BASE_URL/api/auth/login") {
            contentType(ContentType.Application.Json)
            setBody(LoginReq(username, password))
        }
        if (response.status == HttpStatusCode.OK) {
            val auth: AuthResponse = response.body()
            session = auth
            ApiResult.Success(auth)
        } else {
            parseError(response)
        }
    } catch (e: Exception) {
        ApiResult.Failure("网络连接失败：${e.message}")
    }

    suspend fun register(
        username: String,
        password: String,
        deviceId: String,
        nickname: String,
        gender: String,
        age: Int,
        city: String = "",
        orientation: String = "normal"
    ): ApiResult<AuthResponse> = try {
        val response: HttpResponse = client.post("$BASE_URL/api/auth/register") {
            contentType(ContentType.Application.Json)
            setBody(RegisterReq(username, password, deviceId, nickname, gender, age, city, orientation))
        }
        if (response.status == HttpStatusCode.OK) {
            val auth: AuthResponse = response.body()
            session = auth
            ApiResult.Success(auth)
        } else {
            parseError(response)
        }
    } catch (e: Exception) {
        ApiResult.Failure("网络连接失败：${e.message}")
    }

    /** 校验本地 token 是否仍有效 */
    suspend fun verifyToken(token: String): ApiResult<User> = try {
        val response: HttpResponse = client.get("$BASE_URL/api/auth/me?token=$token")
        if (response.status == HttpStatusCode.OK) {
            ApiResult.Success(response.body<User>())
        } else {
            parseError(response)
        }
    } catch (e: Exception) {
        ApiResult.Failure("网络连接失败：${e.message}")
    }

    fun clearSession() {
        session = null
    }
}
