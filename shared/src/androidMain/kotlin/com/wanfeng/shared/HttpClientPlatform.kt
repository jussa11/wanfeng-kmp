package com.wanfeng.shared

import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.okhttp.OkHttp

actual class HttpClientPlatform {
    actual val engine: HttpClientEngine = OkHttp.create()
}
