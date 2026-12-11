package com.ashu.animekeyboard

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.view.inputmethod.InputMethodManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: android.os.Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { VibeTheme { VibeDashboard() } }
    }
}

private val Purple = Color(0xFFA855F7)
private val Deep = Color(0xFF090611)
private val Panel = Color(0xFF171020)

@Composable
private fun VibeTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = darkColorScheme(primary = Purple, secondary = Color(0xFFD946EF), background = Deep, surface = Panel, onPrimary = Color.White, onBackground = Color.White, onSurface = Color.White), content = content)
}

@Composable
private fun VibeDashboard() {
    val context = LocalContext.current
    var video by remember { mutableStateOf(KeyboardPrefs.videoUri(context)) }
    var brightness by remember { mutableFloatStateOf(KeyboardPrefs.brightness(context)) }
    var opacity by remember { mutableFloatStateOf(KeyboardPrefs.keyOpacity(context)) }
    var rgb by remember { mutableStateOf(KeyboardPrefs.rgbEnabled(context)) }
    var rainbow by remember { mutableStateOf(KeyboardPrefs.rainbow(context)) }
    var saver by remember { mutableStateOf(KeyboardPrefs.batterySaver(context)) }
    var height by remember { mutableFloatStateOf(KeyboardPrefs.heightDp(context).toFloat()) }
    var language by remember { mutableStateOf(KeyboardPrefs.language(context)) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
                KeyboardPrefs.setVideoUri(context, uri)
                video = uri
            } catch (_: Exception) {
                android.widget.Toast.makeText(context, "Unable to keep access to this video. Choose another file.", android.widget.Toast.LENGTH_LONG).show()
            }
        }
    }

    val component = ComponentName(context, AnimeKeyboardService::class.java)
    val enabled = Settings.Secure.getString(context.contentResolver, Settings.Secure.ENABLED_INPUT_METHODS)?.contains(component.flattenToString()) == true
    val selected = Settings.Secure.getString(context.contentResolver, Settings.Secure.DEFAULT_INPUT_METHOD)?.contains(component.flattenToString()) == true

    Column(Modifier.fillMaxSize().background(Deep).verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Column {
                Text("VIBE KEYBOARD", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.ExtraBold)
                Text("YOUR VIDEO. YOUR STYLE. YOUR KEYBOARD.", color = Color(0xFFB8A9C9), fontSize = 10.sp, letterSpacing = 1.sp)
            }
            Text("✦", color = Purple, fontSize = 34.sp)
        }

        Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("LIVE KEYBOARD PREVIEW", color = Purple, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                KeyboardPreview()
                Text(if (video == null) "No video selected • Purple default background" else "Your video background is selected", color = Color(0xFFB8A9C9), fontSize = 12.sp)
                VibeButton("＋  Choose video background") { picker.launch(arrayOf("video/*")) }
                if (video != null) VibeButton("Remove selected video", outlined = true) { KeyboardPrefs.setVideoUri(context, null); video = null }
            }
        }

        Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("KEYBOARD CUSTOMIZATION", color = Purple, fontWeight = FontWeight.Bold)
                SettingSlider("Video brightness", brightness, (brightness * 100).toInt().toString() + "%") { brightness = it; KeyboardPrefs.setBrightness(context, it) }
                SettingSlider("Key transparency", opacity, (opacity * 100).toInt().toString() + "%") { opacity = it; KeyboardPrefs.setKeyOpacity(context, it) }
                SettingSlider("Keyboard height", (height - 240f) / 120f, height.toInt().toString() + " dp") { height = 240f + it * 120f; KeyboardPrefs.setHeightDp(context, height.toInt()) }
                ToggleRow("RGB neon lighting", rgb) { rgb = it; KeyboardPrefs.setRgbEnabled(context, it) }
                ToggleRow("Rainbow RGB", rainbow) { rainbow = it; KeyboardPrefs.setRainbow(context, it) }
                ToggleRow("Battery saver", saver) { saver = it; KeyboardPrefs.setBatterySaver(context, it) }
                Text("Language layout", color = Color.White, fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("English", "Hindi", "Hinglish").forEach { item ->
                        VibeButton(item, outlined = language != item, modifier = Modifier.weight(1f)) { language = item; KeyboardPrefs.setLanguage(context, item) }
                    }
                }
            }
        }

        Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("ACTIVATE VIBE KEYBOARD", color = Purple, fontWeight = FontWeight.Bold)
                StatusLine("Keyboard enabled", enabled)
                StatusLine("Selected as current keyboard", selected)
                VibeButton("1. Enable VIBE KEYBOARD") { context.startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)) }
                VibeButton("2. Select VIBE KEYBOARD") { (context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager).showInputMethodPicker() }
                Text("Android displays its own security confirmation when enabling a keyboard. VIBE never bypasses this screen.", color = Color(0xFFB8A9C9), fontSize = 11.sp)
            }
        }
        Text("Privacy first • Videos stay on your device • Typed text is not collected", color = Color(0xFFB8A9C9), fontSize = 11.sp)
        Spacer(Modifier.height(10.dp))
    }
}

@Composable
private fun KeyboardPreview() {
    Column(Modifier.fillMaxWidth().background(Color(0xFF21172D), RoundedCornerShape(14.dp)).padding(8.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
        listOf("Q W E R T Y U I O P", "A S D F G H J K L", "⇧ Z X C V B N M ⌫", "?123       English       ↵").forEach { line ->
            Text(line, Modifier.fillMaxWidth().background(Color(0xAA3B2A51), RoundedCornerShape(7.dp)).padding(vertical = 10.dp), color = Color.White, fontSize = 14.sp)
        }
    }
}

@Composable
private fun SettingSlider(title: String, value: Float, trailing: String, onChange: (Float) -> Unit) {
    Column {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(title, color = Color.White, fontSize = 13.sp)
            Text(trailing, color = Purple, fontSize = 12.sp)
        }
        Slider(value = value.coerceIn(0f, 1f), onValueChange = onChange, colors = SliderDefaults.colors(thumbColor = Purple, activeTrackColor = Purple))
    }
}

@Composable
private fun ToggleRow(title: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
        Text(title, color = Color.White, fontSize = 13.sp)
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

@Composable
private fun StatusLine(title: String, active: Boolean) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(title, color = Color.White, fontSize = 13.sp)
        Text(if (active) "ACTIVE" else "NOT ACTIVE", color = if (active) Color(0xFF65D69A) else Color(0xFFFFB86B), fontSize = 11.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun VibeButton(text: String, outlined: Boolean = false, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Button(onClick = onClick, modifier = modifier.fillMaxWidth().height(48.dp), shape = RoundedCornerShape(14.dp), colors = ButtonDefaults.buttonColors(containerColor = if (outlined) Color.Transparent else Color(0xFF7C3AED), contentColor = Color.White), border = BorderStroke(1.dp, Purple)) {
        Text(text, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
    }
}
