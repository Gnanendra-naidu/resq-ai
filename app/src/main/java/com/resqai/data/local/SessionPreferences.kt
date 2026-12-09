package com.resqai.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.resqai.BuildConfig
import com.resqai.core.security.LocalVault
import com.resqai.domain.model.AssistantLanguage
import com.resqai.domain.model.AuthSession
import com.resqai.domain.model.UserRole
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.resqDataStore: DataStore<Preferences> by preferencesDataStore(name = "resq_session_prefs")

class SessionPreferences(private val context: Context) {
    private object Keys {
        val USER_ID = stringPreferencesKey("user_id")
        val FULL_NAME = stringPreferencesKey("full_name")
        val EMAIL = stringPreferencesKey("email")
        val ROLE_CODE = stringPreferencesKey("role_code")
        val ENCRYPTED_TOKEN = stringPreferencesKey("encrypted_token")
        val IS_DEMO = booleanPreferencesKey("is_demo")
        val LOGGED_IN_AT = longPreferencesKey("logged_in_at")
        val ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
        val API_BASE_URL = stringPreferencesKey("api_base_url")
        val LANGUAGE_CODE = stringPreferencesKey("assistant_lang")
        val LAST_SYNC_EPOCH = longPreferencesKey("last_sync_epoch")
        val OFFLINE_MAP_PACK_DOWNLOADED = booleanPreferencesKey("offline_map_pack_downloaded")
        val OFFLINE_MAP_AREA_NAME = stringPreferencesKey("offline_map_area_name")
        val LOCATION_CONSENT_GRANTED = booleanPreferencesKey("location_consent")
        val SUPABASE_URL = stringPreferencesKey("supabase_url")
        val SUPABASE_ANON_KEY = stringPreferencesKey("supabase_anon_key")
    }

    val sessionFlow: Flow<AuthSession?> = context.resqDataStore.data.map { prefs ->
        val uid = prefs[Keys.USER_ID] ?: return@map null
        val encToken = prefs[Keys.ENCRYPTED_TOKEN] ?: ""
        AuthSession(
            userId = uid,
            fullName = prefs[Keys.FULL_NAME] ?: "RESQ User",
            email = prefs[Keys.EMAIL] ?: "",
            role = UserRole.fromCode(prefs[Keys.ROLE_CODE] ?: "CITIZEN"),
            token = LocalVault.decrypt(encToken),
            isDemoMode = prefs[Keys.IS_DEMO] ?: true,
            loggedInAtEpochMs = prefs[Keys.LOGGED_IN_AT] ?: 0L
        )
    }

    val onboardingCompletedFlow: Flow<Boolean> = context.resqDataStore.data.map {
        it[Keys.ONBOARDING_DONE] ?: false
    }

    val apiBaseUrlFlow: Flow<String> = context.resqDataStore.data.map {
        it[Keys.API_BASE_URL] ?: BuildConfig.DEFAULT_API_BASE_URL
    }

    val languageFlow: Flow<AssistantLanguage> = context.resqDataStore.data.map { prefs ->
        val code = prefs[Keys.LANGUAGE_CODE] ?: "en"
        AssistantLanguage.entries.firstOrNull { it.code == code } ?: AssistantLanguage.ENGLISH
    }

    val lastSyncEpochFlow: Flow<Long> = context.resqDataStore.data.map {
        it[Keys.LAST_SYNC_EPOCH] ?: 0L
    }

    val offlineMapDownloadedFlow: Flow<Pair<Boolean, String>> = context.resqDataStore.data.map {
        (it[Keys.OFFLINE_MAP_PACK_DOWNLOADED] ?: false) to
            (it[Keys.OFFLINE_MAP_AREA_NAME] ?: "Vijayawada-Amaravati Demo Region")
    }

    val locationConsentFlow: Flow<Boolean> = context.resqDataStore.data.map {
        it[Keys.LOCATION_CONSENT_GRANTED] ?: true
    }

    val supabaseConfigFlow: Flow<Pair<String, String>> = context.resqDataStore.data.map { prefs ->
        val url = prefs[Keys.SUPABASE_URL] ?: ""
        val anon = LocalVault.decrypt(prefs[Keys.SUPABASE_ANON_KEY] ?: "")
        url to anon
    }

    suspend fun saveSession(session: AuthSession) {
        context.resqDataStore.edit { prefs ->
            prefs[Keys.USER_ID] = session.userId
            prefs[Keys.FULL_NAME] = session.fullName
            prefs[Keys.EMAIL] = session.email
            prefs[Keys.ROLE_CODE] = session.role.code
            prefs[Keys.ENCRYPTED_TOKEN] = LocalVault.encrypt(session.token)
            prefs[Keys.IS_DEMO] = session.isDemoMode
            prefs[Keys.LOGGED_IN_AT] = session.loggedInAtEpochMs
        }
    }

    suspend fun clearSession() {
        context.resqDataStore.edit { prefs ->
            prefs.remove(Keys.USER_ID)
            prefs.remove(Keys.FULL_NAME)
            prefs.remove(Keys.EMAIL)
            prefs.remove(Keys.ROLE_CODE)
            prefs.remove(Keys.ENCRYPTED_TOKEN)
            prefs.remove(Keys.IS_DEMO)
            prefs.remove(Keys.LOGGED_IN_AT)
        }
    }

    suspend fun setOnboardingCompleted(done: Boolean) {
        context.resqDataStore.edit { it[Keys.ONBOARDING_DONE] = done }
    }

    suspend fun setApiBaseUrl(url: String) {
        context.resqDataStore.edit { it[Keys.API_BASE_URL] = url.trim() }
    }

    suspend fun setLanguage(language: AssistantLanguage) {
        context.resqDataStore.edit { it[Keys.LANGUAGE_CODE] = language.code }
    }

    suspend fun setLastSyncEpoch(epochMs: Long) {
        context.resqDataStore.edit { it[Keys.LAST_SYNC_EPOCH] = epochMs }
    }

    suspend fun setOfflineMapDownloaded(downloaded: Boolean, areaName: String) {
        context.resqDataStore.edit {
            it[Keys.OFFLINE_MAP_PACK_DOWNLOADED] = downloaded
            it[Keys.OFFLINE_MAP_AREA_NAME] = areaName
        }
    }

    suspend fun setLocationConsent(consented: Boolean) {
        context.resqDataStore.edit { it[Keys.LOCATION_CONSENT_GRANTED] = consented }
    }

    suspend fun setSupabaseConfig(projectUrl: String, anonKey: String) {
        context.resqDataStore.edit {
            it[Keys.SUPABASE_URL] = projectUrl.trim()
            it[Keys.SUPABASE_ANON_KEY] = LocalVault.encrypt(anonKey.trim())
        }
    }
}
