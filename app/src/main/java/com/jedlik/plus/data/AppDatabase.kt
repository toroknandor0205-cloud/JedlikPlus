package com.jedlik.plus.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.jedlik.plus.data.dao.LunchDao
import com.jedlik.plus.data.dao.ScheduleDao
import com.jedlik.plus.data.entity.LunchTicket
import com.jedlik.plus.data.entity.ScheduleItem
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [ScheduleItem::class, LunchTicket::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun scheduleDao(): ScheduleDao
    abstract fun lunchDao(): LunchDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "jedlik_plus.db"
                )
                    .addCallback(object : Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            // INSTANCE is assigned right after build(); seed shortly after
                            CoroutineScope(Dispatchers.IO).launch {
                                kotlinx.coroutines.delay(50)
                                INSTANCE?.let { seedData(it) }
                            }
                        }
                    })
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }

        private suspend fun seedData(db: AppDatabase) {
            val scheduleDao = db.scheduleDao()
            val lunchDao = db.lunchDao()

            val sampleSchedule = listOf(
                ScheduleItem(dayOfWeek = 1, weekType = "A", period = 1, startTime = "08:00", endTime = "08:45", subject = "Matematika", room = "A12", teacher = "Kovács Éva"),
                ScheduleItem(dayOfWeek = 1, weekType = "A", period = 2, startTime = "08:55", endTime = "09:40", subject = "Fizika", room = "B03", teacher = "Nagy Péter"),
                ScheduleItem(dayOfWeek = 1, weekType = "A", period = 3, startTime = "09:55", endTime = "10:40", subject = "Magyar irodalom", room = "A05", teacher = "Szabó Anna"),
                ScheduleItem(dayOfWeek = 1, weekType = "A", period = 4, startTime = "10:50", endTime = "11:35", subject = "Angol nyelv", room = "C11", teacher = "Smith John"),
                ScheduleItem(dayOfWeek = 1, weekType = "A", period = 5, startTime = "11:45", endTime = "12:30", subject = "Történelem", room = "A08", teacher = "Tóth Gábor"),
                ScheduleItem(dayOfWeek = 2, weekType = "A", period = 1, startTime = "08:00", endTime = "08:45", subject = "Informatika", room = "D01", teacher = "Varga Dániel"),
                ScheduleItem(dayOfWeek = 2, weekType = "A", period = 2, startTime = "08:55", endTime = "09:40", subject = "Kémia", room = "B07", teacher = "Kiss Judit"),
                ScheduleItem(dayOfWeek = 2, weekType = "A", period = 3, startTime = "09:55", endTime = "10:40", subject = "Matematika", room = "A12", teacher = "Kovács Éva"),
                ScheduleItem(dayOfWeek = 2, weekType = "A", period = 4, startTime = "10:50", endTime = "11:35", subject = "Testnevelés", room = "Tornaterem", teacher = "Horváth István"),
                ScheduleItem(dayOfWeek = 2, weekType = "A", period = 5, startTime = "11:45", endTime = "12:30", subject = "Német nyelv", room = "C09", teacher = "Müller Hans"),
                ScheduleItem(dayOfWeek = 3, weekType = "A", period = 1, startTime = "08:00", endTime = "08:45", subject = "Biológia", room = "B05", teacher = "Fekete Zsófia"),
                ScheduleItem(dayOfWeek = 3, weekType = "A", period = 2, startTime = "08:55", endTime = "09:40", subject = "Fizika", room = "B03", teacher = "Nagy Péter"),
                ScheduleItem(dayOfWeek = 3, weekType = "A", period = 3, startTime = "09:55", endTime = "10:40", subject = "Matematika", room = "A12", teacher = "Kovács Éva"),
                ScheduleItem(dayOfWeek = 3, weekType = "A", period = 4, startTime = "10:50", endTime = "11:35", subject = "Angol nyelv", room = "C11", teacher = "Smith John"),
                ScheduleItem(dayOfWeek = 3, weekType = "A", period = 5, startTime = "11:45", endTime = "12:30", subject = "Ének-zene", room = "A15", teacher = "Pál Katalin"),
                ScheduleItem(dayOfWeek = 4, weekType = "A", period = 1, startTime = "08:00", endTime = "08:45", subject = "Történelem", room = "A08", teacher = "Tóth Gábor"),
                ScheduleItem(dayOfWeek = 4, weekType = "A", period = 2, startTime = "08:55", endTime = "09:40", subject = "Magyar nyelvtan", room = "A05", teacher = "Szabó Anna"),
                ScheduleItem(dayOfWeek = 4, weekType = "A", period = 3, startTime = "09:55", endTime = "10:40", subject = "Informatika", room = "D01", teacher = "Varga Dániel"),
                ScheduleItem(dayOfWeek = 4, weekType = "A", period = 4, startTime = "10:50", endTime = "11:35", subject = "Kémia", room = "B07", teacher = "Kiss Judit"),
                ScheduleItem(dayOfWeek = 4, weekType = "A", period = 5, startTime = "11:45", endTime = "12:30", subject = "Testnevelés", room = "Tornaterem", teacher = "Horváth István"),
                ScheduleItem(dayOfWeek = 5, weekType = "A", period = 1, startTime = "08:00", endTime = "08:45", subject = "Matematika", room = "A12", teacher = "Kovács Éva"),
                ScheduleItem(dayOfWeek = 5, weekType = "A", period = 2, startTime = "08:55", endTime = "09:40", subject = "Angol nyelv", room = "C11", teacher = "Smith John"),
                ScheduleItem(dayOfWeek = 5, weekType = "A", period = 3, startTime = "09:55", endTime = "10:40", subject = "Biológia", room = "B05", teacher = "Fekete Zsófia"),
                ScheduleItem(dayOfWeek = 5, weekType = "A", period = 4, startTime = "10:50", endTime = "11:35", subject = "Osztályfőnöki", room = "A12", teacher = "Kovács Éva"),
                ScheduleItem(dayOfWeek = 1, weekType = "B", period = 1, startTime = "08:00", endTime = "08:45", subject = "Fizika", room = "B03", teacher = "Nagy Péter"),
                ScheduleItem(dayOfWeek = 1, weekType = "B", period = 2, startTime = "08:55", endTime = "09:40", subject = "Matematika", room = "A12", teacher = "Kovács Éva"),
                ScheduleItem(dayOfWeek = 1, weekType = "B", period = 3, startTime = "09:55", endTime = "10:40", subject = "Angol nyelv", room = "C11", teacher = "Smith John"),
                ScheduleItem(dayOfWeek = 1, weekType = "B", period = 4, startTime = "10:50", endTime = "11:35", subject = "Történelem", room = "A08", teacher = "Tóth Gábor"),
                ScheduleItem(dayOfWeek = 1, weekType = "B", period = 5, startTime = "11:45", endTime = "12:30", subject = "Magyar irodalom", room = "A05", teacher = "Szabó Anna"),
                ScheduleItem(dayOfWeek = 5, weekType = "B", period = 1, startTime = "08:00", endTime = "08:45", subject = "Informatika", room = "D01", teacher = "Varga Dániel"),
                ScheduleItem(dayOfWeek = 5, weekType = "B", period = 2, startTime = "08:55", endTime = "09:40", subject = "Kémia", room = "B07", teacher = "Kiss Judit"),
                ScheduleItem(dayOfWeek = 5, weekType = "B", period = 3, startTime = "09:55", endTime = "10:40", subject = "Matematika", room = "A12", teacher = "Kovács Éva"),
                ScheduleItem(dayOfWeek = 5, weekType = "B", period = 4, startTime = "10:50", endTime = "11:35", subject = "Osztályfőnöki", room = "A12", teacher = "Kovács Éva")
            )
            scheduleDao.insertAll(sampleSchedule)

            val sampleLunch = listOf(
                LunchTicket(date = "2026-12-01", dayOfWeek = 1, menuName = "Csirkecomb rizzsel", menuCode = "A1", code = "842195"),
                LunchTicket(date = "2026-12-02", dayOfWeek = 2, menuName = "Sertéspörkölt nokedlivel", menuCode = "B2", code = "317648"),
                LunchTicket(date = "2026-12-03", dayOfWeek = 3, menuName = "Rántott sajt tartármártással", menuCode = "C3", code = "590274"),
                LunchTicket(date = "2026-12-04", dayOfWeek = 4, menuName = "Húsleves és rakott burgonya", menuCode = "D4", code = "163829"),
                LunchTicket(date = "2026-12-05", dayOfWeek = 5, menuName = "Zöldségleves és töltött paprika", menuCode = "E5", code = "726401")
            )
            lunchDao.insertAll(sampleLunch)
        }
    }
}
