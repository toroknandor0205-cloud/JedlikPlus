package com.jedlik.plus.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "schedule_items")
data class ScheduleItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dayOfWeek: Int,          // 1=Monday ... 5=Friday
    val weekType: String,        // "A" or "B"
    val period: Int,             // 1..8
    val startTime: String,       // "08:00"
    val endTime: String,         // "08:45"
    val subject: String,
    val room: String,
    val teacher: String
)
