package com.jedlik.plus.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Fill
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
    textSize: Int = 22,
    jColor: Color = JedlikWhite,
    plusColor: Color = JedlikAccent,
    accentColor: Color = JedlikAccent
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Canvas(modifier = Modifier.size(iconSize)) {
            val w = size.width
            val h = size.height
            val stemLeft = w * 0.28f
            val stemRight = w * 0.48f
            val stemTop = h * 0.12f
            val hookCenterX = w * 0.52f
            val hookCenterY = h * 0.72f
            val hookRadius = w * 0.28f
            val jPath = Path().apply {
                moveTo(stemLeft, stemTop)
                lineTo(stemRight, stemTop)
                lineTo(stemRight, hookCenterY - hookRadius * 0.15f)
                arcTo(
                    Rect(
                        left = hookCenterX - hookRadius,
                        top = hookCenterY - hookRadius,
                        right = hookCenterX + hookRadius,
                        bottom = hookCenterY + hookRadius
                    ),
                    startAngleDegrees = -20f,
                    sweepAngleDegrees = 160f,
                    forceMoveTo = false
                )
                val innerR = hookRadius * 0.55f
                arcTo(
                    Rect(
                        left = hookCenterX - innerR,
                        top = hookCenterY - innerR,
                        right = hookCenterX + innerR,
                        bottom = hookCenterY + innerR
                    ),
                    startAngleDegrees = 140f,
                    sweepAngleDegrees = -140f,
                    forceMoveTo = false
                )
                lineTo(stemLeft, stemTop)
                close()
            }
            drawPath(jPath, color = jColor, style = Fill)
            val accentPath = Path().apply {
                val cx = w * 0.22f
                val cy = h * 0.78f
                val r = w * 0.22f
                moveTo(cx, cy)
                arcTo(
                    Rect(cx - r, cy - r, cx + r, cy + r),
                    startAngleDegrees = 90f,
                    sweepAngleDegrees = 90f,
                    forceMoveTo = false
                )
                close()
            }
            drawPath(accentPath, color = accentColor, style = Fill)
            val plusCx = w * 0.78f
            val plusCy = h * 0.22f
            val arm = w * 0.13f
            val stroke = w * 0.09f
            drawLine(
                color = plusColor,
                start = Offset(plusCx - arm, plusCy),
                end = Offset(plusCx + arm, plusCy),
                strokeWidth = stroke,
                cap = StrokeCap.Round
            )
            drawLine(
                color = plusColor,
                start = Offset(plusCx, plusCy - arm),
                end = Offset(plusCx, plusCy + arm),
                strokeWidth = stroke,
                cap = StrokeCap.Round
            )
        }
        if (showText) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Jedlik",
                    color = jColor,
                    fontSize = textSize.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.5).sp
                )
                Text(
                    text = "+",
                    color = plusColor,
                    fontSize = (textSize + 2).sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
