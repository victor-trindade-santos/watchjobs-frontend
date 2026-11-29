package com.watchjobs.platform

import com.watchjobs.i18n.AppLanguage
import java.util.Locale

actual val currentPlatform: PlatformKind = PlatformKind.DESKTOP

actual fun platformLanguageTag(): String? = Locale.getDefault().toLanguageTag()

actual fun prefersReducedMotion(): Boolean = false

actual fun applyDocumentLanguage(language: AppLanguage) = Unit

actual fun createBrowserHistory(): BrowserHistory? = null
