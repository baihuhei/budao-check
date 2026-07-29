package com.example.fitcheck.ui

import android.app.DatePickerDialog
import android.content.Context
import android.text.TextUtils
import android.view.LayoutInflater
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import com.example.fitcheck.data.CheckInRecord
import com.example.fitcheck.data.RecordStore
import com.example.fitcheck.databinding.DialogCheckInBinding
import com.example.fitcheck.util.DateUtils
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Calendar
import java.util.Locale

/** 时长统一两位小数显示（固定 US locale，避免某些地区小数点变成逗号）。 */
private val durFmt = DecimalFormat("#0.00", DecimalFormatSymbols(Locale.US))

/** 录入框回显：整数去掉尾随 .0，小数保留原样。 */
private fun fmtDurInput(d: Double): String =
    if (d % 1.0 == 0.0) d.toInt().toString() else d.toString()

/**
 * 复用的打卡弹窗：
 * - 默认对「今天」打卡；也可传入任意历史日期做「补打卡」。
 * - 两种结果：不导（成功）/ 开导（需填时长，分钟数校验 > 0）。
 */
object CheckInDialog {

    /** 弹出打卡选择框。date 不传则为今天。onDone 在保存成功后回调（用于刷新界面）。 */
    fun show(context: Context, date: String = DateUtils.today(), onDone: () -> Unit = {}) {
        val existing = RecordStore.getByDate(date)
        val dlg = DialogCheckInBinding.inflate(LayoutInflater.from(context))

            if (existing != null && existing.status == CheckInRecord.KAI_DAO) {
            dlg.rbKaiDao.isChecked = true
            dlg.durationBox.visibility = View.VISIBLE
            if (existing.durationMin > 0) dlg.etDuration.setText(fmtDurInput(existing.durationMin))
        } else {
            dlg.rbBuDao.isChecked = true
            dlg.durationBox.visibility = View.GONE
        }

        dlg.rgStatus.setOnCheckedChangeListener { _, checkedId ->
            dlg.durationBox.visibility =
                if (checkedId == dlg.rbKaiDao.id) View.VISIBLE else View.GONE
        }

        val title = if (date == DateUtils.today()) "今日打卡" else "补打卡 - $date"

        val dialog = AlertDialog.Builder(context)
            .setTitle(title)
            .setView(dlg.root)
            .setNegativeButton("取消", null)
            .setPositiveButton("确定", null)
            .create()

        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val isKai = dlg.rbKaiDao.isChecked
                val status = if (isKai) CheckInRecord.KAI_DAO else CheckInRecord.BU_DAO
                var duration = 0.0
                if (isKai) {
                    val raw = dlg.etDuration.text.toString().trim()
                    val minutes = raw.toDoubleOrNull()
                    if (TextUtils.isEmpty(raw) || minutes == null || minutes <= 0) {
                        dlg.etDuration.error = "请输入有效的开导时长(分钟)"
                        Toast.makeText(context, "请输入有效的开导时长(分钟)", Toast.LENGTH_SHORT).show()
                        return@setOnClickListener
                    }
                    duration = minutes
                }

                val doSave: () -> Unit = {
                    RecordStore.upsertForDate(
                        CheckInRecord(
                            id = existing?.id ?: System.currentTimeMillis(),
                            date = date,
                            status = status,
                            durationMin = duration
                        )
                    )
                    val msg = if (status == CheckInRecord.BU_DAO) {
                        "打卡成功，继续坚持！"
                    } else {
                        "已记录开导，时长 ${durFmt.format(duration)} 分钟"
                    }
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                    dialog.dismiss()
                    onDone()
                }

                // 该日期已有记录：先确认，避免误改覆盖旧数据
                if (existing != null) {
                    val oldDesc = if (existing.status == CheckInRecord.KAI_DAO) {
                        "开导${if (existing.durationMin > 0) " · ${durFmt.format(existing.durationMin)}分钟" else ""}"
                    } else {
                        "不导"
                    }
                    AlertDialog.Builder(context)
                        .setTitle("确认修改")
                        .setMessage("该日期($date)已有记录：$oldDesc\n确定要修改为新的记录吗？")
                        .setNegativeButton("取消", null)
                        .setPositiveButton("确定") { _, _ -> doSave() }
                        .show()
                } else {
                    doSave()
                }
            }
        }
        dialog.show()
    }

    /** 日期选择器：用于「补打卡」，最大可选到今天。onPicked 返回 yyyy-MM-dd。 */
    fun showDatePicker(context: Context, onPicked: (String) -> Unit) {
        val cal = Calendar.getInstance()
        val dp = DatePickerDialog(
            context,
            { _, y, m, d ->
                val mm = String.format("%02d", m + 1)
                val dd = String.format("%02d", d)
                onPicked("$y-$mm-$dd")
            },
            cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)
        )
        dp.datePicker.maxDate = cal.timeInMillis
        dp.show()
    }
}
