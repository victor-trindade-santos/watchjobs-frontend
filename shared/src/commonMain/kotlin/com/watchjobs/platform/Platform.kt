package com.watchjobs.platform

import com.watchjobs.i18n.AppLanguage

enum class PlatformKind { WEB, DESKTOP, ANDROID }

expect val currentPlatform: PlatformKind

// Idioma do navegador (web) ou do sistema (desktop e Android), no formato BCP 47 ("pt-BR", "en-US").
expect fun platformLanguageTag(): String?

// "Reduzir movimento" do sistema/navegador: sem animações contínuas quando ligado.
expect fun prefersReducedMotion(): Boolean

// Web: ajusta o lang/título da página ao idioma escolhido. Nas outras plataformas não faz nada.
expect fun applyDocumentLanguage(language: AppLanguage)

// Histórico do navegador por hash (#/login, #/cadastro...). Só existe no web; nas outras plataformas é null.
interface BrowserHistory {
    val route: String
    fun push(route: String)
    fun replace(route: String)

    // Avisa quando o usuário usa voltar/avançar ou edita a URL. Devolve a função que para de escutar.
    fun listen(onChange: (String) -> Unit): () -> Unit
}

expect fun createBrowserHistory(): BrowserHistory?
