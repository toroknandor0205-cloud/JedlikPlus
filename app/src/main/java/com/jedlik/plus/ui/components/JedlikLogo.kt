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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jedlik.plus.ui.theme.JedlikAccent
import com.jedlik.plus.ui.theme.JedlikPrimaryDark
import com.jedlik.plus.ui.theme.JedlikWhite

/** Brand mark: dark navy tile, white J, red quarter accent, red plus (top-left app icon). */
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
            val corner = w * 0.28f

            drawRoundRect(
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFF123A66), tileColor, Color(0xFF071628)),
                    start = Offset(0f, 0f),
                    end = Offset(w, h)
                ),
                cornerRadius = CornerRadius(corner, corner)
            )
            drawRoundRect(
                brush = Brush.linearGradient(
                    colors = listOf(Color.White.copy(alpha = 0.14f), Color.Transparent),
                    start = Offset(0f, 0f),
                    end = Offset(w * 0.7f, h * 0.55f)
                ),
                cornerRadius = CornerRadius(corner, corner)
            )

            val stroke = w * 0.13f
            val stemX = w * 0.52f
            val topY = h * 0.22f
            val hookBottom = h * 0.72f

            drawLine(
                color = jColor,
                start = Offset(stemX, topY),
                end = Offset(stemX, hookBottom - stroke * 0.35f),
                strokeWidth = stroke,
                cap = StrokeCap.Round
            )
            drawLine(
                color = jColor,
                start = Offset(stemX - w * 0.11f, topY),
                end = Offset(stemX + w * 0.11f, topY),
                strokeWidth = stroke * 0.9f,
                cap = StrokeCap.Round
            )
            val arcSize = w * 0.36f
            drawArc(
                color = jColor,
                startAngle = 0f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = Offset(stemX - arcSize, hookBottom - arcSize),
                size = Size(arcSize, arcSize),
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )

            val qR = w * 0.16f
            val qCx = stemX - arcSize * 0.55f
            val qCy = hookBottom - qR * 0.15f
            val quarter = Path().apply {
                moveTo(qCx, qCy)
                lineTo(qCx - qR, qCy)
                arcTo(
                    rect = Rect(qCx - qR, qCy - qR, qCx + qR, qCy + qR),
                    startAngleDegrees = 180f,
                    sweepAngleDegrees = 90f,
                    forceMoveTo = false
                )
                close()
            }
            drawPath(quarter, color = accentColor)

            val plusCx = w * 0.78f
            val plusCy = h * 0.30f
            val arm = w * 0.09f
            val thick = w * 0.055f
            drawLine(plusColor, Offset(plusCx - arm, plusCy), Offset(plusCx + arm, plusCy), thick, StrokeCap.Round)
            drawLine(plusColor, Offset(plusCx, plusCy - arm), Offset(plusCx, plusCy + arm), thick, StrokeCap.Round)
        }

        if (showText) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Jedlik", color = JedlikWhite, fontSize = textSize.sp, fontWeight = FontWeight.Bold)
                Text("+", color = plusColor, fontSize = textSize.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
