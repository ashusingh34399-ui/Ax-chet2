package com.ashu.animekeyboard

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.view.MotionEvent
import android.view.View

class KeyboardCanvasView(context: Context, private val onKey: (String) -> Unit) : View(context) {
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
        listOf("⇧","*","“","'",":",";","!","?","⌫"),
        listOf("ABC",",","SPACE",".","↵")
    )

    private fun rows() = if (symbols) nums else letters

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val rowList = rows()
        val gap = width * 0.012f
        val top = height * 0.035f
        val bottom = height * 0.035f
        val rowGap = height * 0.025f
        val rowHeight = (height - top - bottom - rowGap * 3) / 4f

        rowList.forEachIndexed { rowIndex, row ->
            val y = top + rowIndex * (rowHeight + rowGap)
            val weights = row.map { key -> keyWeight(key) }
            val available = width - gap * (row.size + 1)
            var x = gap
            row.forEachIndexed { index, raw ->
                val keyWidth = available * weights[index] / weights.sum()
                val rect = RectF(x, y, x + keyWidth, y + rowHeight)
                val pressed = downIndex == rowIndex * 20 + index
                paint.style = Paint.Style.FILL
                paint.color = if (pressed) 0xFF9B72FF.toInt() else 0xCC171D35.toInt()
                canvas.drawRoundRect(rect, 13f, 13f, paint)
                paint.style = Paint.Style.STROKE
                paint.strokeWidth = 1.2f
                paint.color = if (pressed) 0xFFFFFFFF.toInt() else 0xFFB9A5FF.toInt()
                canvas.drawRoundRect(rect, 13f, 13f, paint)
                paint.style = Paint.Style.FILL
                paint.color = 0xFFFFFFFF.toInt()
                paint.textAlign = Paint.Align.CENTER
                paint.textSize = if (raw == "SPACE") 11f else if (raw == "?123" || raw == "ABC") 12f else 19f
                val label = when {
                    raw == "SPACE" -> "English"
                    raw.length == 1 && raw[0].isLetter() && shift -> raw.uppercase()
                    else -> raw
                }
                val baseline = rect.centerY() - (paint.ascent() + paint.descent()) / 2
                canvas.drawText(label, rect.centerX(), baseline, paint)
                x += keyWidth + gap
            }
        }
    }

    private fun keyWeight(key: String): Float = when (key) {
        "SPACE" -> 4.3f
        "?123", "ABC", "↵", "⇧", "⌫" -> 1.45f
        else -> 1f
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.action) {
            MotionEvent.ACTION_DOWN -> {
                downIndex = findKeyIndex(event.x, event.y)
                invalidate()
                return true
            }
            MotionEvent.ACTION_UP -> {
                val index = findKeyIndex(event.x, event.y)
                if (index >= 0 && index == downIndex) {
                    val row = index / 20
                    val col = index % 20
                    val key = rows().getOrNull(row)?.getOrNull(col)
                    if (key != null) {
                        when (key) {
                            "⇧" -> shift = !shift
                            "?123", "ABC" -> symbols = !symbols
                            "SPACE" -> onKey("SPACE")
                            "⌫", "↵" -> onKey(key)
                            else -> {
                                onKey(if (shift && key.length == 1 && key[0].isLetter()) key.uppercase() else key)
                                if (shift) shift = false
                            }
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

    private fun findKeyIndex(x: Float, y: Float): Int {
        val rowList = rows()
        val gap = width * 0.012f
        val top = height * 0.035f
        val bottom = height * 0.035f
        val rowGap = height * 0.025f
        val rowHeight = (height - top - bottom - rowGap * 3) / 4f
        val row = ((y - top) / (rowHeight + rowGap)).toInt()
        if (row !in 0..3) return -1
        val keys = rowList[row]
        val available = width - gap * (keys.size + 1)
        var left = gap
        val totalWeight = keys.sumOf { keyWeight(it).toDouble() }.toFloat()
        for (i in keys.indices) {
            val w = available * keyWeight(keys[i]) / totalWeight
            if (x >= left && x <= left + w) return row * 20 + i
            left += w + gap
        }
        return -1
    }
}
