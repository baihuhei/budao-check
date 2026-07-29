package com.example.fitcheck.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.fitcheck.R
import com.example.fitcheck.data.CheckInRecord
import com.example.fitcheck.databinding.ItemRecordBinding
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

/** 时长统一两位小数显示（固定 US locale，避免某些地区小数点变成逗号）。 */
private val durFmt = DecimalFormat("#0.00", DecimalFormatSymbols(Locale.US))

class RecordAdapter(
    private val items: List<CheckInRecord>,
    private val onDelete: (CheckInRecord) -> Unit
) : RecyclerView.Adapter<RecordAdapter.VH>() {

    inner class VH(val binding: ItemRecordBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemRecordBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val rec = items[position]
        val isKai = rec.status == CheckInRecord.KAI_DAO
        val ctx = holder.itemView.context

        holder.binding.tvType.text = rec.status
        holder.binding.tvType.setTextColor(
            ContextCompat.getColor(ctx, if (isKai) R.color.red_700 else R.color.green_700)
        )

        holder.binding.tvDate.text = if (isKai && rec.durationMin > 0) {
            "${rec.date} · ${durFmt.format(rec.durationMin)}分钟"
        } else {
            rec.date
        }

        holder.binding.btnDelete.setOnClickListener { onDelete(rec) }
    }

    override fun getItemCount(): Int = items.size
}
