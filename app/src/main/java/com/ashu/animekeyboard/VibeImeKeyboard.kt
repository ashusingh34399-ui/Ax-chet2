package com.ashu.animekeyboard

import androidx.compose.animation.core.animateColor
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.weight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState

@Composable
fun VibeImeKeyboard(
    onKey: (String) -> Unit,
    keyboardHeight: Int,
    keyOpacity: Float,
    rgbEnabled: Boolean,
    rgbColor: Int,
    rainbow: Boolean,
    language: String,
    numeric: Boolean,
    password: Boolean
) {
    var shift by remember { mutableStateOf(false) }
    var symbols by remember { mutableStateOf(false) }
    var emojiPanel by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val transition = rememberInfiniteTransition(label = "vibe-rgb")
    val animatedColor by transition.animateColor(
        initialValue = Color(0xFFA855F7),
        targetValue = Color(0xFFD946EF),
        animationSpec = infiniteRepeatable(tween(if (KeyboardPrefs.batterySaver(context)) 4000 else 1800), repeatMode = androidx.compose.animation.core.RepeatMode.Reverse),
        label = "rainbow"
    )
    val neon = if (rainbow && !KeyboardPrefs.batterySaver(context)) animatedColor else Color(rgbColor)

    val rows = when {
        numeric -> listOf(listOf("1","2","3"), listOf("4","5","6"), listOf("7","8","9"), listOf("−","0","⌫"), listOf("SPACE","ENTER"))
        emojiPanel -> listOf(listOf("😀","😁","😂","🥰","😎","😭","🔥","❤️"), listOf("👍","🙏","✨","🎉","💯","😊","😉","🤔"), listOf("ABC","SPACE","⌫","ENTER"))
        language == "Hindi" -> listOf(
            listOf("ौ","ै","ा","ी","ू","ब","ह","ग","द","ज"),
            listOf("ो","े","्","ि","ु","प","र","क","त"),
            listOf("⇧","च","ट","म","न","व","ल","स","⌫"),
            listOf("?123",",","🌐","SPACE",".","ENTER")
        )
        symbols -> listOf(
            listOf("1","2","3","4","5","6","7","8","9","0"),
            listOf("@","#","$","%","&","-","+","(",")","/"),
            listOf("⇧","*","\"","'",":",";","!","?","⌫"),
            listOf("ABC",",","🌐","SPACE",".","ENTER")
        )
        else -> listOf(
            listOf("q","w","e","r","t","y","u","i","o","p"),
            listOf("a","s","d","f","g","h","j","k","l"),
            listOf("⇧","z","x","c","v","b","n","m","⌫"),
            listOf("?123",",","🌐","SPACE",".","ENTER")
        )
    }

    Column(
        Modifier.fillMaxSize().background(Color.Transparent).padding(start = 4.dp, end = 4.dp, top = 7.dp, bottom = 7.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        if (!password && !numeric && !emojiPanel) {
            Row(Modifier.fillMaxWidth().height(27.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Text(if (language == "Hindi") "हिन्दी" else language.uppercase(), color = Color.White, fontSize = 11.sp)
                Text("VIBE  ✦", color = neon, fontSize = 11.sp)
                Text("⋯", color = Color.White, fontSize = 18.sp)
            }
        }
        rows.forEachIndexed { rowIndex, row ->
            Row(Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                row.forEach { key ->
                    val weight = when (key) {
                        "SPACE" -> 4.0f
                        "?123", "ABC", "ENTER", "⌫", "⇧", "🌐" -> 1.45f
                        else -> 1f
                    }
                    val label = when {
                        key == "SPACE" -> if (language == "Hindi") "हिन्दी / English" else "English"
                        key == "ENTER" -> "↵"
                        key == "BACKSPACE" -> "⌫"
                        key.length == 1 && key[0].isLetter() && shift -> key.uppercase()
                        else -> key
                    }
                    VibeKey(
                        label = label,
                        modifier = Modifier.weight(weight).fillMaxHeight(),
                        opacity = keyOpacity,
                        outline = if (rgbEnabled) neon else Color(0xFF655A75),
                        special = key in listOf("SPACE","?123","ABC","ENTER","⌫","⇧","🌐"),
                        onClick = {
                            when (key) {
                                "⇧" -> shift = !shift
                                "?123" -> symbols = true
                                "ABC" -> { symbols = false; emojiPanel = false }
                                "🌐" -> onKey("LANGUAGE")
                                "SPACE" -> onKey("SPACE")
                                "ENTER" -> onKey("ENTER")
                                "⌫" -> onKey("BACKSPACE")
                                else -> {
                                    val out = if (shift && key.length == 1 && key[0].isLetter()) key.uppercase() else key
                                    onKey(out)
                                    if (shift) shift = false
                                }
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun VibeKey(
    label: String,
    modifier: Modifier,
    opacity: Float,
    outline: Color,
    special: Boolean,
    onClick: () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.94f else 1f, label = "key-press")
    Button(
        onClick = onClick,
        modifier = modifier.scale(scale),
        interactionSource = interaction,
        shape = RoundedCornerShape(9.dp),
        border = BorderStroke(1.dp, outline.copy(alpha = if (special) 0.95f else 0.72f)),
        colors = ButtonDefaults.buttonColors(
            containerColor = (if (special) Color(0xFF36244A) else Color(0xFF1C1928)).copy(alpha = opacity.coerceIn(0.25f, 1f)),
            contentColor = Color.White
        ),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp, pressedElevation = 2.dp)
    ) {
        Text(label, fontSize = when (label) { "English", "हिन्दी / English" -> 9.sp; "↵", "⌫", "⇧" -> 17.sp; else -> 16.sp })
    }
}
