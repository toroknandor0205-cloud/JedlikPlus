package com.jedlik.plus

import android.app.Application
import com.jedlik.plus.data.AppDatabase
import com.jedlik.plus.data.UserPreferencesRepository
import com.jedlik.plus.data.repository.JedlikRepository

class JedlikPlusApp : Application() {
    lateinit var repository: JedlikRepository
        private set

    override fun onCreate() {
        super.onCreate()
        val db = AppDatabase.getInstance(this)
        val prefs = UserPreferencesRepository(this)
        repository = JedlikRepository(db.scheduleDao(), db.lunchDao(), prefs)
    }
}
