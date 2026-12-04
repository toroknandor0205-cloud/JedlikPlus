package com.jedlik.plus.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.jedlik.plus.data.entity.LunchTicket
import kotlinx.coroutines.flow.Flow

@Dao
interface LunchDao {
    @Query("SELECT * FROM lunch_tickets ORDER BY date")
    fun getAll(): Flow<List<LunchTicket>>

    @Query("SELECT * FROM lunch_tickets WHERE date = :date LIMIT 1")
    fun getForDate(date: String): Flow<LunchTicket?>

    @Query("SELECT * FROM lunch_tickets WHERE dayOfWeek = :day LIMIT 1")
    fun getForDay(day: Int): Flow<LunchTicket?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<LunchTicket>)

    @Query("DELETE FROM lunch_tickets")
    suspend fun deleteAll()
}
