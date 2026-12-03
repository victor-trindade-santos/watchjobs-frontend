package com.watchjobs.data.remote

import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.okhttp.OkHttp

actual fun createHttpEngine(): HttpClientEngine = OkHttp.create()

actual fun platformBaseUrl(): String =
    System.getProperty("watchjobs.baseUrl") ?: com.watchjobs.BuildEnv.API_URL.ifEmpty { "http://localhost:8081" }

// Ligado por: .\gradlew.bat :desktopApp:run -Pdemo
actual fun platformDemoMode(): Boolean = System.getProperty("watchjobs.demo") == "true"
