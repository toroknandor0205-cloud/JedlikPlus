package com.jedlik.plus.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jedlik.plus.ui.theme.JedlikAccent
import com.jedlik.plus.ui.theme.JedlikPrimaryDark
import com.jedlik.plus.ui.theme.JedlikWhite

@Composable
fun JedlikLogo(
    modifier: Modifier = Modifier,
    iconSize: Dp = 40.dp,
    showText: Boolean = true,
    textSize: Int = 22,
    jColor: Color = JedlikWhite,
    plusColor: Color = JedlikAccent,
    accentColor: Color = JedlikAccent,
    tileColor: Color = JedlikPrimaryDark
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Canvas(modifier = Modifier.size(iconSize)) {
            val w = size.width
            val h = size.height
            val corner = w * 0.22f
            drawRoundRect(color = tileColor, cornerRadius = CornerRadius(corner, corner))
            drawRoundRect(
                color = Color.White.copy(alpha = 0.08f),
                cornerRadius = CornerRadius(corner, corner),
                style = Stroke(width = w * 0.03f)
            )
            val jStroke = w * 0.14f
            val stemX = w * 0.42f
            val topY = h * 0.22f
            val bottomY = h * 0.68f
            val hookCx = w * 0.42f
            val hookCy = h * 0.68f
            val hookR = w * 0.22f
            drawLine(jColor, Offset(stemX, topY), Offset(stemX, bottomY), jStroke, StrokeCap.Round)
            drawLine(jColor, Offset(stemX - w * 0.12f, topY), Offset(stemX + w * 0.12f, topY), jStroke * 0.85f, StrokeCap.Round)
            val hookPath = Path().apply {
                addArc(Rect(hookCx - hookR, hookCy - hookR, hookCx + hookR, hookCy + hookR), 0f, 180f)
            }
            drawPath(hookPath, jColor, style = Stroke(width = jStroke, cap = StrokeCap.Round))
            val accentPath = Path().apply {
                val cx = w * 0.28f
                val cy = h * 0.82f
                val r = w * 0.20f
                moveTo(cx - r * 0.2f, cy)
                quadraticBezierTo(cx, cy + r * 0.9f, cx + r, cy - r * 0.1f)
                quadraticBezierTo(cx + r * 0.2f, cy + r * 0.35f, cx - r * 0.2f, cy)
                close()
            }
            drawPath(accentPath, accentColor, style = Fill)
            val plusCx = w * 0.78f
            val plusCy = h * 0.28f
            val arm = w * 0.11f
            val plusStroke = w * 0.08f
            drawLine(plusColor, Offset(plusCx - arm, plusCy), Offset(plusCx + arm, plusCy), plusStroke, StrokeCap.Round)
            drawLine(plusColor, Offset(plusCx, plusCy - arm), Offset(plusCx, plusCy + arm), plusStroke, StrokeCap.Round)
        }
        if (showText) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Jedlik", color = jColor, fontSize = textSize.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.5).sp)
                Text("+", color = plusColor, fontSize = (textSize + 2).sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
