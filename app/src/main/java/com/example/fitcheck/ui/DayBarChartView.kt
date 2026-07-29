package com.example.fitcheck.ui

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View

/**
 * 近 14 天「每日状态」柱状图（自绘 Canvas，无第三方依赖）：
 * - status = 1（不导/坚持）：绿色实心柱
 * - status = 2（开导/破例）：红色柱，柱高按开导时长比例
 * - status = 0（未打卡）：灰色矮桩 + 柱顶小灰点
 * 不在柱内绘制数字（避免拥挤看不清），改为点击/长按柱子回调 onDaySelected 显示当天详情。
 * 选中列以蓝色加粗描边高亮，未打卡灰桩保留柱顶小灰点体现「当天缺失」。
 */
class DayBarChartView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    init { isClickable = true } // 消费 DOWN 事件，确保 UP 能被派发以触发点击检测

    data class Day(val label: String, val status: Int, val duration: Double)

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
    private val pBase = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFFE0E0E0.toInt()
        strokeWidth = 2f
    }
    private val pDot = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFFB0BEC5.toInt()
    }

    fun setData(data: List<Day>) {
        days.clear()
        days.addAll(data)
        selectedIndex = days.lastIndex // 默认选中今天
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (days.isEmpty()) return

        val w = width.toFloat()
        val h = height.toFloat()
        val padL = 14f
        val padR = 14f
        val padT = 28f
        val padB = 30f
        val plotW = w - padL - padR
        val plotH = h - padT - padB
        val baseY = padT + plotH

        val n = days.size
        val slot = plotW / n
        // 柱子宽度：相对列宽的比例放大一倍（0.55 -> 1.1），上限同步抬高到 40dp
        val bw = minOf(slot * 1.1f, 40f)
        val maxDur = (days.maxOfOrNull { it.duration } ?: 1.0).coerceAtLeast(1.0).toFloat()
        val xAt: (Int) -> Float = { i -> padL + slot * i + (slot - bw) / 2 }

        days.forEachIndexed { i, d ->
            val x = xAt(i)
            val (color, fill, barH) = when (d.status) {
                1 -> Triple(0xFF388E3C.toInt(), 0xFFC8E6C9.toInt(), plotH * 0.78f)
                2 -> Triple(
                    0xFFC62828.toInt(), 0xFFFFCDD2.toInt(),
                    maxOf(plotH * 0.30f, (d.duration.toFloat() / maxDur) * plotH)
                )
                else -> Triple(0xFFCFD8DC.toInt(), 0xFFECEFF1.toInt(), plotH * 0.10f)
            }
            val y = baseY - barH
            val r = minOf(6f, bw / 2f, barH / 2f)
            val rect = RectF(x, y, x + bw, baseY)
            pFill.color = fill
            canvas.drawRoundRect(rect, r, r, pFill)

            val selected = i == selectedIndex
            pStroke.color = if (selected) 0xFF1565C0.toInt() else color
            pStroke.strokeWidth = if (selected) 3f else 2f
            canvas.drawRoundRect(rect, r, r, pStroke)

            if (d.status == 0) {
                canvas.drawCircle(x + bw / 2f, y + 4f, 3f, pDot)
            }
            if (i % 5 == 0 || i == n - 1) {
                pText.textSize = 12f
                pText.color = if (selected) 0xFF1565C0.toInt() else 0xFF9E9E9E.toInt()
                canvas.drawText(d.label, x + bw / 2f, baseY + 8f, pText)
            }
        }

        canvas.drawLine(padL, baseY, w - padR, baseY, pBase)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.action == MotionEvent.ACTION_UP && days.isNotEmpty()) {
            val padL = 14f
            val padR = 14f
            val plotW = width.toFloat() - padL - padR
            val n = days.size
            val slot = plotW / n
            val idx = ((event.x - padL) / slot).toInt()
            if (idx in 0 until n) {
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
