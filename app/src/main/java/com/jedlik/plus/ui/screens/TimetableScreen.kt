package com.jedlik.plus.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jedlik.plus.ui.JedlikViewModel
import com.jedlik.plus.ui.components.LiquidGlassCard
import com.jedlik.plus.ui.theme.JedlikAccent
import com.jedlik.plus.ui.theme.JedlikGlass
import com.jedlik.plus.ui.theme.JedlikPrimaryDark
import com.jedlik.plus.ui.theme.JedlikSecondaryText
import com.jedlik.plus.ui.theme.JedlikWhite
import com.jedlik.plus.util.DateUtils

@Composable
fun TimetableScreen(viewModel: JedlikViewModel) {
    val state by viewModel.uiState.collectAsState()
    val items = viewModel.scheduleForSelectedDay()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(top = 16.dp, bottom = 120.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Órarend",
                color = JedlikWhite,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (state.isLoadingTimetable) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        color = JedlikAccent,
                        strokeWidth = 2.dp
                    )
                    Spacer(Modifier.width(8.dp))
                }
                IconButton(onClick = { viewModel.refreshTimetable() }) {
                    Icon(Icons.Outlined.Refresh, contentDescription = "Frissítés", tint = JedlikWhite)
                }
            }
        }

        if (state.lastRefresh.isNotBlank()) {
            Text(
                text = "Frissítve: ${state.lastRefresh} · forrás: jedlikinfo",
                color = JedlikSecondaryText,
                fontSize = 11.sp
            )
        }
        state.timetableError?.let {
            Text(text = it, color = JedlikAccent, fontSize = 12.sp)
        }

        Spacer(Modifier.height(12.dp))

        Text(
            text = "Osztály",
            color = JedlikSecondaryText,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium
        )
        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val classList = state.classes.ifEmpty {
                listOf("09A", "10A", "11A", "12A", "13A").map {
                    com.jedlik.plus.network.JedlikClass(it, it)
                }
            }
            classList.forEach { cls ->
                val selected = state.selectedClass == cls.short
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (selected) JedlikAccent else JedlikGlass)
                        .clickable { viewModel.selectClass(cls.short) }
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = cls.short,
                        color = JedlikWhite,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                        fontSize = 13.sp
                    )
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .background(JedlikGlass)
                .padding(4.dp)
        ) {
            listOf("A", "B").forEach { week ->
                val selected = state.selectedWeek == week
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (selected) JedlikAccent else Color.Transparent)
                        .clickable { viewModel.selectWeek(week) }
                        .padding(horizontal = 20.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = "$week hét",
                        color = JedlikWhite,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                        fontSize = 13.sp
                    )
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            (1..5).forEach { day ->
                val selected = state.selectedDay == day
                val isToday = day == DateUtils.todayDayOfWeek()
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (selected) JedlikAccent else JedlikGlass)
                        .clickable { viewModel.selectDay(day) }
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = DateUtils.shortDayName(day),
                        color = if (selected) JedlikWhite else JedlikSecondaryText,
                        fontSize = 12.sp
                    )
                    Text(
                        text = DateUtils.dayName(day).take(3),
                        color = JedlikWhite,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    )
                    if (isToday) {
                        Spacer(Modifier.height(2.dp))
                        Box(
                            Modifier
                                .size(4.dp)
                                .clip(CircleShape)
                                .background(if (selected) JedlikWhite else JedlikAccent)
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(20.dp))

        if (items.isEmpty()) {
            LiquidGlassCard(
                modifier = Modifier.fillMaxWidth(),
                content = {
                    Text(
                        text = if (state.isLoadingTimetable) "Órarend betöltése…" else "Nincs óra ezen a napon",
                        color = JedlikSecondaryText,
                        modifier = Modifier.padding(24.dp),
                        fontSize = 15.sp
                    )
                }
            )
        } else {
            items.forEach { item ->
                val isCurrent = DateUtils.isCurrentPeriod(item.startTime, item.endTime) &&
                    state.selectedDay == DateUtils.todayDayOfWeek()
                LiquidGlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp),
                    highlight = isCurrent,
                    content = {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.width(40.dp)
                            ) {
                                Text(
                                    text = "${item.period}.",
                                    color = if (isCurrent) JedlikAccent else JedlikSecondaryText,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.subject,
                                    color = JedlikWhite,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 16.sp
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = "${item.startTime} – ${item.endTime}",
                                    color = JedlikSecondaryText,
                                    fontSize = 13.sp
                                )
                                Text(
                                    text = item.teacher,
                                    color = JedlikSecondaryText,
                                    fontSize = 12.sp
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(JedlikPrimaryDark.copy(alpha = 0.8f))
                                    .border(1.dp, JedlikWhite.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = item.room,
                                    color = JedlikWhite,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                )
            }
        }
    }
}
