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
import com.example.fitcheck.util.durFmt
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
        // 单次解析 + 单次遍历分区出「不导/开导集合」与「开导时长表」，避免多次 filter 重复遍历
        val all = RecordStore.getAll()
        val successSet = mutableSetOf<String>()
        val failSet = mutableSetOf<String>()
        val failMap = mutableMapOf<String, Double>()
        for (r in all) {
            if (r.status == CheckInRecord.BU_DAO) {
                successSet.add(r.date)
            } else if (r.status == CheckInRecord.KAI_DAO) {
                failSet.add(r.date)
                failMap[r.date] = r.durationMin
            }
        }
        val today = DateUtils.today()
        val monthPrefix = today.substring(0, 7)
        val monthCount = successSet.count { it.startsWith(monthPrefix) }

        // 近 14 天每日状态：0=未打卡 1=不导 2=开导(高度=时长)
        val last14 = (13 downTo 0).map { off ->
            val d = DateUtils.addDays(today, -off)
            val status = when {
                failSet.contains(d) -> 2
                successSet.contains(d) -> 1
                else -> 0
            }
            DayBarChartView.Day(d.substring(5), status, failMap[d] ?: 0.0)
        }
        binding.chartWeek.onDaySelected = { day -> showDayDetail(day) }
        binding.chartWeek.setData(last14)
        // 默认展示「今天」的详情（图表默认选中最后一天）
        showDayDetail(last14.last())

        binding.tvStatCheckins.text = successSet.size.toString()
        binding.tvStatMonth.text = monthCount.toString()
        binding.tvStatStreak.text = StreakUtils.current(successSet).toString()
        binding.tvStatLongest.text = StreakUtils.longest(successSet).toString()

        val totalFailMin = failMap.values.sum()
        binding.tvByType.text = "累计开导 ${failMap.size} 天 · 总开导时长 ${durFmt.format(totalFailMin)} 分钟"
    }

    /** 在图表下方的详情区展示某一天的信息；开导时长(红)、坚持住了(绿) 均加粗高亮。 */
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
                ssb.append(" 坚持住了") // 与开导时长对称：重点部分绿色 + 加粗
            }
            2 -> {
                statusColor = ContextCompat.getColor(requireContext(), com.example.fitcheck.R.color.red_700)
                ssb.append("开导 ✗")
                if (day.duration > 0) {
                    ssb.append(" · 开导 ")
                    emphasisStart = ssb.length
                    ssb.append("${durFmt.format(day.duration)} 分钟")
                }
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
        // 重点部分（坚持住了 / 开导时长）加粗高亮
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
