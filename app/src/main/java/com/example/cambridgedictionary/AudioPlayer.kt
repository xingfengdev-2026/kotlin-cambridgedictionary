package com.example.cambridgedictionary

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.util.Log

class AudioPlayer(private val context: Context) {

    private var mediaPlayer: MediaPlayer? = null

    fun play(url: String, onCompletion: () -> Unit = {}, onError: (String) -> Unit = {}) {
        stop()
        mediaPlayer = MediaPlayer().apply {
            setAudioAttributes(
                AudioAttributes.Builder()
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .build()
            )
            setOnErrorListener { _, what, extra ->
                Log.e(TAG, "MediaPlayer error what=$what extra=$extra url=$url")
                onError("Audio error ($what/$extra)")
                stop()
                true
            }
            setOnPreparedListener {
                Log.d(TAG, "Audio prepared for $url")
                it.start()
            }
            setDataSource(url)
            setOnCompletionListener {
                Log.d(TAG, "Audio completed for $url")
                stop()
                onCompletion()
            }
            Log.d(TAG, "Preparing audio for $url")
            prepareAsync()
        }
    }

    fun stop() {
        mediaPlayer?.run {
            runCatching { stop() }
            release()
        }
        mediaPlayer = null
    }

    companion object {
        private const val TAG = "CamWordAudio"
    }
}
