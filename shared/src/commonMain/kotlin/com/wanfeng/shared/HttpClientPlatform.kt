package com.wanfeng.shared

import io.ktor.client.engine.HttpClientEngine

/** 平台特定的网络引擎工厂，由各端 actual 实现 */
expect class HttpClientPlatform() {
    val engine: HttpClientEngine
}
