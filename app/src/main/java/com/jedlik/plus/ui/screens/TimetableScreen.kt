package com.jedlik.plus.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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

private val dayNames = listOf("H", "K", "Sze", "Cs", "P")
private val dayFull = listOf("Hétfő", "Kedd", "Szerda", "Csütörtök", "Péntek")

@Composable
fun TimetableScreen(viewModel: JedlikViewModel) {
    val state by viewModel.uiState.collectAsState()
    val items = viewModel.cardsForSelectedDay()
    var pickMenu by remember { mutableStateOf(false) }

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
            Text("Órarend", color = JedlikWhite, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            IconButton(onClick = {
                viewModel.refreshMeta()
                viewModel.refreshTimetable()
            }) {
                Icon(Icons.Outlined.Refresh, contentDescription = "Frissítés", tint = JedlikWhite)
            }
        }
        if (state.offline) {
            Text(state.message ?: "Offline mód", color = JedlikAccent, fontSize = 12.sp)
        }
        Spacer(Modifier.height(12.dp))

        Row(
            modifier = Modifier.clip(RoundedCornerShape(12.dp)).background(JedlikGlass).padding(4.dp)
        ) {
            listOf("class" to "Osztály", "teacher" to "Tanár", "classroom" to "Terem").forEach { (mode, label) ->
                val selected = state.profile.timetableMode == mode
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (selected) JedlikAccent else Color.Transparent)
                        .clickable { viewModel.setTimetableMode(mode) }
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Text(label, color = JedlikWhite, fontSize = 13.sp,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal)
                }
            }
        }

        Spacer(Modifier.height(10.dp))
        Box {
            LiquidGlassCard(
                modifier = Modifier.fillMaxWidth().clickable { pickMenu = true },
                content = {
                    val label = when (state.profile.timetableMode) {
                        "teacher" -> state.teachers.firstOrNull { it.short == state.profile.selectedTeacher }?.name
                            ?: state.profile.selectedTeacher.ifBlank { "Válassz tanárt" }
                        "classroom" -> state.rooms.firstOrNull { it.short == state.profile.selectedRoom }?.name
                            ?: state.profile.selectedRoom.ifBlank { "Válassz termet" }
                        else -> state.classes.firstOrNull { it.short == state.profile.selectedClass }?.name
                            ?: state.profile.selectedClass
                    }
                    Text(label, color = JedlikWhite, modifier = Modifier.padding(14.dp), fontWeight = FontWeight.Medium)
                }
            )
            DropdownMenu(expanded = pickMenu, onDismissRequest = { pickMenu = false }) {
                when (state.profile.timetableMode) {
                    "teacher" -> state.teachers.take(80).forEach {
                        DropdownMenuItem(text = { Text(it.name) }, onClick = {
                            viewModel.selectTeacher(it.short); pickMenu = false
                        })
                    }
                    "classroom" -> state.rooms.take(80).forEach {
                        DropdownMenuItem(text = { Text(it.name) }, onClick = {
                            viewModel.selectRoom(it.short); pickMenu = false
                        })
                    }
                    else -> state.classes.forEach {
                        DropdownMenuItem(text = { Text(it.name) }, onClick = {
                            viewModel.selectClass(it.short); pickMenu = false
                        })
                    }
                }
            }
        }

        Spacer(Modifier.height(14.dp))
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            (1..5).forEach { day ->
                val selected = state.selectedDay == day
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (selected) JedlikAccent else JedlikGlass)
                        .clickable { viewModel.selectDay(day) }
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Text(dayNames[day - 1], color = if (selected) JedlikWhite else JedlikSecondaryText, fontSize = 12.sp)
                    Text(dayFull[day - 1].take(3), color = JedlikWhite, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                }
            }
        }

        Spacer(Modifier.height(16.dp))
        if (state.loading) {
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = JedlikAccent)
            }
        } else if (items.isEmpty()) {
            LiquidGlassCard(modifier = Modifier.fillMaxWidth(), content = {
                Text("Nincs óra ezen a napon (vagy még nincs betöltve).",
                    color = JedlikSecondaryText, modifier = Modifier.padding(24.dp))
            })
        } else {
            items.forEach { item ->
                LiquidGlassCard(modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp), content = {
                    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(40.dp)) {
                            Text("${item.fromPeriod}.", color = JedlikAccent, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.subject, color = JedlikWhite, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                            Spacer(Modifier.height(2.dp))
                            Text("${item.startTime} – ${item.endTime}", color = JedlikSecondaryText, fontSize = 13.sp)
                            Text(item.teacher, color = JedlikSecondaryText, fontSize = 12.sp)
                            if (item.groupName.isNotBlank()) {
                                Text(item.groupName, color = JedlikSecondaryText.copy(alpha = 0.8f), fontSize = 11.sp)
                            }
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(JedlikPrimaryDark.copy(alpha = 0.8f))
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(item.room, color = JedlikWhite, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                })
            }
        }
        Spacer(Modifier.height(8.dp))
        Text("Forrás: jedlikinfo.jedlik.eu", color = JedlikSecondaryText.copy(alpha = 0.6f), fontSize = 11.sp)
    }
}
