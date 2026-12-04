package com.jedlik.plus.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.jedlik.plus.data.UserProfile
import com.jedlik.plus.data.entity.LunchTicket
import com.jedlik.plus.data.entity.ScheduleItem
import com.jedlik.plus.data.repository.JedlikRepository
import com.jedlik.plus.network.JedlikApi
import com.jedlik.plus.network.JedlikClass
import com.jedlik.plus.network.LiveLesson
import com.jedlik.plus.util.DateUtils
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime

data class JedlikUiState(
    val profile: UserProfile = UserProfile(),
    val schedule: List<ScheduleItem> = emptyList(),
    val lunchTickets: List<LunchTicket> = emptyList(),
    val selectedDay: Int = DateUtils.todayDayOfWeek().coerceIn(1, 5),
    val selectedWeek: String = "A",
    val selectedClass: String = "11A",
    val classes: List<JedlikClass> = emptyList(),
    val liveLessons: List<LiveLesson> = emptyList(),
    val isLoadingTimetable: Boolean = false,
    val timetableError: String? = null,
    val lastRefresh: String = "",
    val loginError: String? = null,
    val isLoggingIn: Boolean = false,
    val isLoading: Boolean = true
)

class JedlikViewModel(private val repository: JedlikRepository) : ViewModel() {

    private val _selectedDay = MutableStateFlow(DateUtils.todayDayOfWeek().coerceIn(1, 5))
    private val _selectedWeek = MutableStateFlow("A")
    private val _selectedClass = MutableStateFlow("11A")
    private val _classes = MutableStateFlow<List<JedlikClass>>(emptyList())
    private val _liveLessons = MutableStateFlow<List<LiveLesson>>(emptyList())
    private val _isLoadingTimetable = MutableStateFlow(false)
    private val _timetableError = MutableStateFlow<String?>(null)
    private val _lastRefresh = MutableStateFlow("")
    private val _loginError = MutableStateFlow<String?>(null)
    private val _isLoggingIn = MutableStateFlow(false)

    private data class LiveBundle(
        val selectedClass: String,
        val classes: List<JedlikClass>,
        val liveLessons: List<LiveLesson>,
        val isLoadingTimetable: Boolean,
        val timetableError: String?,
        val lastRefresh: String,
        val loginError: String?,
        val isLoggingIn: Boolean
    )

    private val livePart1 = combine(
        _selectedClass,
        _classes,
        _liveLessons,
        _isLoadingTimetable,
        _timetableError
    ) { selectedClass, classes, liveLessons, loading, err ->
        Triple(selectedClass, classes, liveLessons) to (loading to err)
    }

    private val liveBundle = combine(
        livePart1,
        _lastRefresh,
        _loginError,
        _isLoggingIn
    ) { part1, lastRefresh, loginError, isLoggingIn ->
        val (triple, loadErr) = part1
        val (selectedClass, classes, liveLessons) = triple
        val (loading, err) = loadErr
        LiveBundle(
            selectedClass = selectedClass,
            classes = classes,
            liveLessons = liveLessons,
            isLoadingTimetable = loading,
            timetableError = err,
            lastRefresh = lastRefresh,
            loginError = loginError,
            isLoggingIn = isLoggingIn
        )
    }

    val uiState: StateFlow<JedlikUiState> = combine(
        repository.userProfile,
        repository.getSchedule(),
        repository.getAllLunchTickets(),
        _selectedDay,
        _selectedWeek
    ) { profile, schedule, tickets, day, week ->
        Triple(profile, schedule, tickets) to (day to week)
    }.combine(liveBundle) { core, live ->
        val (profile, schedule, tickets) = core.first
        val (day, week) = core.second
        JedlikUiState(
            profile = profile,
            schedule = schedule,
            lunchTickets = tickets,
            selectedDay = day,
            selectedWeek = week.ifBlank { profile.preferredWeek },
            selectedClass = live.selectedClass.ifBlank { profile.studentClass.ifBlank { "11A" } },
            classes = live.classes,
            liveLessons = live.liveLessons,
            isLoadingTimetable = live.isLoadingTimetable,
            timetableError = live.timetableError,
            lastRefresh = live.lastRefresh,
            loginError = live.loginError,
            isLoggingIn = live.isLoggingIn,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = JedlikUiState()
    )

    init {
        viewModelScope.launch {
            repository.userProfile.collect { profile ->
                if (profile.preferredWeek.isNotBlank()) {
                    _selectedWeek.value = profile.preferredWeek
                }
                if (profile.studentClass.isNotBlank()) {
                    _selectedClass.value = profile.studentClass
                }
            }
        }
        viewModelScope.launch {
            try {
                _classes.value = JedlikApi.fetchClasses()
            } catch (_: Exception) {
            }
        }
        viewModelScope.launch {
            while (isActive) {
                refreshTimetable()
                delay(5 * 60 * 1000L)
            }
        }
    }

    fun selectDay(day: Int) {
        _selectedDay.value = day
    }

    fun selectWeek(week: String) {
        _selectedWeek.value = week
        viewModelScope.launch { repository.updateProfile(week = week) }
    }

    fun selectClass(classShort: String) {
        _selectedClass.value = classShort
        viewModelScope.launch {
            repository.updateProfile(studentClass = classShort)
            refreshTimetable()
        }
    }

    fun refreshTimetable() {
        viewModelScope.launch {
            val cls = _selectedClass.value.ifBlank { "11A" }
            _isLoadingTimetable.value = true
            _timetableError.value = null
            try {
                _liveLessons.value = JedlikApi.fetchCards(cls, LocalDate.now())
                _lastRefresh.value = LocalTime.now().withSecond(0).withNano(0).toString()
            } catch (e: Exception) {
                _timetableError.value = e.message ?: "Órarend betöltési hiba"
            } finally {
                _isLoadingTimetable.value = false
            }
        }
    }

    fun updateProfile(name: String, studentClass: String, code: String) {
        viewModelScope.launch {
            repository.updateProfile(name = name, studentClass = studentClass, code = code)
        }
    }

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _isLoggingIn.value = true
            _loginError.value = null
            try {
                if (!JedlikApi.isAllowedEmail(email)) {
                    error("Csak @students.jedlik.eu vagy @jedlik.eu email engedélyezett")
                }
                val result = JedlikApi.login(email, password)
                repository.updateProfile(
                    name = result.name,
                    studentClass = result.studentClass.ifBlank { _selectedClass.value },
                    code = result.omIdentifier,
                    email = result.loginName,
                    token = result.token
                )
                if (result.studentClass.isNotBlank()) {
                    _selectedClass.value = result.studentClass
                    refreshTimetable()
                }
            } catch (e: Exception) {
                _loginError.value = e.message ?: "Bejelentkezés sikertelen"
            } finally {
                _isLoggingIn.value = false
            }
        }
    }

    fun logout() {
        viewModelScope.launch { repository.clearSession() }
    }

    fun addOrUpdateScheduleItem(item: ScheduleItem) {
        viewModelScope.launch {
            if (item.id == 0L) repository.insertScheduleItem(item)
            else repository.updateScheduleItem(item)
        }
    }

    fun deleteScheduleItem(item: ScheduleItem) {
        viewModelScope.launch { repository.deleteScheduleItem(item) }
    }

    suspend fun exportSchedule(): String {
        return repository.exportScheduleJson(uiState.value.schedule)
    }

    fun importSchedule(json: String) {
        viewModelScope.launch {
            try {
                repository.importScheduleJson(json)
            } catch (_: Exception) {
            }
        }
    }

    fun scheduleForSelectedDay(): List<ScheduleItem> {
        val state = uiState.value
        val live = state.liveLessons
            .filter { it.dayOfWeek == state.selectedDay }
            .filter {
                it.week.contains(state.selectedWeek, ignoreCase = true) ||
                    it.week.equals("AB", true) || it.week.isBlank()
            }
            .sortedBy { it.period }
        if (live.isNotEmpty()) {
            return live.map {
                ScheduleItem(
                    dayOfWeek = it.dayOfWeek,
                    weekType = it.week,
                    period = it.period,
                    startTime = it.startTime,
                    endTime = it.endTime,
                    subject = it.subject,
                    room = it.room,
                    teacher = it.teacher
                )
            }
        }
        return state.schedule
            .filter { it.dayOfWeek == state.selectedDay && (it.weekType == state.selectedWeek || it.weekType == "AB") }
            .sortedBy { it.period }
    }

    fun nextLesson(): ScheduleItem? {
        val state = uiState.value
        val today = DateUtils.todayDayOfWeek()
        val nowMins = DateUtils.nowMinutes()
        val live = state.liveLessons
            .filter { it.dayOfWeek == today }
            .filter {
                it.week.contains(state.selectedWeek, ignoreCase = true) ||
                    it.week.equals("AB", true) || it.week.isBlank()
            }
            .sortedBy { it.period }
        val fromLive = live.firstOrNull { lesson ->
            val parts = lesson.endTime.split(":")
            val end = parts[0].toInt() * 60 + parts.getOrElse(1) { "0" }.toInt()
            end > nowMins
        }
        if (fromLive != null) {
            return ScheduleItem(
                dayOfWeek = fromLive.dayOfWeek,
                weekType = fromLive.week,
                period = fromLive.period,
                startTime = fromLive.startTime,
                endTime = fromLive.endTime,
                subject = fromLive.subject,
                room = fromLive.room,
                teacher = fromLive.teacher
            )
        }
        val todayItems = state.schedule
            .filter { it.dayOfWeek == today && (it.weekType == state.selectedWeek || it.weekType == "AB") }
            .sortedBy { it.period }
        return todayItems.firstOrNull { DateUtils.isCurrentPeriod(it.startTime, it.endTime) }
            ?: todayItems.firstOrNull { DateUtils.minutesUntil(it.startTime) != null }
            ?: todayItems.firstOrNull()
    }

    fun todayLunch(): LunchTicket? {
        val today = DateUtils.todayDayOfWeek()
        return uiState.value.lunchTickets.firstOrNull { it.dayOfWeek == today }
            ?: uiState.value.lunchTickets.firstOrNull()
    }

    class Factory(private val repository: JedlikRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return JedlikViewModel(repository) as T
        }
    }
}
