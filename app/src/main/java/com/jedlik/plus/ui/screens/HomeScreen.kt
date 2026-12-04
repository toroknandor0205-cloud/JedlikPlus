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
import com.jedlik.plus.data.UserRole
import com.jedlik.plus.ui.JedlikViewModel
import com.jedlik.plus.ui.components.JedlikLogo
import com.jedlik.plus.ui.components.LiquidGlassCard
import com.jedlik.plus.ui.components.StatusBadge
import com.jedlik.plus.ui.theme.JedlikAccent
import com.jedlik.plus.ui.theme.JedlikSecondaryText
import com.jedlik.plus.ui.theme.JedlikWhite

@Composable
fun HomeScreen(
    viewModel: JedlikViewModel,
    onOpenSettings: () -> Unit,
    onOpenTimetable: () -> Unit,
    onShowLunch: () -> Unit,
    onLogin: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val next = viewModel.cardsForSelectedDay().firstOrNull()
    val lunch = viewModel.todayLunchItems()
    val profile = state.profile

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
                JedlikLogo(iconSize = 40.dp, textSize = 22)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (profile.isLoggedIn) profile.displayName else "Vendég mód",
                    color = JedlikSecondaryText,
                    fontSize = 13.sp
                )
            }
            IconButton(onClick = onOpenSettings) {
                Icon(Icons.Outlined.Settings, contentDescription = "Beállítások", tint = JedlikWhite, modifier = Modifier.size(26.dp))
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        if (!profile.isLoggedIn) {
            LiquidGlassCard(modifier = Modifier.fillMaxWidth(), content = {
                Column(Modifier.padding(16.dp)) {
                    Text("Jelentkezz be Workspace e-maillel a QR-hez", color = JedlikWhite, fontWeight = FontWeight.Medium)
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = onLogin,
                        colors = ButtonDefaults.buttonColors(containerColor = JedlikAccent),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().height(46.dp)
                    ) { Text("Bejelentkezés", color = JedlikWhite) }
                }
            })
            Spacer(modifier = Modifier.height(20.dp))
        } else {
            LiquidGlassCard(modifier = Modifier.fillMaxWidth(), highlight = true, content = {
                Column(Modifier.padding(16.dp)) {
                    Text(viewModel.codeLabel(), color = JedlikSecondaryText, fontSize = 12.sp)
                    Text(profile.code, color = JedlikWhite, fontSize = 22.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                    Text(
                        if (profile.role == UserRole.TEACHER) "Tanár fiók" else "Diák fiók",
                        color = JedlikAccent,
                        fontSize = 13.sp
                    )
                }
            })
            Spacer(modifier = Modifier.height(20.dp))
        }

        Text("Következő / mai órák", color = JedlikSecondaryText, fontSize = 13.sp, fontWeight = FontWeight.Medium)
        Spacer(modifier = Modifier.height(8.dp))
        LiquidGlassCard(
            modifier = Modifier.fillMaxWidth().clickable { onOpenTimetable() },
            highlight = true,
            content = {
                Column(modifier = Modifier.padding(18.dp)) {
                    if (next != null) {
                        Text(next.subject, color = JedlikWhite, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("${next.startTime} – ${next.endTime}  •  ${next.room}", color = JedlikSecondaryText, fontSize = 14.sp)
                        Text(next.teacher, color = JedlikSecondaryText, fontSize = 13.sp)
                    } else {
                        Text("Nincs óra a kiválasztott napra – nyisd meg az órarendet", color = JedlikWhite, fontSize = 15.sp)
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Órarend (jedlikinfo)", color = JedlikWhite.copy(alpha = 0.7f), fontSize = 12.sp)
                        Icon(Icons.Rounded.ArrowForward, null, tint = JedlikWhite.copy(alpha = 0.7f), modifier = Modifier.size(14.dp).padding(start = 4.dp))
                    }
                }
            }
        )

        Spacer(modifier = Modifier.height(24.dp))
        Text("Mai ebéd", color = JedlikSecondaryText, fontSize = 13.sp, fontWeight = FontWeight.Medium)
        Spacer(modifier = Modifier.height(8.dp))
        LiquidGlassCard(modifier = Modifier.fillMaxWidth(), content = {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = lunch.firstOrNull() ?: "Nincs menü adat",
                        color = JedlikWhite,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.weight(1f)
                    )
                    StatusBadge(active = lunch.isNotEmpty())
                }
                if (lunch.size > 1) {
                    Spacer(modifier = Modifier.height(8.dp))
                    lunch.drop(1).take(4).forEach {
                        Text("• $it", color = JedlikSecondaryText, fontSize = 13.sp)
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
                Button(
                    onClick = onShowLunch,
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = JedlikAccent)
                ) {
                    Text(if (profile.isLoggedIn) "QR / jegy mutatása" else "Részletek", fontWeight = FontWeight.SemiBold, color = JedlikWhite)
                }
            }
        })
    }
}
