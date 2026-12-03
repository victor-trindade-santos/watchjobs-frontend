package com.watchjobs

import com.watchjobs.data.local.InMemoryKeyValueStore
import com.watchjobs.data.local.TokenStorage
import com.watchjobs.data.remote.ApiClient
import com.watchjobs.data.remote.ApiJson
import com.watchjobs.data.remote.HttpResult
import com.watchjobs.data.remote.scriptedEngine
import com.watchjobs.data.repository.CatalogRepository
import com.watchjobs.data.repository.ProfileRepository
import com.watchjobs.model.AffirmativeConsent
import com.watchjobs.model.AffirmativeGroup
import com.watchjobs.model.AffirmativeProfile
import com.watchjobs.model.AffirmativeProfileRequest
import com.watchjobs.model.ConsentEvent
import com.watchjobs.model.Preferences
import com.watchjobs.model.RemoteScope
import com.watchjobs.viewmodel.AffirmativeProfileViewModel
import com.watchjobs.viewmodel.AffirmativeState
import com.watchjobs.viewmodel.PreferencesViewModel
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

// Versão do contrato: 1 (cópia literal dos JSONs de watchjobs-backend/src/test/resources/contract).
private fun contract(name: String): String =
    checkNotNull(object {}.javaClass.getResource("/contract/$name")) { "contrato ausente: $name" }.readText()

private class Call(val method: String, val url: String, val body: String?)

private class RecordingTransport(private val reply: (Call) -> HttpResult) {
    val calls = mutableListOf<Call>()
    suspend fun send(method: String, url: String, headers: Map<String, String>, body: String?): HttpResult {
        val call = Call(method, url, body)
        synchronized(calls) { calls += call }
        return reply(call)
    }

    fun count(method: String, suffix: String) = synchronized(calls) { calls.count { it.method == method && it.url.endsWith(suffix) } }
}

private fun repositoryOf(transport: RecordingTransport): ApiClient =
    ApiClient(scriptedEngine(transport::send), TokenStorage(InMemoryKeyValueStore(), ApiJson), "http://test")

private suspend fun until(condition: () -> Boolean) = withTimeout(5_000) { while (!condition()) delay(10) }

class ProfileContractTest {
    @Test
    fun preferencesContractDecodesWithCountriesAndScope() {
        val preferences = ApiJson.decodeFromString(Preferences.serializer(), contract("preferences.json"))

        assertEquals(listOf("BR", "PT"), preferences.targetCountries)
        assertEquals("PROFILE_COUNTRY", preferences.remoteScope)
        assertEquals(listOf("BR"), preferences.effectiveRemoteCountries)
        assertEquals(RemoteScope.PROFILE_COUNTRY, RemoteScope.from(preferences.remoteScope))
        assertEquals(listOf(2L), preferences.desiredLanguages.map { it.id })
    }

    @Test
    fun affirmativeContractsDecodeAndTheirGroupsAreKnownEnumValues() {
        val profile = ApiJson.decodeFromString(AffirmativeProfile.serializer(), contract("affirmative-profile.json"))
        val consents = ApiJson.decodeFromString(ListSerializer(ConsentEvent.serializer()), contract("affirmative-consents.json"))

        assertTrue(profile.groups.all { name -> AffirmativeGroup.entries.any { it.name == name } })
        assertEquals(AffirmativeConsent.VERSION, profile.consentTextVersion)
        assertEquals(listOf("REVOKED", "GRANTED"), consents.map { it.action })
        assertTrue(consents.all { it.consentTextVersion == AffirmativeConsent.VERSION })
    }

    @Test
    fun sensitiveDataNeverShowsUpInToString() {
        val profile = ApiJson.decodeFromString(AffirmativeProfile.serializer(), contract("affirmative-profile.json"))
        val request = AffirmativeProfileRequest(true, AffirmativeConsent.VERSION, false, listOf("BLACK", "WOMAN"))
        val state = AffirmativeState(
            form = com.watchjobs.viewmodel.AffirmativeForm(true, false, setOf(AffirmativeGroup.BLACK)),
            saved = profile
        )

        for (text in listOf(profile.toString(), request.toString(), state.toString(), state.form.toString())) {
            assertFalse(text.contains("BLACK") || text.contains("WOMAN"), text)
        }
    }
}

class PreferencesViewModelTest {
    private fun transport(
        preferences: String?,
        languages: String = """[{"id":1,"languageId":2,"languageName":"Inglês","proficiencyLevel":"B2"},{"id":2,"languageId":3,"languageName":"Espanhol","proficiencyLevel":"A2"}]"""
    ) = RecordingTransport { call ->
        when {
            call.method == "GET" && call.url.endsWith("/profile/preferences") ->
                if (preferences == null) HttpResult(204, "") else HttpResult(200, preferences)
            call.method == "PUT" && call.url.endsWith("/profile/preferences") -> HttpResult(200, contract("preferences.json"))
            call.method == "GET" && call.url.endsWith("/profile") -> HttpResult(200, """{"languages":$languages}""")
            else -> HttpResult(404, """{"code":"NOT_FOUND","message":"x"}""")
        }
    }

    private fun viewModel(transport: RecordingTransport): PreferencesViewModel {
        val api = repositoryOf(transport)
        return PreferencesViewModel(ProfileRepository(api), CatalogRepository(api))
    }

    @Test
    fun savingSendsCountriesScopeAndKeepsTheServerLanguages() = runBlocking {
        val transport = transport(contract("preferences.json"))
        val viewModel = viewModel(transport)
        until { !viewModel.state.value.loading }

        var saved = false
        viewModel.save { saved = true }
        until { saved }

        val body = Json.parseToJsonElement(transport.calls.last { it.method == "PUT" }.body!!).jsonObject
        assertEquals(listOf("BR", "PT"), body.getValue("targetCountries").jsonArray.map { it.jsonPrimitive.content })
        assertEquals("PROFILE_COUNTRY", body.getValue("remoteScope").jsonPrimitive.content)
        assertEquals(listOf("2"), body.getValue("desiredLanguageIds").jsonArray.map { it.jsonPrimitive.content })
    }

    @Test
    fun fourthCountryIsRejectedWithAFieldError() = runBlocking {
        val viewModel = viewModel(transport(null))
        until { !viewModel.state.value.loading }

        listOf("PT", "US", "AR").forEach(viewModel::addCountry)

        assertEquals(listOf("BR", "PT", "US"), viewModel.state.value.form.targetCountries)
        assertTrue(viewModel.state.value.fieldErrors["targetCountries"] != null)
    }

    @Test
    fun newProfileSuggestsTheLocationCountryAndConfirmedGlobalStaysGlobal() = runBlocking {
        val fresh = viewModel(transport(null))
        until { !fresh.state.value.loading }
        assertEquals(listOf("BR"), fresh.state.value.form.targetCountries)
        assertEquals(RemoteScope.TARGET_COUNTRIES, fresh.state.value.form.remoteScope)

        val global = contract("preferences.json")
            .replace(""""targetCountries": ["BR", "PT"]""", """"targetCountries": []""")
            .replace("PROFILE_COUNTRY", "GLOBAL")
        val confirmed = viewModel(transport(global))
        until { !confirmed.state.value.loading }
        assertEquals(RemoteScope.GLOBAL, confirmed.state.value.form.remoteScope)
        assertTrue(confirmed.state.value.form.targetCountries.isEmpty())
    }

    @Test
    fun fluentLanguagesOnlyListB1OrAbove() = runBlocking {
        val viewModel = viewModel(transport(contract("preferences.json")))
        until { !viewModel.state.value.loading }

        assertEquals(listOf("Inglês (B2)"), viewModel.state.value.fluentLanguages)
    }
}

class AffirmativeProfileViewModelTest {
    private fun transport(saved: String? = null) = RecordingTransport { call ->
        when {
            call.method == "GET" && call.url.endsWith("/profile/affirmative") ->
                if (saved == null) HttpResult(204, "") else HttpResult(200, saved)
            call.method == "PUT" && call.url.endsWith("/profile/affirmative") -> HttpResult(200, contract("affirmative-profile.json"))
            call.method == "DELETE" && call.url.endsWith("/profile/affirmative") -> HttpResult(204, "")
            call.url.endsWith("/profile/affirmative/consents") -> HttpResult(200, contract("affirmative-consents.json"))
            else -> HttpResult(404, """{"code":"NOT_FOUND","message":"x"}""")
        }
    }

    private fun viewModel(transport: RecordingTransport) = AffirmativeProfileViewModel(ProfileRepository(repositoryOf(transport)))

    @Test
    fun withoutConsentNothingIsSent() = runBlocking {
        val transport = transport()
        val viewModel = viewModel(transport)
        until { !viewModel.state.value.loading }

        viewModel.toggleGroup(AffirmativeGroup.BLACK)
        viewModel.save { }
        delay(100)

        assertEquals(0, transport.count("PUT", "/profile/affirmative"))
        assertTrue(viewModel.state.value.error != null)
    }

    @Test
    fun preferNotToSayAndGroupsExcludeEachOther() = runBlocking {
        val viewModel = viewModel(transport())
        until { !viewModel.state.value.loading }

        viewModel.toggleGroup(AffirmativeGroup.BLACK)
        viewModel.setPreferNotToSay(true)
        assertTrue(viewModel.state.value.form.groups.isEmpty())
        assertTrue(viewModel.state.value.form.preferNotToSay)

        viewModel.toggleGroup(AffirmativeGroup.WOMAN)
        assertFalse(viewModel.state.value.form.preferNotToSay)
        assertEquals(setOf(AffirmativeGroup.WOMAN), viewModel.state.value.form.groups)
    }

    @Test
    fun savingSendsTheConsentVersion() = runBlocking {
        val transport = transport()
        val viewModel = viewModel(transport)
        until { !viewModel.state.value.loading }

        viewModel.setConsent(true)
        viewModel.toggleGroup(AffirmativeGroup.BLACK)
        val done = CompletableDeferred<String>()
        viewModel.save { done.complete(it) }
        withTimeout(5_000) { done.await() }

        val body = Json.parseToJsonElement(transport.calls.last { it.method == "PUT" }.body!!).jsonObject
        assertEquals(AffirmativeConsent.VERSION, body.getValue("consentTextVersion").jsonPrimitive.content)
        assertEquals(listOf("BLACK"), body.getValue("groups").jsonArray.map { it.jsonPrimitive.content })
        assertTrue(body.getValue("consent").jsonPrimitive.content.toBoolean())
    }

    @Test
    fun deleteAllClearsTheStateAndReloadsTheOwnConsentHistory() = runBlocking {
        val transport = transport(contract("affirmative-profile.json"))
        val viewModel = viewModel(transport)
        until { !viewModel.state.value.loading }
        assertTrue(viewModel.state.value.form.consent)
        assertEquals(2, viewModel.state.value.consents.size)

        val done = CompletableDeferred<String>()
        viewModel.deleteAll { done.complete(it) }
        withTimeout(5_000) { done.await() }

        assertEquals(1, transport.count("DELETE", "/profile/affirmative"))
        assertTrue(viewModel.state.value.form.groups.isEmpty())
        assertFalse(viewModel.state.value.form.consent)
        assertNull(viewModel.state.value.saved)
        assertEquals(2, transport.count("GET", "/profile/affirmative/consents"))
    }

    @Test
    fun noContentOnReloadMeansEmptyFormAndUncheckedConsentButKeepsTheHistory() = runBlocking {
        val viewModel = viewModel(transport(null))
        until { !viewModel.state.value.loading }

        assertFalse(viewModel.state.value.form.consent)
        assertTrue(viewModel.state.value.form.groups.isEmpty())
        assertEquals(2, viewModel.state.value.consents.size)
    }
}
