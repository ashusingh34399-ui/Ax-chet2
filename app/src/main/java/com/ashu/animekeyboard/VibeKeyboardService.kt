package com.ashu.animekeyboard

import android.inputmethodservice.InputMethodService
import android.net.Uri
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.FrameLayout
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.ViewTreeLifecycleOwner
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView

class VibeKeyboardService : InputMethodService(), LifecycleOwner {
    private val serviceLifecycle = LifecycleRegistry(this)
    override val lifecycle: Lifecycle get() = serviceLifecycle

    override fun onCreate() {
        super.onCreate()
        serviceLifecycle.handleLifecycleEvent(Lifecycle.Event.ON_CREATE)
    }
    private var player: ExoPlayer? = null
    private var playerView: PlayerView? = null
    private var composeView: ComposeView? = null

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()

    override fun onEvaluateFullscreenMode(): Boolean = false

    override fun onCreateInputView(): View {
        val root = FrameLayout(this).apply {
            setBackgroundColor(android.graphics.Color.rgb(9, 6, 17))
            ViewTreeLifecycleOwner.set(this, this@VibeKeyboardService)
        }
        val video = PlayerView(this).apply {
            useController = false
            resizeMode = AspectRatioFrameLayout.RESIZE_MODE_ZOOM
            setShutterBackgroundColor(android.graphics.Color.rgb(9, 6, 17))
        }
        playerView = video
        root.addView(video, FrameLayout.LayoutParams(-1, -1))

        val compose = ComposeView(this).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnDetachedFromWindow)
            setContent {
                VibeImeKeyboard(
                    onKey = { key -> handleKey(key) },
                    keyboardHeight = KeyboardPrefs.heightDp(this@VibeKeyboardService),
                    keyOpacity = KeyboardPrefs.keyOpacity(this@VibeKeyboardService),
                    rgbEnabled = KeyboardPrefs.rgbEnabled(this@VibeKeyboardService),
                    rgbColor = KeyboardPrefs.rgbColor(this@VibeKeyboardService),
                    rainbow = KeyboardPrefs.rainbow(this@VibeKeyboardService),
                    language = KeyboardPrefs.language(this@VibeKeyboardService),
                    numeric = currentInputEditorInfo?.let { (it.inputType and android.text.InputType.TYPE_MASK_CLASS) == android.text.InputType.TYPE_CLASS_NUMBER } == true,
                    password = currentInputEditorInfo?.let { (it.inputType and android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD) != 0 } == true
                )
            }
        }
        composeView = compose
        root.addView(compose, FrameLayout.LayoutParams(-1, -1))
        root.layoutParams = FrameLayout.LayoutParams(-1, dp(KeyboardPrefs.heightDp(this)))
        return root
    }

    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        if (serviceLifecycle.currentState == Lifecycle.State.CREATED || serviceLifecycle.currentState == Lifecycle.State.STOPPED) {
            serviceLifecycle.handleLifecycleEvent(Lifecycle.Event.ON_START)
        }
        serviceLifecycle.handleLifecycleEvent(Lifecycle.Event.ON_RESUME)
        startBackgroundVideo()
        composeView?.requestLayout()
    }

    private fun startBackgroundVideo() {
        val uri = KeyboardPrefs.videoUri(this)
        if (uri == null) {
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
            playerView?.alpha = KeyboardPrefs.brightness(this).coerceIn(0.15f, 1f)
            if (player?.currentMediaItem?.localConfiguration?.uri != uri) {
                player?.setMediaItem(MediaItem.fromUri(uri))
                player?.prepare()
            }
            if (!KeyboardPrefs.batterySaver(this)) player?.play() else player?.pause()
        } catch (_: Exception) {
            releasePlayer()
        }
    }

    private fun handleKey(key: String) {
        val connection = currentInputConnection ?: return
        when (key) {
            "BACKSPACE" -> {
                val selected = connection.getSelectedText(0)
                if (!selected.isNullOrEmpty()) connection.commitText("", 1)
                else connection.deleteSurroundingText(1, 0)
            }
            "SPACE" -> {
                if (KeyboardPrefs.language(this) == "Hinglish") transliterateLastWord()
                connection.commitText(" ", 1)
            }
            "ENTER" -> {
                val action = currentInputEditorInfo?.imeOptions?.and(EditorInfo.IME_MASK_ACTION) ?: EditorInfo.IME_ACTION_NONE
                if (action != EditorInfo.IME_ACTION_NONE && action != EditorInfo.IME_ACTION_UNSPECIFIED) connection.performEditorAction(action)
                else connection.commitText("\n", 1)
            }
            else -> connection.commitText(key, 1)
        }
    }

    private fun transliterateLastWord() {
        val connection = currentInputConnection ?: return
        val before = connection.getTextBeforeCursor(32, 0)?.toString() ?: return
        val word = before.takeLastWhile { it.isLetter() }
        val map = mapOf(
            "namaste" to "नमस्ते", "namaskar" to "नमस्कार", "mera" to "मेरा", "meri" to "मेरी",
            "tum" to "तुम", "kaise" to "कैसे", "ho" to "हो", "hai" to "है", "hain" to "हैं",
            "kya" to "क्या", "kyu" to "क्यों", "nahi" to "नहीं", "acha" to "अच्छा",
            "achha" to "अच्छा", "bhai" to "भाई", "dost" to "दोस्त", "pyaar" to "प्यार",
            "shukriya" to "शुक्रिया", "dhanyawad" to "धन्यवाद", "ka" to "का", "ki" to "की",
            "ke" to "के", "mein" to "में", "main" to "मैं", "aap" to "आप", "hum" to "हम"
        )
        val hindi = map[word.lowercase()] ?: return
        connection.deleteSurroundingText(word.length, 0)
        connection.commitText(hindi, 1)
    }

    override fun onFinishInputView(finishingInput: Boolean) {
        super.onFinishInputView(finishingInput)
        player?.pause()
        if (serviceLifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
            serviceLifecycle.handleLifecycleEvent(Lifecycle.Event.ON_PAUSE)
        }
        if (serviceLifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) {
            serviceLifecycle.handleLifecycleEvent(Lifecycle.Event.ON_STOP)
        }
    }

    private fun releasePlayer() {
        playerView?.player = null
        player?.release()
        player = null
    }

    override fun onDestroy() {
        releasePlayer()
        if (serviceLifecycle.currentState != Lifecycle.State.DESTROYED) {
            serviceLifecycle.handleLifecycleEvent(Lifecycle.Event.ON_DESTROY)
        }
        super.onDestroy()
    }
}
