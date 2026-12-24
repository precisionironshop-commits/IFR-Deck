package com.example.ui.components

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.data.seed.PlateHotspot
import com.example.data.seed.ProcedurePlate
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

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
        paper = Color(0xFF0C1422),
        ink = Color(0xFFEAF1FB),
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
        paper = Color(0xFFF8F9F4),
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

@Composable
fun InteractiveProcedurePlateView(
    plate: ProcedurePlate,
    nightMode: Boolean,
    scale: Float,
    offsetX: Float,
    offsetY: Float,
    selectedHotspotId: String?,
    showHotspots: Boolean,
    onTransform: (zoom: Float, panX: Float, panY: Float) -> Unit,
    onSelectHotspot: (PlateHotspot) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = paletteFor(nightMode)
    val density = LocalDensity.current

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(0.74f)
            .clip(RoundedCornerShape(18.dp))
            .background(palette.paper)
            .border(1.5.dp, palette.grid, RoundedCornerShape(18.dp))
            .pointerInput(Unit) {
                detectTransformGestures { _, pan, zoom, _ ->
                    onTransform(zoom, pan.x, pan.y)
                }
            },
    ) {
        val boxW = with(density) { maxWidth.toPx() }
        val boxH = with(density) { maxHeight.toPx() }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                    translationX = offsetX
                    translationY = offsetY
                },
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                when (plate.id) {
                    "plate_ils_27r" -> drawIls27rPlate(plate, palette)
                    "plate_rnav_18" -> drawRnav18Plate(plate, palette)
                    "plate_vor_36" -> drawVor36Plate(plate, palette)
                    "plate_sid_valley2" -> drawSidValley2Plate(plate, palette)
                    "plate_star_metro3" -> drawStarMetro3Plate(plate, palette)
                    "plate_loc_bc_09" -> drawLocBc09Plate(plate, palette)
                    "plate_rnav_cold_32" -> drawRnavCold32Plate(plate, palette)
                    "plate_vor_a_circle" -> drawVorACirclingPlate(plate, palette)
                    "plate_enroute_l14" -> drawLowEnrouteL14Plate(plate, palette)
                    else -> drawIls27rPlate(plate, palette)
                }
            }

            if (showHotspots) {
                val hitPx = with(density) { 48.dp.toPx() }
                plate.hotspots.forEach { hs ->
                    val isSelected = hs.id == selectedHotspotId
                    val px = (hs.normX * boxW - hitPx / 2f).roundToInt()
                    val py = (hs.normY * boxH - hitPx / 2f).roundToInt()
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .offset { IntOffset(px, py) }
                            .size(48.dp)
                            .clip(CircleShape)
                            .clickable { onSelectHotspot(hs) }
                            .testTag("plate_hotspot_${hs.badge}"),
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(28.dp)
                                .shadow(if (isSelected) 6.dp else 3.dp, CircleShape)
                                .clip(CircleShape)
                                .background(if (isSelected) palette.danger else palette.navBlue)
                                .border(2.dp, Color.White, CircleShape),
                        ) {
                            Text(
                                text = hs.badge,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color.White,
                            )
                        }
                    }
                }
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

    // Subtle paper outer border
    drawRect(
        color = p.ink.copy(alpha = 0.7f),
        topLeft = Offset(margin, margin),
        size = Size(w - margin * 2, h - margin * 2),
        style = Stroke(width = 2.5f),
    )

    // Header band
    val headerH = h * 0.175f
    drawRect(
        color = p.headerBg,
        topLeft = Offset(margin, margin),
        size = Size(w - margin * 2, headerH),
    )
    drawLine(p.ink, Offset(margin, margin + headerH), Offset(w - margin, margin + headerH), strokeWidth = 2.5f)

    // Inverted T & A badges
    val tPaint = makePaint(p.ink, w * 0.026f, Paint.Align.CENTER, bold = true)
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

    // Frequency strip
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
    // T/A miniature tag right side
    if (bottomRightLabel.isNotEmpty()) {
        drawContext.canvas.nativeCanvas.drawText(
            bottomRightLabel,
            w * 0.94f,
            stripY + headerH * 0.34f,
            makePaint(p.warn, w * 0.022f, Paint.Align.RIGHT, bold = true, mono = true),
        )
    }

    // Divider line separating Plan View and Profile View
    drawLine(p.ink, Offset(margin, h * 0.61f), Offset(w - margin, h * 0.61f), strokeWidth = 2f)
    // Divider line separating Profile and Minimums table
    drawLine(p.ink, Offset(margin, h * 0.80f), Offset(w - margin, h * 0.80f), strokeWidth = 2f)

    // Tiny subtle watermark corner
    tPaint.textSize = w * 0.020f
}

internal fun DrawScope.drawMalteseCross(center: Offset, sizePx: Float, color: Color) {
    val s = sizePx
    drawLine(color, Offset(center.x - s, center.y - s), Offset(center.x + s, center.y + s), strokeWidth = 3.5f)
    drawLine(color, Offset(center.x - s, center.y + s), Offset(center.x + s, center.y - s), strokeWidth = 3.5f)
    drawLine(color, Offset(center.x, center.y - s * 1.1f), Offset(center.x, center.y + s * 1.1f), strokeWidth = 2f)
    drawLine(color, Offset(center.x - s * 1.1f, center.y), Offset(center.x + s * 1.1f, center.y), strokeWidth = 2f)
}

private fun DrawScope.drawInvertedTriangle(center: Offset, sizePx: Float, fillColor: Color, text: String, textColor: Color) {
    val path = Path().apply {
        moveTo(center.x - sizePx, center.y - sizePx * 0.8f)
        lineTo(center.x + sizePx, center.y - sizePx * 0.8f)
        lineTo(center.x, center.y + sizePx * 0.9f)
        close()
    }
    drawPath(path, fillColor)
    drawContext.canvas.nativeCanvas.drawText(
        text,
        center.x,
        center.y + sizePx * 0.25f,
        makePaint(textColor, sizePx * 0.95f, Paint.Align.CENTER, bold = true),
    )
}

private fun DrawScope.drawIls27rPlate(plate: ProcedurePlate, p: PlatePalette) {
    val w = size.width
    val h = size.height
    drawPlateFrame(plate, p, "AL-270 · ILS / LOC", "▼T  ▼A  MALSR")

    // Inverted T & A symbols in header
    drawInvertedTriangle(Offset(w * 0.80f, h * 0.145f), w * 0.018f, p.ink, "T", p.paper)
    drawInvertedTriangle(Offset(w * 0.85f, h * 0.145f), w * 0.018f, p.ink, "A", p.paper)

    // ---------- PLAN VIEW (h: 0.20..0.60) ----------
    // Subtle graticule lines
    drawLine(p.grid.copy(alpha = 0.5f), Offset(w * 0.04f, h * 0.42f), Offset(w * 0.96f, h * 0.42f), strokeWidth = 1f)
    drawLine(p.grid.copy(alpha = 0.5f), Offset(w * 0.26f, h * 0.22f), Offset(w * 0.26f, h * 0.59f), strokeWidth = 1f)

    // Runway 27R (horizontal at x=0.22..0.34, y=0.42)
    drawRect(p.ink, Offset(w * 0.19f, h * 0.412f), Size(w * 0.12f, h * 0.016f))
    drawContext.canvas.nativeCanvas.drawText("RW27R", w * 0.25f, h * 0.395f, makePaint(p.ink, w * 0.022f, Paint.Align.CENTER, bold = true, mono = true))
    drawContext.canvas.nativeCanvas.drawText("TDZE 420'", w * 0.25f, h * 0.452f, makePaint(p.muted, w * 0.019f, Paint.Align.CENTER, mono = true))

    // Localizer Feather extending East from RW27R (x=0.31..0.88)
    val featherPath = Path().apply {
        moveTo(w * 0.31f, h * 0.42f)
        lineTo(w * 0.86f, h * 0.395f)
        lineTo(w * 0.86f, h * 0.445f)
        close()
    }
    drawPath(featherPath, p.navBlue.copy(alpha = 0.22f))
    drawPath(featherPath, p.navBlue, style = Stroke(2f))
    drawLine(p.ink, Offset(w * 0.31f, h * 0.42f), Offset(w * 0.90f, h * 0.42f), strokeWidth = 3f)

    // Inbound Course Label
    drawContext.canvas.nativeCanvas.drawText("← 270°", w * 0.48f, h * 0.402f, makePaint(p.navBlue, w * 0.024f, Paint.Align.CENTER, bold = true, mono = true))

    // DELTA FAF triangle at x=0.62, y=0.42
    drawMalteseCross(Offset(w * 0.62f, h * 0.42f), w * 0.012f, p.ink)
    drawContext.canvas.nativeCanvas.drawText("DELTA (FAF)", w * 0.62f, h * 0.380f, makePaint(p.ink, w * 0.023f, Paint.Align.CENTER, bold = true))
    drawContext.canvas.nativeCanvas.drawText("6.0 NM · 2200", w * 0.62f, h * 0.466f, makePaint(p.muted, w * 0.020f, Paint.Align.CENTER, mono = true))

    // CHARLIE IF at x=0.80, y=0.42
    drawCircle(p.ink, radius = 6f, center = Offset(w * 0.80f, h * 0.42f))
    drawContext.canvas.nativeCanvas.drawText("CHARLIE (IF)", w * 0.82f, h * 0.380f, makePaint(p.ink, w * 0.022f, Paint.Align.CENTER, bold = true))
    drawContext.canvas.nativeCanvas.drawText("3000", w * 0.82f, h * 0.466f, makePaint(p.muted, w * 0.020f, Paint.Align.CENTER, mono = true))

    // Holding oval at XYZ VORTAC (missed approach hold)
    drawRoundRect(
        color = p.danger,
        topLeft = Offset(w * 0.08f, h * 0.27f),
        size = Size(w * 0.16f, h * 0.06f),
        cornerRadius = CornerRadius(h * 0.03f, h * 0.03f),
        style = Stroke(2.5f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 6f))),
    )
    drawContext.canvas.nativeCanvas.drawText("XYZ HOLD 3000'", w * 0.16f, h * 0.255f, makePaint(p.danger, w * 0.020f, Paint.Align.CENTER, bold = true, mono = true))

    // Obstacles
    drawContext.canvas.nativeCanvas.drawText("▲ 812'", w * 0.40f, h * 0.54f, makePaint(p.warn, w * 0.022f, Paint.Align.CENTER, bold = true, mono = true))
    drawContext.canvas.nativeCanvas.drawText("▲ 945'", w * 0.72f, h * 0.55f, makePaint(p.warn, w * 0.022f, Paint.Align.CENTER, bold = true, mono = true))

    // ---------- PROFILE VIEW (h: 0.61..0.80) ----------
    // Runway ground line
    drawLine(p.ink, Offset(w * 0.06f, h * 0.77f), Offset(w * 0.94f, h * 0.77f), strokeWidth = 2f)
    // Descent step-down from CHARLIE (0.82) -> DELTA (0.58) -> RW27R (0.20)
    val stepPath = Path().apply {
        moveTo(w * 0.88f, h * 0.66f)
        lineTo(w * 0.58f, h * 0.69f)
        lineTo(w * 0.22f, h * 0.765f)
    }
    drawPath(stepPath, p.navBlue, style = Stroke(3.5f))
    // LOC non-precision dashed floor
    drawLine(p.muted, Offset(w * 0.58f, h * 0.735f), Offset(w * 0.22f, h * 0.735f), strokeWidth = 2f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f)))

    // Missed climb arrow
    drawLine(p.danger, Offset(w * 0.20f, h * 0.76f), Offset(w * 0.09f, h * 0.65f), strokeWidth = 3f)
    drawContext.canvas.nativeCanvas.drawText("↗ 1200 → 3000", w * 0.14f, h * 0.635f, makePaint(p.danger, w * 0.020f, Paint.Align.CENTER, bold = true, mono = true))

    // Maltese cross on Profile
    drawMalteseCross(Offset(w * 0.58f, h * 0.69f), w * 0.011f, p.ink)
    drawContext.canvas.nativeCanvas.drawText("3000'", w * 0.84f, h * 0.645f, makePaint(p.ink, w * 0.022f, Paint.Align.CENTER, bold = true, mono = true))
    drawContext.canvas.nativeCanvas.drawText("2200' · 6.0 NM", w * 0.58f, h * 0.662f, makePaint(p.ink, w * 0.021f, Paint.Align.CENTER, bold = true, mono = true))
    drawContext.canvas.nativeCanvas.drawText("GS 3.00°", w * 0.39f, h * 0.71f, makePaint(p.navBlue, w * 0.020f, Paint.Align.CENTER, bold = true, mono = true))
    drawContext.canvas.nativeCanvas.drawText("DA 620 / MDA 820", w * 0.32f, h * 0.79f, makePaint(p.accent, w * 0.019f, Paint.Align.CENTER, bold = true, mono = true))

    // ---------- MINIMUMS & LIGHTING BOX (h: 0.80..0.97) ----------
    drawRect(p.headerBg.copy(alpha = 0.7f), Offset(w * 0.05f, h * 0.82f), Size(w * 0.28f, h * 0.13f))
    drawContext.canvas.nativeCanvas.drawText("MALSR", w * 0.19f, h * 0.855f, makePaint(p.ink, w * 0.022f, Paint.Align.CENTER, bold = true))
    // Stylized approach light bar
    for (i in 0..4) {
        val lx = w * (0.09f + i * 0.045f)
        drawLine(p.warn, Offset(lx, h * 0.895f), Offset(lx + 10f, h * 0.895f), strokeWidth = 4f)
    }
    drawLine(p.accent, Offset(w * 0.28f, h * 0.865f), Offset(w * 0.28f, h * 0.925f), strokeWidth = 6f)
    drawContext.canvas.nativeCanvas.drawText("100' TDZE rule", w * 0.19f, h * 0.938f, makePaint(p.muted, w * 0.018f, Paint.Align.CENTER, mono = true))

    // Minimums table right side
    val tx = w * 0.36f
    drawContext.canvas.nativeCanvas.drawText("CATEGORY          A        B        C        D", tx, h * 0.84f, makePaint(p.muted, w * 0.020f, Paint.Align.LEFT, bold = true, mono = true))
    drawLine(p.grid, Offset(tx, h * 0.852f), Offset(w * 0.95f, h * 0.852f), strokeWidth = 1.5f)
    drawContext.canvas.nativeCanvas.drawText("S-ILS 27R       620-½   620-½   620-½   620-½", tx, h * 0.882f, makePaint(p.accent, w * 0.020f, Paint.Align.LEFT, bold = true, mono = true))
    drawContext.canvas.nativeCanvas.drawText("S-LOC 27R       820-1   820-1   820-1   820-1", tx, h * 0.914f, makePaint(p.navBlue, w * 0.020f, Paint.Align.LEFT, bold = true, mono = true))
    drawContext.canvas.nativeCanvas.drawText("CIRCLING        900-1   960-1  980-1½  980-2", tx, h * 0.946f, makePaint(p.ink, w * 0.020f, Paint.Align.LEFT, mono = true))
}

private fun DrawScope.drawRnav18Plate(plate: ProcedurePlate, p: PlatePalette) {
    val w = size.width
    val h = size.height
    drawPlateFrame(plate, p, "RNAV (GPS) · WAAS", "LPV / VNAV / LNAV")

    // T-shape RNAV feeder routes
    // CEDAR (0.18, 0.34) -> BIRCH (0.50, 0.34) <- MAPLE (0.76, 0.34)
    drawLine(p.navBlue, Offset(w * 0.16f, h * 0.34f), Offset(w * 0.66f, h * 0.34f), strokeWidth = 3.5f)
    drawLine(p.ink, Offset(w * 0.44f, h * 0.34f), Offset(w * 0.44f, h * 0.56f), strokeWidth = 3.5f)

    // Fix stars
    listOf(
        Triple(Offset(w * 0.16f, h * 0.34f), "CEDAR (IAF)", "3800 NoPT"),
        Triple(Offset(w * 0.44f, h * 0.34f), "BIRCH (IF)", "3500"),
        Triple(Offset(w * 0.66f, h * 0.34f), "MAPLE (IAF)", "3800 NoPT"),
        Triple(Offset(w * 0.44f, h * 0.46f), "FIR (FAF)", "2800 · 5.2 NM"),
    ).forEach { (pt, title, sub) ->
        drawCircle(p.paper, radius = 9f, center = pt)
        drawCircle(p.ink, radius = 9f, center = pt, style = Stroke(2.5f))
        val tx = if (title.startsWith("FIR")) pt.x + w * 0.13f else pt.x
        val ty = if (title.startsWith("FIR")) pt.y else pt.y - h * 0.025f
        drawContext.canvas.nativeCanvas.drawText(title, tx, ty, makePaint(p.ink, w * 0.021f, Paint.Align.CENTER, bold = true))
        drawContext.canvas.nativeCanvas.drawText(sub, tx, ty + h * 0.022f, makePaint(p.muted, w * 0.018f, Paint.Align.CENTER, mono = true))
    }

    // RW18 endpoint
    drawRect(p.ink, Offset(w * 0.432f, h * 0.545f), Size(w * 0.016f, h * 0.045f))
    drawContext.canvas.nativeCanvas.drawText("RW18 (MAP)", w * 0.44f, h * 0.602f, makePaint(p.ink, w * 0.020f, Paint.Align.CENTER, bold = true, mono = true))

    // OAKIE hold dashed
    drawRoundRect(
        color = p.danger,
        topLeft = Offset(w * 0.16f, h * 0.52f),
        size = Size(w * 0.16f, h * 0.055f),
        cornerRadius = CornerRadius(h * 0.028f, h * 0.028f),
        style = Stroke(2.2f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f))),
    )
    drawContext.canvas.nativeCanvas.drawText("OAKIE 3200'", w * 0.24f, h * 0.505f, makePaint(p.danger, w * 0.019f, Paint.Align.CENTER, bold = true, mono = true))

    // 25 NM MSA Circle on right
    val mcx = w * 0.82f
    val mcy = h * 0.34f
    val mr = w * 0.11f
    drawCircle(p.navBlue.copy(alpha = 0.08f), radius = mr, center = Offset(mcx, mcy))
    drawCircle(p.navBlue, radius = mr, center = Offset(mcx, mcy), style = Stroke(2f))
    drawLine(p.navBlue, Offset(mcx - mr, mcy), Offset(mcx + mr, mcy), strokeWidth = 1.5f)
    drawContext.canvas.nativeCanvas.drawText("MSA 25 NM", mcx, mcy - mr - 8f, makePaint(p.navBlue, w * 0.018f, Paint.Align.CENTER, bold = true, mono = true))
    drawContext.canvas.nativeCanvas.drawText("3400", mcx, mcy - mr * 0.3f, makePaint(p.ink, w * 0.024f, Paint.Align.CENTER, bold = true, mono = true))
    drawContext.canvas.nativeCanvas.drawText("4100", mcx, mcy + mr * 0.55f, makePaint(p.warn, w * 0.024f, Paint.Align.CENTER, bold = true, mono = true))

    // ---------- PROFILE VIEW ----------
    drawLine(p.ink, Offset(w * 0.06f, h * 0.77f), Offset(w * 0.94f, h * 0.77f), strokeWidth = 2f)
    val profPath = Path().apply {
        moveTo(w * 0.14f, h * 0.65f) // BIRCH 3500
        lineTo(w * 0.44f, h * 0.68f) // FIR 2800
        lineTo(w * 0.82f, h * 0.765f) // RW18
    }
    drawPath(profPath, p.navBlue, style = Stroke(3.5f))
    // LNAV floor + VDP [V]
    drawLine(p.muted, Offset(w * 0.44f, h * 0.725f), Offset(w * 0.82f, h * 0.725f), strokeWidth = 2f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f)))
    drawContext.canvas.nativeCanvas.drawText("BIRCH 3500'", w * 0.18f, h * 0.638f, makePaint(p.ink, w * 0.020f, Paint.Align.CENTER, bold = true, mono = true))
    drawContext.canvas.nativeCanvas.drawText("FIR 2800' · 5.2 NM", w * 0.44f, h * 0.665f, makePaint(p.ink, w * 0.020f, Paint.Align.CENTER, bold = true, mono = true))
    drawContext.canvas.nativeCanvas.drawText("V [1.4 NM]", w * 0.65f, h * 0.715f, makePaint(p.warn, w * 0.022f, Paint.Align.CENTER, bold = true, mono = true))
    drawContext.canvas.nativeCanvas.drawText("GP 3.00°", w * 0.63f, h * 0.758f, makePaint(p.accent, w * 0.019f, Paint.Align.CENTER, bold = true, mono = true))

    // Minimums table
    val tx = w * 0.08f
    drawContext.canvas.nativeCanvas.drawText("PROCEDURE             CAT A/B        CAT C         HAT", tx, h * 0.84f, makePaint(p.muted, w * 0.020f, Paint.Align.LEFT, bold = true, mono = true))
    drawLine(p.grid, Offset(tx, h * 0.852f), Offset(w * 0.92f, h * 0.852f), strokeWidth = 1.5f)
    drawContext.canvas.nativeCanvas.drawText("LPV DA                1340-½       1340-½        200'", tx, h * 0.883f, makePaint(p.accent, w * 0.021f, Paint.Align.LEFT, bold = true, mono = true))
    drawContext.canvas.nativeCanvas.drawText("LNAV/VNAV DA          1490-¾       1490-¾        350'", tx, h * 0.916f, makePaint(p.navBlue, w * 0.021f, Paint.Align.LEFT, bold = true, mono = true))
    drawContext.canvas.nativeCanvas.drawText("LNAV MDA              1580-1       1580-1        440'", tx, h * 0.948f, makePaint(p.ink, w * 0.021f, Paint.Align.LEFT, mono = true))
}

private fun DrawScope.drawVor36Plate(plate: ProcedurePlate, p: PlatePalette) {
    val w = size.width
    val h = size.height
    drawPlateFrame(plate, p, "VOR · 10 DME ARC", "S-36  NON-PREC")

    // VLY VOR on field
    val vx = w * 0.50f
    val vy = h * 0.30f
    drawCircle(p.navBlue, radius = 11f, center = Offset(vx, vy), style = Stroke(2.5f))
    drawCircle(p.navBlue, radius = 3.5f, center = Offset(vx, vy))
    drawContext.canvas.nativeCanvas.drawText("VLY 114.2 · RWY 36", vx, vy - 18f, makePaint(p.navBlue, w * 0.022f, Paint.Align.CENTER, bold = true, mono = true))

    // 10 DME Arc from R-270 (left) sweeping down to R-178 (bottom)
    val arcR = h * 0.25f
    drawArc(
        color = p.navBlue,
        startAngle = 90f,
        sweepAngle = 90f,
        useCenter = false,
        topLeft = Offset(vx - arcR, vy - arcR),
        size = Size(arcR * 2, arcR * 2),
        style = Stroke(3.5f),
    )
    drawContext.canvas.nativeCanvas.drawText("10 DME ARC (3200')", w * 0.21f, h * 0.43f, makePaint(p.navBlue, w * 0.021f, Paint.Align.CENTER, bold = true, mono = true))
    drawContext.canvas.nativeCanvas.drawText("LR-188", w * 0.39f, h * 0.56f, makePaint(p.warn, w * 0.020f, Paint.Align.CENTER, bold = true, mono = true))

    // Final Course 358° north from RIVER -> STONE -> VLY
    drawLine(p.ink, Offset(vx, vy + arcR), Offset(vx, vy), strokeWidth = 3.5f)
    // Holding-in-lieu-of-PT oval at RIVER
    drawRoundRect(
        color = p.accent,
        topLeft = Offset(vx + 6f, h * 0.50f),
        size = Size(w * 0.16f, h * 0.055f),
        cornerRadius = CornerRadius(h * 0.028f, h * 0.028f),
        style = Stroke(3f),
    )
    drawContext.canvas.nativeCanvas.drawText("RIVER (5.2 DME)", vx + w * 0.22f, h * 0.525f, makePaint(p.ink, w * 0.020f, Paint.Align.LEFT, bold = true))
    drawContext.canvas.nativeCanvas.drawText("HOLD 2400'", vx + w * 0.22f, h * 0.548f, makePaint(p.accent, w * 0.019f, Paint.Align.LEFT, bold = true, mono = true))

    // STONE step-down fix
    drawMalteseCross(Offset(vx, h * 0.415f), w * 0.011f, p.warn)
    drawContext.canvas.nativeCanvas.drawText("STONE 3.0 DME · 1800'", vx + 16f, h * 0.42f, makePaint(p.warn, w * 0.019f, Paint.Align.LEFT, bold = true, mono = true))

    // Profile view with step-downs
    drawLine(p.ink, Offset(w * 0.06f, h * 0.77f), Offset(w * 0.94f, h * 0.77f), strokeWidth = 2f)
    val step = Path().apply {
        moveTo(w * 0.12f, h * 0.65f)
        lineTo(w * 0.30f, h * 0.65f)
        lineTo(w * 0.30f, h * 0.695f)
        lineTo(w * 0.55f, h * 0.695f)
        lineTo(w * 0.55f, h * 0.735f)
        lineTo(w * 0.86f, h * 0.735f)
    }
    drawPath(step, p.navBlue, style = Stroke(3.5f))
    drawContext.canvas.nativeCanvas.drawText("ARC 3200'", w * 0.18f, h * 0.635f, makePaint(p.ink, w * 0.019f, Paint.Align.CENTER, bold = true, mono = true))
    drawContext.canvas.nativeCanvas.drawText("RIVER 2400'", w * 0.40f, h * 0.680f, makePaint(p.ink, w * 0.019f, Paint.Align.CENTER, bold = true, mono = true))
    drawContext.canvas.nativeCanvas.drawText("STONE 1800'", w * 0.62f, h * 0.720f, makePaint(p.warn, w * 0.019f, Paint.Align.CENTER, bold = true, mono = true))
    drawContext.canvas.nativeCanvas.drawText("MDA 1220'", w * 0.78f, h * 0.760f, makePaint(p.accent, w * 0.020f, Paint.Align.CENTER, bold = true, mono = true))

    // Timing Table (bottom-left) + Minimums (bottom-right)
    drawContext.canvas.nativeCanvas.drawText("FAF→MAP (5.2 NM)", w * 0.07f, h * 0.84f, makePaint(p.muted, w * 0.020f, Paint.Align.LEFT, bold = true, mono = true))
    drawContext.canvas.nativeCanvas.drawText("90 KT   3:28", w * 0.07f, h * 0.875f, makePaint(p.ink, w * 0.021f, Paint.Align.LEFT, mono = true))
    drawContext.canvas.nativeCanvas.drawText("120 KT  2:36", w * 0.07f, h * 0.910f, makePaint(p.navBlue, w * 0.021f, Paint.Align.LEFT, bold = true, mono = true))
    drawContext.canvas.nativeCanvas.drawText("150 KT  2:05", w * 0.07f, h * 0.945f, makePaint(p.ink, w * 0.021f, Paint.Align.LEFT, mono = true))

    drawLine(p.grid, Offset(w * 0.42f, h * 0.815f), Offset(w * 0.42f, h * 0.96f), strokeWidth = 1.5f)
    drawContext.canvas.nativeCanvas.drawText("MINIMUMS (CAT A/B/C)", w * 0.46f, h * 0.84f, makePaint(p.muted, w * 0.020f, Paint.Align.LEFT, bold = true, mono = true))
    drawContext.canvas.nativeCanvas.drawText("S-36        1220-1  (440')", w * 0.46f, h * 0.88f, makePaint(p.accent, w * 0.021f, Paint.Align.LEFT, bold = true, mono = true))
    drawContext.canvas.nativeCanvas.drawText("CIRCLING A/B 1320-1", w * 0.46f, h * 0.915f, makePaint(p.ink, w * 0.021f, Paint.Align.LEFT, mono = true))
    drawContext.canvas.nativeCanvas.drawText("CIRCLING C   1380-1½", w * 0.46f, h * 0.948f, makePaint(p.warn, w * 0.021f, Paint.Align.LEFT, bold = true, mono = true))
}

private fun DrawScope.drawSidValley2Plate(plate: ProcedurePlate, p: PlatePalette) {
    val w = size.width
    val h = size.height
    drawPlateFrame(plate, p, "SID · DEPARTURE", "300 ft/NM MIN")

    // Runway 36 at bottom-left of main area
    val rx = w * 0.24f
    val ry = h * 0.56f
    drawRect(p.ink, Offset(rx - 8f, ry - 18f), Size(16f, 36f))
    drawContext.canvas.nativeCanvas.drawText("KVAL RWY 36", rx, ry + 34f, makePaint(p.ink, w * 0.021f, Paint.Align.CENTER, bold = true, mono = true))

    // Initial climb 358° to 1200' -> Right turn 045° to PINEY
    val routePath = Path().apply {
        moveTo(rx, ry - 18f)
        lineTo(rx, h * 0.40f)
        lineTo(w * 0.56f, h * 0.40f)
    }
    drawPath(routePath, p.navBlue, style = Stroke(4f))
    drawContext.canvas.nativeCanvas.drawText("HDG 358° → 1200'", rx + 10f, h * 0.46f, makePaint(p.navBlue, w * 0.020f, Paint.Align.LEFT, bold = true, mono = true))
    drawContext.canvas.nativeCanvas.drawText("R 045° →", w * 0.40f, h * 0.382f, makePaint(p.navBlue, w * 0.021f, Paint.Align.CENTER, bold = true, mono = true))

    // Ridge obstacles
    drawContext.canvas.nativeCanvas.drawText("▲ 1,040' RIDGE", w * 0.14f, h * 0.30f, makePaint(p.warn, w * 0.020f, Paint.Align.LEFT, bold = true, mono = true))

    // PINEY fix with UNDERLINED 4000 (AT OR ABOVE)
    val px = w * 0.56f
    val py = h * 0.40f
    drawCircle(p.paper, radius = 9f, center = Offset(px, py))
    drawCircle(p.ink, radius = 9f, center = Offset(px, py), style = Stroke(3f))
    drawContext.canvas.nativeCanvas.drawText("PINEY", px, py + h * 0.042f, makePaint(p.ink, w * 0.024f, Paint.Align.CENTER, bold = true))
    drawContext.canvas.nativeCanvas.drawText("4000", px, py + h * 0.072f, makePaint(p.accent, w * 0.024f, Paint.Align.CENTER, bold = true, mono = true))
    drawLine(p.accent, Offset(px - 30f, py + h * 0.080f), Offset(px + 30f, py + h * 0.080f), strokeWidth = 3f)

    // Transitions to NORTH and EAST
    drawLine(p.accent, Offset(px, py), Offset(w * 0.56f, h * 0.24f), strokeWidth = 3f)
    drawLine(p.accent, Offset(px, py), Offset(w * 0.86f, h * 0.40f), strokeWidth = 3f)
    drawContext.canvas.nativeCanvas.drawText("NORTH (355° · 22 NM)", w * 0.56f, h * 0.225f, makePaint(p.accent, w * 0.020f, Paint.Align.CENTER, bold = true, mono = true))
    drawContext.canvas.nativeCanvas.drawText("EAST (085° · 28 NM)", w * 0.77f, h * 0.375f, makePaint(p.accent, w * 0.020f, Paint.Align.CENTER, bold = true, mono = true))

    // Narrative text block (middle panel)
    drawContext.canvas.nativeCanvas.drawText("DEPARTURE DESCRIPTION", w * 0.07f, h * 0.655f, makePaint(p.muted, w * 0.020f, Paint.Align.LEFT, bold = true, mono = true))
    drawContext.canvas.nativeCanvas.drawText("Climb heading 358° to 1,200' MSL, then turn right heading 045°", w * 0.07f, h * 0.695f, makePaint(p.ink, w * 0.022f, Paint.Align.LEFT))
    drawContext.canvas.nativeCanvas.drawText("direct PINEY. Cross PINEY AT OR ABOVE 4,000' MSL.", w * 0.07f, h * 0.728f, makePaint(p.ink, w * 0.022f, Paint.Align.LEFT))
    drawContext.canvas.nativeCanvas.drawText("Minimum climb: 300 ft/NM to 1,200' MSL (non-standard).", w * 0.07f, h * 0.765f, makePaint(p.warn, w * 0.022f, Paint.Align.LEFT, bold = true))

    // Climb rate conversion table (bottom)
    drawContext.canvas.nativeCanvas.drawText("CLIMB GRADIENT TABLE — 300 FT/NM REQUIRED", w * 0.08f, h * 0.842f, makePaint(p.muted, w * 0.020f, Paint.Align.LEFT, bold = true, mono = true))
    drawLine(p.grid, Offset(w * 0.08f, h * 0.855f), Offset(w * 0.92f, h * 0.855f), strokeWidth = 1.5f)
    drawContext.canvas.nativeCanvas.drawText("GROUNDSPEED      90 KT       120 KT       150 KT", w * 0.08f, h * 0.892f, makePaint(p.ink, w * 0.021f, Paint.Align.LEFT, bold = true, mono = true))
    drawContext.canvas.nativeCanvas.drawText("REQUIRED FPM    450 FPM     600 FPM      750 FPM", w * 0.08f, h * 0.935f, makePaint(p.navBlue, w * 0.021f, Paint.Align.LEFT, bold = true, mono = true))
}

private fun DrawScope.drawStarMetro3Plate(plate: ProcedurePlate, p: PlatePalette) {
    val w = size.width
    val h = size.height
    drawPlateFrame(plate, p, "STAR · ARRIVAL", "DESCEND VIA")

    // Transitions LAKE (0.14, 0.27) & RIDGE (0.14, 0.44) -> BLUFF (0.34, 0.36) -> CANAL (0.54, 0.48) -> METRO (0.76, 0.54)
    val lake = Offset(w * 0.14f, h * 0.27f)
    val ridge = Offset(w * 0.14f, h * 0.45f)
    val bluff = Offset(w * 0.34f, h * 0.36f)
    val canal = Offset(w * 0.55f, h * 0.46f)
    val metro = Offset(w * 0.77f, h * 0.52f)

    drawLine(p.navBlue, lake, bluff, strokeWidth = 3.5f)
    drawLine(p.navBlue, ridge, bluff, strokeWidth = 3.5f)
    drawLine(p.ink, bluff, canal, strokeWidth = 4f)
    drawLine(p.ink, canal, metro, strokeWidth = 4f)
    drawLine(p.danger, metro, Offset(w * 0.92f, h * 0.55f), strokeWidth = 3f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 6f)))

    listOf(lake to "LAKE", ridge to "RIDGE").forEach { (pt, lbl) ->
        drawCircle(p.paper, radius = 8f, center = pt)
        drawCircle(p.navBlue, radius = 8f, center = pt, style = Stroke(2.5f))
        drawContext.canvas.nativeCanvas.drawText(lbl, pt.x, pt.y - 14f, makePaint(p.navBlue, w * 0.021f, Paint.Align.CENTER, bold = true, mono = true))
    }

    // BLUFF
    drawCircle(p.paper, radius = 8f, center = bluff)
    drawCircle(p.ink, radius = 8f, center = bluff, style = Stroke(2.5f))
    drawContext.canvas.nativeCanvas.drawText("BLUFF", bluff.x, bluff.y - 18f, makePaint(p.ink, w * 0.022f, Paint.Align.CENTER, bold = true))
    drawContext.canvas.nativeCanvas.drawText("EXPECT FL180", bluff.x, bluff.y + 28f, makePaint(p.muted, w * 0.019f, Paint.Align.CENTER, mono = true))

    // CANAL: MANDATORY AT 11000 (lines ABOVE AND BELOW)
    drawCircle(p.paper, radius = 8f, center = canal)
    drawCircle(p.ink, radius = 8f, center = canal, style = Stroke(2.5f))
    drawContext.canvas.nativeCanvas.drawText("CANAL", canal.x, canal.y - 34f, makePaint(p.ink, w * 0.022f, Paint.Align.CENTER, bold = true))
    drawLine(p.danger, Offset(canal.x - 36f, canal.y - 28f), Offset(canal.x + 36f, canal.y - 28f), strokeWidth = 2.8f)
    drawContext.canvas.nativeCanvas.drawText("11000", canal.x, canal.y - 11f, makePaint(p.danger, w * 0.022f, Paint.Align.CENTER, bold = true, mono = true))
    drawLine(p.danger, Offset(canal.x - 36f, canal.y - 4f), Offset(canal.x + 36f, canal.y - 4f), strokeWidth = 2.8f)

    // METRO: AT OR BELOW 8000 (line ABOVE ONLY) + 210 KT
    drawCircle(p.paper, radius = 8f, center = metro)
    drawCircle(p.ink, radius = 8f, center = metro, style = Stroke(2.5f))
    drawContext.canvas.nativeCanvas.drawText("METRO", metro.x, metro.y - 42f, makePaint(p.ink, w * 0.022f, Paint.Align.CENTER, bold = true))
    drawLine(p.warn, Offset(metro.x - 34f, metro.y - 36f), Offset(metro.x + 34f, metro.y - 36f), strokeWidth = 2.8f)
    drawContext.canvas.nativeCanvas.drawText("8000", metro.x, metro.y - 16f, makePaint(p.warn, w * 0.022f, Paint.Align.CENTER, bold = true, mono = true))
    drawContext.canvas.nativeCanvas.drawText("210 KT MAX", metro.x, metro.y + 30f, makePaint(p.accent, w * 0.020f, Paint.Align.CENTER, bold = true, mono = true))

    // Altitude & Speed rules legend (middle band)
    drawContext.canvas.nativeCanvas.drawText("ALTITUDE CONSTRAINTS LEGEND", w * 0.07f, h * 0.655f, makePaint(p.muted, w * 0.020f, Paint.Align.LEFT, bold = true, mono = true))
    drawContext.canvas.nativeCanvas.drawText("Line BELOW (4000̲) → AT OR ABOVE     Line ABOVE (8000̅) → AT OR BELOW", w * 0.07f, h * 0.700f, makePaint(p.ink, w * 0.020f, Paint.Align.LEFT, mono = true))
    drawContext.canvas.nativeCanvas.drawText("Lines ABOVE + BELOW (11000) → CROSS EXACTLY AT 11,000' MSL", w * 0.07f, h * 0.738f, makePaint(p.danger, w * 0.020f, Paint.Align.LEFT, bold = true, mono = true))
    drawContext.canvas.nativeCanvas.drawText("Max 250 KIAS below 10,000' MSL (§91.117) · 210 KIAS at METRO", w * 0.07f, h * 0.774f, makePaint(p.accent, w * 0.020f, Paint.Align.LEFT, bold = true, mono = true))

    // Bottom Arrival Routing Notes
    drawContext.canvas.nativeCanvas.drawText("AFTER METRO — EXPECT RADAR VECTORS", w * 0.08f, h * 0.848f, makePaint(p.navBlue, w * 0.021f, Paint.Align.LEFT, bold = true, mono = true))
    drawContext.canvas.nativeCanvas.drawText("Landing West: Vectors to ILS RWY 27R / 27L", w * 0.08f, h * 0.892f, makePaint(p.ink, w * 0.021f, Paint.Align.LEFT))
    drawContext.canvas.nativeCanvas.drawText("Landing East: Vectors to ILS RWY 09L / 09R", w * 0.08f, h * 0.928f, makePaint(p.ink, w * 0.021f, Paint.Align.LEFT))
}
