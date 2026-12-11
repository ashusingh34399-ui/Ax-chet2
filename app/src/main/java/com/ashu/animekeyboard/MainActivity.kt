package com.ashu.animekeyboard

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private val requestVideo = 4102

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val pad = (20 * resources.displayMetrics.density).toInt()
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(pad, pad, pad, pad)
            setBackgroundColor(0xFF090B14.toInt())
        }
        val title = TextView(this).apply {
            text = "ANIME VIDEO KEYBOARD"
            textSize = 24f
            setTextColor(0xFFFFFFFF.toInt())
            gravity = Gravity.CENTER
        }
        val subtitle = TextView(this).apply {
            text = "Choose a looping video background, then enable the keyboard in Android Settings."
            textSize = 14f
            setTextColor(0xFFB9C0D8.toInt())
            gravity = Gravity.CENTER
            setPadding(0, pad, 0, pad)
        }
        val choose = Button(this).apply {
            text = "Choose keyboard video"
            setOnClickListener {
                val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                    addCategory(Intent.CATEGORY_OPENABLE)
                    type = "video/*"
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION)
                }
                startActivityForResult(intent, requestVideo)
            }
        }
        val enable = Button(this).apply {
            text = "Enable keyboard"
            setOnClickListener { startActivity(Intent("android.settings.INPUT_METHOD_SETTINGS")) }
        }
        val select = Button(this).apply {
            text = "Select keyboard"
            setOnClickListener {
                val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
                imm.showInputMethodPicker()
            }
        }
        layout.addView(title)
        layout.addView(subtitle)
        layout.addView(choose)
        layout.addView(enable)
        layout.addView(select)
        setContentView(layout)
    }

    @Deprecated("Deprecated in Android API, kept for broad device compatibility")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == requestVideo && resultCode == RESULT_OK) {
            val uri: Uri? = data?.data
            if (uri != null) {
                try {
                    contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    getSharedPreferences("keyboard_prefs", MODE_PRIVATE)
                        .edit().putString("video_uri", uri.toString()).apply()
                    Toast.makeText(this, "Video saved. Open the keyboard to preview it.", Toast.LENGTH_LONG).show()
                } catch (_: Exception) {
                    Toast.makeText(this, "Couldn't save this video. Please choose another file.", Toast.LENGTH_LONG).show()
                }
            }
        }
    }
}
