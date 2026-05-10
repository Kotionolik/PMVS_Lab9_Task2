package com.fedar.calculatorapp.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fedar.calculatorapp.logic.CalculatorResult

@Composable
fun GrowthChart(
    result: CalculatorResult,
    principal: Double,
    title: String,
    useGradient: Boolean = true,
    modifier: Modifier = Modifier
) {
    val textMeasurer = rememberTextMeasurer()

    val animProgress by remember { mutableStateOf(Animatable(0f)) }
    LaunchedEffect(result) {
        animProgress.snapTo(0f)
        animProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 1200, easing = EaseOutCubic)
        )
    }

    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary
    val onSurface = MaterialTheme.colorScheme.onSurface
    val surfaceVariant = MaterialTheme.colorScheme.surfaceVariant

    Column(modifier = modifier) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = onSurface,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
                .background(surfaceVariant, RoundedCornerShape(12.dp))
                .padding(16.dp)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val data = result.yearlyBreakdown
                if (data.isEmpty()) return@Canvas

                val paddingLeft = 56f
                val paddingBottom = 32f
                val chartW = size.width - paddingLeft - 8f
                val chartH = size.height - paddingBottom - 8f

                val maxAmount = data.maxOf { it.amount }
                val minAmount = principal.coerceAtMost(data.minOf { it.amount })

                val gridLines = 4
                for (i in 0..gridLines) {
                    val y = 8f + chartH * (1f - i.toFloat() / gridLines)
                    drawLine(
                        color = onSurface.copy(alpha = 0.1f),
                        start = Offset(paddingLeft, y),
                        end = Offset(size.width - 8f, y),
                        strokeWidth = 1f
                    )
                }

                val points = buildList {
                    add(
                        Offset(
                            paddingLeft,
                            8f + chartH * (1f - (principal - minAmount) / (maxAmount - minAmount).coerceAtLeast(1.0)).toFloat()
                        )
                    )
                    data.forEach { d ->
                        val x = paddingLeft + chartW * (d.year.toFloat() / data.size.toFloat())
                        val y = 8f + chartH * (1f - ((d.amount - minAmount) / (maxAmount - minAmount).coerceAtLeast(1.0)).toFloat())
                        add(Offset(x, y))
                    }
                }

                val visibleCount = (points.size * animProgress.value).toInt().coerceAtLeast(2)
                val visiblePoints = points.take(visibleCount)

                if (useGradient && visiblePoints.size >= 2) {
                    val path = Path().apply {
                        moveTo(visiblePoints.first().x, size.height - paddingBottom)
                        visiblePoints.forEach { lineTo(it.x, it.y) }
                        lineTo(visiblePoints.last().x, size.height - paddingBottom)
                        close()
                    }
                    drawPath(
                        path = path,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                primaryColor.copy(alpha = 0.4f),
                                primaryColor.copy(alpha = 0.05f)
                            ),
                            startY = 0f,
                            endY = size.height
                        )
                    )
                }

                if (visiblePoints.size >= 2) {
                    val path = Path().apply {
                        moveTo(visiblePoints.first().x, visiblePoints.first().y)
                        visiblePoints.drop(1).forEach { lineTo(it.x, it.y) }
                    }
                    drawPath(
                        path = path,
                        color = primaryColor,
                        style = Stroke(width = 2.5f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                }

                if (maxAmount > principal) {
                    val baselineY = 8f + chartH * (1f - ((principal - minAmount) / (maxAmount - minAmount)).toFloat())
                    drawLine(
                        color = secondaryColor.copy(alpha = 0.6f),
                        start = Offset(paddingLeft, baselineY),
                        end = Offset(size.width - 8f, baselineY),
                        strokeWidth = 1.5f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 4f))
                    )
                }

                visiblePoints.forEachIndexed { i, pt ->
                    if (i > 0 && i % maxOf(1, data.size / 5) == 0) {
                        drawCircle(color = primaryColor, radius = 4f, center = pt)
                        drawCircle(
                            color = Color.White,
                            radius = 2f,
                            center = pt
                        )
                    }
                }

                data.forEachIndexed { idx, d ->
                    if (idx % maxOf(1, data.size / 5) == 0) {
                        val x = paddingLeft + chartW * ((idx + 1).toFloat() / data.size.toFloat())
                        val measured = textMeasurer.measure(
                            "${d.year}",
                            style = TextStyle(fontSize = 9.sp, color = onSurface.copy(alpha = 0.6f))
                        )
                        drawText(
                            textMeasurer = textMeasurer,
                            text = "${d.year}",
                            topLeft = Offset(x - measured.size.width / 2f, size.height - paddingBottom + 4f),
                            style = TextStyle(fontSize = 9.sp, color = onSurface.copy(alpha = 0.6f))
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier.padding(top = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            LegendItem(color = primaryColor, label = "Total amount")
            LegendItem(color = secondaryColor, label = "Principal")
        }
    }
}

@Composable
private fun LegendItem(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Box(
            modifier = Modifier
                .size(12.dp)
                .background(color, RoundedCornerShape(2.dp))
        )
        Text(label, style = MaterialTheme.typography.labelSmall)
    }
}
