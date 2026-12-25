package com.example.ui.components

import android.graphics.Paint
import android.graphics.Typeface
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.seed.NormalizedRect
import com.example.data.seed.ProcedurePlate

internal data class PlatePalette(
    val paper: Color,
    val ink: Color,
    val muted: Color,
    val grid: Color,
    val headerBg: Color,
    val navBlue: Color,
    val accent: Color,
    val warn: Color,
    val danger: Color,
)

private fun paletteFor(nightMode: Boolean): PlatePalette = if (nightMode) {
    PlatePalette(
        paper = Color(0xFF121A26),
        ink = Color(0xFFDDE6F2),
        muted = Color(0xFF8FA7C7),
        grid = Color(0xFF233652),
        headerBg = Color(0xFF132036),
        navBlue = Color(0xFF38BDF8),
        accent = Color(0xFF34D399),
        warn = Color(0xFFFBBF24),
        danger = Color(0xFFFB7185),
    )
} else {
    PlatePalette(
        paper = Color(0xFFFFFFFF),
        ink = Color(0xFF0F172A),
        muted = Color(0xFF475569),
        grid = Color(0xFFCBD5E1),
        headerBg = Color(0xFFE8EEF5),
        navBlue = Color(0xFF0369A1),
        accent = Color(0xFF0F766E),
        warn = Color(0xFFB45309),
        danger = Color(0xFFBE123C),
    )
}

@DrawableRes
internal fun realPlateDrawableRes(plateId: String): Int? = when (plateId) {
    "plate_ils_27r" -> R.drawable.plate_ils_27r
    "plate_rnav_18" -> R.drawable.plate_rnav_18
    "plate_vor_36" -> R.drawable.plate_vor_36
    "plate_loc_bc_09" -> R.drawable.plate_loc_bc_09
    "plate_rnav_cold_32" -> R.drawable.plate_rnav_cold_32
    "plate_vor_a_circle" -> R.drawable.plate_vor_a_circle
    "plate_sid_valley2" -> R.drawable.plate_sid_valley2
    "plate_star_metro3" -> R.drawable.plate_star_metro3
    "plate_lda_dca_19" -> R.drawable.plate_lda_dca_19
    "plate_locdme_ase_e" -> R.drawable.plate_locdme_ase_e
    "plate_ils_cat23_den_34l" -> R.drawable.plate_ils_cat23_den_34l
    "plate_rnav_rnp_jac_19" -> R.drawable.plate_rnav_rnp_jac_19
    else -> null
}

/**
 * Soft cockpit night-mode invert matrix:
 * Maps pure white FAA chart paper (255) -> deep slate-navy (#161E2B)
 * Maps pure black ink (0) -> crisp soft light-gray (#DDE6F2)
 */
private fun nightChartColorFilter(): ColorFilter = ColorFilter.colorMatrix(
    ColorMatrix(
        floatArrayOf(
            -0.780f, 0f, 0f, 0f, 221f,
            0f, -0.784f, 0f, 0f, 230f,
            0f, 0f, -0.780f, 0f, 242f,
            0f, 0f, 0f, 1f, 0f,
        ),
    ),
)

@Composable
fun CleanProcedurePlateView(
    plate: ProcedurePlate,
    nightMode: Boolean,
    scale: Float,
    offsetX: Float,
    offsetY: Float,
    highlightRect: NormalizedRect? = null,
    highlightColor: Color = Color(0xFF38BDF8),
    missTapNormalized: Offset? = null,
    onTransform: (zoom: Float, panX: Float, panY: Float) -> Unit,
    onTapNormalized: (nx: Float, ny: Float) -> Unit,
    onDoubleTap: (nx: Float, ny: Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = paletteFor(nightMode)
    val density = LocalDensity.current
    val curScale by rememberUpdatedState(scale)
    val curOffX by rememberUpdatedState(offsetX)
    val curOffY by rememberUpdatedState(offsetY)
    val curOnTap by rememberUpdatedState(onTapNormalized)
    val curOnDoubleTap by rememberUpdatedState(onDoubleTap)

    val drawableRes = realPlateDrawableRes(plate.id)
    val plateAspect = if (drawableRes != null) 0.652f else 0.74f
    val nightFilter = remember { nightChartColorFilter() }

    BoxWithConstraints(
        modifier = modifier
            .aspectRatio(plateAspect)
            .clip(RoundedCornerShape(14.dp))
            .background(palette.paper)
            .border(1.5.dp, palette.grid, RoundedCornerShape(14.dp))
            .pointerInput(plate.id) {
                detectTransformGestures { _, pan, zoom, _ ->
                    onTransform(zoom, pan.x, pan.y)
                }
            }
            .pointerInput(plate.id) {
                detectTapGestures(
                    onTap = { pos ->
                        val w = size.width.toFloat().coerceAtLeast(1f)
                        val h = size.height.toFloat().coerceAtLeast(1f)
                        val lx = (pos.x - curOffX - w / 2f) / curScale + w / 2f
                        val ly = (pos.y - curOffY - h / 2f) / curScale + h / 2f
                        if (lx in 0f..w && ly in 0f..h) {
                            curOnTap((lx / w).coerceIn(0f, 1f), (ly / h).coerceIn(0f, 1f))
                        }
                    },
                    onDoubleTap = { pos ->
                        val w = size.width.toFloat().coerceAtLeast(1f)
                        val h = size.height.toFloat().coerceAtLeast(1f)
                        val lx = (pos.x - curOffX - w / 2f) / curScale + w / 2f
                        val ly = (pos.y - curOffY - h / 2f) / curScale + h / 2f
                        curOnDoubleTap((lx / w).coerceIn(0f, 1f), (ly / h).coerceIn(0f, 1f))
                    },
                )
            },
    ) {
        val strokePx = with(density) { 2.5.dp.toPx() }
        val transformMod = Modifier
            .fillMaxSize()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                translationX = offsetX
                translationY = offsetY
            }

        if (drawableRes != null) {
            Image(
                painter = painterResource(id = drawableRes),
                contentDescription = "${plate.airportCode} ${plate.title} FAA approach plate",
                contentScale = ContentScale.FillBounds,
                colorFilter = if (nightMode) nightFilter else null,
                modifier = transformMod,
            )
        }

        Canvas(modifier = transformMod) {
            if (drawableRes == null) {
                drawLowEnrouteL14Plate(plate, palette)
            }

            highlightRect?.let { r ->
                val topLeft = Offset(r.left * size.width, r.top * size.height)
                val boxSize = Size((r.right - r.left) * size.width, (r.bottom - r.top) * size.height)
                drawRoundRect(
                    color = highlightColor.copy(alpha = 0.16f),
                    topLeft = topLeft,
                    size = boxSize,
                    cornerRadius = CornerRadius(8f, 8f),
                )
                drawRoundRect(
                    color = highlightColor,
                    topLeft = topLeft,
                    size = boxSize,
                    cornerRadius = CornerRadius(8f, 8f),
                    style = Stroke(width = strokePx / scale.coerceAtLeast(1f)),
                )
            }

            missTapNormalized?.let { pt ->
                val cx = pt.x * size.width
                val cy = pt.y * size.height
                drawCircle(
                    color = palette.danger.copy(alpha = 0.25f),
                    radius = 18f / scale.coerceAtLeast(1f),
                    center = Offset(cx, cy),
                )
                drawCircle(
                    color = palette.danger,
                    radius = 6f / scale.coerceAtLeast(1f),
                    center = Offset(cx, cy),
                )
            }
        }
    }
}

internal fun makePaint(
    color: Color,
    sizePx: Float,
    align: Paint.Align = Paint.Align.LEFT,
    bold: Boolean = false,
    mono: Boolean = false,
): Paint = Paint().apply {
    this.color = color.toArgb()
    this.textSize = sizePx
    this.textAlign = align
    this.isAntiAlias = true
    this.typeface = Typeface.create(
        if (mono) Typeface.MONOSPACE else Typeface.SANS_SERIF,
        if (bold) Typeface.BOLD else Typeface.NORMAL,
    )
}

internal fun DrawScope.drawPlateFrame(plate: ProcedurePlate, p: PlatePalette, topLabel: String, bottomRightLabel: String) {
    val w = size.width
    val h = size.height
    val margin = w * 0.03f

    drawRect(
        color = p.ink.copy(alpha = 0.7f),
        topLeft = Offset(margin, margin),
        size = Size(w - margin * 2, h - margin * 2),
        style = Stroke(width = 2.5f),
    )

    val headerH = h * 0.175f
    drawRect(
        color = p.headerBg,
        topLeft = Offset(margin, margin),
        size = Size(w - margin * 2, headerH),
    )
    drawLine(p.ink, Offset(margin, margin + headerH), Offset(w - margin, margin + headerH), strokeWidth = 2.5f)

    drawContext.canvas.nativeCanvas.drawText(
        topLabel,
        w * 0.055f,
        margin + w * 0.045f,
        makePaint(p.navBlue, w * 0.026f, Paint.Align.LEFT, bold = true, mono = true),
    )
    drawContext.canvas.nativeCanvas.drawText(
        plate.title,
        w * 0.94f,
        margin + w * 0.045f,
        makePaint(p.ink, w * 0.038f, Paint.Align.RIGHT, bold = true),
    )
    drawContext.canvas.nativeCanvas.drawText(
        "${plate.airportCode} · ${plate.airportName}",
        w * 0.94f,
        margin + w * 0.080f,
        makePaint(p.muted, w * 0.025f, Paint.Align.RIGHT, bold = false),
    )

    val stripY = margin + headerH * 0.56f
    drawLine(p.grid, Offset(margin, stripY), Offset(w - margin, stripY), strokeWidth = 1.5f)
    drawContext.canvas.nativeCanvas.drawText(
        plate.frequencyLine,
        w * 0.055f,
        stripY + headerH * 0.18f,
        makePaint(p.ink, w * 0.022f, Paint.Align.LEFT, bold = true, mono = true),
    )
    drawContext.canvas.nativeCanvas.drawText(
        plate.courseLine,
        w * 0.055f,
        stripY + headerH * 0.36f,
        makePaint(p.navBlue, w * 0.021f, Paint.Align.LEFT, bold = true, mono = true),
    )
    if (bottomRightLabel.isNotEmpty()) {
        drawContext.canvas.nativeCanvas.drawText(
            bottomRightLabel,
            w * 0.94f,
            stripY + headerH * 0.34f,
            makePaint(p.warn, w * 0.022f, Paint.Align.RIGHT, bold = true, mono = true),
        )
    }

    drawLine(p.ink, Offset(margin, h * 0.61f), Offset(w - margin, h * 0.61f), strokeWidth = 2f)
    drawLine(p.ink, Offset(margin, h * 0.80f), Offset(w - margin, h * 0.80f), strokeWidth = 2f)
}
