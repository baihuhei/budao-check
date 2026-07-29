package com.example.fitcheck.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object DateUtils {
    const val DATE_FORMAT = "yyyy-MM-dd"
    // isLenient=false：拒绝 "2026-13-45" 这类畸形日期（本地数据被手动改坏时直接判为无效，而非静默换算）
    private val sdf = SimpleDateFormat(DATE_FORMAT, Locale.CHINA).apply { isLenient = false }

    fun today(): String = sdf.format(Date())

    fun format(date: Date): String = sdf.format(date)

    fun parse(dateStr: String): Date? = runCatching { sdf.parse(dateStr) }.getOrNull()

    fun addDays(dateStr: String, days: Int): String {
        val cal = Calendar.getInstance()
        cal.time = parse(dateStr) ?: Date()
        cal.add(Calendar.DATE, days)
        return sdf.format(cal.time)
    }

    /** 两个日期之间相差的天数（按自然日计算，规避夏令时误差）。 */
    fun daysBetween(from: String, to: String): Int {
        val a = parse(from) ?: return 0
        val b = parse(to) ?: return 0
        val calA = Calendar.getInstance().apply {
            time = a
            set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
        }
        val calB = Calendar.getInstance().apply {
            time = b
            set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
        }
        return ((calB.timeInMillis - calA.timeInMillis) / 86_400_000L).toInt()
    }

    /** 生成某年某月（1-12）的日历格子，前面用空格子补齐到周日对齐。 */
    fun weekdayOfMonthGrid(year: Int, month: Int): List<DayCell> {
        val cal = Calendar.getInstance()
        cal.set(year, month - 1, 1)
        val firstDayWeekday = cal.get(Calendar.DAY_OF_WEEK) // 1=周日 ... 7=周六
        val daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
        val cells = mutableListOf<DayCell>()
        val pad = (firstDayWeekday - Calendar.SUNDAY) % 7
        for (i in 0 until pad) cells.add(DayCell.empty())
        for (d in 1..daysInMonth) {
            cal.set(year, month - 1, d)
            cells.add(DayCell(d, sdf.format(cal.time)))
        }
        return cells
    }

    fun monthLabel(year: Int, month: Int): String = "${year}年${month}月"

    data class DayCell(
        val day: Int,
        val date: String,
        val isEmpty: Boolean = false
    ) {
        companion object {
            fun empty() = DayCell(0, "", true)
        }
    }
}
