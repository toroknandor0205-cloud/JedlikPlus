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
import com.jedlik.plus.ui.JedlikViewModel
import com.jedlik.plus.ui.components.JedlikLogo
import com.jedlik.plus.ui.components.LiquidGlassCard
import com.jedlik.plus.ui.components.StatusBadge
import com.jedlik.plus.ui.theme.JedlikAccent
import com.jedlik.plus.ui.theme.JedlikSecondaryText
import com.jedlik.plus.ui.theme.JedlikWhite
import com.jedlik.plus.util.DateUtils
import com.jedlik.plus.util.QrGenerator

@Composable
fun LunchPassScreen(
    viewModel: JedlikViewModel,
    onOpenFullscreen: () -> Unit,
    onOpenSettings: () -> Unit = {}
) {
    val state by viewModel.uiState.collectAsState()
    val lunch = viewModel.todayLunch()
    val profile = state.profile
    val loggedIn = profile.isLoggedIn

    val qrBitmap: Bitmap? = remember(profile.studentCode, lunch?.menuCode, lunch?.date, loggedIn) {
        if (!loggedIn || profile.studentCode.isBlank()) null
        else {
            val menuCode = lunch?.menuCode ?: "XX"
            val date = lunch?.date ?: DateUtils.todayIso()
            val payload = QrGenerator.buildPayload(profile.studentCode, date, menuCode)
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
            text = "Digitális ebédjegy",
            color = JedlikWhite,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(20.dp))

        LiquidGlassCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 24.dp,
            highlight = true,
            content = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        JedlikLogo(iconSize = 28.dp, textSize = 16)
                        if (loggedIn) StatusBadge(active = lunch?.isActive != false)
                    }

                    Spacer(Modifier.height(16.dp))

                    if (!loggedIn) {
                        Text(
                            text = "A QR kódhoz bejelentkezés szükséges",
                            color = JedlikWhite,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "Használj @students.jedlik.eu vagy @jedlik.eu email címet a Beállításokban.",
                            color = JedlikSecondaryText,
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(18.dp))
                        Button(
                            onClick = onOpenSettings,
                            modifier = Modifier.fillMaxWidth().height(50.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = JedlikAccent,
                                contentColor = JedlikWhite
                            )
                        ) {
                            Text("Bejelentkezés", fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                        }
                    } else {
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
                                    contentDescription = "Ebédjegy QR-kód",
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }

                        Spacer(Modifier.height(14.dp))

                        Text(
                            text = profile.studentCode,
                            color = JedlikWhite,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = lunch?.menuName ?: "Nincs menü adat",
                            color = JedlikSecondaryText,
                            fontSize = 14.sp,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = listOf(profile.studentName, profile.studentClass)
                                .filter { it.isNotBlank() }
                                .joinToString(" • "),
                            color = JedlikSecondaryText.copy(alpha = 0.8f),
                            fontSize = 12.sp
                        )

                        Spacer(Modifier.height(18.dp))

                        Button(
                            onClick = onOpenFullscreen,
                            modifier = Modifier.fillMaxWidth().height(50.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = JedlikAccent,
                                contentColor = JedlikWhite
                            )
                        ) {
                            Text("Menzás mód", fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                        }
                    }
                }
            }
        )
    }
}

@Composable
fun LunchFullscreenScreen(
    viewModel: JedlikViewModel,
    onClose: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val lunch = viewModel.todayLunch()
    val profile = state.profile

    val qrBitmap: Bitmap? = remember(profile.studentCode, lunch?.menuCode) {
        if (profile.studentCode.isBlank()) null
        else {
            val menuCode = lunch?.menuCode ?: "XX"
            val date = lunch?.date ?: DateUtils.todayIso()
            val payload = QrGenerator.buildPayload(profile.studentCode, date, menuCode)
            QrGenerator.generateQrBitmap(payload, 768)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .clickable { onClose() },
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            if (qrBitmap != null) {
                Image(
                    bitmap = qrBitmap.asImageBitmap(),
                    contentDescription = "QR teljes képernyő",
                    modifier = Modifier.size(300.dp)
                )
            }
            Spacer(Modifier.height(16.dp))
            Text(
                text = profile.studentCode,
                color = Color.Black,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = profile.studentName,
                color = Color.DarkGray,
                fontSize = 16.sp
            )
            Spacer(Modifier.height(24.dp))
            Text(
                text = "Koppints a bezáráshoz",
                color = Color.Gray,
                fontSize = 13.sp
            )
        }
    }
}
