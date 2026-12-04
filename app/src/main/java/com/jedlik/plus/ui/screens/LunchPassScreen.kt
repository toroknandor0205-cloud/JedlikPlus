package com.jedlik.plus.ui.screens

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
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
import com.jedlik.plus.util.QrGenerator
import java.time.LocalDate

@Composable
fun LunchPassScreen(
    viewModel: JedlikViewModel,
    onOpenFullscreen: () -> Unit,
    onLogin: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val profile = state.profile
    val lunchItems = viewModel.todayLunchItems()
    val loggedIn = profile.isLoggedIn && profile.code.isNotBlank()

    val qrBitmap: Bitmap? = remember(profile.code, profile.email) {
        if (!loggedIn) null
        else {
            val payload = QrGenerator.buildPayload(
                profile.code,
                LocalDate.now().toString(),
                if (profile.role == UserRole.TEACHER) "TCH" else "STD"
            )
            QrGenerator.generateQrBitmap(payload, 512)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(top = 16.dp, bottom = 100.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = if (profile.role == UserRole.TEACHER) "Tanár azonosító" else "Digitális jegy / QR",
            color = JedlikWhite,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(16.dp))

        if (!loggedIn) {
            LiquidGlassCard(modifier = Modifier.fillMaxWidth(), content = {
                Column(Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        "A QR és a Jedlik kód csak Workspace e-mailes bejelentkezés után érhető el.",
                        color = JedlikSecondaryText,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(14.dp))
                    Button(
                        onClick = onLogin,
                        colors = ButtonDefaults.buttonColors(containerColor = JedlikAccent),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text("Bejelentkezés", color = JedlikWhite, fontWeight = FontWeight.SemiBold)
                    }
                }
            })
        } else {
            LiquidGlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 24.dp, highlight = true, content = {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        JedlikLogo(iconSize = 28.dp, textSize = 16)
                        StatusBadge(active = true)
                    }
                    Spacer(Modifier.height(16.dp))
                    Box(
                        modifier = Modifier
                            .size(220.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(JedlikWhite)
                            .padding(12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        if (qrBitmap != null) {
                            Image(
                                bitmap = qrBitmap.asImageBitmap(),
                                contentDescription = "QR kód",
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    Text(viewModel.codeLabel(), color = JedlikSecondaryText, fontSize = 13.sp)
                    Text(
                        profile.code,
                        color = JedlikWhite,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp
                    )
                    Text(
                        profile.displayName + " • " + profile.email,
                        color = JedlikSecondaryText.copy(alpha = 0.85f),
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(16.dp))
                    Button(
                        onClick = onOpenFullscreen,
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = JedlikAccent)
                    ) {
                        Text("Teljes képernyős QR (offline is)", fontWeight = FontWeight.SemiBold, color = JedlikWhite)
                    }
                }
            })
        }

        Spacer(Modifier.height(24.dp))
        Text("Mai étlap (eatrend)", color = JedlikSecondaryText, fontSize = 13.sp, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        LiquidGlassCard(modifier = Modifier.fillMaxWidth(), content = {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                if (lunchItems.isEmpty()) {
                    Text("Nincs betöltött étlap (ellenőrizd a hálózatot).", color = JedlikSecondaryText)
                } else {
                    lunchItems.forEach { item ->
                        Text("• $item", color = JedlikWhite, fontSize = 14.sp)
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text("Forrás: eatrend.hu – Jedlik kollégium", color = JedlikSecondaryText.copy(alpha = 0.7f), fontSize = 11.sp)
            }
        })
    }
}

@Composable
fun LunchFullscreenScreen(viewModel: JedlikViewModel, onClose: () -> Unit) {
    val state by viewModel.uiState.collectAsState()
    val profile = state.profile
    val qrBitmap: Bitmap? = remember(profile.code) {
        if (profile.code.isBlank()) null
        else {
            val payload = QrGenerator.buildPayload(profile.code, LocalDate.now().toString(), "FS")
            QrGenerator.generateQrBitmap(payload, 768)
        }
    }
    Box(
        modifier = Modifier.fillMaxSize().background(Color.White).clickable { onClose() },
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            if (qrBitmap != null) {
                Image(bitmap = qrBitmap.asImageBitmap(), contentDescription = "QR", modifier = Modifier.size(300.dp))
            }
            Spacer(Modifier.height(16.dp))
            Text(profile.code, color = Color.Black, fontSize = 28.sp, fontWeight = FontWeight.Bold, letterSpacing = 3.sp)
            Text(profile.displayName, color = Color.DarkGray, fontSize = 16.sp)
            Spacer(Modifier.height(24.dp))
            Text("Koppints a bezáráshoz – offline is működik", color = Color.Gray, fontSize = 13.sp)
        }
    }
}
