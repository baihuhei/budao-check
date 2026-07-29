package com.example.fitcheck.ui

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View

/**
 * 近 14 天「连续坚持天数」趋势图（自绘 Canvas，无第三方依赖）。
 *
 * 设计说明：
 * - 打卡状态本身是分类数据，之前的等高柱/格子无法体现"势头"；
 *   本图让柱高第一次有了真实含义：柱高 = 截至当天已连续坚持（不导）的天数。
 * - status = 1（不导）：绿色柱，柱顶标连续天数，能直观看到"连续记录一路涨"
 * - status = 2（开导）：红色 ✗ 标记，连续天数清零（柱子归零），断签一目了然
 * - status = 0（未打卡）：灰色小圆点，同样从零重新计
 * 点击任意一列回调 onDaySelected 展示当天详情；选中列有浅蓝背景带高亮。
 */
class DayBarChartView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    init { isClickable = true } // 消费 DOWN 事件，确保 UP 能被派发以触发点击检测

    /** streak = 截至当天的连续坚持天数（status!=1 时为 0）。 */
    data class Day(val label: String, val status: Int, val streak: Int = 0)

    private val days = mutableListOf<Day>()
    private var selectedIndex = -1

    /** 点击某一天时回调，由调用方决定如何展示详情。 */
    var onDaySelected: ((Day) -> Unit)? = null

    private val pFill = Paint(Paint.ANTI_ALIAS_FLAG)
    private val pStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 1.5f
    }
    private val pLine = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFFE0E0E0.toInt()
        strokeWidth = 1f
    }
    private val pText = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
    }

    fun setData(data: List<Day>) {
        days.clear()
        days.addAll(data)
        selectedIndex = days.lastIndex // 默认选中今天
        invalidate()
    }

    private companion object {
        const val PAD_L = 10f
        const val PAD_R = 10f
        const val PAD_T = 22f
        const val PAD_B = 26f
        const val FONT_SMALL = 11f
    }

    private fun dp(v: Float): Float = v * resources.displayMetrics.density

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (days.isEmpty()) return

        val padL = dp(PAD_L); val padR = dp(PAD_R)
        val padT = dp(PAD_T); val padB = dp(PAD_B)
        val plotW = width - padL - padR
        val plotH = height - padT - padB
        val baseY = padT + plotH
        val n = days.size
        val slot = plotW / n
        val bw = minOf(slot * 0.62f, dp(26f))
        val maxStreak = maxOf(1, days.maxOf { it.streak })
        val smallText = dp(FONT_SMALL)

        // 选中列浅蓝背景带
        if (selectedIndex in days.indices) {
            pFill.color = 0x261565C0
            canvas.drawRoundRect(
                RectF(padL + slot * selectedIndex + 1f, padT - dp(4f),
                    padL + slot * (selectedIndex + 1) - 1f, baseY + dp(20f)),
                dp(6f), dp(6f), pFill
            )
        }

        days.forEachIndexed { i, d ->
            val cx = padL + slot * i + slot / 2
            when (d.status) {
                1 -> { // 绿柱：高度 = 连续坚持天数
                    val h = maxOf(plotH * 0.10f, plotH * d.streak / maxStreak)
                    val rect = RectF(cx - bw / 2, baseY - h, cx + bw / 2, baseY)
                    val r = minOf(dp(4f), bw / 2)
                    pFill.color = 0xFFC8E6C9.toInt()
                    canvas.drawRoundRect(rect, r, r, pFill)
                    pStroke.color = 0xFF388E3C.toInt()
                    canvas.drawRoundRect(rect, r, r, pStroke)
                    // 柱顶标连续天数
                    pText.color = 0xFF2E7D32.toInt()
                    pText.isFakeBoldText = true
                    pText.textSize = smallText
                    canvas.drawText(d.streak.toString(), cx, rect.top - dp(4f), pText)
                    pText.isFakeBoldText = false
                }
                2 -> { // 开导：红色 ✗（清零）
                    pText.color = 0xFFC62828.toInt()
                    pText.isFakeBoldText = true
                    pText.textSize = dp(15f)
                    canvas.drawText("✗", cx, baseY - dp(5f), pText)
                    pText.isFakeBoldText = false
                }
                else -> { // 未打卡：灰点
                    pFill.color = 0xFFB0BEC5.toInt()
                    canvas.drawCircle(cx, baseY - dp(6f), dp(2.4f), pFill)
                }
            }
            // 日期标签：每 5 天一个 + 最后一天（今天）
            if (i % 5 == 0 || i == n - 1) {
                pText.color = if (i == selectedIndex) 0xFF1565C0.toInt() else 0xFF9E9E9E.toInt()
                pText.textSize = smallText
                canvas.drawText(d.label, cx, baseY + dp(15f), pText)
            }
        }
        // 基线
        canvas.drawLine(padL, baseY, width - padR, baseY, pLine)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.action == MotionEvent.ACTION_UP && days.isNotEmpty()) {
            val padL = dp(PAD_L); val padR = dp(PAD_R)
            val slot = (width - padL - padR) / days.size
            val idx = ((event.x - padL) / slot).toInt()
            if (idx in days.indices) {
                if (idx != selectedIndex) {
                    selectedIndex = idx
                    invalidate()
                }
                onDaySelected?.invoke(days[idx])
                performClick() // 无障碍：让点击事件同时走标准 click 通道
                return true
            }
        }
        return super.onTouchEvent(event)
    }

    override fun performClick(): Boolean {
        super.performClick()
        return true
    }
}
