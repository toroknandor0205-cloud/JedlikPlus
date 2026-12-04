package com.jedlik.plus.network

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import java.util.concurrent.TimeUnit

data class JedlikClass(
    val short: String,
    val name: String
)

data class LiveLesson(
    val dayOfWeek: Int,
    val week: String,
    val period: Int,
    val startTime: String,
    val endTime: String,
    val subject: String,
    val room: String,
    val teacher: String,
    val groupName: String
)

data class LoginResult(
    val token: String,
    val loginName: String,
    val name: String,
    val studentClass: String,
    val omIdentifier: String,
    val isTeacher: Boolean
)

object JedlikApi {
    private const val BASE = "https://jedlikinfo.jedlik.eu/api/api"
    private val jsonMedia = "application/json; charset=utf-8".toMediaType()

    private val client = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()

    fun isAllowedEmail(email: String): Boolean {
        val e = email.trim().lowercase()
        return e.endsWith("@students.jedlik.eu") || e.endsWith("@jedlik.eu")
    }

    suspend fun fetchClasses(): List<JedlikClass> = withContext(Dispatchers.IO) {
        val req = Request.Builder().url("$BASE/timetable/classes").get().build()
        client.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) error("Osztálylista hiba: ${resp.code}")
            val arr = JSONArray(resp.body?.string().orEmpty())
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    add(JedlikClass(short = o.optString("short"), name = o.optString("name")))
                }
            }
        }
    }

    suspend fun fetchCards(
        classShort: String,
        fromDate: LocalDate = LocalDate.now()
    ): List<LiveLesson> = withContext(Dispatchers.IO) {
        val body = JSONObject()
            .put("class", classShort)
            .put("classroom", "")
            .put("teacher", "")
            .put("full", true)
            .put("fromDate", fromDate.toString())
            .toString()
            .toRequestBody(jsonMedia)
        val req = Request.Builder()
            .url("$BASE/timetable/cards")
            .post(body)
            .build()
        client.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) error("Órarend hiba: ${resp.code}")
            val root = JSONObject(resp.body?.string().orEmpty())
            val cards = root.optJSONArray("cards") ?: JSONArray()
            buildList {
                for (i in 0 until cards.length()) {
                    val c = cards.getJSONObject(i)
                    val sh = c.optInt("startHour")
                    val sm = c.optInt("startMinute")
                    val eh = c.optInt("endHour")
                    val em = c.optInt("endMinute")
                    add(
                        LiveLesson(
                            dayOfWeek = c.optInt("dayOfWeek"),
                            week = c.optString("week").ifBlank { "AB" },
                            period = c.optInt("fromPeriod"),
                            startTime = "%02d:%02d".format(sh, sm),
                            endTime = "%02d:%02d".format(eh, em),
                            subject = c.optString("textTitle").ifBlank { c.optString("text") },
                            room = c.optString("leftBottom"),
                            teacher = c.optString("rightBottomTitle").ifBlank { c.optString("rightBottom") },
                            groupName = c.optString("groupName")
                        )
                    )
                }
            }
        }
    }

    suspend fun login(email: String, password: String): LoginResult = withContext(Dispatchers.IO) {
        if (!isAllowedEmail(email)) {
            error("Csak @students.jedlik.eu vagy @jedlik.eu email engedélyezett")
        }
        val body = JSONObject()
            .put("loginName", email.trim())
            .put("password", password)
            .toString()
            .toRequestBody(jsonMedia)
        val req = Request.Builder()
            .url("$BASE/login")
            .post(body)
            .build()
        client.newCall(req).execute().use { resp ->
            val raw = resp.body?.string().orEmpty()
            if (!resp.isSuccessful) {
                error(raw.ifBlank { "Hibás felhasználónév vagy jelszó" })
            }
            val o = JSONObject(raw)
            LoginResult(
                token = o.optString("token"),
                loginName = o.optString("loginName").ifBlank { email.trim() },
                name = o.optString("name"),
                studentClass = o.optString("class"),
                omIdentifier = o.optString("omIdentifier"),
                isTeacher = o.optBoolean("isTeacher")
            )
        }
    }
}
