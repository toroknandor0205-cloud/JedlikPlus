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
    val studentName: String = "Minta Diák",
    val studentClass: String = "11.A",
    val studentCode: String = "JD20261234",
    val preferredWeek: String = "A"
)

class UserPreferencesRepository(private val context: Context) {
    private object Keys {
        val NAME = stringPreferencesKey("student_name")
        val CLASS = stringPreferencesKey("student_class")
        val CODE = stringPreferencesKey("student_code")
        val WEEK = stringPreferencesKey("preferred_week")
    }

    val userProfile: Flow<UserProfile> = context.dataStore.data.map { prefs ->
        UserProfile(
            studentName = prefs[Keys.NAME] ?: "Minta Diák",
            studentClass = prefs[Keys.CLASS] ?: "11.A",
            studentCode = prefs[Keys.CODE] ?: "JD20261234",
            preferredWeek = prefs[Keys.WEEK] ?: "A"
        )
    }

    suspend fun updateProfile(
        name: String? = null,
        studentClass: String? = null,
        code: String? = null,
        week: String? = null
    ) {
        context.dataStore.edit { prefs ->
            name?.let { prefs[Keys.NAME] = it }
            studentClass?.let { prefs[Keys.CLASS] = it }
            code?.let { prefs[Keys.CODE] = it }
            week?.let { prefs[Keys.WEEK] = it }
        }
    }
}
