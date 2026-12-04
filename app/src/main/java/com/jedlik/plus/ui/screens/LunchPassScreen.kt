package com.jedlik.plus.ui.screens

import android.graphics.Bitmap
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
    onOpenFullscreen: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val lunch = viewModel.todayLunch()
    val profile = state.profile

    val qrBitmap: Bitmap? = remember(profile.studentCode, lunch?.menuCode, lunch?.date) {
        val menuCode = lunch?.menuCode ?: "XX"
        val date = lunch?.date ?: DateUtils.todayIso()
        val payload = QrGenerator.buildPayload(profile.studentCode, date, menuCode)
        QrGenerator.generateQrBitmap(payload, 512)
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
            highlight = true
        ) {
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
                    StatusBadge(active = lunch?.isActive != false)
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
                            contentDescription = "Ebédjegy QR-kód",
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))

                Text(
                    text = QrGenerator.formatDisplayCode(lunch?.code ?: "000000"),
                    color = JedlikWhite,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = lunch?.menuName ?: "Nincs menü",
                    color = JedlikSecondaryText,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = profile.studentName + " • " + profile.studentClass,
                    color = JedlikSecondaryText.copy(alpha = 0.8f),
                    fontSize = 12.sp
                )

                Spacer(Modifier.height(18.dp))

                Button(
                    onClick = onOpenFullscreen,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = JedlikAccent,
                        contentColor = JedlikWhite
                    )
                ) {
                    Text(
                        text = "Menzás mód",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp
                    )
                }
            }
        }

        Spacer(Modifier.height(28.dp))

        Text(
            text = "Heti jegyek",
            color = JedlikSecondaryText,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(10.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            (1..5).forEach { day ->
                val ticket = state.lunchTickets.firstOrNull { it.dayOfWeek == day }
                val isToday = day == DateUtils.todayDayOfWeek()
                LiquidGlassCard(
                    modifier = Modifier
                        .width(110.dp)
                        .height(90.dp),
                    cornerRadius = 16.dp,
                    highlight = isToday
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = DateUtils.dayName(day),
                            color = if (isToday) JedlikAccent else JedlikSecondaryText,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = ticket?.menuName?.take(18) ?: "—",
                            color = JedlikWhite,
                            fontSize = 12.sp,
                            maxLines = 2
                        )
                        Text(
                            text = if (ticket?.isActive == true) "Aktív" else "—",
                            color = if (ticket?.isActive == true) JedlikAccent else JedlikSecondaryText,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }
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
        val menuCode = lunch?.menuCode ?: "XX"
        val date = lunch?.date ?: DateUtils.todayIso()
        val payload = QrGenerator.buildPayload(profile.studentCode, date, menuCode)
        QrGenerator.generateQrBitmap(payload, 768)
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
                text = QrGenerator.formatDisplayCode(lunch?.code ?: "000000"),
                color = Color.Black,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 3.sp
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
