package com.ashu.animekeyboard

import android.inputmethodservice.InputMethodService
import android.net.Uri
import android.view.View
import android.widget.FrameLayout
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView

class AnimeKeyboardService : InputMethodService() {
    private var player: ExoPlayer? = null
    private var playerView: PlayerView? = null
    private var keyboardView: KeyboardCanvasView? = null

    override fun onCreateInputView(): View {
        val density = resources.displayMetrics.density
        val root = FrameLayout(this).apply {
            setBackgroundColor(0xFF101426.toInt())
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                (270 * density).toInt()
            )
        }
        val video = PlayerView(this).apply {
            useController = false
            resizeMode = AspectRatioFrameLayout.RESIZE_MODE_ZOOM
            setShutterBackgroundColor(0xFF101426.toInt())
            alpha = 0.72f
        }
        playerView = video
        root.addView(video, FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.MATCH_PARENT
        ))
        val keys = KeyboardCanvasView(this) { key -> handleKey(key) }
        keyboardView = keys
        root.addView(keys, FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.MATCH_PARENT
        ))
        return root
    }

    override fun onStartInputView(info: android.view.inputmethod.EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        startBackgroundVideo()
        keyboardView?.invalidate()
    }

    private fun startBackgroundVideo() {
        val rawUri = getSharedPreferences("keyboard_prefs", MODE_PRIVATE).getString("video_uri", null)
        if (rawUri.isNullOrBlank()) {
            playerView?.player = null
            releasePlayer()
            return
        }
        try {
            if (player == null) {
                player = ExoPlayer.Builder(this).build().apply {
                    repeatMode = Player.REPEAT_MODE_ONE
                    volume = 0f
                    playWhenReady = true
                }
            }
            playerView?.player = player
            player?.setMediaItem(MediaItem.fromUri(Uri.parse(rawUri)))
            player?.prepare()
            player?.play()
        } catch (_: Exception) {
            releasePlayer()
        }
    }

    private fun handleKey(key: String) {
        val connection = currentInputConnection ?: return
        when (key) {
            "⌫" -> {
                val selected = connection.getSelectedText(0)
                if (!selected.isNullOrEmpty()) connection.commitText("", 1)
                else connection.deleteSurroundingText(1, 0)
            }
            "↵" -> connection.commitText("\n", 1)
            "SPACE" -> connection.commitText(" ", 1)
            else -> connection.commitText(key, 1)
        }
    }

    private fun releasePlayer() {
        playerView?.player = null
        player?.release()
        player = null
    }

    override fun onFinishInputView(finishingInput: Boolean) {
        super.onFinishInputView(finishingInput)
        player?.pause()
    }

    override fun onDestroy() {
        releasePlayer()
        super.onDestroy()
    }
}
