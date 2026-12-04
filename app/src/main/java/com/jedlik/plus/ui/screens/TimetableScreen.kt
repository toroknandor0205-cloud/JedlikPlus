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
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.jedlik.plus.data.entity.ScheduleItem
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
    var showDialog by remember { mutableStateOf(false) }
    var editingItem by remember { mutableStateOf<ScheduleItem?>(null) }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(top = 16.dp, bottom = 120.dp)
        ) {
            Text(
                text = "Órarend",
                color = JedlikWhite,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(16.dp))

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

            Spacer(Modifier.height(16.dp))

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
                LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Nincs óra ezen a napon",
                        color = JedlikSecondaryText,
                        modifier = Modifier.padding(24.dp),
                        fontSize = 15.sp
                    )
                }
            } else {
                items.forEach { item ->
                    val isCurrent = DateUtils.isCurrentPeriod(item.startTime, item.endTime) &&
                        state.selectedDay == DateUtils.todayDayOfWeek()
                    LiquidGlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 10.dp)
                            .clickable {
                                editingItem = item
                                showDialog = true
                            },
                        highlight = isCurrent
                    ) {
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
                }
            }
        }

        FloatingActionButton(
            onClick = {
                editingItem = null
                showDialog = true
            },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 24.dp, bottom = 100.dp),
            containerColor = JedlikAccent,
            contentColor = JedlikWhite,
            shape = CircleShape
        ) {
            Icon(Icons.Outlined.Add, contentDescription = "Új óra")
        }
    }

    if (showDialog) {
        ScheduleEditDialog(
            item = editingItem,
            defaultDay = state.selectedDay,
            defaultWeek = state.selectedWeek,
            onDismiss = { showDialog = false },
            onSave = { item ->
                viewModel.addOrUpdateScheduleItem(item)
                showDialog = false
            },
            onDelete = { item ->
                viewModel.deleteScheduleItem(item)
                showDialog = false
            }
        )
    }
}

@Composable
private fun ScheduleEditDialog(
    item: ScheduleItem?,
    defaultDay: Int,
    defaultWeek: String,
    onDismiss: () -> Unit,
    onSave: (ScheduleItem) -> Unit,
    onDelete: (ScheduleItem) -> Unit
) {
    var subject by remember { mutableStateOf(item?.subject ?: "") }
    var room by remember { mutableStateOf(item?.room ?: "") }
    var teacher by remember { mutableStateOf(item?.teacher ?: "") }
    var startTime by remember { mutableStateOf(item?.startTime ?: "08:00") }
    var endTime by remember { mutableStateOf(item?.endTime ?: "08:45") }
    var period by remember { mutableStateOf(item?.period?.toString() ?: "1") }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = JedlikWhite,
        unfocusedTextColor = JedlikWhite,
        focusedBorderColor = JedlikAccent,
        unfocusedBorderColor = JedlikSecondaryText.copy(alpha = 0.4f),
        cursorColor = JedlikAccent,
        focusedLabelColor = JedlikSecondaryText,
        unfocusedLabelColor = JedlikSecondaryText
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = JedlikPrimaryDark,
        title = {
            Text(
                text = if (item == null) "Új óra" else "Óra szerkesztése",
                color = JedlikWhite
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = subject, onValueChange = { subject = it }, label = { Text("Tantárgy") }, colors = fieldColors, singleLine = true)
                OutlinedTextField(value = room, onValueChange = { room = it }, label = { Text("Terem") }, colors = fieldColors, singleLine = true)
                OutlinedTextField(value = teacher, onValueChange = { teacher = it }, label = { Text("Tanár") }, colors = fieldColors, singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = period, onValueChange = { period = it }, label = { Text("Óraszám") }, colors = fieldColors, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = startTime, onValueChange = { startTime = it }, label = { Text("Kezdés") }, colors = fieldColors, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = endTime, onValueChange = { endTime = it }, label = { Text("Vége") }, colors = fieldColors, singleLine = true, modifier = Modifier.weight(1f))
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                onSave(
                    ScheduleItem(
                        id = item?.id ?: 0L,
                        dayOfWeek = item?.dayOfWeek ?: defaultDay,
                        weekType = item?.weekType ?: defaultWeek,
                        period = period.toIntOrNull() ?: 1,
                        startTime = startTime,
                        endTime = endTime,
                        subject = subject,
                        room = room,
                        teacher = teacher
                    )
                )
            }) {
                Text("Mentés", color = JedlikAccent)
            }
        },
        dismissButton = {
            Row {
                if (item != null) {
                    TextButton(onClick = { onDelete(item) }) {
                        Text("Törlés", color = JedlikAccent)
                    }
                }
                TextButton(onClick = onDismiss) {
                    Text("Mégse", color = JedlikSecondaryText)
                }
            }
        }
    )
}
