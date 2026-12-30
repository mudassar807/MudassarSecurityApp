package com.example.mudassarsecuritypro.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun CyberpunkBackground(
    glowColor: Color = Color(0xFF00FF88),
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF050A12))
            .drawBehind {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(glowColor.copy(alpha = 0.18f), Color.Transparent),
                        center = Offset(size.width / 2f, size.height * 0.15f),
                        radius = size.width * 0.8f
                    )
                )
                val lineColor = glowColor.copy(alpha = 0.12f)
                val stroke = 2.dp.toPx()
                val pathLeft = Path().apply {
                    moveTo(0f, size.height * 0.12f)
                    lineTo(size.width * 0.15f, size.height * 0.12f)
                    lineTo(size.width * 0.22f, size.height * 0.18f)
                    lineTo(size.width * 0.22f, size.height * 0.30f)
                }
                drawPath(pathLeft, lineColor, style = Stroke(width = stroke))
                drawCircle(lineColor, radius = 4.dp.toPx(), center = Offset(size.width * 0.22f, size.height * 0.30f))
                val pathRight = Path().apply {
                    moveTo(size.width, size.height * 0.12f)
                    lineTo(size.width * 0.85f, size.height * 0.12f)
                    lineTo(size.width * 0.78f, size.height * 0.18f)
                    lineTo(size.width * 0.78f, size.height * 0.30f)
                }
                drawPath(pathRight, lineColor, style = Stroke(width = stroke))
                drawCircle(lineColor, radius = 4.dp.toPx(), center = Offset(size.width * 0.78f, size.height * 0.30f))
            }
    ) {
        content()
    }
}

@Composable
fun NeonGlowCard(
    neonColor: Color,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 16.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    Column(
        modifier = modifier
            .clip(shape)
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        neonColor.copy(alpha = 0.22f),
                        Color(0xFF0A111E).copy(alpha = 0.90f)
                    )
                )
            )
            .border(
                width = 1.5.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(neonColor, neonColor.copy(alpha = 0.3f))
                ),
                shape = shape
            )
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        content = content
    )
}

@Composable
fun GlowingCircularScanner(
    progress: Float,
    neonColor: Color = Color(0xFF00D2FF),
    centerText: String = "${(progress * 100).toInt()}%"
) {
    val safeProgress = progress.coerceIn(0f, 1f)
    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(180.dp)) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = 10.dp.toPx()
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(neonColor.copy(alpha = 0.25f), Color.Transparent)
                ),
                radius = size.minDimension / 2f
            )
            drawCircle(
                color = neonColor.copy(alpha = 0.15f),
                style = Stroke(width = strokeWidth)
            )
            drawArc(
                color = neonColor,
                startAngle = -90f,
                sweepAngle = 360 * safeProgress,
                useCenter = false,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
        }
        Text(
            text = centerText,
            color = Color.White,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )
    }
}
