package com.example.cambridgedictionary

import android.content.ActivityNotFoundException
import android.content.ClipDescription
import android.content.ClipboardManager
import android.content.Intent
import android.media.AudioManager
import android.net.Uri
import android.os.Bundle
import android.view.KeyEvent
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlin.concurrent.thread

class MainActivity : AppCompatActivity() {

    private lateinit var wordInput: EditText
    private lateinit var favoriteButton: ImageButton
    private lateinit var historyRecycler: RecyclerView
    private lateinit var favoritesRecycler: RecyclerView
    private lateinit var clipboardBanner: View
    private lateinit var clipboardText: TextView
    private lateinit var clipboardSearchButton: Button
    private lateinit var progressBar: ProgressBar
    private lateinit var resultCard: View
    private lateinit var emptyState: TextView
    private lateinit var openInBrowserButton: Button
    private lateinit var headwordText: TextView
    private lateinit var ukIpaText: TextView
    private lateinit var usIpaText: TextView
    private lateinit var mainChineseText: TextView
    private lateinit var extraExamplesText: TextView
    private lateinit var senseRecycler: RecyclerView
    private lateinit var playUkButton: ImageButton
    private lateinit var playUsButton: ImageButton

    private lateinit var historyAdapter: WordAdapter
    private lateinit var favoritesAdapter: WordAdapter
    private lateinit var senseAdapter: SenseAdapter

    private val store by lazy { WordStore(this) }
    private val repository by lazy { CambridgeRepository() }
    private val audioPlayer by lazy { AudioPlayer(this) }
    private val audioCache by lazy { AudioCache(this) }

    private var currentWord: String? = null
    private var currentEntry: DictionaryEntry? = null
    private var clipboardCandidate: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        bindViews()
        setupLists()
        setupActions()
        refreshSavedWords()

        if (savedInstanceState == null) {
            lookupWord(DEFAULT_WORD, saveToHistory = false, updateInput = true)
        }

        showClipboardSuggestionIfAvailable()

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                isEnabled = false
                onBackPressedDispatcher.onBackPressed()
            }
        })
    }

    override fun onResume() {
        super.onResume()
        showClipboardSuggestionIfAvailable()
    }

    override fun onDestroy() {
        audioPlayer.stop()
        super.onDestroy()
    }

    private fun bindViews() {
        wordInput = findViewById(R.id.wordInput)
        favoriteButton = findViewById(R.id.favoriteButton)
        historyRecycler = findViewById(R.id.historyRecycler)
        favoritesRecycler = findViewById(R.id.favoritesRecycler)
        clipboardBanner = findViewById(R.id.clipboardBanner)
        clipboardText = findViewById(R.id.clipboardText)
        clipboardSearchButton = findViewById(R.id.clipboardSearchButton)
        progressBar = findViewById(R.id.progressBar)
        resultCard = findViewById(R.id.resultCard)
        emptyState = findViewById(R.id.emptyState)
        openInBrowserButton = findViewById(R.id.openInBrowserButton)
        headwordText = findViewById(R.id.headwordText)
        ukIpaText = findViewById(R.id.ukIpaText)
        usIpaText = findViewById(R.id.usIpaText)
        mainChineseText = findViewById(R.id.mainChineseText)
        extraExamplesText = findViewById(R.id.extraExamplesText)
        senseRecycler = findViewById(R.id.senseRecycler)
        playUkButton = findViewById(R.id.playUkButton)
        playUsButton = findViewById(R.id.playUsButton)
    }

    private fun setupLists() {
        historyAdapter = WordAdapter(
            onWordClick = { lookupWord(it, saveToHistory = false, updateInput = true) },
            onWordLongClick = { confirmDeleteWord(it, isFavorite = false) }
        )
        favoritesAdapter = WordAdapter(
            onWordClick = { lookupWord(it, saveToHistory = false, updateInput = true) },
            onWordLongClick = { confirmDeleteWord(it, isFavorite = true) }
        )
        senseAdapter = SenseAdapter()

        historyRecycler.layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        historyRecycler.adapter = historyAdapter

        favoritesRecycler.layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        favoritesRecycler.adapter = favoritesAdapter

        senseRecycler.layoutManager = LinearLayoutManager(this)
        senseRecycler.adapter = senseAdapter
    }

    private fun setupActions() {
        findViewById<View>(R.id.searchButton).setOnClickListener { searchFromInput() }
        findViewById<View>(R.id.pasteButton).setOnClickListener { pasteAndSearch() }
        findViewById<View>(R.id.refreshButton).setOnClickListener {
            currentWord?.let { lookupWord(it, saveToHistory = false, updateInput = false) }
        }
        findViewById<View>(R.id.backButton).setOnClickListener {
            val previous = store.getHistory().drop(1).firstOrNull()
            if (previous != null) lookupWord(previous, saveToHistory = false, updateInput = true)
        }
        findViewById<View>(R.id.forwardButton).setOnClickListener {
            currentWord?.let { lookupWord(it, saveToHistory = false, updateInput = false) }
        }
        favoriteButton.setOnClickListener { toggleFavorite() }
        clipboardSearchButton.setOnClickListener {
            clipboardCandidate?.let { lookupWord(it, saveToHistory = true, updateInput = true) }
            clipboardBanner.isVisible = false
        }
        findViewById<View>(R.id.clipboardDismissButton).setOnClickListener {
            clipboardBanner.isVisible = false
        }
        openInBrowserButton.setOnClickListener {
            currentWord?.let(::openInBrowser)
        }

        playUkButton.setOnClickListener {
            currentEntry?.ukAudioUrl?.let { url ->
                ensureAudibleVolume()
                playAudio(url)
            } ?: Toast.makeText(this, R.string.no_audio, Toast.LENGTH_SHORT).show()
        }
        playUsButton.setOnClickListener {
            currentEntry?.usAudioUrl?.let { url ->
                ensureAudibleVolume()
                playAudio(url)
            } ?: Toast.makeText(this, R.string.no_audio, Toast.LENGTH_SHORT).show()
        }

        wordInput.setOnEditorActionListener { _, actionId, event ->
            val isEnter = event?.keyCode == KeyEvent.KEYCODE_ENTER && event.action == KeyEvent.ACTION_DOWN
            if (actionId == EditorInfo.IME_ACTION_SEARCH || isEnter) {
                searchFromInput()
                true
            } else {
                false
            }
        }
    }

    private fun searchFromInput() {
        val word = sanitizeWord(wordInput.text?.toString())
        if (word == null) {
            Toast.makeText(this, R.string.empty_word_message, Toast.LENGTH_SHORT).show()
            return
        }
        lookupWord(word, saveToHistory = true, updateInput = true)
    }

    private fun pasteAndSearch() {
        val clipboard = getSystemService(ClipboardManager::class.java)
        val text = clipboard.primaryClip?.getItemAt(0)?.coerceToText(this)?.toString()
        val word = sanitizeWord(text)
        if (word == null) {
            Toast.makeText(this, R.string.clipboard_invalid_message, Toast.LENGTH_SHORT).show()
            return
        }
        lookupWord(word, saveToHistory = true, updateInput = true)
    }

    private fun lookupWord(word: String, saveToHistory: Boolean, updateInput: Boolean) {
        currentWord = word
        if (updateInput) {
            wordInput.setText(word)
            wordInput.setSelection(word.length)
        }
        if (saveToHistory) {
            store.addHistory(word)
            refreshSavedWords()
        }
        showLoading(true)
        emptyState.isVisible = false
        openInBrowserButton.isVisible = false

        thread {
            val result = repository.lookup(word)
            runOnUiThread {
                showLoading(false)
                result.onSuccess { entry ->
                    currentEntry = entry
                    renderEntry(entry)
                    updateFavoriteIcon()
                    openInBrowserButton.isVisible = false
                    thread {
                        audioCache.preload(entry.ukAudioUrl)
                        audioCache.preload(entry.usAudioUrl)
                    }
                }.onFailure {
                    showLookupFailure(word)
                }
            }
        }
    }

    private fun renderEntry(entry: DictionaryEntry) {
        resultCard.isVisible = true
        headwordText.text = entry.word
        ukIpaText.text = formatIpa("UK", entry.ukIpa)
        usIpaText.text = formatIpa("US", entry.usIpa)
        mainChineseText.text = entry.senses.mapNotNull { it.chineseDefinition }.firstOrNull().orEmpty()
        mainChineseText.isVisible = mainChineseText.text.isNotBlank()
        playUkButton.isEnabled = !entry.ukAudioUrl.isNullOrBlank()
        playUsButton.isEnabled = !entry.usAudioUrl.isNullOrBlank()
        playUkButton.alpha = if (playUkButton.isEnabled) 1f else 0.35f
        playUsButton.alpha = if (playUsButton.isEnabled) 1f else 0.35f
        senseAdapter.submitList(entry.senses)
        extraExamplesText.isVisible = entry.examples.isNotEmpty()
        extraExamplesText.text = entry.examples.joinToString(separator = "\n") { "- $it" }
    }

    private fun formatIpa(region: String, ipa: String?): String {
        return if (ipa.isNullOrBlank()) "$region: -" else "$region: /$ipa/"
    }

    private fun showLoading(loading: Boolean) {
        progressBar.isVisible = loading
        resultCard.isVisible = !loading && currentEntry != null
    }

    private fun showLookupFailure(word: String) {
        currentEntry = null
        resultCard.isVisible = false
        emptyState.isVisible = true
        emptyState.text = getString(R.string.lookup_failed, word)
        openInBrowserButton.isVisible = true
    }

    private fun openInBrowser(word: String) {
        val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse(repository.buildLookupUrl(word)))
        try {
            startActivity(browserIntent)
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(this, R.string.no_browser_found, Toast.LENGTH_SHORT).show()
        }
    }

    private fun ensureAudibleVolume() {
        val audioManager = getSystemService(AudioManager::class.java)
        val current = audioManager?.getStreamVolume(AudioManager.STREAM_MUSIC) ?: return
        if (current == 0) {
            audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, 6, 0)
        }
    }

    private fun playAudio(url: String) {
        thread {
            runCatching {
                audioCache.resolveCachedPath(url)
            }.onSuccess { localPath ->
                runOnUiThread {
                    audioPlayer.play(
                        localPath,
                        onError = { message -> Toast.makeText(this, message, Toast.LENGTH_SHORT).show() }
                    )
                }
            }.onFailure {
                runOnUiThread {
                    audioPlayer.play(
                        url,
                        onError = { message -> Toast.makeText(this, message, Toast.LENGTH_SHORT).show() }
                    )
                }
            }
        }
    }

    private fun refreshSavedWords() {
        historyAdapter.submitList(store.getHistory())
        favoritesAdapter.submitList(store.getFavorites())
        findViewById<TextView>(R.id.historyEmpty).isVisible = store.getHistory().isEmpty()
        findViewById<TextView>(R.id.favoritesEmpty).isVisible = store.getFavorites().isEmpty()
        updateFavoriteIcon()
    }

    private fun toggleFavorite() {
        val word = currentWord ?: sanitizeWord(wordInput.text?.toString()) ?: return
        if (store.isFavorite(word)) {
            store.removeFavorite(word)
            Toast.makeText(this, getString(R.string.favorite_removed, word), Toast.LENGTH_SHORT).show()
        } else {
            store.addFavorite(word)
            Toast.makeText(this, getString(R.string.favorite_added, word), Toast.LENGTH_SHORT).show()
        }
        refreshSavedWords()
    }

    private fun confirmDeleteWord(word: String, isFavorite: Boolean) {
        val messageRes = if (isFavorite) R.string.delete_favorite_message else R.string.delete_history_message
        MaterialAlertDialogBuilder(this)
            .setTitle(word)
            .setMessage(getString(messageRes, word))
            .setNegativeButton(R.string.cancel, null)
            .setPositiveButton(R.string.delete) { _, _ ->
                if (isFavorite) store.removeFavorite(word) else store.removeHistory(word)
                refreshSavedWords()
            }
            .show()
    }

    private fun updateFavoriteIcon() {
        val word = currentWord
        favoriteButton.setImageResource(
            if (word != null && store.isFavorite(word)) R.drawable.ic_star_filled else R.drawable.ic_star_outline
        )
    }

    private fun showClipboardSuggestionIfAvailable() {
        val clipboard = getSystemService(ClipboardManager::class.java)
        val hasText = clipboard.primaryClipDescription?.hasMimeType(ClipDescription.MIMETYPE_TEXT_PLAIN) == true ||
            clipboard.primaryClipDescription?.hasMimeType(ClipDescription.MIMETYPE_TEXT_HTML) == true
        if (!hasText) {
            clipboardCandidate = null
            clipboardBanner.isVisible = false
            return
        }

        val text = clipboard.primaryClip?.getItemAt(0)?.coerceToText(this)?.toString()
        val word = sanitizeWord(text)
        if (word == null || word.equals(currentWord, ignoreCase = true)) {
            clipboardCandidate = null
            clipboardBanner.isVisible = false
            return
        }

        clipboardCandidate = word
        clipboardText.text = getString(R.string.clipboard_detected, word)
        clipboardBanner.isVisible = true
    }

    private fun sanitizeWord(raw: String?): String? {
        val cleaned = raw
            ?.trim()
            ?.replace("\\s+".toRegex(), " ")
            ?.substringBefore('/')
            ?.substringBefore('?')
            ?.substringBefore('#')
            ?.lowercase()
            ?.replace(" ", "-")

        return cleaned?.takeIf { it.matches(Regex("[a-zA-Z\\-'. ]+")) }?.replace(" ", "-")
    }

    companion object {
        private const val DEFAULT_WORD = "welcome"
    }
}
