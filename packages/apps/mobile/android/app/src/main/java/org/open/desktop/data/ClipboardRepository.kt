package org.open.desktop.data

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class ClipboardEntry(
    val text: String,
    val timestamp: Long,
)

class ClipboardRepository(
    private val context: Context,
) {
    private val clipboardManager = context.getSystemService(ClipboardManager::class.java)
    private val _entries = MutableStateFlow<List<ClipboardEntry>>(emptyList())
    val entries: StateFlow<List<ClipboardEntry>> = _entries.asStateFlow()

    var historyEnabled: Boolean = false
        private set

    private val listener =
        ClipboardManager.OnPrimaryClipChangedListener {
            captureCurrentClipboard()
        }

    fun setHistoryEnabled(enabled: Boolean) {
        if (enabled == historyEnabled) return
        historyEnabled = enabled
        if (enabled) {
            clipboardManager?.addPrimaryClipChangedListener(listener)
            captureCurrentClipboard()
        } else {
            clipboardManager?.removePrimaryClipChangedListener(listener)
        }
    }

    fun captureCurrentClipboard() {
        if (!historyEnabled) return
        val text = readCurrentText() ?: return
        val now = System.currentTimeMillis()
        _entries.value = (listOf(ClipboardEntry(text, now)) + _entries.value.filterNot { it.text == text }).take(20)
    }

    fun readCurrentText(): String? {
        val manager = clipboardManager ?: return null
        return runCatching {
            val clip = manager.primaryClip ?: return null
            if (clip.itemCount == 0) return null
            clip
                .getItemAt(0)
                .coerceToText(context)
                ?.toString()
                ?.takeIf { it.isNotBlank() }
        }.getOrNull()
    }

    fun copyText(text: String) {
        clipboardManager?.setPrimaryClip(ClipData.newPlainText("OpenDesktop clipboard", text))
    }

    fun clearHistory() {
        _entries.value = emptyList()
    }

    fun close() {
        clipboardManager?.removePrimaryClipChangedListener(listener)
    }
}
