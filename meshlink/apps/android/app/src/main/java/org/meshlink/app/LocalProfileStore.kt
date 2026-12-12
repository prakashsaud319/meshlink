package org.meshlink.app

import android.content.SharedPreferences
import java.nio.CharBuffer
import java.nio.charset.CodingErrorAction
import java.nio.charset.StandardCharsets
import java.util.UUID

internal class LocalProfileStore(private val preferences: SharedPreferences) {
    val identity: UUID = preferences.getString("identity", null)?.let(UUID::fromString) ?: UUID.randomUUID().also {
        check(preferences.edit().putString("identity", it.toString()).commit()) { "Local storage unavailable" }
    }
    val name: String get() = preferences.getString("name", "").orEmpty()
    fun saveName(input: String): Boolean {
        val name = input.trim()
        if (!validName(name)) return false
        return preferences.edit().putString("name", name).commit()
    }
    fun draft(): String = preferences.getString("draft", "").orEmpty()
    fun draft(value: String) { preferences.edit().putString("draft", value).apply() }
    fun contacts(): Map<String, String> = preferences.all.keys.filter { it.startsWith("contact.") }
        .associate { it.removePrefix("contact.") to preferences.getString(it, "").orEmpty() }
    fun saveContact(id: UUID, alias: String) { preferences.edit().putString("contact.$id", alias.take(64)).apply() }

    companion object {
        fun validName(name: String): Boolean {
            if (name != name.trim() || name.codePointCount(0, name.length) !in 2..40) return false
            if (name.codePoints().anyMatch { Character.isISOControl(it) }) return false
            if (!name.codePoints().anyMatch { !Character.isWhitespace(it) && Character.getType(it) != Character.FORMAT.toInt() }) return false
            return try { StandardCharsets.UTF_8.newEncoder().onMalformedInput(CodingErrorAction.REPORT).encode(CharBuffer.wrap(name)); true } catch (_: Exception) { false }
        }
    }
}
