package com.watchjobs.data.remote

import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.android.Android

actual fun createHttpEngine(): HttpClientEngine = Android.create()

// 10.0.2.2 é o "localhost do PC" visto de dentro do emulador.
// No celular de verdade, gere o APK com -Pwatchjobs.apiUrl=http://IP-DO-PC:8081 (ou a variável WATCHJOBS_API_URL).
actual fun platformBaseUrl(): String = com.watchjobs.BuildEnv.API_URL.ifEmpty { "http://10.0.2.2:8081" }

// No Android o app sempre usa o backend; o modo demonstração é para Desktop e Web.
actual fun platformDemoMode(): Boolean = false
