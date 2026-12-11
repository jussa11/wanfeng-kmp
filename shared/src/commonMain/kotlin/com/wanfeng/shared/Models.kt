package com.wanfeng.shared

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** 后端 /api/auth/login 与 /api/auth/me 返回的用户对象 */
@Serializable
data class User(
    val id: String = "",
    val nickname: String = "匿名用户",
    val avatar: String = "🙂",
    val gender: String = "",
    val age: Int = 0,
    val city: String = "",
    val bio: String = "",
    val interests: String = "",
    @SerialName("videoUrl") val videoUrl: String = "",
    @SerialName("videoCover") val videoCover: String = "",
    val coins: Int = 0
)

/** 登录/注册成功响应：{token, user} */
@Serializable
data class AuthResponse(
    val token: String = "",
    val user: User = User()
)

/** 后端错误体：{"detail": "..."} */
@Serializable
data class ErrorBody(val detail: String = "请求失败")

/** 会话结果：成功返回数据，失败返回错误信息 */
sealed class ApiResult<out T> {
    data class Success<T>(val data: T) : ApiResult<T>()
    data class Failure(val message: String, val code: Int = 0) : ApiResult<Nothing>()
}
