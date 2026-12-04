package com.jedlik.plus.data.network

import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

data class TimetableOption(val short: String, val name: String)

data class TimetableCardDto(
    val date: String,
    val dayOfWeek: Int,
    val fromPeriod: Int,
    val startHour: Int,
    val startMinute: Int,
    val endHour: Int,
    val endMinute: Int,
    val subjectShort: String,
    val subject: String,
    val teacherShort: String,
    val teacher: String,
    val room: String,
    val groupName: String,
    val week: String,
    val filter: String,
    val type: String
) {
    val startTime: String get() = "%02d:%02d".format(startHour, startMinute)
    val endTime: String get() = "%02d:%02d".format(endHour, endMinute)
}

object JedlikInfoApi {
    private const val BASE = "https://jedlikinfo.jedlik.eu/api/api"
    private val client = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(40, TimeUnit.SECONDS)
        .build()
    private val jsonMedia = "application/json; charset=utf-8".toMediaType()

    fun fetchClasses(): List<TimetableOption> = getOptions("$BASE/timetable/classes")
    fun fetchTeachers(): List<TimetableOption> = getOptions("$BASE/timetable/teachers")
    fun fetchRooms(): List<TimetableOption> = getOptions("$BASE/timetable/classrooms")

    fun fetchCards(type: String, shortCode: String): List<TimetableCardDto> {
        val bodyJson = JSONObject()
            .put("class", if (type == "class") shortCode else JSONObject.NULL)
            .put("classroom", if (type == "classroom") shortCode else JSONObject.NULL)
            .put("teacher", if (type == "teacher") shortCode else JSONObject.NULL)
            .put("full", false)

        val req = Request.Builder()
            .url("$BASE/timetable/cards")
            .post(bodyJson.toString().toRequestBody(jsonMedia))
            .header("Accept", "application/json")
            .build()

        client.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) error("Órarend hiba: HTTP ${resp.code}")
            val raw = resp.body?.string().orEmpty().trim()
            if (raw.isEmpty()) return emptyList()

            val parsed = parseObject(raw)
            val cards = parsed.optJSONArray("cards") ?: JSONArray()
            val out = ArrayList<TimetableCardDto>(cards.length())
            for (i in 0 until cards.length()) {
                val c = cards.getJSONObject(i)
                out += TimetableCardDto(
                    date = c.optString("date"),
                    dayOfWeek = c.optInt("dayOfWeek"),
                    fromPeriod = c.optInt("fromPeriod"),
                    startHour = c.optInt("startHour"),
                    startMinute = c.optInt("startMinute"),
                    endHour = c.optInt("endHour"),
                    endMinute = c.optInt("endMinute"),
                    subjectShort = c.optString("text"),
                    subject = c.optString("textTitle").ifBlank { c.optString("text") },
                    teacherShort = c.optString("rightBottom"),
                    teacher = c.optString("rightBottomTitle").ifBlank { c.optString("rightBottom") },
                    room = c.optString("leftBottomTitle").ifBlank { c.optString("leftBottom") },
                    groupName = c.optString("groupName"),
                    week = c.optString("week"),
                    filter = c.optString("filter"),
                    type = c.optString("type")
                )
            }
            return out
        }
    }

    private fun parseObject(raw: String): JSONObject {
        val trimmed = raw.trim()
        return try {
            when {
                trimmed.startsWith("{") -> JSONObject(trimmed)
                trimmed.startsWith("\"") -> JSONObject(JSONArray("[$trimmed]").getString(0))
                else -> JSONObject()
            }
        } catch (_: Exception) {
            JSONObject()
        }
    }

    private fun getOptions(url: String): List<TimetableOption> {
        val req = Request.Builder().url(url).get().header("Accept", "application/json").build()
        client.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) return emptyList()
            val body = resp.body?.string().orEmpty().trim()
            val arr = try {
                when {
                    body.startsWith("[") -> JSONArray(body)
                    body.startsWith("\"") -> JSONArray(JSONArray("[$body]").getString(0))
                    else -> JSONArray()
                }
            } catch (_: Exception) {
                JSONArray()
            }
            val list = ArrayList<TimetableOption>(arr.length())
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                list += TimetableOption(
                    short = o.optString("short"),
                    name = o.optString("name").ifBlank { o.optString("short") }
                )
            }
            return list.sortedBy { it.name.lowercase() }
        }
    }
}
