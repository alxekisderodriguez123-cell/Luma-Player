package com.xanderai.lumaplayer.data.preferences

import android.content.Context
import androidx.compose.runtime.Immutable
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

@Immutable
data class ConfigurationProfile(
    val id: String,
    val name: String,
    val updatedAtMs: Long,
    val settingsJson: String,
    val equalizerJson: String
)

/**
 * Local store for user-named Aureo Player configuration profiles.
 * Persists only AppSettings + Equalizer JSON snapshots using existing LumaPreferences
 * export/import helpers, without modifying accounts, backups, media permissions, or playback state.
 */
object ConfigurationProfileStore {

    private const val PREFS_NAME = "aureo_config_profiles"
    private const val KEY_PROFILES_JSON = "profiles_list_json"
    private const val KEY_ACTIVE_PROFILE_ID = "active_profile_id"

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadProfiles(context: Context): List<ConfigurationProfile> {
        val raw = prefs(context).getString(KEY_PROFILES_JSON, "[]") ?: "[]"
        val arr = runCatching { JSONArray(raw) }.getOrNull() ?: return emptyList()
        val list = ArrayList<ConfigurationProfile>(arr.length())
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            val id = obj.optString("id", "").trim()
            if (id.isBlank()) continue
            val name = obj.optString("name", "").trim()
            if (name.isBlank()) continue
            val rawSettings = obj.optString("settingsJson", "{}")
            val validSettings = if (runCatching { JSONObject(rawSettings) }.isSuccess) rawSettings else "{}"
            val rawEq = obj.optString("equalizerJson", "{}")
            val validEq = if (runCatching { JSONObject(rawEq) }.isSuccess) rawEq else "{}"
            val updatedAt = obj.optLong("updatedAtMs", 0L).coerceAtLeast(0L)
            list.add(
                ConfigurationProfile(
                    id = id,
                    name = name,
                    updatedAtMs = updatedAt,
                    settingsJson = validSettings,
                    equalizerJson = validEq
                )
            )
        }
        return list.sortedByDescending { it.updatedAtMs }
    }

    fun getActiveProfileId(context: Context): String? {
        val activeId = prefs(context).getString(KEY_ACTIVE_PROFILE_ID, null)?.takeIf { it.isNotBlank() }
            ?: return null
        val exists = loadProfiles(context).any { it.id == activeId }
        if (!exists) {
            setActiveProfileId(context, null)
            return null
        }
        return activeId
    }

    fun setActiveProfileId(context: Context, profileId: String?) {
        val editor = prefs(context).edit()
        if (profileId.isNullOrBlank()) {
            editor.remove(KEY_ACTIVE_PROFILE_ID)
        } else {
            editor.putString(KEY_ACTIVE_PROFILE_ID, profileId)
        }
        editor.apply()
    }

    private fun saveProfiles(context: Context, profiles: List<ConfigurationProfile>) {
        val arr = JSONArray()
        profiles.forEach { profile ->
            arr.put(
                JSONObject().apply {
                    put("id", profile.id)
                    put("name", profile.name)
                    put("updatedAtMs", profile.updatedAtMs)
                    put("settingsJson", profile.settingsJson)
                    put("equalizerJson", profile.equalizerJson)
                }
            )
        }
        prefs(context).edit().putString(KEY_PROFILES_JSON, arr.toString()).apply()
    }

    suspend fun createProfile(
        context: Context,
        preferences: LumaPreferences,
        name: String
    ): ConfigurationProfile? {
        val cleanName = name.trim()
        if (cleanName.isEmpty()) return null
        val settingsObj = preferences.exportSettingsJson()
        val eqObj = preferences.exportEqualizerJson()
        val profile = ConfigurationProfile(
            id = UUID.randomUUID().toString(),
            name = cleanName,
            updatedAtMs = System.currentTimeMillis(),
            settingsJson = settingsObj.toString(),
            equalizerJson = eqObj.toString()
        )
        val updated = listOf(profile) + loadProfiles(context)
        saveProfiles(context, updated)
        setActiveProfileId(context, profile.id)
        return profile
    }

    suspend fun overwriteProfileWithCurrent(
        context: Context,
        preferences: LumaPreferences,
        profileId: String
    ): List<ConfigurationProfile> {
        val settingsObj = preferences.exportSettingsJson()
        val eqObj = preferences.exportEqualizerJson()
        val now = System.currentTimeMillis()
        val updated = loadProfiles(context).map { existing ->
            if (existing.id == profileId) {
                existing.copy(
                    updatedAtMs = now,
                    settingsJson = settingsObj.toString(),
                    equalizerJson = eqObj.toString()
                )
            } else existing
        }
        saveProfiles(context, updated)
        setActiveProfileId(context, profileId)
        return updated.sortedByDescending { it.updatedAtMs }
    }

    fun renameProfile(
        context: Context,
        profileId: String,
        newName: String
    ): List<ConfigurationProfile> {
        val cleanName = newName.trim()
        if (cleanName.isEmpty()) return loadProfiles(context)
        val updated = loadProfiles(context).map { existing ->
            if (existing.id == profileId) existing.copy(name = cleanName) else existing
        }
        saveProfiles(context, updated)
        return updated
    }

    fun deleteProfile(
        context: Context,
        profileId: String
    ): List<ConfigurationProfile> {
        val updated = loadProfiles(context).filterNot { it.id == profileId }
        saveProfiles(context, updated)
        if (getActiveProfileId(context) == profileId) {
            setActiveProfileId(context, null)
        }
        return updated
    }

    suspend fun applyProfile(
        context: Context,
        preferences: LumaPreferences,
        profile: ConfigurationProfile
    ): Boolean {
        val settingsObj = runCatching { JSONObject(profile.settingsJson) }.getOrNull() ?: return false
        val eqObj = runCatching { JSONObject(profile.equalizerJson) }.getOrNull() ?: JSONObject()
        // Preserve the user's current local background file path/type when applying a profile
        // so switching profiles never unexpectedly breaks or deletes their background media.
        settingsObj.remove("customBackgroundPath")
        settingsObj.remove("customBackgroundType")
        settingsObj.remove("presetBackgroundId")
        preferences.importPreferencesFromJson(
            settingsObj = settingsObj,
            eqObj = eqObj,
            restoredBackgroundPath = null
        )
        setActiveProfileId(context, profile.id)
        return true
    }
}
