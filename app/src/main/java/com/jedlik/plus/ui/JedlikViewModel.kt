package com.jedlik.plus.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.jedlik.plus.data.UserProfile
import com.jedlik.plus.data.entity.LunchTicket
import com.jedlik.plus.data.entity.ScheduleItem
import com.jedlik.plus.data.repository.JedlikRepository
import com.jedlik.plus.util.DateUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class JedlikUiState(
    val profile: UserProfile = UserProfile(),
    val schedule: List<ScheduleItem> = emptyList(),
    val lunchTickets: List<LunchTicket> = emptyList(),
    val selectedDay: Int = DateUtils.todayDayOfWeek(),
    val selectedWeek: String = "A",
    val isLoading: Boolean = true
)

class JedlikViewModel(private val repository: JedlikRepository) : ViewModel() {

    private val _selectedDay = MutableStateFlow(DateUtils.todayDayOfWeek())
    private val _selectedWeek = MutableStateFlow("A")

    val uiState: StateFlow<JedlikUiState> = combine(
        repository.userProfile,
        repository.getSchedule(),
        repository.getAllLunchTickets(),
        _selectedDay,
        _selectedWeek
    ) { profile, schedule, tickets, day, week ->
        JedlikUiState(
            profile = profile,
            schedule = schedule,
            lunchTickets = tickets,
            selectedDay = day,
            selectedWeek = week.ifBlank { profile.preferredWeek },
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
                if (_selectedWeek.value == "A" && profile.preferredWeek != "A") {
                    _selectedWeek.value = profile.preferredWeek
                }
            }
        }
    }

    fun selectDay(day: Int) {
        _selectedDay.value = day
    }

    fun selectWeek(week: String) {
        _selectedWeek.value = week
        viewModelScope.launch {
            repository.updateProfile(week = week)
        }
    }

    fun updateProfile(name: String, studentClass: String, code: String) {
        viewModelScope.launch {
            repository.updateProfile(name = name, studentClass = studentClass, code = code)
        }
    }

    fun addOrUpdateScheduleItem(item: ScheduleItem) {
        viewModelScope.launch {
            if (item.id == 0L) repository.insertScheduleItem(item)
            else repository.updateScheduleItem(item)
        }
    }

    fun deleteScheduleItem(item: ScheduleItem) {
        viewModelScope.launch {
            repository.deleteScheduleItem(item)
        }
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
        return state.schedule
            .filter { it.dayOfWeek == state.selectedDay && it.weekType == state.selectedWeek }
            .sortedBy { it.period }
    }

    fun nextLesson(): ScheduleItem? {
        val state = uiState.value
        val today = DateUtils.todayDayOfWeek()
        val todayItems = state.schedule
            .filter { it.dayOfWeek == today && it.weekType == state.selectedWeek }
            .sortedBy { it.period }
        return todayItems.firstOrNull { !DateUtils.isCurrentPeriod(it.startTime, it.endTime) &&
            (DateUtils.minutesUntil(it.startTime) != null || DateUtils.isCurrentPeriod(it.startTime, it.endTime)) }
            ?: todayItems.firstOrNull { DateUtils.isCurrentPeriod(it.startTime, it.endTime) }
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
