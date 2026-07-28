package com.example.fitcheck.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.fitcheck.data.CheckInRecord
import com.example.fitcheck.data.RecordStore
import com.example.fitcheck.databinding.FragmentHomeBinding
import com.example.fitcheck.util.DateUtils
import com.example.fitcheck.util.StreakUtils
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class HomeFragment : Fragment() {
    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.listRecords.layoutManager = LinearLayoutManager(requireContext())
        binding.btnCheckIn.setOnClickListener {
            CheckInDialog.show(requireContext()) { refresh() }
        }
        binding.btnMakeup.setOnClickListener {
            CheckInDialog.showDatePicker(requireContext()) { picked ->
                CheckInDialog.show(requireContext(), picked) { refresh() }
            }
        }
        // 注：首次加载由 onResume() 统一刷新，避免与 onViewCreated 重复读取数据
    }

    override fun onResume() {
        super.onResume()
        refresh()
    }

    private fun refresh() {
        val today = DateUtils.today()
        val successSet = RecordStore.successDates()
        val todayRec = RecordStore.getByDate(today)

        val cal = Calendar.getInstance()
        val sdf = SimpleDateFormat("M月d日 EEEE", Locale.CHINA)
        binding.tvDate.text = sdf.format(cal.time)

        binding.tvCheckedState.text = when (todayRec?.status) {
            CheckInRecord.BU_DAO -> "今日已打卡 ✓ 不导"
            CheckInRecord.KAI_DAO -> "今日开导（未坚持）"
            else -> "今日尚未打卡"
        }
        binding.btnCheckIn.text = if (todayRec != null) "修改今日打卡" else "今日打卡"

        val monthPrefix = today.substring(0, 7)
        val monthCount = successSet.count { it.startsWith(monthPrefix) }
        binding.tvStreak.text = StreakUtils.current(successSet).toString()
        binding.tvTotalCheckins.text = successSet.size.toString()
        binding.tvTotalMinutes.text = monthCount.toString()

        val all = RecordStore.getAll()
        binding.listRecords.adapter = RecordAdapter(all) { rec ->
            RecordStore.remove(rec.id)
            refresh()
        }
        binding.tvEmpty.visibility = if (all.isEmpty()) View.VISIBLE else View.GONE
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
