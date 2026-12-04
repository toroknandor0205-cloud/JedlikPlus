package com.jedlik.plus.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.security.MessageDigest

private val Context.dataStore by preferencesDataStore("jedlik_plus_prefs")

enum class UserRole { STUDENT, TEACHER, GUEST }

data class UserProfile(
    val email: String = "",
    val displayName: String = "",
    val role: UserRole = UserRole.GUEST,
    val code: String = "",
    val isLoggedIn: Boolean = false,
    val selectedClass: String = "09A",
    val selectedTeacher: String = "",
    val selectedRoom: String = "",
    val timetableMode: String = "class",
    val offlineTimetableJson: String = "",
    val offlineMenuJson: String = "",
    val offlineTimetableLabel: String = ""
)

class UserPreferences(private val context: Context) {
    private val KEY_EMAIL = stringPreferencesKey("email")
    private val KEY_NAME = stringPreferencesKey("display_name")
    private val KEY_ROLE = stringPreferencesKey("role")
    private val KEY_CODE = stringPreferencesKey("code")
    private val KEY_LOGGED = booleanPreferencesKey("logged_in")
    private val KEY_CLASS = stringPreferencesKey("selected_class")
    private val KEY_TEACHER = stringPreferencesKey("selected_teacher")
    private val KEY_ROOM = stringPreferencesKey("selected_room")
    private val KEY_MODE = stringPreferencesKey("timetable_mode")
    private val KEY_TT_JSON = stringPreferencesKey("offline_timetable_json")
    private val KEY_MENU_JSON = stringPreferencesKey("offline_menu_json")
    private val KEY_TT_LABEL = stringPreferencesKey("offline_timetable_label")

    val profileFlow: Flow<UserProfile> = context.dataStore.data.map { p ->
        UserProfile(
            email = p[KEY_EMAIL].orEmpty(),
            displayName = p[KEY_NAME].orEmpty(),
            role = runCatching { UserRole.valueOf(p[KEY_ROLE] ?: "GUEST") }.getOrDefault(UserRole.GUEST),
            code = p[KEY_CODE].orEmpty(),
            isLoggedIn = p[KEY_LOGGED] ?: false,
            selectedClass = p[KEY_CLASS] ?: "09A",
            selectedTeacher = p[KEY_TEACHER].orEmpty(),
            selectedRoom = p[KEY_ROOM].orEmpty(),
            timetableMode = p[KEY_MODE] ?: "class",
            offlineTimetableJson = p[KEY_TT_JSON].orEmpty(),
            offlineMenuJson = p[KEY_MENU_JSON].orEmpty(),
            offlineTimetableLabel = p[KEY_TT_LABEL].orEmpty()
        )
    }

    // Compatibility aliases used by older repository code
    val userProfile: Flow<UserProfile> get() = profileFlow

    suspend fun login(email: String, displayName: String) {
        val normalized = email.trim().lowercase()
        val role = when {
            normalized.endsWith("@students.jedlik.eu") -> UserRole.STUDENT
            normalized.endsWith("@jedlik.eu") -> UserRole.TEACHER
            else -> throw IllegalArgumentException("Csak @students.jedlik.eu vagy @jedlik.eu email engedélyezett")
        }
        val code = generateCode(normalized, role)
        context.dataStore.edit { p ->
            p[KEY_EMAIL] = normalized
            p[KEY_NAME] = displayName.ifBlank { normalized.substringBefore("@") }
            p[KEY_ROLE] = role.name
            p[KEY_CODE] = code
            p[KEY_LOGGED] = true
        }
    }

    suspend fun logout() {
        context.dataStore.edit { p ->
            p[KEY_LOGGED] = false
            p[KEY_CODE] = ""
            p[KEY_ROLE] = UserRole.GUEST.name
        }
    }

    suspend fun clearSession() = logout()

    suspend fun updateProfile(
        name: String? = null,
        studentClass: String? = null,
        code: String? = null,
        week: String? = null,
        email: String? = null,
        token: String? = null
    ) {
        context.dataStore.edit { p ->
            name?.let { p[KEY_NAME] = it }
            studentClass?.let { p[KEY_CLASS] = it }
            code?.let { p[KEY_CODE] = it }
            email?.let { p[KEY_EMAIL] = it }
        }
    }

    suspend fun setTimetableSelection(mode: String, classShort: String, teacher: String, room: String) {
        context.dataStore.edit { p ->
            p[KEY_MODE] = mode
            p[KEY_CLASS] = classShort
            p[KEY_TEACHER] = teacher
            p[KEY_ROOM] = room
        }
    }

    suspend fun saveOfflineTimetable(json: String, label: String) {
        context.dataStore.edit { p ->
            p[KEY_TT_JSON] = json
            p[KEY_TT_LABEL] = label
        }
    }

    suspend fun saveOfflineMenu(json: String) {
        context.dataStore.edit { p -> p[KEY_MENU_JSON] = json }
    }

    companion object {
        fun isAllowedEmail(email: String): Boolean {
            val e = email.trim().lowercase()
            return e.endsWith("@students.jedlik.eu") || e.endsWith("@jedlik.eu")
        }

        fun generateCode(email: String, role: UserRole): String {
            val digest = MessageDigest.getInstance("SHA-256")
                .digest(email.lowercase().toByteArray())
            val num = digest.take(4).fold(0L) { acc, b -> (acc shl 8) or (b.toLong() and 0xff) }
            val six = (num % 1_000_000).toString().padStart(6, '0')
            return when (role) {
                UserRole.STUDENT -> "D$six"
                UserRole.TEACHER -> "T$six"
                UserRole.GUEST -> six
            }
        }
    }
}

/** Compatibility type alias for older repository code. */
typealias UserPreferencesRepository = UserPreferences
