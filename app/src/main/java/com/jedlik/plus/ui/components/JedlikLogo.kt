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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jedlik.plus.ui.theme.JedlikAccent
import com.jedlik.plus.ui.theme.JedlikWhite

@Composable
fun JedlikLogo(
    modifier: Modifier = Modifier,
    iconSize: Dp = 40.dp,
    showText: Boolean = true,
    textSize: Int = 22
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Canvas(modifier = Modifier.size(iconSize)) {
            val w = size.width
            val h = size.height
            val stroke = w * 0.11f

            drawRoundRect(
                color = Color.White.copy(alpha = 0.08f),
                cornerRadius = CornerRadius(w * 0.22f, h * 0.22f),
                size = Size(w, h)
            )
            drawRoundRect(
                color = Color.White.copy(alpha = 0.22f),
                cornerRadius = CornerRadius(w * 0.22f, h * 0.22f),
                size = Size(w, h),
                style = Stroke(width = w * 0.03f)
            )

            val jPath = Path().apply {
                val left = w * 0.34f
                val right = w * 0.52f
                val top = h * 0.18f
                val midY = h * 0.58f
                moveTo(left, top)
                lineTo(right, top)
                moveTo((left + right) / 2f, top)
                lineTo((left + right) / 2f, midY)
                cubicTo(
                    (left + right) / 2f, h * 0.82f,
                    w * 0.22f, h * 0.88f,
                    w * 0.18f, h * 0.72f
                )
            }
            drawPath(
                path = jPath,
                color = JedlikWhite,
                style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )

            val cx = w * 0.72f
            val cy = h * 0.32f
            val arm = w * 0.14f
            val plusStroke = stroke * 0.9f
            drawLine(
                color = JedlikAccent,
                start = Offset(cx - arm, cy),
                end = Offset(cx + arm, cy),
                strokeWidth = plusStroke,
                cap = StrokeCap.Round
            )
            drawLine(
                color = JedlikAccent,
                start = Offset(cx, cy - arm),
                end = Offset(cx, cy + arm),
                strokeWidth = plusStroke,
                cap = StrokeCap.Round
            )
        }

        if (showText) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Jedlik",
                    color = JedlikWhite,
                    fontSize = textSize.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.3).sp
                )
                Text(
                    text = "+",
                    color = JedlikAccent,
                    fontSize = (textSize + 2).sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
