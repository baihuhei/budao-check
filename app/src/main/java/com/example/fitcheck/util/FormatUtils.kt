package com.example.fitcheck.util

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

/** 时长统一两位小数显示（固定 US locale，避免某些地区小数点变成逗号）。 */
val durFmt: DecimalFormat = DecimalFormat("#0.00", DecimalFormatSymbols(Locale.US))

/** 录入框回显：整数去掉尾随 .0，小数保留原样。 */
fun fmtDurInput(d: Double): String =
    if (d % 1.0 == 0.0) d.toInt().toString() else d.toString()
