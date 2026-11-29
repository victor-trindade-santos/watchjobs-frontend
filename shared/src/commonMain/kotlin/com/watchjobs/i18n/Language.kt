package com.watchjobs.i18n

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import com.watchjobs.data.local.KeyValueStore
import com.watchjobs.platform.applyDocumentLanguage
import com.watchjobs.platform.platformLanguageTag

enum class AppLanguage(val tag: String, val label: String) {
    PT("pt-BR", "PT"),
    EN("en", "EN")
}

// Inglês só quando o navegador/sistema estiver em inglês; qualquer outro idioma (ou nenhum) fica em pt-BR.
fun languageForTag(tag: String?): AppLanguage =
    if (tag?.trim()?.lowercase()?.startsWith("en") == true) AppLanguage.EN else AppLanguage.PT

// Idioma atual, observável como o tema: trocar recompõe as telas traduzidas na hora.
object I18n {
    var language: AppLanguage by mutableStateOf(AppLanguage.PT)
        private set

    val strings: Strings get() = stringsFor(language)

    fun apply(next: AppLanguage) {
        if (language != next) language = next
        applyDocumentLanguage(next)
    }
}

fun stringsFor(language: AppLanguage): Strings = if (language == AppLanguage.EN) EnStrings else PtStrings

// Idioma escolhido no seletor PT/EN (chave "language"), no mesmo armazenamento do token e do tema.
// Sem escolha salva, usa o idioma do navegador/sistema.
class LanguagePreference(
    private val store: KeyValueStore,
    private val systemTag: () -> String? = ::platformLanguageTag
) {
    fun get(): AppLanguage =
        store.get(KEY)?.let { saved -> AppLanguage.entries.firstOrNull { it.name == saved } } ?: languageForTag(systemTag())

    fun applySaved() = I18n.apply(get())

    fun set(language: AppLanguage) {
        store.put(KEY, language.name)
        I18n.apply(language)
    }

    private companion object {
        const val KEY = "language"
    }
}

val LocalStrings = compositionLocalOf { PtStrings }

// Quem troca o idioma (o seletor PT/EN chama isto); o App liga à LanguagePreference para lembrar a escolha.
val LocalLanguageSelector = staticCompositionLocalOf<(AppLanguage) -> Unit> { { I18n.apply(it) } }

@Composable
fun ProvideStrings(onSelectLanguage: (AppLanguage) -> Unit, content: @Composable () -> Unit) {
    CompositionLocalProvider(
        LocalStrings provides I18n.strings,
        LocalLanguageSelector provides onSelectLanguage,
        content = content
    )
}
