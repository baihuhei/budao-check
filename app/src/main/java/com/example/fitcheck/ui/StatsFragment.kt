package com.example.fitcheck.ui

import android.graphics.Typeface
import android.os.Bundle
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.style.ForegroundColorSpan
import android.text.style.StyleSpan
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.example.fitcheck.data.CheckInRecord
import com.example.fitcheck.data.RecordStore
import com.example.fitcheck.databinding.FragmentStatsBinding
import com.example.fitcheck.util.DateUtils
import com.example.fitcheck.util.StreakUtils

class StatsFragment : Fragment() {
    private var _binding: FragmentStatsBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentStatsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        buildStats()
    }

    override fun onResume() {
        super.onResume()
        buildStats()
    }

    private fun buildStats() {
        // 单次解析 + 单次遍历分区出「不导/开导集合」，避免多次 filter 重复遍历
        val all = RecordStore.getAll()
        val successSet = mutableSetOf<String>()
        val failSet = mutableSetOf<String>()
        for (r in all) {
            if (r.status == CheckInRecord.BU_DAO) {
                successSet.add(r.date)
            } else if (r.status == CheckInRecord.KAI_DAO) {
                failSet.add(r.date)
            }
        }
        val today = DateUtils.today()
        val monthPrefix = today.substring(0, 7)
        val monthCount = successSet.count { it.startsWith(monthPrefix) }

        // 近 14 天每日状态：0=未打卡 1=不导 2=开导；
        // streak = 截至当天的连续坚持天数。只在窗口起点前回溯一次，窗口内逐日递推，
        // 避免原来每一天都独立向历史回溯（O(N×M) → O(N+M)）
        var prevStreak = 0
        run {
            var cur = DateUtils.addDays(today, -14) // 窗口首日的前一天
            while (successSet.contains(cur)) {
                prevStreak++
                cur = DateUtils.addDays(cur, -1)
            }
        }
        val last14 = (13 downTo 0).map { off ->
            val d = DateUtils.addDays(today, -off)
            val status = when {
                failSet.contains(d) -> 2
                successSet.contains(d) -> 1
                else -> 0
            }
            prevStreak = if (status == 1) prevStreak + 1 else 0
            DayBarChartView.Day(d.substring(5), status, if (status == 1) prevStreak else 0)
        }
        binding.chartWeek.onDaySelected = { day -> showDayDetail(day) }
        binding.chartWeek.setData(last14)
        // 默认展示「今天」的详情（图表默认选中最后一天）
        showDayDetail(last14.last())

        binding.tvStatCheckins.text = successSet.size.toString()
        binding.tvStatMonth.text = monthCount.toString()
        binding.tvStatStreak.text = StreakUtils.current(successSet).toString()
        binding.tvStatLongest.text = StreakUtils.longest(successSet).toString()

        binding.tvByType.text = "累计开导 ${failSet.size} 天"
    }

    /** 在图表下方的详情区展示某一天的信息；开导(红)、坚持住了(绿) 均加粗高亮。 */
    private fun showDayDetail(day: DayBarChartView.Day) {
        val ssb = SpannableStringBuilder()
        ssb.append(day.label).append("  ")
        val statusStart = ssb.length
        var statusColor = ContextCompat.getColor(requireContext(), com.example.fitcheck.R.color.text_secondary)
        var emphasisStart = -1
        when (day.status) {
            1 -> {
                statusColor = ContextCompat.getColor(requireContext(), com.example.fitcheck.R.color.green_700)
                ssb.append("不导 ✓")
                emphasisStart = ssb.length
                ssb.append(" 连续坚持第 ${day.streak} 天") // 重点部分绿色 + 加粗
            }
            2 -> {
                statusColor = ContextCompat.getColor(requireContext(), com.example.fitcheck.R.color.red_700)
                ssb.append("开导 ✗")
                emphasisStart = ssb.length
                ssb.append(" 破例了，连续记录清零") // 与绿色重点对称：红色 + 加粗
            }
            else -> {
                ssb.append("未打卡")
            }
        }
        // 整段状态文字着色
        ssb.setSpan(
            ForegroundColorSpan(statusColor),
            statusStart, ssb.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
        )
        // 重点部分（坚持住了 / 破例了）加粗高亮
        if (emphasisStart >= 0) {
            ssb.setSpan(
                StyleSpan(Typeface.BOLD),
                emphasisStart, ssb.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
            )
        }
        binding.tvChartTip.setText(ssb)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
