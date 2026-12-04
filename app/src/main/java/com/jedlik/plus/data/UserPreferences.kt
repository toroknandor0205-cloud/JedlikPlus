package com.jedlik.plus.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "jedlik_prefs")

data class UserProfile(
    val studentName: String = "",
    val studentClass: String = "11A",
    val studentCode: String = "",
    val preferredWeek: String = "A",
    val email: String = "",
    val token: String = ""
) {
    val isLoggedIn: Boolean get() = token.isNotBlank() && studentCode.isNotBlank()
}

class UserPreferencesRepository(private val context: Context) {
    private object Keys {
        val NAME = stringPreferencesKey("student_name")
        val CLASS = stringPreferencesKey("student_class")
        val CODE = stringPreferencesKey("student_code")
        val WEEK = stringPreferencesKey("preferred_week")
        val EMAIL = stringPreferencesKey("email")
        val TOKEN = stringPreferencesKey("token")
    }

    val userProfile: Flow<UserProfile> = context.dataStore.data.map { prefs ->
        UserProfile(
            studentName = prefs[Keys.NAME].orEmpty(),
            studentClass = prefs[Keys.CLASS] ?: "11A",
            studentCode = prefs[Keys.CODE].orEmpty(),
            preferredWeek = prefs[Keys.WEEK] ?: "A",
            email = prefs[Keys.EMAIL].orEmpty(),
            token = prefs[Keys.TOKEN].orEmpty()
        )
    }

    suspend fun updateProfile(
        name: String? = null,
        studentClass: String? = null,
        code: String? = null,
        week: String? = null,
        email: String? = null,
        token: String? = null
    ) {
        context.dataStore.edit { prefs ->
            name?.let { prefs[Keys.NAME] = it }
            studentClass?.let { prefs[Keys.CLASS] = it }
            code?.let { prefs[Keys.CODE] = it }
            week?.let { prefs[Keys.WEEK] = it }
            email?.let { prefs[Keys.EMAIL] = it }
            token?.let { prefs[Keys.TOKEN] = it }
        }
    }

    suspend fun clearSession() {
        context.dataStore.edit { prefs ->
            prefs.remove(Keys.TOKEN)
            prefs.remove(Keys.CODE)
            prefs.remove(Keys.EMAIL)
            prefs.remove(Keys.NAME)
        }
    }
}
