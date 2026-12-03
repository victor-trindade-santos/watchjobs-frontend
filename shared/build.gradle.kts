import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidMultiplatformLibrary)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.kotlinxSerialization)
}

// URL do backend definida no build, não no código: -Pwatchjobs.apiUrl=https://api.exemplo.com ou a variável de ambiente WATCHJOBS_API_URL.
// Vazia = cada plataforma usa a sua padrão de desenvolvimento (desktop/web: http://localhost:8081; emulador Android: http://10.0.2.2:8081).
val apiUrl = providers.gradleProperty("watchjobs.apiUrl").orElse(providers.environmentVariable("WATCHJOBS_API_URL")).orElse("")
// Push no Android (F04): dados públicos do app no Firebase. Vazios = push desligado.
val fcmProps = listOf("appId", "apiKey", "projectId", "senderId").associateWith { key ->
    providers.gradleProperty("watchjobs.fcm.$key").orElse(providers.environmentVariable("WATCHJOBS_FCM_${key.uppercase()}")).orElse("")
}
// Login com Google: Client IDs (públicos) e o secret do app Desktop (não confidencial, exigido pelo Google). Vazios = botão "não configurado".
val googleProps = listOf("webClientId", "desktopClientId", "desktopClientSecret").associateWith { key ->
    val envName = "WATCHJOBS_GOOGLE_" + key.replace(Regex("([a-z])([A-Z])"), "$1_$2").uppercase()
    providers.gradleProperty("watchjobs.google.$key").orElse(providers.environmentVariable(envName)).orElse("")
}
val generateBuildEnv = tasks.register("generateBuildEnv") {
    val output = layout.buildDirectory.dir("generated/buildEnv/kotlin")
    val url = apiUrl
    val fcm = fcmProps
    val google = googleProps
    inputs.property("apiUrl", url)
    fcm.forEach { (key, value) -> inputs.property("fcm_$key", value) }
    google.forEach { (key, value) -> inputs.property("google_$key", value) }
    outputs.dir(output)
    doLast {
        val file = output.get().file("com/watchjobs/BuildEnv.kt").asFile
        file.parentFile.mkdirs()
        fun esc(value: String) = value.replace("\\", "\\\\").replace("\"", "\\\"")
        fun constName(prefix: String, key: String) = prefix + key.replace(Regex("([a-z])([A-Z])"), "$1_$2").uppercase()
        val fcmLines = fcm.entries.joinToString("") { (key, value) ->
            "    const val ${constName("FCM_", key)}: String = \"${esc(value.get())}\"\n"
        }
        val googleLines = google.entries.joinToString("") { (key, value) ->
            "    const val ${constName("GOOGLE_", key)}: String = \"${esc(value.get())}\"\n"
        }
        file.writeText("package com.watchjobs\n\ninternal object BuildEnv {\n    const val API_URL: String = \"${esc(url.get())}\"\n$fcmLines$googleLines}\n")
    }
}

kotlin {
    jvm()

    @OptIn(ExperimentalWasmDsl::class)
    wasmJs {
        browser()
    }

    android {
        namespace = "com.watchjobs.shared"
        compileSdk = libs.versions.android.compileSdk.get().toInt()
        minSdk = libs.versions.android.minSdk.get().toInt()

        compilerOptions {
            jvmTarget = JvmTarget.JVM_11
        }
    }

    sourceSets {
        commonMain.dependencies {
            implementation(libs.compose.runtime)
            implementation(libs.compose.foundation)
            implementation(libs.compose.material3)
            implementation(libs.compose.ui)
            implementation(libs.compose.material.icons.core)
            implementation(libs.androidx.lifecycle.viewmodelCompose)
            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.kotlinx.serialization.json)
            implementation(libs.kotlinx.datetime)
            implementation(libs.ktor.client.core)
            implementation(libs.ktor.client.contentNegotiation)
            implementation(libs.ktor.serialization.kotlinxJson)
            // MockEngine também serve o modo demonstração (FakeBackendTransport), por isso fica no código principal.
            implementation(libs.ktor.client.mock)
            implementation(libs.navigation3.ui)
            implementation(libs.lifecycle.viewmodel.navigation3)
        }
        jvmMain.dependencies {
            implementation(libs.ktor.client.okhttp)
        }
        wasmJsMain.dependencies {
            implementation(libs.kotlinx.browser)
            implementation(libs.ktor.client.js)
        }
        androidMain.dependencies {
            implementation(libs.ktor.client.android)
            implementation(libs.androidx.activity.compose)
            implementation(libs.firebase.messaging)
            implementation(libs.androidx.credentials)
            implementation(libs.androidx.credentials.playServicesAuth)
            implementation(libs.googleid)
        }
        commonMain {
            kotlin.srcDir(generateBuildEnv)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
        jvmTest.dependencies {
            implementation(libs.compose.ui.test)
            implementation(compose.desktop.currentOs)
            implementation(libs.kotlinx.coroutines.swing)
        }
    }
}

// Permite apontar o teste integrado para outro backend: gradlew :shared:jvmTest -Pwatchjobs.baseUrl=http://localhost:8082
tasks.withType<Test>().configureEach {
    providers.gradleProperty("watchjobs.baseUrl").orNull?.let { systemProperty("watchjobs.baseUrl", it) }
    // Os testes de tela esperam os textos em português, qualquer que seja o idioma da máquina.
    systemProperty("user.language", "pt")
    systemProperty("user.country", "BR")
}
