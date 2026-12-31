package com.quienesmasprobable.app.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

class LocalGameRepository(context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadSettings(): UserSettings {
        return UserSettings(
            soundEnabled = prefs.getBoolean(KEY_SOUND, true),
            hapticsEnabled = prefs.getBoolean(KEY_HAPTICS, true),
            adultEnabled = prefs.getBoolean(KEY_ADULT, true),
            autoCountdown = prefs.getBoolean(KEY_AUTO_COUNTDOWN, false)
        )
    }

    fun saveSettings(settings: UserSettings) {
        prefs.edit()
            .putBoolean(KEY_SOUND, settings.soundEnabled)
            .putBoolean(KEY_HAPTICS, settings.hapticsEnabled)
            .putBoolean(KEY_ADULT, settings.adultEnabled)
            .putBoolean(KEY_AUTO_COUNTDOWN, settings.autoCountdown)
            .apply()
    }

    fun loadFavoriteIds(): Set<String> {
        return prefs.getStringSet(KEY_FAVORITES, emptySet())?.toSet() ?: emptySet()
    }

    fun saveFavoriteIds(ids: Set<String>) {
        prefs.edit().putStringSet(KEY_FAVORITES, ids.toSet()).apply()
    }

    fun loadSeenIds(deckId: DeckId): Set<String> {
        val key = seenKey(deckId)
        return prefs.getStringSet(key, emptySet())?.toSet() ?: emptySet()
    }

    fun saveSeenIds(deckId: DeckId, ids: Set<String>) {
        prefs.edit().putStringSet(seenKey(deckId), ids.toSet()).apply()
    }

    fun clearAllProgress() {
        val editor = prefs.edit()
        DeckId.entries.forEach { editor.remove(seenKey(it)) }
        editor.apply()
    }

    fun loadCustomPrompts(): List<PromptCard> {
        val raw = prefs.getString(KEY_CUSTOM_PROMPTS, null) ?: return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    val deckName = obj.optString("deckId", DeckId.CLASICO.name)
                    val deckId = DeckId.entries.firstOrNull { it.name == deckName } ?: DeckId.CLASICO
                    add(
                        PromptCard(
                            id = obj.getString("id"),
                            deckId = deckId,
                            text = obj.getString("text"),
                            isCustom = true
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    fun saveCustomPrompts(prompts: List<PromptCard>) {
        val array = JSONArray()
        prompts.forEach { card ->
            val obj = JSONObject()
                .put("id", card.id)
                .put("deckId", card.deckId.name)
                .put("text", card.text)
            array.put(obj)
        }
        prefs.edit().putString(KEY_CUSTOM_PROMPTS, array.toString()).apply()
    }

    fun newCustomPromptId(): String = "custom_${UUID.randomUUID()}"

    private fun seenKey(deckId: DeckId): String = "seen_${deckId.name}"

    companion object {
        private const val PREFS_NAME = "quien_es_mas_probable_prefs"
        private const val KEY_SOUND = "setting_sound"
        private const val KEY_HAPTICS = "setting_haptics"
        private const val KEY_ADULT = "setting_adult"
        private const val KEY_AUTO_COUNTDOWN = "setting_auto_countdown"
        private const val KEY_FAVORITES = "favorite_ids"
        private const val KEY_CUSTOM_PROMPTS = "custom_prompts_json"
    }
}
