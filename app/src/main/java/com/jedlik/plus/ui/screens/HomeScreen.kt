package com.jedlik.plus.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.ArrowForward
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jedlik.plus.ui.JedlikViewModel
import com.jedlik.plus.ui.components.JedlikLogo
import com.jedlik.plus.ui.components.LiquidGlassCard
import com.jedlik.plus.ui.components.StatusBadge
import com.jedlik.plus.ui.theme.JedlikAccent
import com.jedlik.plus.ui.theme.JedlikSecondaryText
import com.jedlik.plus.ui.theme.JedlikWhite
import com.jedlik.plus.util.DateUtils

@Composable
fun HomeScreen(
    viewModel: JedlikViewModel,
    onOpenSettings: () -> Unit,
    onOpenTimetable: () -> Unit,
    onShowLunch: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val next = viewModel.nextLesson()
    val lunch = viewModel.todayLunch()
    val weekLabel = DateUtils.weekLabel(state.selectedWeek)
    val dayName = DateUtils.currentDayName()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(top = 16.dp, bottom = 100.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                JedlikLogo(iconSize = 36.dp, textSize = 20)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "$weekLabel • $dayName",
                    color = JedlikSecondaryText,
                    fontSize = 13.sp
                )
            }
            IconButton(onClick = onOpenSettings) {
                Icon(
                    imageVector = Icons.Outlined.Settings,
                    contentDescription = "Beállítások",
                    tint = JedlikWhite,
                    modifier = Modifier.size(26.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Következő óra",
            color = JedlikSecondaryText,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium
        )
        Spacer(modifier = Modifier.height(8.dp))

        LiquidGlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onOpenTimetable),
            highlight = true,
            content = {
                Column(modifier = Modifier.padding(18.dp)) {
                    if (next != null) {
                        Text(
                            text = next.subject,
                            color = JedlikWhite,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "${next.startTime} – ${next.endTime}  •  ${next.room}",
                            color = JedlikSecondaryText,
                            fontSize = 14.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = next.teacher,
                            color = JedlikSecondaryText,
                            fontSize = 13.sp
                        )
                        val mins = DateUtils.minutesUntil(next.startTime)
                        if (mins != null) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "Kezdés $mins perc múlva",
                                color = JedlikAccent,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium
                            )
                        } else if (DateUtils.isCurrentPeriod(next.startTime, next.endTime)) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "Most folyik",
                                color = JedlikAccent,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Órarend megnyitása",
                                color = JedlikWhite.copy(alpha = 0.7f),
                                fontSize = 12.sp
                            )
                            Icon(
                                imageVector = Icons.Rounded.ArrowForward,
                                contentDescription = null,
                                tint = JedlikWhite.copy(alpha = 0.7f),
                                modifier = Modifier
                                    .size(14.dp)
                                    .padding(start = 4.dp)
                            )
                        }
                    } else {
                        Text(
                            text = "Nincs több óra ma",
                            color = JedlikWhite,
                            fontSize = 16.sp
                        )
                    }
                }
            }
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Mai ebédjegy",
            color = JedlikSecondaryText,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium
        )
        Spacer(modifier = Modifier.height(8.dp))

        LiquidGlassCard(
            modifier = Modifier.fillMaxWidth(),
            content = {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = lunch?.menuName ?: "Nincs menü",
                            color = JedlikWhite,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.weight(1f)
                        )
                        StatusBadge(active = lunch?.isActive == true)
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = onShowLunch,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = JedlikAccent,
                            contentColor = JedlikWhite
                        )
                    ) {
                        Text(
                            text = "Jegy mutatása",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp
                        )
                    }
                }
            }
        )
    }
}
