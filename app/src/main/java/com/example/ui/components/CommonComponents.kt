package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.FlightTakeoff
import androidx.compose.material.icons.outlined.Gavel
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.rounded.OfflinePin
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.seed.IfrCategory
import com.example.ui.theme.IfrTheme
import com.example.ui.theme.MonoMetricLarge
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

fun categoryIcon(category: IfrCategory): ImageVector = when (category) {
    IfrCategory.REGULATIONS -> Icons.Outlined.Gavel
    IfrCategory.INSTRUMENTS -> Icons.Outlined.Speed
    IfrCategory.WEATHER -> Icons.Outlined.Cloud
    IfrCategory.NAVIGATION -> Icons.Outlined.Explore
    IfrCategory.APPROACHES -> Icons.Outlined.FlightTakeoff
    IfrCategory.PLANNING -> Icons.Outlined.Map
}

@Composable
fun categoryAccentColor(category: IfrCategory): Color {
    val cs = MaterialTheme.colorScheme
    val ext = IfrTheme.colors
    return when (category) {
        IfrCategory.REGULATIONS -> cs.primary
        IfrCategory.INSTRUMENTS -> cs.secondary
        IfrCategory.WEATHER -> ext.warning
        IfrCategory.NAVIGATION -> ext.success
        IfrCategory.APPROACHES -> cs.primary
        IfrCategory.PLANNING -> ext.danger
    }
}

@Composable
fun LocalDrawableImage(
    @DrawableRes resId: Int,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
) {
    val previewPainter = if (LocalInspectionMode.current) painterResource(resId) else null
    AsyncImage(
        model = resId,
        contentDescription = contentDescription,
        placeholder = previewPainter,
        error = previewPainter,
        contentScale = contentScale,
        modifier = modifier,
    )
}

@Composable
fun OfflineReadyBadge(
    label: String = "Offline Ready",
    modifier: Modifier = Modifier,
) {
    val ext = IfrTheme.colors
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        modifier = modifier
            .clip(RoundedCornerShape(999.dp))
            .background(ext.successContainer.copy(alpha = 0.92f))
            .border(1.dp, ext.success.copy(alpha = 0.4f), RoundedCornerShape(999.dp))
            .padding(horizontal = 10.dp, vertical = 4.dp),
    ) {
        Icon(
            imageVector = Icons.Rounded.OfflinePin,
            contentDescription = null,
            tint = ext.success,
            modifier = Modifier.size(13.dp),
        )
        Text(
            text = label.uppercase(),
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = ext.onSuccessContainer,
        )
    }
}

@Composable
fun StatusPill(
    text: String,
    backgroundColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(999.dp))
            .background(backgroundColor)
            .padding(horizontal = 10.dp, vertical = 4.dp),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = contentColor,
        )
    }
}

@Composable
fun ReadinessGauge(
    percent: Int,
    subtitle: String = "CHECKRIDE READY",
    size: Dp = 148.dp,
    modifier: Modifier = Modifier,
) {
    val animatedSweep by animateFloatAsState(
        targetValue = (percent.coerceIn(0, 100) / 100f) * 260f,
        animationSpec = tween(durationMillis = 700),
        label = "gauge_sweep",
    )
    val ext = IfrTheme.colors
    val cs = MaterialTheme.colorScheme
    val activeColor = when {
        percent >= 80 -> ext.success
        percent >= 70 -> cs.primary
        percent >= 50 -> ext.warning
        else -> cs.primary
    }
    val trackColor = cs.surfaceContainerHighest

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.size(size),
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(8.dp)) {
            val strokePx = 11.dp.toPx()
            val arcSize = Size(this.size.width - strokePx, this.size.height - strokePx)
            val topLeft = Offset(strokePx / 2f, strokePx / 2f)

            // Base arc (260° sweep starting at 140°)
            drawArc(
                color = trackColor,
                startAngle = 140f,
                sweepAngle = 260f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round),
            )

            // Active progress arc
            drawArc(
                color = activeColor,
                startAngle = 140f,
                sweepAngle = animatedSweep,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round),
            )

            // FAA 70% pass benchmark tick mark
            val passAngleDeg = 140f + 0.70f * 260f
            val rad = passAngleDeg * PI / 180.0
            val center = Offset(this.size.width / 2f, this.size.height / 2f)
            val radius = (this.size.width - strokePx) / 2f
            val tickIn = radius - strokePx * 0.75f
            val tickOut = radius + strokePx * 0.75f
            drawLine(
                color = ext.success,
                start = Offset(
                    center.x + (tickIn * cos(rad)).toFloat(),
                    center.y + (tickIn * sin(rad)).toFloat(),
                ),
                end = Offset(
                    center.x + (tickOut * cos(rad)).toFloat(),
                    center.y + (tickOut * sin(rad)).toFloat(),
                ),
                strokeWidth = 3.dp.toPx(),
                cap = StrokeCap.Round,
            )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "$percent%",
                style = MonoMetricLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
fun ScoreTrendChart(
    scores: List<Int>,
    modifier: Modifier = Modifier,
) {
    val cs = MaterialTheme.colorScheme
    val ext = IfrTheme.colors
    val lineCol = cs.primary
    val gridCol = cs.outlineVariant
    val passCol = ext.success

    if (scores.isEmpty()) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = modifier
                .fillMaxWidth()
                .height(150.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(cs.surfaceContainerLow),
        ) {
            Text(
                text = "Complete a practice test to plot your trend",
                style = MaterialTheme.typography.bodySmall,
                color = cs.onSurfaceVariant,
            )
        }
        return
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp)
                .padding(top = 8.dp, bottom = 4.dp),
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val padX = 14.dp.toPx()
                val padY = 14.dp.toPx()
                val chartW = size.width - padX * 2
                val chartH = size.height - padY * 2

                // Horizontal reference lines (0, 50, 70 pass, 100)
                listOf(100, 50, 0).forEach { pct ->
                    val y = padY + chartH * (1f - pct / 100f)
                    drawLine(
                        color = gridCol,
                        start = Offset(padX, y),
                        end = Offset(size.width - padX, y),
                        strokeWidth = 1.dp.toPx(),
                    )
                }

                // FAA 70% pass benchmark line
                val passY = padY + chartH * 0.30f
                drawLine(
                    color = passCol.copy(alpha = 0.75f),
                    start = Offset(padX, passY),
                    end = Offset(size.width - padX, passY),
                    strokeWidth = 1.5.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f)),
                )

                val pts = scores.mapIndexed { idx, score ->
                    val x = if (scores.size == 1) {
                        size.width / 2f
                    } else {
                        padX + chartW * idx.toFloat() / (scores.size - 1)
                    }
                    val y = padY + chartH * (1f - score.coerceIn(0, 100) / 100f)
                    Offset(x, y)
                }

                if (pts.size > 1) {
                    val areaPath = Path().apply {
                        moveTo(pts.first().x, padY + chartH)
                        pts.forEach { lineTo(it.x, it.y) }
                        lineTo(pts.last().x, padY + chartH)
                        close()
                    }
                    drawPath(
                        path = areaPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(lineCol.copy(alpha = 0.28f), Color.Transparent),
                            startY = padY,
                            endY = padY + chartH,
                        ),
                    )
                    val linePath = Path().apply {
                        moveTo(pts.first().x, pts.first().y)
                        for (i in 1 until pts.size) {
                            lineTo(pts[i].x, pts[i].y)
                        }
                    }
                    drawPath(
                        path = linePath,
                        color = lineCol,
                        style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round),
                    )
                }

                pts.forEachIndexed { idx, pt ->
                    val dotColor = if (scores[idx] >= 70) ext.success else ext.danger
                    drawCircle(color = cs.surface, radius = 6.dp.toPx(), center = pt)
                    drawCircle(color = dotColor, radius = 4.dp.toPx(), center = pt)
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text("0% – 100%", style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(ext.success))
                Spacer(modifier = Modifier.width(5.dp))
                Text("70% FAA Pass", style = MaterialTheme.typography.labelSmall, color = ext.success)
            }
        }
    }
}
