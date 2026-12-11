package com.ashu.animekeyboard

import android.content.Context
import android.net.Uri

object KeyboardPrefs {
    private const val FILE = "vibe_keyboard_settings"
    private fun prefs(context: Context) = context.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    fun videoUri(context: Context): Uri? = prefs(context).getString("video_uri", null)?.let(Uri::parse)
    fun setVideoUri(context: Context, uri: Uri?) {
        prefs(context).edit().putString("video_uri", uri?.toString()).apply()
    }
    fun brightness(context: Context) = prefs(context).getFloat("brightness", 0.82f)
    fun setBrightness(context: Context, value: Float) = prefs(context).edit().putFloat("brightness", value.coerceIn(0f, 1f)).apply()
    fun keyOpacity(context: Context) = prefs(context).getFloat("key_opacity", 0.78f)
    fun setKeyOpacity(context: Context, value: Float) = prefs(context).edit().putFloat("key_opacity", value.coerceIn(0.25f, 1f)).apply()
    fun rgbEnabled(context: Context) = prefs(context).getBoolean("rgb_enabled", true)
    fun setRgbEnabled(context: Context, value: Boolean) = prefs(context).edit().putBoolean("rgb_enabled", value).apply()
    fun rgbColor(context: Context) = prefs(context).getLong("rgb_color", 0xFFA855F7L).toInt()
    fun setRgbColor(context: Context, value: Int) = prefs(context).edit().putLong("rgb_color", value.toLong()).apply()
    fun rainbow(context: Context) = prefs(context).getBoolean("rainbow", false)
    fun setRainbow(context: Context, value: Boolean) = prefs(context).edit().putBoolean("rainbow", value).apply()
    fun batterySaver(context: Context) = prefs(context).getBoolean("battery_saver", false)
    fun setBatterySaver(context: Context, value: Boolean) = prefs(context).edit().putBoolean("battery_saver", value).apply()
    fun heightDp(context: Context) = prefs(context).getInt("height_dp", 280)
    fun setHeightDp(context: Context, value: Int) = prefs(context).edit().putInt("height_dp", value.coerceIn(240, 360)).apply()
    fun language(context: Context) = prefs(context).getString("language", "English") ?: "English"
    fun setLanguage(context: Context, value: String) = prefs(context).edit().putString("language", value).apply()
}
