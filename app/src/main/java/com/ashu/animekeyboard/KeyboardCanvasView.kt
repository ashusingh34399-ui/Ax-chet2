package com.ashu.animekeyboard

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.view.MotionEvent
import android.view.View
import kotlin.math.max

class KeyboardCanvasView(context: Context, private val onKey: (String) -> Unit) : View(context) {
    private val density = resources.displayMetrics.density
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private var shift = false
    private var symbols = false
    private var downIndex = -1

    private val letters = listOf(
        listOf("q","w","e","r","t","y","u","i","o","p"),
        listOf("a","s","d","f","g","h","j","k","l"),
        listOf("⇧","z","x","c","v","b","n","m","⌫"),
        listOf("?123",",","SPACE",".","↵")
    )
    private val nums = listOf(
        listOf("1","2","3","4","5","6","7","8","9","0"),
        listOf("@","#","$","%","&","-","+","(",")","/"),
        listOf("⇧","*","“","' ",":",";","!","?","⌫"),
        listOf("ABC",",","SPACE",".","↵")
    )

    private fun rows() = if (symbols) nums else letters
    private fun dp(value: Float) = value * density

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val rowList = rows()
        val horizontalPad = dp(5f)
        val gap = dp(5f)
        val top = dp(8f)
        val bottom = dp(8f)
        val rowGap = dp(8f)
        val rowHeight = max(dp(42f), (height - top - bottom - rowGap * 3f) / 4f)

        rowList.forEachIndexed { rowIndex, row ->
            val y = top + rowIndex * (rowHeight + rowGap)
            val totalWeight = row.sumOf { keyWeight(it).toDouble() }.toFloat()
            val available = width - horizontalPad * 2f - gap * (row.size - 1)
            var x = horizontalPad
            row.forEachIndexed { index, raw ->
                val keyWidth = available * keyWeight(raw) / totalWeight
                val rect = RectF(x, y, x + keyWidth, y + rowHeight)
                val pressed = downIndex == rowIndex * 20 + index
                val special = raw in listOf("⇧", "⌫", "?123", "ABC", "↵")
                paint.style = Paint.Style.FILL
                paint.color = when {
                    pressed -> 0xFF7654D8.toInt()
                    special -> 0xCC343B55.toInt()
                    else -> 0xCC20283D.toInt()
                }
                canvas.drawRoundRect(rect, dp(7f), dp(7f), paint)
                paint.style = Paint.Style.STROKE
                paint.strokeWidth = dp(1f)
                paint.color = if (pressed) 0xFFE5D9FF.toInt() else 0x66FFFFFF
                canvas.drawRoundRect(rect, dp(7f), dp(7f), paint)

                paint.style = Paint.Style.FILL
                paint.color = 0xFFFFFFFF.toInt()
                paint.textAlign = Paint.Align.CENTER
                paint.textSize = when (raw) {
                    "SPACE" -> dp(13f)
                    "?123", "ABC" -> dp(12f)
                    "⇧", "⌫", "↵" -> dp(18f)
                    else -> dp(19f)
                }
                val label = when {
                    raw == "SPACE" -> "English"
                    raw.length == 1 && raw[0].isLetter() && shift -> raw.uppercase()
                    else -> raw.trim()
                }
                val baseline = rect.centerY() - (paint.ascent() + paint.descent()) / 2f
                canvas.drawText(label, rect.centerX(), baseline, paint)
                x += keyWidth + gap
            }
        }
    }

    private fun keyWeight(key: String): Float = when (key) {
        "SPACE" -> 4.1f
        "?123", "ABC", "↵", "⇧", "⌫" -> 1.45f
        else -> 1f
    }

    private fun keyAt(x: Float, y: Float): Pair<Int, String>? {
        val rowList = rows()
        val horizontalPad = dp(5f)
        val gap = dp(5f)
        val top = dp(8f)
        val bottom = dp(8f)
        val rowGap = dp(8f)
        val rowHeight = max(dp(42f), (height - top - bottom - rowGap * 3f) / 4f)
        val row = ((y - top) / (rowHeight + rowGap)).toInt()
        if (row !in rowList.indices) return null
        val rowY = top + row * (rowHeight + rowGap)
        if (y < rowY || y > rowY + rowHeight) return null

        val keys = rowList[row]
        val totalWeight = keys.sumOf { keyWeight(it).toDouble() }.toFloat()
        val available = width - horizontalPad * 2f - gap * (keys.size - 1)
        var left = horizontalPad
        keys.forEachIndexed { index, key ->
            val w = available * keyWeight(key) / totalWeight
            if (x >= left && x <= left + w) return (row * 20 + index) to key
            left += w + gap
        }
        return null
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.action) {
            MotionEvent.ACTION_DOWN -> {
                downIndex = keyAt(event.x, event.y)?.first ?: -1
                invalidate()
                return true
            }
            MotionEvent.ACTION_UP -> {
                val hit = keyAt(event.x, event.y)
                if (hit != null && hit.first == downIndex) {
                    when (hit.second) {
                        "⇧" -> shift = !shift
                        "?123", "ABC" -> symbols = !symbols
                        "SPACE" -> onKey("SPACE")
                        "⌫", "↵" -> onKey(hit.second)
                        else -> {
                            val value = if (shift && hit.second.length == 1 && hit.second[0].isLetter()) hit.second.uppercase() else hit.second
                            onKey(value)
                            if (shift) shift = false
                        }
                    }
                }
                downIndex = -1
                invalidate()
                return true
            }
            MotionEvent.ACTION_CANCEL -> {
                downIndex = -1
                invalidate()
                return true
            }
        }
        return true
    }
}
