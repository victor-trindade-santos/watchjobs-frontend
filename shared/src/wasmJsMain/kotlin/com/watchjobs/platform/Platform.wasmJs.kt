package com.watchjobs.platform

import com.watchjobs.i18n.AppLanguage
import kotlinx.browser.document
import kotlinx.browser.window
import org.w3c.dom.events.Event

actual val currentPlatform: PlatformKind = PlatformKind.WEB

actual fun platformLanguageTag(): String? = window.navigator.language

actual fun prefersReducedMotion(): Boolean =
    runCatching { window.matchMedia("(prefers-reduced-motion: reduce)").matches }.getOrDefault(false)

actual fun applyDocumentLanguage(language: AppLanguage) {
    document.documentElement?.setAttribute("lang", language.tag)
    document.title = if (language == AppLanguage.EN) {
        "WatchJobs — Never lose track of a job again"
    } else {
        "WatchJobs — Pare de perder vagas de vista"
    }
}

actual fun createBrowserHistory(): BrowserHistory? = HashHistory()

// Rotas no hash (#/login): funcionam no GitHub Pages com subcaminho e sobrevivem ao recarregar a página.
private class HashHistory : BrowserHistory {
    override val route: String get() = window.location.hash

    override fun push(route: String) {
        if (window.location.hash != route) window.location.hash = route
    }

    @OptIn(kotlin.js.ExperimentalWasmJsInterop::class)
    override fun replace(route: String) {
        if (window.location.hash != route) window.history.replaceState(null, "", route)
    }

    override fun listen(onChange: (String) -> Unit): () -> Unit {
        val listener: (Event) -> Unit = { onChange(window.location.hash) }
        window.addEventListener("hashchange", listener)
        return { window.removeEventListener("hashchange", listener) }
    }
}
