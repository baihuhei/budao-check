package com.example.fitcheck.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import androidx.fragment.app.Fragment
import com.example.fitcheck.R
import com.example.fitcheck.data.RecordStore
import com.example.fitcheck.databinding.FragmentCalendarBinding
import com.example.fitcheck.databinding.ItemDayBinding
import com.example.fitcheck.util.DateUtils
import java.util.Calendar

class CalendarFragment : Fragment() {
    private var _binding: FragmentCalendarBinding? = null
    private val binding get() = _binding!!

    private var year = Calendar.getInstance().get(Calendar.YEAR)
    private var month = Calendar.getInstance().get(Calendar.MONTH) + 1

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCalendarBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.btnPrev.setOnClickListener { changeMonth(-1) }
        binding.btnNext.setOnClickListener { changeMonth(1) }
        buildGrid()
    }

    override fun onResume() {
        super.onResume()
        buildGrid()
    }

    private fun changeMonth(delta: Int) {
        month += delta
        if (month < 1) { month = 12; year-- }
        if (month > 12) { month = 1; year++ }
        buildGrid()
    }

    private fun buildGrid() {
        binding.tvMonth.text = DateUtils.monthLabel(year, month)
        val cells = DateUtils.weekdayOfMonthGrid(year, month)
        val successSet = RecordStore.successDates()
        val failSet = RecordStore.failDates()
        binding.gridDays.adapter = CalendarAdapter(cells, successSet, failSet) { date ->
            CheckInDialog.show(requireContext(), date) { buildGrid() }
        }
    }

    private class CalendarAdapter(
        private val cells: List<DateUtils.DayCell>,
        private val successSet: Set<String>,
        private val failSet: Set<String>,
        private val onDayClick: (String) -> Unit
    ) : BaseAdapter() {

        override fun getCount(): Int = cells.size
        override fun getItem(i: Int): Any = cells[i]
        override fun getItemId(i: Int): Long = i.toLong()

        override fun getView(pos: Int, convertView: View?, parent: ViewGroup): View {
            val binding = if (convertView != null) {
                ItemDayBinding.bind(convertView)
            } else {
                ItemDayBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            }
            val cell = cells[pos]
            if (cell.isEmpty) {
                binding.tvDay.text = ""
                binding.tvDay.setBackgroundResource(0)
                binding.tvDay.isClickable = false
                binding.tvDay.setOnClickListener(null) // 清空复用格子可能残留的旧点击监听
            } else {
                binding.tvDay.text = cell.day.toString()
                when {
                    successSet.contains(cell.date) ->
                        binding.tvDay.setBackgroundResource(R.drawable.bg_day_checked)
                    failSet.contains(cell.date) ->
                        binding.tvDay.setBackgroundResource(R.drawable.bg_day_fail)
                    else ->
                        binding.tvDay.setBackgroundResource(R.drawable.bg_day_normal)
                }
                binding.tvDay.setOnClickListener { onDayClick(cell.date) }
            }
            return binding.root
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
