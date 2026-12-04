package com.jedlik.plus.ui.components

import android.graphics.RenderEffect
import android.graphics.RuntimeShader
import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.jedlik.plus.ui.theme.JedlikAccent
import com.jedlik.plus.ui.theme.JedlikGlass
import com.jedlik.plus.ui.theme.JedlikPrimary
import com.jedlik.plus.ui.theme.JedlikPrimaryDark

@Composable
fun LiquidGlassSurface(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(JedlikPrimary)
            .drawBehind {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(JedlikAccent.copy(alpha = 0.18f), Color.Transparent),
                        center = Offset(size.width * 0.85f, size.height * 0.12f),
                        radius = size.minDimension * 0.55f
                    ),
                    radius = size.minDimension * 0.55f,
                    center = Offset(size.width * 0.85f, size.height * 0.12f)
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFF3B82F6).copy(alpha = 0.12f), Color.Transparent),
                        center = Offset(size.width * 0.15f, size.height * 0.88f),
                        radius = size.minDimension * 0.6f
                    ),
                    radius = size.minDimension * 0.6f,
                    center = Offset(size.width * 0.15f, size.height * 0.88f)
                )
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            JedlikPrimaryDark.copy(alpha = 0.4f),
                            Color.Transparent,
                            JedlikPrimaryDark.copy(alpha = 0.35f)
                        )
                    )
                )
            },
        content = content
    )
}

@Composable
fun LiquidGlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 22.dp,
    borderWidth: Dp = 1.dp,
    highlight: Boolean = false,
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    val glassModifier = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val shader = remember {
            RuntimeShader(
                """
                uniform shader content;
                uniform float2 size;
                half4 main(float2 fragCoord) {
                    float2 uv = fragCoord / size;
                    float noise = fract(sin(dot(uv, float2(12.9898, 78.233))) * 43758.5453);
                    float vignette = 1.0 - length(uv - 0.5) * 0.45;
                    half4 c = content.eval(fragCoord);
                    c.rgb *= vignette;
                    c.rgb += noise * 0.015;
                    return c;
                }
                """.trimIndent()
            )
        }
        Modifier.graphicsLayer {
            shader.setFloatUniform("size", size.width, size.height)
            renderEffect = RenderEffect
                .createRuntimeShaderEffect(shader, "content")
                .asComposeRenderEffect()
        }
    } else {
        Modifier
    }
    Box(
        modifier = modifier
            .clip(shape)
            .then(glassModifier)
            .background(JedlikGlass)
            .border(
                width = borderWidth,
                brush = Brush.linearGradient(
                    colors = if (highlight) {
                        listOf(
                            Color.White.copy(alpha = 0.55f),
                            JedlikAccent.copy(alpha = 0.45f),
                            Color.White.copy(alpha = 0.15f)
                        )
                    } else {
                        listOf(
                            Color.White.copy(alpha = 0.32f),
                            Color.White.copy(alpha = 0.08f),
                            Color(0xFF3B82F6).copy(alpha = 0.12f)
                        )
                    },
                    start = Offset.Zero,
                    end = Offset.Infinite
                ),
                shape = shape
            ),
        content = content
    )
}
