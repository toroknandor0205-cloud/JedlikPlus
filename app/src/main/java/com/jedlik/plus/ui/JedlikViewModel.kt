package com.jedlik.plus.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.jedlik.plus.data.UserPreferences
import com.jedlik.plus.data.UserProfile
import com.jedlik.plus.data.UserRole
import com.jedlik.plus.data.network.EatrendApi
import com.jedlik.plus.data.network.JedlikInfoApi
import com.jedlik.plus.data.network.MenuDay
import com.jedlik.plus.data.network.TimetableCardDto
import com.jedlik.plus.data.network.TimetableOption
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

data class UiState(
    val profile: UserProfile = UserProfile(),
    val classes: List<TimetableOption> = emptyList(),
    val teachers: List<TimetableOption> = emptyList(),
    val rooms: List<TimetableOption> = emptyList(),
    val cards: List<TimetableCardDto> = emptyList(),
    val menuDays: List<MenuDay> = emptyList(),
    val selectedDay: Int = java.util.Calendar.getInstance().get(java.util.Calendar.DAY_OF_WEEK).let {
        when (it) {
            java.util.Calendar.MONDAY -> 1
            java.util.Calendar.TUESDAY -> 2
            java.util.Calendar.WEDNESDAY -> 3
            java.util.Calendar.THURSDAY -> 4
            java.util.Calendar.FRIDAY -> 5
            java.util.Calendar.SATURDAY -> 6
            else -> 7
        }
    },
    val loading: Boolean = false,
    val offline: Boolean = false,
    val message: String? = null
)

class JedlikViewModel(app: Application) : AndroidViewModel(app) {
    private val prefs = UserPreferences(app)
    private val _ui = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _ui.asStateFlow()

    init {
        viewModelScope.launch {
            prefs.profileFlow.collect { profile ->
                _ui.update { it.copy(profile = profile) }
                if (profile.offlineTimetableJson.isNotBlank() && _ui.value.cards.isEmpty()) {
                    restoreOfflineTimetable(profile.offlineTimetableJson)
                }
                if (profile.offlineMenuJson.isNotBlank() && _ui.value.menuDays.isEmpty()) {
                    restoreOfflineMenu(profile.offlineMenuJson)
                }
            }
        }
        refreshMeta()
        refreshTimetable()
        refreshMenu()
    }

    fun login(email: String, name: String) {
        viewModelScope.launch { prefs.login(email, name) }
    }

    fun logout() {
        viewModelScope.launch { prefs.logout() }
    }

    fun selectDay(day: Int) { _ui.update { it.copy(selectedDay = day) } }

    fun setTimetableMode(mode: String) {
        val p = _ui.value.profile
        viewModelScope.launch {
            prefs.setTimetableSelection(mode, p.selectedClass, p.selectedTeacher, p.selectedRoom)
            refreshTimetable()
        }
    }

    fun selectClass(short: String) {
        val p = _ui.value.profile
        viewModelScope.launch {
            prefs.setTimetableSelection("class", short, p.selectedTeacher, p.selectedRoom)
            refreshTimetable()
        }
    }

    fun selectTeacher(short: String) {
        val p = _ui.value.profile
        viewModelScope.launch {
            prefs.setTimetableSelection("teacher", p.selectedClass, short, p.selectedRoom)
            refreshTimetable()
        }
    }

    fun selectRoom(short: String) {
        val p = _ui.value.profile
        viewModelScope.launch {
            prefs.setTimetableSelection("classroom", p.selectedClass, p.selectedTeacher, short)
            refreshTimetable()
        }
    }

    fun refreshMeta() {
        viewModelScope.launch {
            runCatching {
                withContext(Dispatchers.IO) {
                    Triple(JedlikInfoApi.fetchClasses(), JedlikInfoApi.fetchTeachers(), JedlikInfoApi.fetchRooms())
                }
            }.onSuccess { (c, t, r) ->
                _ui.update { it.copy(classes = c, teachers = t, rooms = r, offline = false) }
            }.onFailure {
                _ui.update { it.copy(offline = true, message = "Offline – metaadatok cache-ből") }
            }
        }
    }

    fun refreshTimetable() {
        viewModelScope.launch {
            _ui.update { it.copy(loading = true, message = null) }
            val p = _ui.value.profile
            val (type, code) = when (p.timetableMode) {
                "teacher" -> "teacher" to p.selectedTeacher.ifBlank { _ui.value.teachers.firstOrNull()?.short.orEmpty() }
                "classroom" -> "classroom" to p.selectedRoom.ifBlank { _ui.value.rooms.firstOrNull()?.short.orEmpty() }
                else -> "class" to p.selectedClass.ifBlank { "09A" }
            }
            if (code.isBlank()) {
                _ui.update { it.copy(loading = false, message = "Válassz osztályt / tanárt / termet") }
                return@launch
            }
            runCatching {
                withContext(Dispatchers.IO) { JedlikInfoApi.fetchCards(type, code) }
            }.onSuccess { cards ->
                _ui.update { it.copy(cards = cards, loading = false, offline = false) }
                prefs.saveOfflineTimetable(cardsToJson(cards), "$type:$code")
            }.onFailure {
                val cached = _ui.value.profile.offlineTimetableJson
                if (cached.isNotBlank()) {
                    restoreOfflineTimetable(cached)
                    _ui.update {
                        it.copy(
                            loading = false,
                            offline = true,
                            message = "Offline – utolsó betöltött órarend (${_ui.value.profile.offlineTimetableLabel})"
                        )
                    }
                } else {
                    _ui.update { it.copy(loading = false, offline = true, message = "Nincs hálózat és nincs mentett órarend") }
                }
            }
        }
    }

    fun refreshMenu() {
        viewModelScope.launch {
            runCatching {
                withContext(Dispatchers.IO) { EatrendApi.fetchCurrentWeekMenu() }
            }.onSuccess { days ->
                _ui.update { it.copy(menuDays = days) }
                prefs.saveOfflineMenu(menuToJson(days))
            }.onFailure {
                val cached = _ui.value.profile.offlineMenuJson
                if (cached.isNotBlank()) restoreOfflineMenu(cached)
            }
        }
    }

    fun cardsForSelectedDay(): List<TimetableCardDto> {
        val day = _ui.value.selectedDay
        return _ui.value.cards.filter { it.dayOfWeek == day }
            .sortedWith(compareBy({ it.startHour }, { it.startMinute }, { it.fromPeriod }))
    }

    fun todayLunchItems(): List<String> {
        val today = java.time.LocalDate.now().toString()
        return _ui.value.menuDays.filter {
            it.date == today && it.mealType.contains("Ebéd", ignoreCase = true)
        }.flatMap { it.items }.distinct()
    }

    private fun cardsToJson(cards: List<TimetableCardDto>): String {
        val arr = JSONArray()
        cards.forEach { c ->
            arr.put(
                JSONObject()
                    .put("date", c.date).put("dayOfWeek", c.dayOfWeek).put("fromPeriod", c.fromPeriod)
                    .put("startHour", c.startHour).put("startMinute", c.startMinute)
                    .put("endHour", c.endHour).put("endMinute", c.endMinute)
                    .put("subjectShort", c.subjectShort).put("subject", c.subject)
                    .put("teacherShort", c.teacherShort).put("teacher", c.teacher)
                    .put("room", c.room).put("groupName", c.groupName).put("week", c.week)
                    .put("filter", c.filter).put("type", c.type)
            )
        }
        return arr.toString()
    }

    private fun restoreOfflineTimetable(json: String) {
        runCatching {
            val arr = JSONArray(json)
            val list = ArrayList<TimetableCardDto>(arr.length())
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                list += TimetableCardDto(
                    date = o.optString("date"), dayOfWeek = o.optInt("dayOfWeek"), fromPeriod = o.optInt("fromPeriod"),
                    startHour = o.optInt("startHour"), startMinute = o.optInt("startMinute"),
                    endHour = o.optInt("endHour"), endMinute = o.optInt("endMinute"),
                    subjectShort = o.optString("subjectShort"), subject = o.optString("subject"),
                    teacherShort = o.optString("teacherShort"), teacher = o.optString("teacher"),
                    room = o.optString("room"), groupName = o.optString("groupName"), week = o.optString("week"),
                    filter = o.optString("filter"), type = o.optString("type")
                )
            }
            _ui.update { it.copy(cards = list) }
        }
    }

    private fun menuToJson(days: List<MenuDay>): String {
        val arr = JSONArray()
        days.forEach { d ->
            arr.put(JSONObject().put("date", d.date).put("mealType", d.mealType).put("items", JSONArray(d.items)))
        }
        return arr.toString()
    }

    private fun restoreOfflineMenu(json: String) {
        runCatching {
            val arr = JSONArray(json)
            val list = ArrayList<MenuDay>(arr.length())
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                val itemsArr = o.optJSONArray("items") ?: JSONArray()
                val items = (0 until itemsArr.length()).map { itemsArr.getString(it) }
                list += MenuDay(o.optString("date"), o.optString("mealType"), items)
            }
            _ui.update { it.copy(menuDays = list) }
        }
    }

    fun codeLabel(): String = when (_ui.value.profile.role) {
        UserRole.TEACHER -> "Jedlik Tanár kód"
        UserRole.STUDENT -> "Jedlik Diák kód"
        UserRole.GUEST -> "Kód"
    }
}
