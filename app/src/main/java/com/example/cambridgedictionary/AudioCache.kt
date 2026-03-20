package com.example.cambridgedictionary

import android.content.Context
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest

class AudioCache(private val context: Context) {

    private val cacheDir: File by lazy {
        File(context.cacheDir, "audio").apply { mkdirs() }
    }

    fun resolveCachedPath(url: String): String {
        val file = fileFor(url)
        if (file.exists() && file.length() > 0L) {
            return file.absolutePath
        }

        download(url, file)
        return file.absolutePath
    }

    fun preload(url: String?) {
        if (url.isNullOrBlank()) return
        runCatching { resolveCachedPath(url) }
    }

    private fun download(url: String, destination: File) {
        val connection = (URL(url).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 15000
            readTimeout = 15000
            instanceFollowRedirects = true
            setRequestProperty("User-Agent", USER_AGENT)
            setRequestProperty("Referer", "https://dictionary.cambridge.org/")
            setRequestProperty("Accept", "audio/mpeg,audio/*;q=0.9,*/*;q=0.8")
        }

        connection.connect()
        if (connection.responseCode !in 200..299) {
            throw IllegalStateException("Audio download failed: HTTP ${connection.responseCode}")
        }

        destination.outputStream().use { output ->
            connection.inputStream.use { input ->
                input.copyTo(output)
            }
        }
    }

    private fun fileFor(url: String): File {
        return File(cacheDir, sha1(url) + ".mp3")
    }

    private fun sha1(text: String): String {
        val digest = MessageDigest.getInstance("SHA-1").digest(text.toByteArray())
        return digest.joinToString(separator = "") { "%02x".format(it) }
    }

    companion object {
        private const val USER_AGENT =
            "Mozilla/5.0 (Linux; Android 13; Honor 70) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/123.0 Mobile Safari/537.36"
    }
}
