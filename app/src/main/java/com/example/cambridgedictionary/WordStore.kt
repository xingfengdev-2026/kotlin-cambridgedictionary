package com.example.cambridgedictionary

import android.content.Context
import org.json.JSONArray

class WordStore(context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun getHistory(): List<String> = readList(KEY_HISTORY)

    fun getFavorites(): List<String> = readList(KEY_FAVORITES)

    fun addHistory(word: String) {
        val updated = moveToFront(readList(KEY_HISTORY), word).take(MAX_HISTORY)
        writeList(KEY_HISTORY, updated)
    }

    fun removeHistory(word: String) {
        writeList(KEY_HISTORY, readList(KEY_HISTORY).filterNot { it == word })
    }

    fun addFavorite(word: String) {
        writeList(KEY_FAVORITES, moveToFront(readList(KEY_FAVORITES), word))
    }

    fun removeFavorite(word: String) {
        writeList(KEY_FAVORITES, readList(KEY_FAVORITES).filterNot { it == word })
    }

    fun isFavorite(word: String): Boolean = readList(KEY_FAVORITES).contains(word)

    private fun moveToFront(list: List<String>, word: String): List<String> {
        return buildList {
            add(word)
            addAll(list.filterNot { it == word })
        }
    }

    private fun readList(key: String): List<String> {
        val raw = prefs.getString(key, null) ?: return emptyList()
        val jsonArray = JSONArray(raw)
        return List(jsonArray.length()) { index -> jsonArray.optString(index) }
            .filter { it.isNotBlank() }
    }

    private fun writeList(key: String, items: List<String>) {
        val array = JSONArray()
        items.forEach(array::put)
        prefs.edit().putString(key, array.toString()).apply()
    }

    companion object {
        private const val PREFS_NAME = "dictionary_store"
        private const val KEY_HISTORY = "history"
        private const val KEY_FAVORITES = "favorites"
        private const val MAX_HISTORY = 20
    }
}
