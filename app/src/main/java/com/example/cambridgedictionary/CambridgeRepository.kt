package com.example.cambridgedictionary

import java.io.BufferedInputStream
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

class CambridgeRepository(
    private val parser: CambridgeParser = CambridgeParser()
) {

    fun buildLookupUrl(word: String): String {
        val encodedWord = URLEncoder.encode(word, StandardCharsets.UTF_8.toString())
        return "$BASE_URL$encodedWord"
    }

    fun lookup(word: String): Result<DictionaryEntry> {
        return runCatching {
            val url = URL(buildLookupUrl(word))
            val connection = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 15000
                readTimeout = 15000
                setRequestProperty("User-Agent", USER_AGENT)
                setRequestProperty("Accept-Language", "en-US,en;q=0.9,zh-TW;q=0.8")
                instanceFollowRedirects = true
            }

            connection.connect()
            val code = connection.responseCode
            if (code !in 200..299) {
                throw IllegalStateException("HTTP $code")
            }

            val html = BufferedInputStream(connection.inputStream).bufferedReader().use { it.readText() }
            parser.parse(html) ?: throw IllegalStateException("No dictionary entry found")
        }
    }

    companion object {
        private const val BASE_URL =
            "https://dictionary.cambridge.org/us/dictionary/english-chinese-traditional/"
        private const val USER_AGENT =
            "Mozilla/5.0 (Linux; Android 13; Honor 70) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/123.0 Mobile Safari/537.36"
    }
}
