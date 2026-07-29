package com.example.fitcheck.data

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray

/**
 * 本地数据存储：所有打卡记录以 JSON 数组形式保存在 SharedPreferences 中。
 * 数据仅存于本机，无需联网。
 *
 * 约定：每一天最多保留一条记录（以「状态」表示当天结果）。
 * 选择「不导」= 打卡成功；选择「开导」= 打卡不成功（并附带时长）。
 */
object RecordStore {
    private const val PREFS_NAME = "fitcheck_prefs"
    private const val KEY_RECORDS = "records"

    private lateinit var prefs: SharedPreferences

    fun init(context: Context) {
        prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    fun getAll(): List<CheckInRecord> {
        val json = prefs.getString(KEY_RECORDS, "[]") ?: "[]"
        return try {
            val arr = JSONArray(json)
            val list = mutableListOf<CheckInRecord>()
            for (i in 0 until arr.length()) {
                list.add(CheckInRecord.fromJson(arr.getJSONObject(i)))
            }
            list.sortedByDescending { it.id }
        } catch (e: Exception) {
            // 本地存储数据损坏时降级为空列表，避免崩溃（网页版同样做了 try-catch）
            emptyList()
        }
    }

    /** 写入/更新某一天的记录：同一天只保留一条。 */
    fun upsertForDate(record: CheckInRecord) {
        val list = getAll().filter { it.date != record.date }.toMutableList()
        list.add(record)
        save(list)
    }

    /** 取某一天的记录（一天最多一条）。 */
    fun getByDate(date: String): CheckInRecord? =
        getAll().firstOrNull { it.date == date }

    fun remove(id: Long) {
        val list = getAll().filter { it.id != id }
        save(list)
    }

    /** 成功（不导）的日期集合。 */
    fun successDates(): Set<String> =
        getAll().filter { it.status == CheckInRecord.BU_DAO }.map { it.date }.toSet()

    /** 破例（开导）的日期集合。 */
    fun failDates(): Set<String> =
        getAll().filter { it.status == CheckInRecord.KAI_DAO }.map { it.date }.toSet()

    /** 日期 -> 开导时长（分钟，可为小数）。 */
    fun failDurationByDate(): Map<String, Double> =
        getAll().filter { it.status == CheckInRecord.KAI_DAO }
            .associate { it.date to it.durationMin }

    private fun save(list: List<CheckInRecord>) {
        val arr = JSONArray()
        list.forEach { arr.put(it.toJson()) }
        prefs.edit().putString(KEY_RECORDS, arr.toString()).apply()
    }
}
