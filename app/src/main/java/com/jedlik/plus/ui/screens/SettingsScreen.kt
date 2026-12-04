package com.jedlik.plus.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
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
import com.jedlik.plus.ui.components.LiquidGlassCard
import com.jedlik.plus.ui.theme.JedlikAccent
import com.jedlik.plus.ui.theme.JedlikSecondaryText
import com.jedlik.plus.ui.theme.JedlikWhite

@Composable
fun SettingsScreen(
    viewModel: JedlikViewModel,
    onBack: () -> Unit,
    onLogin: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val profile = state.profile

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(top = 8.dp, bottom = 40.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Outlined.ArrowBack, "Vissza", tint = JedlikWhite)
            }
            Text("Beállítások", color = JedlikWhite, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(20.dp))

        LiquidGlassCard(modifier = Modifier.fillMaxWidth(), content = {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Fiók", color = JedlikWhite, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                if (profile.isLoggedIn) {
                    Text(profile.displayName, color = JedlikWhite)
                    Text(profile.email, color = JedlikSecondaryText, fontSize = 13.sp)
                    Text(viewModel.codeLabel() + ": " + profile.code, color = JedlikAccent, fontSize = 14.sp)
                    Spacer(Modifier.height(8.dp))
                    Button(
                        onClick = { viewModel.logout() },
                        colors = ButtonDefaults.buttonColors(containerColor = JedlikAccent.copy(alpha = 0.85f)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().height(46.dp)
                    ) { Text("Kijelentkezés", color = JedlikWhite) }
                } else {
                    Text("Nincs bejelentkezve", color = JedlikSecondaryText)
                    Button(
                        onClick = onLogin,
                        colors = ButtonDefaults.buttonColors(containerColor = JedlikAccent),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().height(46.dp)
                    ) { Text("Bejelentkezés", color = JedlikWhite) }
                }
            }
        })

        Spacer(Modifier.height(16.dp))
        LiquidGlassCard(modifier = Modifier.fillMaxWidth(), content = {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Offline", color = JedlikWhite, fontWeight = FontWeight.SemiBold)
                Text(
                    "Az utolsó betöltött órarend és étlap mentésre kerül. A QR offline is megjeleníthető bejelentkezés után.",
                    color = JedlikSecondaryText,
                    fontSize = 13.sp
                )
                if (profile.offlineTimetableLabel.isNotBlank()) {
                    Text("Mentett órarend: ${profile.offlineTimetableLabel}", color = JedlikAccent, fontSize = 12.sp)
                }
            }
        })

        Spacer(Modifier.height(16.dp))
        LiquidGlassCard(modifier = Modifier.fillMaxWidth(), content = {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Adatforrások", color = JedlikWhite, fontWeight = FontWeight.SemiBold)
                Text("Órarend: jedlikinfo.jedlik.eu", color = JedlikSecondaryText, fontSize = 13.sp)
                Text("Étrend: eatrend.hu (intézmény 416)", color = JedlikSecondaryText, fontSize = 13.sp)
            }
        })

        Spacer(Modifier.height(24.dp))
        Text("Jedlik+ v1.2.0", color = JedlikSecondaryText.copy(alpha = 0.6f), fontSize = 12.sp, modifier = Modifier.align(Alignment.CenterHorizontally))
    }
}
