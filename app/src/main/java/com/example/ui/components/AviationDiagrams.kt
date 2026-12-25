package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Radar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.seed.DiagramType
import com.example.ui.theme.CautionAmber
import com.example.ui.theme.GlideslopeCoral
import com.example.ui.theme.IfrEmerald
import com.example.ui.theme.IfrTheme
import com.example.ui.theme.PfdCyan
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun AviationDiagramCard(
    diagramType: String,
    modifier: Modifier = Modifier,
) {
    if (diagramType.isBlank()) return

    val ext = IfrTheme.colors
    val label = when (diagramType) {
        DiagramType.HOLDING_ENTRY -> "HOLDING ENTRY SECTORS · R-090° RIGHT TURNS"
        DiagramType.VOR_CDI -> "VOR CDI · OBS 360° · FROM · 2 DOTS LEFT"
        DiagramType.ILS_GLIDESLOPE -> "ILS APPROACH · LOCALIZER & GLIDESLOPE"
        DiagramType.PITOT_STATIC -> "PITOT-STATIC SYSTEM SCHEMATIC"
        DiagramType.COMPASS_ERRORS -> "MAGNETIC COMPASS · ANDS / UNOS"
        DiagramType.CRUISE_ALTITUDES -> "IFR CRUISE ALTITUDES · §91.179"
        else -> return
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(ext.diagramCanvas)
            .border(1.dp, ext.diagramGrid, RoundedCornerShape(16.dp))
            .padding(12.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.Radar,
                contentDescription = null,
                tint = PfdCyan,
                modifier = Modifier.size(14.dp),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = PfdCyan,
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(172.dp),
        ) {
            when (diagramType) {
                DiagramType.HOLDING_ENTRY -> HoldingEntryDiagram()
                DiagramType.VOR_CDI -> VorCdiDiagram()
                DiagramType.ILS_GLIDESLOPE -> IlsGlideslopeDiagram()
                DiagramType.PITOT_STATIC -> PitotStaticDiagram()
                DiagramType.COMPASS_ERRORS -> CompassErrorsDiagram()
                DiagramType.CRUISE_ALTITUDES -> CruiseAltitudeDiagram()
            }
        }
    }
}

private fun android.graphics.Paint.configureLabel(
    colorInt: Int,
    sizePx: Float,
    align: android.graphics.Paint.Align = android.graphics.Paint.Align.CENTER,
) {
    color = colorInt
    textSize = sizePx
    textAlign = align
    isAntiAlias = true
    isFakeBoldText = true
}

@Composable
private fun HoldingEntryDiagram() {
    val grid = IfrTheme.colors.diagramGrid
    val textCol = android.graphics.Color.parseColor("#EAF1FB")
    val cyanInt = android.graphics.Color.parseColor("#38BDF8")
    val amberInt = android.graphics.Color.parseColor("#F59E0B")
    val greenInt = android.graphics.Color.parseColor("#10B981")

    Canvas(modifier = Modifier.fillMaxWidth().height(172.dp)) {
        val cx = size.width * 0.44f
        val cy = size.height * 0.56f
        val r = minOf(size.width * 0.25f, size.height * 0.40f)

        // Sector wedges for standard right-hand hold inbound 270° (fix centered, east/outbound right, oval north).
        // Canvas 0° = East (3 o'clock), clockwise. Wedges show where aircraft arrives FROM toward the fix:
        // arrivalCanvasAngle = (heading + 180) - 90 = heading + 90.
        // Teardrop (heading 020–090 -> arriving from SW/W): lower-left 70° sector (110°..180°)
        drawArc(
            color = CautionAmber.copy(alpha = 0.22f),
            startAngle = 110f,
            sweepAngle = 70f,
            useCenter = true,
            topLeft = Offset(cx - r, cy - r),
            size = Size(r * 2, r * 2),
        )
        // Parallel (heading 090–200 -> arriving from W/NW/NNE): upper-left 110° sector (180°..290°)
        drawArc(
            color = PfdCyan.copy(alpha = 0.20f),
            startAngle = 180f,
            sweepAngle = 110f,
            useCenter = true,
            topLeft = Offset(cx - r, cy - r),
            size = Size(r * 2, r * 2),
        )
        // Direct (heading 200–020 -> arriving from NNE/E/SSW): right 180° sector (-70°..110°)
        drawArc(
            color = IfrEmerald.copy(alpha = 0.16f),
            startAngle = -70f,
            sweepAngle = 180f,
            useCenter = true,
            topLeft = Offset(cx - r, cy - r),
            size = Size(r * 2, r * 2),
        )

        drawCircle(color = grid, radius = r, center = Offset(cx, cy), style = Stroke(width = 3f))

        // Holding racetrack oval (North of inbound line, right turns)
        val trackW = r * 1.15f
        val trackH = r * 0.62f
        drawRoundRect(
            color = PfdCyan,
            topLeft = Offset(cx, cy - trackH),
            size = Size(trackW, trackH),
            cornerRadius = CornerRadius(trackH / 2f, trackH / 2f),
            style = Stroke(width = 4f),
        )

        // Divider lines
        val rad290 = (-70.0) * PI / 180.0
        drawLine(
            color = grid,
            start = Offset(cx, cy),
            end = Offset(cx + (r * cos(rad290)).toFloat(), cy + (r * sin(rad290)).toFloat()),
            strokeWidth = 2.5f,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f)),
        )
        val rad110 = 110.0 * PI / 180.0
        drawLine(
            color = grid,
            start = Offset(cx, cy),
            end = Offset(cx + (r * cos(rad110)).toFloat(), cy + (r * sin(rad110)).toFloat()),
            strokeWidth = 2.5f,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f)),
        )
        drawLine(
            color = grid,
            start = Offset(cx, cy),
            end = Offset(cx - r, cy),
            strokeWidth = 2.5f,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f)),
        )
        // Fix dot
        drawCircle(color = Color.White, radius = 7f, center = Offset(cx, cy))
        drawCircle(color = PfdCyan, radius = 4f, center = Offset(cx, cy))

        // Inbound arrow chevron pointing West (left) on bottom leg
        val ax = cx + trackW * 0.55f
        val arrowPath = Path().apply {
            moveTo(ax - 10f, cy)
            lineTo(ax + 6f, cy - 8f)
            lineTo(ax + 6f, cy + 8f)
            close()
        }
        drawPath(arrowPath, color = PfdCyan)

        // Legend on the right side
        val paint = android.graphics.Paint()
        val lx = size.width * 0.72f
        paint.configureLabel(textCol, 28f, android.graphics.Paint.Align.CENTER)
        drawContext.canvas.nativeCanvas.drawText("FIX", cx - 18f, cy + 28f, paint)
        paint.configureLabel(cyanInt, 24f, android.graphics.Paint.Align.CENTER)
        drawContext.canvas.nativeCanvas.drawText("← 270° IN", cx + trackW * 0.55f, cy + 26f, paint)
        drawContext.canvas.nativeCanvas.drawText("090° OUT →", cx + trackW * 0.55f, cy - trackH - 10f, paint)

        paint.configureLabel(amberInt, 26f, android.graphics.Paint.Align.LEFT)
        drawContext.canvas.nativeCanvas.drawText("● Teardrop (70°)", lx - 24f, size.height * 0.24f, paint)
        paint.configureLabel(textCol, 22f, android.graphics.Paint.Align.LEFT)
        drawContext.canvas.nativeCanvas.drawText("   Hdg 020°–090°", lx - 24f, size.height * 0.36f, paint)

        paint.configureLabel(cyanInt, 26f, android.graphics.Paint.Align.LEFT)
        drawContext.canvas.nativeCanvas.drawText("● Parallel (110°)", lx - 24f, size.height * 0.52f, paint)
        paint.configureLabel(textCol, 22f, android.graphics.Paint.Align.LEFT)
        drawContext.canvas.nativeCanvas.drawText("   Hdg 090°–200°", lx - 24f, size.height * 0.64f, paint)

        paint.configureLabel(greenInt, 26f, android.graphics.Paint.Align.LEFT)
        drawContext.canvas.nativeCanvas.drawText("● Direct (180°)", lx - 24f, size.height * 0.80f, paint)
        paint.configureLabel(textCol, 22f, android.graphics.Paint.Align.LEFT)
        drawContext.canvas.nativeCanvas.drawText("   Hdg 200°–020°", lx - 24f, size.height * 0.92f, paint)
    }
}

@Composable
private fun VorCdiDiagram() {
    val grid = IfrTheme.colors.diagramGrid
    val whiteInt = android.graphics.Color.parseColor("#EAF1FB")
    val cyanInt = android.graphics.Color.parseColor("#38BDF8")
    val amberInt = android.graphics.Color.parseColor("#F59E0B")

    Canvas(modifier = Modifier.fillMaxWidth().height(172.dp)) {
        val cx = size.width * 0.34f
        val cy = size.height * 0.5f
        val r = minOf(size.width * 0.28f, size.height * 0.44f)

        // Outer compass bezel
        drawCircle(color = Color(0xFF142238), radius = r, center = Offset(cx, cy))
        drawCircle(color = grid, radius = r, center = Offset(cx, cy), style = Stroke(width = 4f))

        // Tick marks every 30°
        for (deg in 0 until 360 step 30) {
            val rad = (deg - 90) * PI / 180.0
            val inner = if (deg % 90 == 0) r * 0.80f else r * 0.87f
            drawLine(
                color = if (deg == 0) PfdCyan else grid,
                start = Offset(cx + (inner * cos(rad)).toFloat(), cy + (inner * sin(rad)).toFloat()),
                end = Offset(cx + (r * 0.96f * cos(rad)).toFloat(), cy + (r * 0.96f * sin(rad)).toFloat()),
                strokeWidth = if (deg % 90 == 0) 4f else 2f,
            )
        }

        // 5-dot CDI scale (2° per dot)
        val dotSpacing = r * 0.14f
        for (i in -4..4) {
            if (i == 0) {
                drawCircle(color = Color.White, radius = 9f, center = Offset(cx, cy), style = Stroke(3f))
            } else if (i % 2 == 0 || i == -1 || i == 1 || i == -3 || i == 3) {
                if (i == -4 || i == -2 || i == 2 || i == 4) {
                    drawCircle(color = Color(0xFF94A3B8), radius = 4f, center = Offset(cx + i * dotSpacing, cy))
                }
            }
        }
        // Extra dots so 5 each side feel crisp
        for (i in listOf(-5, -3, -1, 1, 3, 5)) {
            drawCircle(color = Color(0xFF64748B), radius = 2.5f, center = Offset(cx + i * (dotSpacing * 0.5f), cy))
        }

        // CDI Needle deflected 2 dots LEFT
        val needleX = cx - dotSpacing * 2f
        drawLine(
            color = CautionAmber,
            start = Offset(needleX, cy - r * 0.58f),
            end = Offset(needleX, cy + r * 0.58f),
            strokeWidth = 6f,
            cap = StrokeCap.Round,
        )

        // FROM flag triangle pointing DOWN
        val fromPath = Path().apply {
            moveTo(cx + r * 0.28f - 10f, cy + r * 0.14f)
            lineTo(cx + r * 0.28f + 10f, cy + r * 0.14f)
            lineTo(cx + r * 0.28f, cy + r * 0.30f)
            close()
        }
        drawPath(fromPath, color = PfdCyan)

        val paint = android.graphics.Paint()
        paint.configureLabel(cyanInt, 26f, android.graphics.Paint.Align.CENTER)
        drawContext.canvas.nativeCanvas.drawText("360°", cx, cy - r - 6f + 26f, paint)
        paint.configureLabel(cyanInt, 20f, android.graphics.Paint.Align.CENTER)
        drawContext.canvas.nativeCanvas.drawText("FROM", cx + r * 0.28f, cy + r * 0.44f, paint)

        // Explanatory text on right
        val rx = size.width * 0.62f
        paint.configureLabel(whiteInt, 26f, android.graphics.Paint.Align.LEFT)
        drawContext.canvas.nativeCanvas.drawText("OBS = 360° (N)", rx, size.height * 0.28f, paint)
        paint.configureLabel(amberInt, 25f, android.graphics.Paint.Align.LEFT)
        drawContext.canvas.nativeCanvas.drawText("Needle: 2 dots LEFT", rx, size.height * 0.46f, paint)
        paint.configureLabel(whiteInt, 23f, android.graphics.Paint.Align.LEFT)
        drawContext.canvas.nativeCanvas.drawText("• 2° / dot = 4° off course", rx, size.height * 0.63f, paint)
        paint.configureLabel(cyanInt, 23f, android.graphics.Paint.Align.LEFT)
        drawContext.canvas.nativeCanvas.drawText("• Full scale: ±10° VOR", rx, size.height * 0.78f, paint)
    }
}

@Composable
private fun IlsGlideslopeDiagram() {
    val grid = IfrTheme.colors.diagramGrid
    val whiteInt = android.graphics.Color.parseColor("#EAF1FB")
    val cyanInt = android.graphics.Color.parseColor("#38BDF8")
    val coralInt = android.graphics.Color.parseColor("#FB7185")

    Canvas(modifier = Modifier.fillMaxWidth().height(172.dp)) {
        val cx = size.width * 0.34f
        val cy = size.height * 0.50f
        val boxW = size.width * 0.42f
        val boxH = size.height * 0.80f

        // PFD Horizon box
        drawRoundRect(
            color = Color(0xFF0E2B4B),
            topLeft = Offset(cx - boxW / 2, cy - boxH / 2),
            size = Size(boxW, boxH / 2),
            cornerRadius = CornerRadius(14f, 14f),
        )
        drawRoundRect(
            color = Color(0xFF3E2B1E),
            topLeft = Offset(cx - boxW / 2, cy),
            size = Size(boxW, boxH / 2),
            cornerRadius = CornerRadius(14f, 14f),
        )
        drawLine(Color.White, Offset(cx - boxW / 2, cy), Offset(cx + boxW / 2, cy), strokeWidth = 3f)
        drawRoundRect(
            color = grid,
            topLeft = Offset(cx - boxW / 2, cy - boxH / 2),
            size = Size(boxW, boxH),
            cornerRadius = CornerRadius(14f, 14f),
            style = Stroke(3f),
        )

        // Aircraft symbol
        drawLine(CautionAmber, Offset(cx - 32f, cy), Offset(cx - 10f, cy), strokeWidth = 5f)
        drawLine(CautionAmber, Offset(cx + 10f, cy), Offset(cx + 32f, cy), strokeWidth = 5f)
        drawCircle(CautionAmber, radius = 4f, center = Offset(cx, cy))

        // Vertical Glideslope deviation scale on right inside box
        val gsX = cx + boxW * 0.37f
        for (i in -2..2) {
            val y = cy + i * 24f
            if (i == 0) {
                drawLine(Color.White, Offset(gsX - 8f, y), Offset(gsX + 8f, y), strokeWidth = 3f)
            } else {
                drawCircle(Color.White.copy(alpha = 0.7f), radius = 4f, center = Offset(gsX, y), style = Stroke(2f))
            }
        }
        // Glideslope DIAMOND below center -> You are HIGH
        val dy = cy + 28f
        val diamond = Path().apply {
            moveTo(gsX, dy - 10f)
            lineTo(gsX + 10f, dy)
            lineTo(gsX, dy + 10f)
            lineTo(gsX - 10f, dy)
            close()
        }
        drawPath(diamond, color = IfrEmerald)

        // Localizer scale on bottom centered
        val locY = cy + boxH * 0.36f
        for (i in -2..2) {
            val x = cx + i * 22f
            if (i == 0) {
                drawLine(Color.White, Offset(x, locY - 7f), Offset(x, locY + 7f), strokeWidth = 3f)
            } else {
                drawCircle(Color.White.copy(alpha = 0.7f), radius = 3.5f, center = Offset(x, locY), style = Stroke(2f))
            }
        }
        val locDiamond = Path().apply {
            moveTo(cx, locY - 8f)
            lineTo(cx + 8f, locY)
            lineTo(cx, locY + 8f)
            lineTo(cx - 8f, locY)
            close()
        }
        drawPath(locDiamond, color = PfdCyan)

        // Text readout on right
        val rx = size.width * 0.60f
        val paint = android.graphics.Paint()
        paint.configureLabel(whiteInt, 25f, android.graphics.Paint.Align.LEFT)
        drawContext.canvas.nativeCanvas.drawText("GS Diamond LOW", rx, size.height * 0.30f, paint)
        paint.configureLabel(coralInt, 24f, android.graphics.Paint.Align.LEFT)
        drawContext.canvas.nativeCanvas.drawText("→ Aircraft is HIGH", rx, size.height * 0.47f, paint)
        paint.configureLabel(cyanInt, 23f, android.graphics.Paint.Align.LEFT)
        drawContext.canvas.nativeCanvas.drawText("• Fly DOWN toward bug", rx, size.height * 0.64f, paint)
        paint.configureLabel(whiteInt, 22f, android.graphics.Paint.Align.LEFT)
        drawContext.canvas.nativeCanvas.drawText("• 3.0° GS ≈ GS × 5 fpm", rx, size.height * 0.80f, paint)
    }
}

@Composable
private fun PitotStaticDiagram() {
    val grid = IfrTheme.colors.diagramGrid
    val whiteInt = android.graphics.Color.parseColor("#EAF1FB")
    val cyanInt = android.graphics.Color.parseColor("#38BDF8")
    val amberInt = android.graphics.Color.parseColor("#F59E0B")
    val coralInt = android.graphics.Color.parseColor("#FB7185")

    Canvas(modifier = Modifier.fillMaxWidth().height(172.dp)) {
        val w = size.width
        val h = size.height

        // Pitot tube box
        drawRoundRect(
            color = PfdCyan.copy(alpha = 0.16f),
            topLeft = Offset(16f, h * 0.16f),
            size = Size(w * 0.25f, h * 0.26f),
            cornerRadius = CornerRadius(12f, 12f),
        )
        drawRoundRect(
            color = PfdCyan,
            topLeft = Offset(16f, h * 0.16f),
            size = Size(w * 0.25f, h * 0.26f),
            cornerRadius = CornerRadius(12f, 12f),
            style = Stroke(2.5f),
        )

        // Static port box
        drawRoundRect(
            color = CautionAmber.copy(alpha = 0.16f),
            topLeft = Offset(16f, h * 0.58f),
            size = Size(w * 0.25f, h * 0.26f),
            cornerRadius = CornerRadius(12f, 12f),
        )
        drawRoundRect(
            color = CautionAmber,
            topLeft = Offset(16f, h * 0.58f),
            size = Size(w * 0.25f, h * 0.26f),
            cornerRadius = CornerRadius(12f, 12f),
            style = Stroke(2.5f),
        )

        // Instrument boxes on right
        val ix = w * 0.56f
        val iw = w * 0.40f
        val ih = h * 0.23f
        val ys = listOf(h * 0.08f, h * 0.39f, h * 0.70f)
        ys.forEach { y ->
            drawRoundRect(
                color = Color(0xFF16243B),
                topLeft = Offset(ix, y),
                size = Size(iw, ih),
                cornerRadius = CornerRadius(12f, 12f),
            )
            drawRoundRect(
                color = grid,
                topLeft = Offset(ix, y),
                size = Size(iw, ih),
                cornerRadius = CornerRadius(12f, 12f),
                style = Stroke(2f),
            )
        }

        // Pitot -> ASI (top)
        drawLine(PfdCyan, Offset(16f + w * 0.25f, h * 0.29f), Offset(ix, ys[0] + ih / 2), strokeWidth = 4f)
        // Static -> ASI, Altimeter, VSI
        val sx = 16f + w * 0.25f
        val sy = h * 0.71f
        val busX = w * 0.44f
        drawLine(CautionAmber, Offset(sx, sy), Offset(busX, sy), strokeWidth = 4f)
        drawLine(CautionAmber, Offset(busX, ys[0] + ih * 0.7f), Offset(busX, ys[2] + ih / 2), strokeWidth = 4f)
        drawLine(CautionAmber, Offset(busX, ys[0] + ih * 0.7f), Offset(ix, ys[0] + ih * 0.7f), strokeWidth = 3f)
        drawLine(CautionAmber, Offset(busX, ys[1] + ih / 2), Offset(ix, ys[1] + ih / 2), strokeWidth = 3f)
        drawLine(CautionAmber, Offset(busX, ys[2] + ih / 2), Offset(ix, ys[2] + ih / 2), strokeWidth = 3f)

        val paint = android.graphics.Paint()
        paint.configureLabel(cyanInt, 24f, android.graphics.Paint.Align.CENTER)
        drawContext.canvas.nativeCanvas.drawText("PITOT + DRAIN", 16f + w * 0.125f, h * 0.31f, paint)
        paint.configureLabel(amberInt, 24f, android.graphics.Paint.Align.CENTER)
        drawContext.canvas.nativeCanvas.drawText("STATIC PORT", 16f + w * 0.125f, h * 0.73f, paint)

        paint.configureLabel(whiteInt, 25f, android.graphics.Paint.Align.CENTER)
        drawContext.canvas.nativeCanvas.drawText("AIRSPEED (ASI)", ix + iw / 2, ys[0] + ih * 0.62f, paint)
        drawContext.canvas.nativeCanvas.drawText("ALTIMETER", ix + iw / 2, ys[1] + ih * 0.62f, paint)
        drawContext.canvas.nativeCanvas.drawText("VSI", ix + iw / 2, ys[2] + ih * 0.62f, paint)

        paint.configureLabel(coralInt, 19f, android.graphics.Paint.Align.CENTER)
        drawContext.canvas.nativeCanvas.drawText("RAM + STATIC", w * 0.43f, h * 0.14f, paint)
    }
}

@Composable
private fun CompassErrorsDiagram() {
    val grid = IfrTheme.colors.diagramGrid
    val whiteInt = android.graphics.Color.parseColor("#EAF1FB")
    val cyanInt = android.graphics.Color.parseColor("#38BDF8")
    val amberInt = android.graphics.Color.parseColor("#F59E0B")
    val greenInt = android.graphics.Color.parseColor("#10B981")

    Canvas(modifier = Modifier.fillMaxWidth().height(172.dp)) {
        val cx = size.width * 0.32f
        val cy = size.height * 0.50f
        val r = minOf(size.width * 0.25f, size.height * 0.42f)

        drawCircle(color = Color(0xFF142238), radius = r, center = Offset(cx, cy))
        drawCircle(color = grid, radius = r, center = Offset(cx, cy), style = Stroke(3.5f))

        // North lag arc
        drawArc(
            color = CautionAmber,
            startAngle = -118f,
            sweepAngle = 56f,
            useCenter = false,
            topLeft = Offset(cx - r * 0.85f, cy - r * 0.85f),
            size = Size(r * 1.7f, r * 1.7f),
            style = Stroke(width = 6f, cap = StrokeCap.Round),
        )
        // South lead arc
        drawArc(
            color = IfrEmerald,
            startAngle = 62f,
            sweepAngle = 56f,
            useCenter = false,
            topLeft = Offset(cx - r * 0.85f, cy - r * 0.85f),
            size = Size(r * 1.7f, r * 1.7f),
            style = Stroke(width = 6f, cap = StrokeCap.Round),
        )

        val paint = android.graphics.Paint()
        paint.configureLabel(amberInt, 28f, android.graphics.Paint.Align.CENTER)
        drawContext.canvas.nativeCanvas.drawText("N", cx, cy - r * 0.52f, paint)
        paint.configureLabel(greenInt, 28f, android.graphics.Paint.Align.CENTER)
        drawContext.canvas.nativeCanvas.drawText("S", cx, cy + r * 0.66f, paint)
        paint.configureLabel(cyanInt, 26f, android.graphics.Paint.Align.CENTER)
        drawContext.canvas.nativeCanvas.drawText("W", cx - r * 0.64f, cy + 10f, paint)
        drawContext.canvas.nativeCanvas.drawText("E", cx + r * 0.64f, cy + 10f, paint)

        val rx = size.width * 0.58f
        paint.configureLabel(cyanInt, 26f, android.graphics.Paint.Align.LEFT)
        drawContext.canvas.nativeCanvas.drawText("ANDS (E / W hdgs)", rx, size.height * 0.28f, paint)
        paint.configureLabel(whiteInt, 22f, android.graphics.Paint.Align.LEFT)
        drawContext.canvas.nativeCanvas.drawText("Accelerate → North", rx, size.height * 0.42f, paint)
        drawContext.canvas.nativeCanvas.drawText("Decelerate → South", rx, size.height * 0.54f, paint)

        paint.configureLabel(amberInt, 26f, android.graphics.Paint.Align.LEFT)
        drawContext.canvas.nativeCanvas.drawText("UNOS (N / S turns)", rx, size.height * 0.72f, paint)
        paint.configureLabel(whiteInt, 22f, android.graphics.Paint.Align.LEFT)
        drawContext.canvas.nativeCanvas.drawText("Undershoot N · Overshoot S", rx, size.height * 0.86f, paint)
    }
}

@Composable
private fun CruiseAltitudeDiagram() {
    val whiteInt = android.graphics.Color.parseColor("#EAF1FB")
    val cyanInt = android.graphics.Color.parseColor("#38BDF8")
    val greenInt = android.graphics.Color.parseColor("#10B981")

    Canvas(modifier = Modifier.fillMaxWidth().height(172.dp)) {
        val cx = size.width * 0.50f
        val cy = size.height * 0.52f
        val r = minOf(size.width * 0.34f, size.height * 0.42f)

        // West semicircle (180–359°) left half -> EVEN
        drawArc(
            color = PfdCyan.copy(alpha = 0.22f),
            startAngle = 90f,
            sweepAngle = 180f,
            useCenter = true,
            topLeft = Offset(cx - r, cy - r),
            size = Size(r * 2, r * 2),
        )
        // East semicircle (000–179°) right half -> ODD
        drawArc(
            color = IfrEmerald.copy(alpha = 0.22f),
            startAngle = -90f,
            sweepAngle = 180f,
            useCenter = true,
            topLeft = Offset(cx - r, cy - r),
            size = Size(r * 2, r * 2),
        )

        drawLine(Color.White.copy(alpha = 0.7f), Offset(cx, cy - r - 8f), Offset(cx, cy + r + 8f), strokeWidth = 3f)

        val paint = android.graphics.Paint()
        paint.configureLabel(whiteInt, 24f, android.graphics.Paint.Align.CENTER)
        drawContext.canvas.nativeCanvas.drawText("360°", cx, cy - r - 12f, paint)
        drawContext.canvas.nativeCanvas.drawText("180°", cx, cy + r + 24f, paint)

        paint.configureLabel(cyanInt, 28f, android.graphics.Paint.Align.CENTER)
        drawContext.canvas.nativeCanvas.drawText("EVEN", cx - r * 0.50f, cy - 10f, paint)
        paint.configureLabel(whiteInt, 21f, android.graphics.Paint.Align.CENTER)
        drawContext.canvas.nativeCanvas.drawText("4k · 6k · 8k", cx - r * 0.50f, cy + 20f, paint)
        drawContext.canvas.nativeCanvas.drawText("180°–359°", cx - r * 0.50f, cy + 44f, paint)

        paint.configureLabel(greenInt, 28f, android.graphics.Paint.Align.CENTER)
        drawContext.canvas.nativeCanvas.drawText("ODD", cx + r * 0.50f, cy - 10f, paint)
        paint.configureLabel(whiteInt, 21f, android.graphics.Paint.Align.CENTER)
        drawContext.canvas.nativeCanvas.drawText("3k · 5k · 7k", cx + r * 0.50f, cy + 20f, paint)
        drawContext.canvas.nativeCanvas.drawText("000°–179°", cx + r * 0.50f, cy + 44f, paint)
    }
}
