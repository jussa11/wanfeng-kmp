package com.wanfeng.shared

import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.darwin.Darwin

actual class HttpClientPlatform {
    actual val engine: HttpClientEngine = Darwin.create()
}
