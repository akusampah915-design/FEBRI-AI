package com.kingfebri.febriai.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.kingfebri.febriai.data.model.ChatAttachment
import com.kingfebri.febriai.data.model.ChatMessage
import com.kingfebri.febriai.data.model.ChatSession
import com.kingfebri.febriai.data.model.FontScaleOption
import com.kingfebri.febriai.data.model.ResponsePersona
import com.kingfebri.febriai.data.model.Sender
import com.kingfebri.febriai.data.model.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.util.UUID

private val Context.chatDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "febri_ai_prefs"
)

class ChatStorage(private val context: Context) {

    private companion object {
        val KEY_SESSIONS = stringPreferencesKey("chat_sessions_json")
        val KEY_LEGACY_MESSAGES = stringPreferencesKey("chat_messages_json")
        val KEY_THEME_MODE = stringPreferencesKey("theme_mode")
        val KEY_PERSONA = stringPreferencesKey("response_persona")
        val KEY_FONT_SCALE = stringPreferencesKey("font_scale_option")
    }

    val themeModeFlow: Flow<ThemeMode> = preferencesFlow().map { prefs ->
        val raw = prefs[KEY_THEME_MODE]
        ThemeMode.entries.firstOrNull { it.name == raw } ?: ThemeMode.SYSTEM
    }

    val personaFlow: Flow<ResponsePersona> = preferencesFlow().map { prefs ->
        val raw = prefs[KEY_PERSONA]
        ResponsePersona.entries.firstOrNull { it.name == raw } ?: ResponsePersona.CASUAL
    }

    val fontScaleFlow: Flow<FontScaleOption> = preferencesFlow().map { prefs ->
        val raw = prefs[KEY_FONT_SCALE]
        FontScaleOption.entries.firstOrNull { it.name == raw } ?: FontScaleOption.NORMAL
    }

    private fun preferencesFlow(): Flow<Preferences> = context.chatDataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }

    suspend fun loadSessions(): List<ChatSession> {
        return try {
            val prefs = context.chatDataStore.data.first()
            val rawSessions = prefs[KEY_SESSIONS].orEmpty()
            if (rawSessions.isNotBlank()) {
                return sortSessions(deserializeSessions(rawSessions))
            }

            // Migrasi otomatis dari format riwayat tunggal versi sebelumnya
            val legacyRaw = prefs[KEY_LEGACY_MESSAGES].orEmpty()
            if (legacyRaw.isNotBlank()) {
                val legacyMessages = deserializeMessages(legacyRaw)
                if (legacyMessages.isNotEmpty()) {
                    val migratedTitle = legacyMessages
                        .firstOrNull { it.sender == Sender.USER }
                        ?.text
                        ?.trim()
                        ?.replace("\n", " ")
                        ?.take(40)
                        ?.ifBlank { "Obrolan tersimpan" }
                        ?: "Obrolan tersimpan"
                    val migrated = listOf(
                        ChatSession(
                            title = migratedTitle,
                            messages = legacyMessages,
                            updatedAt = legacyMessages.last().timestamp
                        )
                    )
                    saveSessions(migrated)
                    return migrated
                }
            }
            emptyList()
        } catch (_: Exception) {
            emptyList()
        }
    }

    suspend fun saveSessions(sessions: List<ChatSession>) {
        val json = serializeSessions(sortSessions(sessions))
        context.chatDataStore.edit { prefs ->
            prefs[KEY_SESSIONS] = json
            prefs.remove(KEY_LEGACY_MESSAGES)
        }
    }

    suspend fun clearAllSessions() {
        context.chatDataStore.edit { prefs ->
            prefs.remove(KEY_SESSIONS)
            prefs.remove(KEY_LEGACY_MESSAGES)
        }
    }

    suspend fun saveThemeMode(themeMode: ThemeMode) {
        context.chatDataStore.edit { prefs ->
            prefs[KEY_THEME_MODE] = themeMode.name
        }
    }

    suspend fun savePersona(persona: ResponsePersona) {
        context.chatDataStore.edit { prefs ->
            prefs[KEY_PERSONA] = persona.name
        }
    }

    suspend fun saveFontScale(fontScale: FontScaleOption) {
        context.chatDataStore.edit { prefs ->
            prefs[KEY_FONT_SCALE] = fontScale.name
        }
    }

    private fun sortSessions(sessions: List<ChatSession>): List<ChatSession> {
        return sessions.sortedWith(
            compareByDescending<ChatSession> { it.isPinned }
                .thenByDescending { it.updatedAt }
        )
    }

    private fun serializeSessions(sessions: List<ChatSession>): String {
        val array = JSONArray()
        sessions.forEach { session ->
            val obj = JSONObject()
                .put("id", session.id)
                .put("title", session.title)
                .put("updatedAt", session.updatedAt)
                .put("isPinned", session.isPinned)
                .put("messages", serializeMessagesArray(session.messages))
            array.put(obj)
        }
        return array.toString()
    }

    private fun deserializeSessions(rawJson: String): List<ChatSession> {
        val array = JSONArray(rawJson)
        val result = ArrayList<ChatSession>(array.length())
        for (i in 0 until array.length()) {
            val obj = array.optJSONObject(i) ?: continue
            val messagesArray = obj.optJSONArray("messages") ?: JSONArray()
            val messages = deserializeMessagesArray(messagesArray)
            result.add(
                ChatSession(
                    id = obj.optString("id", UUID.randomUUID().toString()),
                    title = obj.optString("title", "Obrolan baru").ifBlank { "Obrolan baru" },
                    messages = messages,
                    updatedAt = obj.optLong("updatedAt", System.currentTimeMillis()),
                    isPinned = obj.optBoolean("isPinned", false)
                )
            )
        }
        return result
    }

    private fun serializeMessagesArray(messages: List<ChatMessage>): JSONArray {
        val array = JSONArray()
        messages.forEach { message ->
            val obj = JSONObject()
                .put("id", message.id)
                .put("text", message.text)
                .put("sender", message.sender.name)
                .put("timestamp", message.timestamp)
                .put("isError", message.isError)
            message.attachment?.let { att ->
                val attObj = JSONObject()
                    .put("id", att.id)
                    .put("displayName", att.displayName)
                    .put("mimeType", att.mimeType)
                    .put("isImage", att.isImage)
                    .put("sizeBytes", att.sizeBytes)
                    .put("localPath", att.localPath ?: "")
                obj.put("attachment", attObj)
            }
            array.put(obj)
        }
        return array
    }

    private fun deserializeMessages(rawJson: String): List<ChatMessage> {
        return deserializeMessagesArray(JSONArray(rawJson))
    }

    private fun deserializeMessagesArray(array: JSONArray): List<ChatMessage> {
        val result = ArrayList<ChatMessage>(array.length())
        for (i in 0 until array.length()) {
            val obj = array.optJSONObject(i) ?: continue
            val text = obj.optString("text", "")
            val attObj = obj.optJSONObject("attachment")
            val attachment = attObj?.let {
                ChatAttachment(
                    id = it.optString("id", UUID.randomUUID().toString()),
                    displayName = it.optString("displayName", "lampiran"),
                    mimeType = it.optString("mimeType", "application/octet-stream"),
                    isImage = it.optBoolean("isImage", false),
                    sizeBytes = it.optLong("sizeBytes", 0L),
                    localPath = it.optString("localPath", "").ifBlank { null }
                )
            }
            if (text.isBlank() && attachment == null) continue
            val senderName = obj.optString("sender", Sender.USER.name)
            val sender = Sender.entries.firstOrNull { it.name == senderName } ?: Sender.USER
            result.add(
                ChatMessage(
                    id = obj.optString("id", UUID.randomUUID().toString()),
                    text = text,
                    sender = sender,
                    timestamp = obj.optLong("timestamp", System.currentTimeMillis()),
                    isError = obj.optBoolean("isError", false),
                    attachment = attachment
                )
            )
        }
        return result
    }
}
