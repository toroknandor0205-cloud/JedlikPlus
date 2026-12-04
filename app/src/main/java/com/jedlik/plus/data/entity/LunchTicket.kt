package com.jedlik.plus.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "lunch_tickets")
data class LunchTicket(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: String,            // yyyy-MM-dd
    val dayOfWeek: Int,          // 1=Monday ... 5=Friday
    val menuName: String,
    val menuCode: String,
    val isActive: Boolean = true,
    val code: String             // 6-digit display code
)
