package com.example.fitcheck.data

import org.json.JSONObject

/**
 * 一条「不导打卡」记录。每天可选择：
 * - "不导"：打卡成功（坚持住了）
 * - "开导"：打卡不成功（破例了），需要记录时长(分钟)
 *
 * @param id         唯一 id（时间戳），用于删除/更新
 * @param date       日期，格式 yyyy-MM-dd
 * @param status     状态："不导" 或 "开导"
 * @param durationMin 开导时长（分钟），仅当 status == "开导" 时有意义
 */
data class CheckInRecord(
    val id: Long,
    val date: String,
    val status: String,        // CheckInRecord.BU_DAO | CheckInRecord.KAI_DAO
    val durationMin: Double = 0.0
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put("id", id)
        put("date", date)
        put("status", status)
        put("durationMin", durationMin)
    }

    companion object {
        const val BU_DAO = "不导"
        const val KAI_DAO = "开导"

        fun fromJson(o: JSONObject): CheckInRecord {
            val raw = o.optString("status", BU_DAO)
            // 兜底：只接受合法状态，防止本地数据被手动改坏后统计错乱
            val status = if (raw == BU_DAO || raw == KAI_DAO) raw else BU_DAO
            return CheckInRecord(
                id = o.optLong("id", System.currentTimeMillis()),
                date = o.optString("date"),
                status = status,
                durationMin = o.optDouble("durationMin", 0.0)
            )
        }
    }
}
