package ru.jcdesign.habitimer.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ru.jcdesign.habitimer.ui.theme.ChronoColors
import ru.jcdesign.habitimer.ui.theme.HabiTimerTheme
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private const val FULL_CIRCLE_DEG = 360f
private const val HALF_CIRCLE_DEG = 180.0
private const val START_ANGLE_TOP = -90f
private const val HERO_TICK_COUNT = 24
private const val HERO_MAJOR_STEP = 6
private const val DETAIL_TICK_COUNT = 60
private const val DETAIL_MAJOR_STEP = 5
private const val EMBLEM_TICK_COUNT = 12
private const val EMBLEM_MAJOR_STEP = 3
private const val MIN_VISIBLE_PROGRESS = 0.04f
private const val THREE_CHAR_THRESHOLD = 4

private data class TickRingSpec(
    val tickCount: Int,
    val majorStep: Int,
    val majorLenPx: Float,
    val minorLenPx: Float,
)

@Composable
fun ChronoMiniDial(
    progress: Float,
    centerText: String,
    modifier: Modifier = Modifier,
    size: Dp = 56.dp,
) {
    val colors = HabiTimerTheme.colors
    val clamped = progress.coerceIn(MIN_VISIBLE_PROGRESS, 1f)
    val fontSize = if (centerText.length >= THREE_CHAR_THRESHOLD) 11.sp else 13.sp

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val inset = 3.dp.toPx()
            val arcSize = Size(this.size.width - inset * 2, this.size.height - inset * 2)
            val stroke = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
            drawArc(
                color = colors.surfaceHigh,
                startAngle = START_ANGLE_TOP,
                sweepAngle = FULL_CIRCLE_DEG,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = stroke,
            )
            drawArc(
                color = colors.accent,
                startAngle = START_ANGLE_TOP,
                sweepAngle = FULL_CIRCLE_DEG * clamped,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = stroke,
            )
        }
        Text(
            text = centerText,
            style = MaterialTheme.typography.labelLarge.copy(
                fontSize = fontSize,
                fontWeight = FontWeight.Bold,
            ),
            color = colors.text,
            maxLines = 1,
            softWrap = false,
        )
    }
}

@Composable
fun ChronoHeroDial(
    progress: Float,
    primaryValue: String,
    unitLabel: String,
    modifier: Modifier = Modifier,
    size: Dp = 116.dp,
) {
    val colors = HabiTimerTheme.colors
    ChronoHeroDial(
        progress = progress,
        modifier = modifier,
        size = size,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = primaryValue,
                style = MaterialTheme.typography.headlineLarge,
                color = colors.text,
                maxLines = 1,
                softWrap = false,
            )
            Text(
                text = unitLabel,
                style = MaterialTheme.typography.labelMedium,
                color = colors.muted,
                maxLines = 1,
                softWrap = false,
            )
        }
    }
}

@Composable
fun ChronoHeroDial(
    progress: Float,
    modifier: Modifier = Modifier,
    size: Dp = 116.dp,
    content: @Composable () -> Unit,
) {
    val colors = HabiTimerTheme.colors
    val clamped = progress.coerceIn(MIN_VISIBLE_PROGRESS, 1f)

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawTickRing(
                colors = colors,
                progress = clamped,
                spec = TickRingSpec(
                    tickCount = HERO_TICK_COUNT,
                    majorStep = HERO_MAJOR_STEP,
                    majorLenPx = 6.dp.toPx(),
                    minorLenPx = 3.dp.toPx(),
                ),
            )
            val inset = 13.dp.toPx()
            val arcSize = Size(this.size.width - inset * 2, this.size.height - inset * 2)
            val stroke = Stroke(width = 5.dp.toPx(), cap = StrokeCap.Round)
            drawCircle(
                color = colors.surface,
                radius = arcSize.width / 2f,
                center = center,
            )
            drawArc(
                color = colors.surfaceHigh,
                startAngle = START_ANGLE_TOP,
                sweepAngle = FULL_CIRCLE_DEG,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = stroke,
            )
            drawArc(
                color = colors.accent,
                startAngle = START_ANGLE_TOP,
                sweepAngle = FULL_CIRCLE_DEG * clamped,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = stroke,
            )
        }
        content()
    }
}

@Composable
fun ChronoDetailDial(
    progress: Float,
    modifier: Modifier = Modifier,
    size: Dp = 248.dp,
    content: @Composable () -> Unit,
) {
    val colors = HabiTimerTheme.colors
    val clamped = progress.coerceIn(MIN_VISIBLE_PROGRESS, 1f)

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawDetailDialFace(colors = colors, progress = clamped)
        }
        content()
    }
}

@Composable
fun ChronoWatchEmblem(
    modifier: Modifier = Modifier,
    size: Dp = 72.dp,
    content: @Composable () -> Unit,
) {
    val colors = HabiTimerTheme.colors
    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(this.size.width / 2f, this.size.height / 2f)
            val radius = this.size.minDimension / 2f - 2.dp.toPx()
            val innerRadius = radius - 6.dp.toPx()
            drawCircle(color = colors.surface, radius = innerRadius, center = center)
            drawCircle(
                color = colors.border,
                radius = innerRadius,
                center = center,
                style = Stroke(width = 1.dp.toPx()),
            )
            val stepDeg = FULL_CIRCLE_DEG / EMBLEM_TICK_COUNT
            for (i in 0 until EMBLEM_TICK_COUNT) {
                val angle = (i * stepDeg + START_ANGLE_TOP) * (PI / HALF_CIRCLE_DEG)
                val isMajor = i % EMBLEM_MAJOR_STEP == 0
                val tickLen = 4.dp.toPx()
                drawLine(
                    color = if (isMajor) colors.accent else colors.border,
                    start = Offset(
                        center.x + (radius * cos(angle)).toFloat(),
                        center.y + (radius * sin(angle)).toFloat(),
                    ),
                    end = Offset(
                        center.x + ((radius - tickLen) * cos(angle)).toFloat(),
                        center.y + ((radius - tickLen) * sin(angle)).toFloat(),
                    ),
                    strokeWidth = if (isMajor) 2.dp.toPx() else 1.2.dp.toPx(),
                    cap = StrokeCap.Round,
                )
            }
        }
        content()
    }
}

private fun DrawScope.drawDetailDialFace(
    colors: ChronoColors,
    progress: Float,
) {
    val center = Offset(size.width / 2f, size.height / 2f)
    val outerRadius = size.minDimension / 2f - 4.dp.toPx()

    if (!colors.isDark) {
        drawCircle(
            color = colors.surface,
            radius = outerRadius - 14.dp.toPx(),
            center = center,
        )
    }
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(colors.accent.copy(alpha = 0.08f), Color.Transparent),
            center = center,
            radius = outerRadius,
        ),
        radius = outerRadius,
        center = center,
    )
    drawTickRing(
        colors = colors,
        progress = progress,
        spec = TickRingSpec(
            tickCount = DETAIL_TICK_COUNT,
            majorStep = DETAIL_MAJOR_STEP,
            majorLenPx = 9.dp.toPx(),
            minorLenPx = 4.dp.toPx(),
        ),
    )
    drawDetailProgressArc(colors = colors, progress = progress, center = center)
}

private fun DrawScope.drawDetailProgressArc(
    colors: ChronoColors,
    progress: Float,
    center: Offset,
) {
    val arcInset = 20.dp.toPx()
    val arcSize = Size(size.width - arcInset * 2, size.height - arcInset * 2)
    val topLeft = Offset(arcInset, arcInset)
    val stroke = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round)

    drawArc(
        color = colors.surfaceHigh,
        startAngle = START_ANGLE_TOP,
        sweepAngle = FULL_CIRCLE_DEG,
        useCenter = false,
        topLeft = topLeft,
        size = arcSize,
        style = stroke,
    )
    drawArc(
        brush = Brush.sweepGradient(
            colors = listOf(colors.accentGlow, colors.accent, colors.accentTip),
            center = center,
        ),
        startAngle = START_ANGLE_TOP,
        sweepAngle = FULL_CIRCLE_DEG * progress,
        useCenter = false,
        topLeft = topLeft,
        size = arcSize,
        style = stroke,
    )

    val endAngle = (FULL_CIRCLE_DEG * progress + START_ANGLE_TOP) * (PI / HALF_CIRCLE_DEG)
    val arcRadius = arcSize.width / 2f
    val dotCenter = Offset(
        center.x + (arcRadius * cos(endAngle)).toFloat(),
        center.y + (arcRadius * sin(endAngle)).toFloat(),
    )
    drawCircle(color = colors.accent.copy(alpha = 0.25f), radius = 9.dp.toPx(), center = dotCenter)
    drawCircle(color = colors.accentTip, radius = 4.dp.toPx(), center = dotCenter)
}

private fun DrawScope.drawTickRing(
    colors: ChronoColors,
    progress: Float,
    spec: TickRingSpec,
) {
    val center = Offset(size.width / 2f, size.height / 2f)
    val outerRadius = size.minDimension / 2f - 4.dp.toPx()
    val stepDeg = FULL_CIRCLE_DEG / spec.tickCount

    for (i in 0 until spec.tickCount) {
        val angle = (i * stepDeg + START_ANGLE_TOP) * (PI / HALF_CIRCLE_DEG)
        val isMajor = i % spec.majorStep == 0
        val isActive = i.toFloat() / spec.tickCount <= progress
        val tickLen = if (isMajor) spec.majorLenPx else spec.minorLenPx
        drawLine(
            color = when {
                isActive && isMajor -> colors.accent
                isActive -> colors.accent.copy(alpha = 0.55f)
                isMajor -> colors.border
                else -> colors.border.copy(alpha = 0.6f)
            },
            start = Offset(
                center.x + (outerRadius * cos(angle)).toFloat(),
                center.y + (outerRadius * sin(angle)).toFloat(),
            ),
            end = Offset(
                center.x + ((outerRadius - tickLen) * cos(angle)).toFloat(),
                center.y + ((outerRadius - tickLen) * sin(angle)).toFloat(),
            ),
            strokeWidth = if (isMajor) 2.dp.toPx() else 1.dp.toPx(),
            cap = StrokeCap.Round,
        )
    }
}
