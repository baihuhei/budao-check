package com.example.fitcheck.ui

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View

/**
 * 近 14 天「打卡格子」视图（自绘 Canvas，无第三方依赖）。
 * 打卡状态是分类数据（不导/开导/未打卡），柱状图的"高度"并无含义，
 * 因此改为 GitHub 风格的 2 行 x 7 列日历格：上排=前 7 天，下排=近 7 天（右下角即今天）。
 * - status = 1（不导/坚持）：绿色格
 * - status = 2（开导/破例）：红色格
 * - status = 0（未打卡）：灰色格
 * 格内直接写日期号；今天格子加深描边 + 底部小蓝点；点击格子回调 onDaySelected 显示当天详情，
 * 选中格以蓝色加粗描边高亮。
 */
class DayBarChartView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    init { isClickable = true } // 消费 DOWN 事件，确保 UP 能被派发以触发点击检测

    data class Day(val label: String, val status: Int)

    private val days = mutableListOf<Day>()
    private var selectedIndex = -1

    /** 点击某一天时回调，由调用方决定如何展示详情（如 Toast / 弹窗）。 */
    var onDaySelected: ((Day) -> Unit)? = null

    private val pFill = Paint(Paint.ANTI_ALIAS_FLAG)
    private val pStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 2f
    }
    private val pText = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
    }
    private val pDot = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFF1565C0.toInt()
    }

    fun setData(data: List<Day>) {
        days.clear()
        days.addAll(data)
        selectedIndex = days.lastIndex // 默认选中今天
        invalidate()
    }

    private companion object {
        const val COLS = 7
        const val PAD = 10f
        const val GAP = 5f
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (days.isEmpty()) return

        val rows = (days.size + COLS - 1) / COLS
        val cellW = (width - PAD * 2) / COLS
        val cellH = (height - PAD * 2) / rows

        days.forEachIndexed { i, d ->
            val row = i / COLS
            val col = i % COLS
            val rect = RectF(
                PAD + col * cellW + GAP,
                PAD + row * cellH + GAP,
                PAD + (col + 1) * cellW - GAP,
                PAD + (row + 1) * cellH - GAP
            )
            val (stroke, fill, txtColor) = when (d.status) {
                1 -> Triple(0xFF388E3C.toInt(), 0xFFC8E6C9.toInt(), 0xFF2E7D32.toInt())
                2 -> Triple(0xFFC62828.toInt(), 0xFFFFCDD2.toInt(), 0xFFB71C1C.toInt())
                else -> Triple(0xFFCFD8DC.toInt(), 0xFFECEFF1.toInt(), 0xFF90A4AE.toInt())
            }
            val r = 10f
            pFill.color = fill
            canvas.drawRoundRect(rect, r, r, pFill)

            val selected = i == selectedIndex
            val isToday = i == days.lastIndex
            pStroke.color = if (selected) 0xFF1565C0.toInt() else stroke
            pStroke.strokeWidth = if (selected) 3.5f else if (isToday) 2.5f else 1.5f
            canvas.drawRoundRect(rect, r, r, pStroke)

            // 格内绘制日期号（label 为 MM-dd，取 dd）
            pText.color = txtColor
            pText.isFakeBoldText = true
            pText.textSize = minOf(rect.width(), rect.height()) * 0.36f
            val cy = rect.centerY() - (pText.ascent() + pText.descent()) / 2
            canvas.drawText(d.label.substringAfter('-'), rect.centerX(), cy, pText)
            pText.isFakeBoldText = false

            if (isToday) { // 今天：格子底部小蓝点标识
                canvas.drawCircle(rect.centerX(), rect.bottom - 7f, 2.5f, pDot)
            }
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.action == MotionEvent.ACTION_UP && days.isNotEmpty()) {
            val rows = (days.size + COLS - 1) / COLS
            val cellW = (width - PAD * 2) / COLS
            val cellH = (height - PAD * 2) / rows
            val col = ((event.x - PAD) / cellW).toInt()
            val row = ((event.y - PAD) / cellH).toInt()
            val idx = row * COLS + col
            if (col in 0 until COLS && row in 0 until rows && idx in days.indices) {
                if (idx != selectedIndex) {
                    selectedIndex = idx
                    invalidate()
                }
                onDaySelected?.invoke(days[idx])
                return true
            }
        }
        return super.onTouchEvent(event)
    }
}
