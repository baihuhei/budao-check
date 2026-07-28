package com.example.fitcheck.util

import com.example.fitcheck.util.DateUtils
import kotlin.math.maxOf

object StreakUtils {

    /** 当前连续打卡天数（含今天；若今天没打但昨天打了，则从昨天算起）。 */
    fun current(checkedDates: Set<String>): Int {
        if (checkedDates.isEmpty()) return 0
        var cursor = DateUtils.today()
        if (!checkedDates.contains(cursor)) {
            cursor = DateUtils.addDays(cursor, -1)
            if (!checkedDates.contains(cursor)) return 0
        }
        var streak = 0
        while (checkedDates.contains(cursor)) {
            streak++
            cursor = DateUtils.addDays(cursor, -1)
        }
        return streak
    }

    /** 历史最长连续打卡天数。 */
    fun longest(checkedDates: Set<String>): Int {
        if (checkedDates.isEmpty()) return 0
        val sorted = checkedDates.sorted()
        var best = 1
        var run = 1
        for (i in 1 until sorted.size) {
            if (DateUtils.daysBetween(sorted[i - 1], sorted[i]) == 1) {
                run++
            } else {
                run = 1
            }
            best = maxOf(best, run)
        }
        return best
    }
}
