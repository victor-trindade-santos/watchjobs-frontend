package com.watchjobs.platform

import android.provider.Settings
import com.watchjobs.data.local.AndroidPlatform
import com.watchjobs.i18n.AppLanguage
import java.util.Locale

actual val currentPlatform: PlatformKind = PlatformKind.ANDROID

actual fun platformLanguageTag(): String? = Locale.getDefault().toLanguageTag()

// "Remover animações" nas opções de acessibilidade zera a escala de animação.
actual fun prefersReducedMotion(): Boolean = runCatching {
    Settings.Global.getFloat(AndroidPlatform.context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
}.getOrDefault(false)

actual fun applyDocumentLanguage(language: AppLanguage) = Unit

actual fun createBrowserHistory(): BrowserHistory? = null
