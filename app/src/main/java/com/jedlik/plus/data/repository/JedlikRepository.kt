package com.jedlik.plus.data.repository

import com.jedlik.plus.data.UserPreferencesRepository
import com.jedlik.plus.data.UserProfile
import com.jedlik.plus.data.dao.LunchDao
import com.jedlik.plus.data.dao.ScheduleDao
import com.jedlik.plus.data.entity.LunchTicket
import com.jedlik.plus.data.entity.ScheduleItem
import kotlinx.coroutines.flow.Flow
import org.json.JSONArray
import org.json.JSONObject

class JedlikRepository(
    private val scheduleDao: ScheduleDao,
    private val lunchDao: LunchDao,
    private val userPrefs: UserPreferencesRepository
) {
    val userProfile: Flow<UserProfile> = userPrefs.userProfile

    fun getSchedule(): Flow<List<ScheduleItem>> = scheduleDao.getAll()

    fun getScheduleForDay(day: Int, weekType: String): Flow<List<ScheduleItem>> =
        scheduleDao.getForDay(day, weekType)

    suspend fun insertScheduleItem(item: ScheduleItem) = scheduleDao.insert(item)

    suspend fun updateScheduleItem(item: ScheduleItem) = scheduleDao.update(item)

    suspend fun deleteScheduleItem(item: ScheduleItem) = scheduleDao.delete(item)

    fun getAllLunchTickets(): Flow<List<LunchTicket>> = lunchDao.getAll()

    fun getLunchForDate(date: String): Flow<LunchTicket?> = lunchDao.getForDate(date)

    fun getLunchForDay(day: Int): Flow<LunchTicket?> = lunchDao.getForDay(day)

    suspend fun updateProfile(
        name: String? = null,
        studentClass: String? = null,
        code: String? = null,
        week: String? = null,
        email: String? = null,
        token: String? = null
    ) = userPrefs.updateProfile(name, studentClass, code, week, email, token)

    suspend fun clearSession() = userPrefs.clearSession()

    suspend fun exportScheduleJson(items: List<ScheduleItem>): String {
        val array = JSONArray()
        items.forEach { item ->
            array.put(JSONObject().apply {
                put("dayOfWeek", item.dayOfWeek)
                put("weekType", item.weekType)
                put("period", item.period)
                put("startTime", item.startTime)
                put("endTime", item.endTime)
                put("subject", item.subject)
                put("room", item.room)
                put("teacher", item.teacher)
            })
        }
        return array.toString(2)
    }

    suspend fun importScheduleJson(json: String) {
        val array = JSONArray(json)
        val items = mutableListOf<ScheduleItem>()
        for (i in 0 until array.length()) {
            val obj = array.getJSONObject(i)
            items.add(
                ScheduleItem(
                    dayOfWeek = obj.getInt("dayOfWeek"),
                    weekType = obj.getString("weekType"),
                    period = obj.getInt("period"),
                    startTime = obj.getString("startTime"),
                    endTime = obj.getString("endTime"),
                    subject = obj.getString("subject"),
                    room = obj.getString("room"),
                    teacher = obj.getString("teacher")
                )
            )
        }
        scheduleDao.deleteAll()
        scheduleDao.insertAll(items)
    }
}
