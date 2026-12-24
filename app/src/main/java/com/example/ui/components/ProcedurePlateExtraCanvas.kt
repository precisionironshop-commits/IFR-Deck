package com.example.ui.components

import android.graphics.Paint
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import com.example.data.seed.ProcedurePlate

internal fun DrawScope.drawLocBc09Plate(plate: ProcedurePlate, p: PlatePalette) {
    val w = size.width
    val h = size.height
    drawPlateFrame(plate, p, "LOC BC · NO GS", "REV SENSING")

    // Runway 09 on right side of plan view
    drawRect(p.ink, Offset(w * 0.68f, h * 0.412f), Size(w * 0.13f, h * 0.016f))
    drawContext.canvas.nativeCanvas.drawText("RW09", w * 0.745f, h * 0.395f, makePaint(p.ink, w * 0.022f, Paint.Align.CENTER, bold = true, mono = true))
    drawContext.canvas.nativeCanvas.drawText("TDZE 420'", w * 0.745f, h * 0.452f, makePaint(p.muted, w * 0.019f, Paint.Align.CENTER, mono = true))

    // Back-course localizer feather extending West
    val feather = Path().apply {
        moveTo(w * 0.68f, h * 0.42f)
        lineTo(w * 0.12f, h * 0.392f)
        lineTo(w * 0.12f, h * 0.448f)
        close()
    }
    drawPath(feather, p.warn.copy(alpha = 0.18f))
    drawPath(feather, p.warn, style = Stroke(2f))
    drawLine(p.ink, Offset(w * 0.12f, h * 0.42f), Offset(w * 0.68f, h * 0.42f), strokeWidth = 3f)
    drawContext.canvas.nativeCanvas.drawText("090° →", w * 0.56f, h * 0.402f, makePaint(p.navBlue, w * 0.023f, Paint.Align.CENTER, bold = true, mono = true))

    // ECHO (FAF) & ALPHA step-down
    drawMalteseCross(Offset(w * 0.32f, h * 0.42f), w * 0.012f, p.ink)
    drawContext.canvas.nativeCanvas.drawText("ECHO (FAF)", w * 0.32f, h * 0.380f, makePaint(p.ink, w * 0.022f, Paint.Align.CENTER, bold = true))
    drawContext.canvas.nativeCanvas.drawText("5.4 NM · 2400", w * 0.32f, h * 0.466f, makePaint(p.muted, w * 0.019f, Paint.Align.CENTER, mono = true))

    drawMalteseCross(Offset(w * 0.50f, h * 0.42f), w * 0.010f, p.warn)
    drawContext.canvas.nativeCanvas.drawText("ALPHA (2.6)", w * 0.50f, h * 0.466f, makePaint(p.warn, w * 0.019f, Paint.Align.CENTER, bold = true, mono = true))

    // Reverse sensing warning banner
    drawRoundRect(
        color = p.danger.copy(alpha = 0.12f),
        topLeft = Offset(w * 0.12f, h * 0.25f),
        size = Size(w * 0.52f, h * 0.055f),
        cornerRadius = CornerRadius(10f, 10f),
    )
    drawContext.canvas.nativeCanvas.drawText("STANDARD CDI: REVERSE SENSING INBOUND", w * 0.38f, h * 0.285f, makePaint(p.danger, w * 0.019f, Paint.Align.CENTER, bold = true, mono = true))

    // Missed hold BRAVO east
    drawRoundRect(
        color = p.danger,
        topLeft = Offset(w * 0.78f, h * 0.26f),
        size = Size(w * 0.16f, h * 0.055f),
        cornerRadius = CornerRadius(h * 0.027f, h * 0.027f),
        style = Stroke(2.2f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(9f, 5f))),
    )
    drawContext.canvas.nativeCanvas.drawText("BRAVO 2200'", w * 0.86f, h * 0.245f, makePaint(p.danger, w * 0.018f, Paint.Align.CENTER, bold = true, mono = true))

    // Profile View
    drawLine(p.ink, Offset(w * 0.06f, h * 0.77f), Offset(w * 0.94f, h * 0.77f), strokeWidth = 2f)
    val step = Path().apply {
        moveTo(w * 0.14f, h * 0.655f)
        lineTo(w * 0.32f, h * 0.655f)
        lineTo(w * 0.32f, h * 0.700f)
        lineTo(w * 0.56f, h * 0.700f)
        lineTo(w * 0.56f, h * 0.735f)
        lineTo(w * 0.80f, h * 0.735f)
    }
    drawPath(step, p.navBlue, style = Stroke(3.5f))
    drawContext.canvas.nativeCanvas.drawText("ECHO 2400'", w * 0.24f, h * 0.642f, makePaint(p.ink, w * 0.020f, Paint.Align.CENTER, bold = true, mono = true))
    drawContext.canvas.nativeCanvas.drawText("ALPHA 1500'", w * 0.45f, h * 0.686f, makePaint(p.warn, w * 0.020f, Paint.Align.CENTER, bold = true, mono = true))
    drawContext.canvas.nativeCanvas.drawText("MDA 880'", w * 0.70f, h * 0.760f, makePaint(p.accent, w * 0.020f, Paint.Align.CENTER, bold = true, mono = true))

    // Minimums table
    val tx = w * 0.08f
    drawContext.canvas.nativeCanvas.drawText("PROCEDURE             A        B        C        D", tx, h * 0.84f, makePaint(p.muted, w * 0.020f, Paint.Align.LEFT, bold = true, mono = true))
    drawLine(p.grid, Offset(tx, h * 0.852f), Offset(w * 0.92f, h * 0.852f), strokeWidth = 1.5f)
    drawContext.canvas.nativeCanvas.drawText("S-LOC BC 09         880-1¼   880-1¼   880-1¼   880-1¼", tx, h * 0.888f, makePaint(p.accent, w * 0.020f, Paint.Align.LEFT, bold = true, mono = true))
    drawContext.canvas.nativeCanvas.drawText("CIRCLING            960-1    960-1   980-1½   980-2", tx, h * 0.925f, makePaint(p.ink, w * 0.020f, Paint.Align.LEFT, mono = true))
}

internal fun DrawScope.drawRnavCold32Plate(plate: ProcedurePlate, p: PlatePalette) {
    val w = size.width
    val h = size.height
    drawPlateFrame(plate, p, "RNAV · COLD TEMP", "❄ -15°C")

    // Snowflake badge top-right
    drawRoundRect(
        color = p.navBlue.copy(alpha = 0.16f),
        topLeft = Offset(w * 0.74f, h * 0.115f),
        size = Size(w * 0.20f, h * 0.042f),
        cornerRadius = CornerRadius(10f, 10f),
    )
    drawContext.canvas.nativeCanvas.drawText("❄ -15°C REQ", w * 0.84f, h * 0.143f, makePaint(p.navBlue, w * 0.019f, Paint.Align.CENTER, bold = true, mono = true))

    // Plan View diagonal approach 320°
    val start = Offset(w * 0.70f, h * 0.56f)
    val faf = Offset(w * 0.55f, h * 0.45f)
    val rwy = Offset(w * 0.36f, h * 0.31f)
    drawLine(p.ink, start, rwy, strokeWidth = 3.5f)
    drawRect(p.ink, Offset(rwy.x - 10f, rwy.y - 16f), Size(20f, 32f))
    drawContext.canvas.nativeCanvas.drawText("RW32 · 5200'", rwy.x, rwy.y - 24f, makePaint(p.ink, w * 0.021f, Paint.Align.CENTER, bold = true, mono = true))

    drawCircle(p.paper, radius = 9f, center = faf)
    drawCircle(p.ink, radius = 9f, center = faf, style = Stroke(2.5f))
    drawContext.canvas.nativeCanvas.drawText("FROST (FAF)", faf.x + w * 0.14f, faf.y, makePaint(p.ink, w * 0.021f, Paint.Align.CENTER, bold = true))
    drawContext.canvas.nativeCanvas.drawText("6.0 NM · 7100'", faf.x + w * 0.14f, faf.y + h * 0.025f, makePaint(p.navBlue, w * 0.019f, Paint.Align.CENTER, mono = true))

    drawContext.canvas.nativeCanvas.drawText("RIDGE HOLD 7200'", w * 0.22f, h * 0.52f, makePaint(p.danger, w * 0.020f, Paint.Align.CENTER, bold = true, mono = true))
    drawRoundRect(
        color = p.danger,
        topLeft = Offset(w * 0.13f, h * 0.535f),
        size = Size(w * 0.18f, h * 0.05f),
        cornerRadius = CornerRadius(h * 0.025f, h * 0.025f),
        style = Stroke(2.2f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 5f))),
    )

    // Profile View
    drawLine(p.ink, Offset(w * 0.06f, h * 0.77f), Offset(w * 0.94f, h * 0.77f), strokeWidth = 2f)
    val gp = Path().apply {
        moveTo(w * 0.16f, h * 0.65f)
        lineTo(w * 0.48f, h * 0.68f)
        lineTo(w * 0.84f, h * 0.765f)
    }
    drawPath(gp, p.navBlue, style = Stroke(3.5f))
    drawContext.canvas.nativeCanvas.drawText("FROST 7100' (+corr)", w * 0.44f, h * 0.665f, makePaint(p.navBlue, w * 0.020f, Paint.Align.CENTER, bold = true, mono = true))
    drawContext.canvas.nativeCanvas.drawText("DA 5400' / MDA 5720'", w * 0.70f, h * 0.715f, makePaint(p.accent, w * 0.019f, Paint.Align.CENTER, bold = true, mono = true))

    // Bottom split: ICAO Cold-Temp quick table (left) + Minimums (right)
    drawContext.canvas.nativeCanvas.drawText("COLD TEMP (+1000' HAT)", w * 0.06f, h * 0.84f, makePaint(p.navBlue, w * 0.018f, Paint.Align.LEFT, bold = true, mono = true))
    drawContext.canvas.nativeCanvas.drawText("-10°C  →  +100 FT", w * 0.06f, h * 0.875f, makePaint(p.ink, w * 0.019f, Paint.Align.LEFT, mono = true))
    drawContext.canvas.nativeCanvas.drawText("-20°C  →  +140 FT", w * 0.06f, h * 0.910f, makePaint(p.warn, w * 0.019f, Paint.Align.LEFT, bold = true, mono = true))
    drawContext.canvas.nativeCanvas.drawText("-30°C  →  +190 FT", w * 0.06f, h * 0.945f, makePaint(p.danger, w * 0.019f, Paint.Align.LEFT, mono = true))

    drawLine(p.grid, Offset(w * 0.46f, h * 0.815f), Offset(w * 0.46f, h * 0.96f), strokeWidth = 1.5f)
    drawContext.canvas.nativeCanvas.drawText("MINIMUMS (TDZE 5200')", w * 0.50f, h * 0.84f, makePaint(p.muted, w * 0.018f, Paint.Align.LEFT, bold = true, mono = true))
    drawContext.canvas.nativeCanvas.drawText("LPV DA      5400-¾", w * 0.50f, h * 0.882f, makePaint(p.accent, w * 0.021f, Paint.Align.LEFT, bold = true, mono = true))
    drawContext.canvas.nativeCanvas.drawText("LNAV MDA    5720-1¼", w * 0.50f, h * 0.922f, makePaint(p.ink, w * 0.021f, Paint.Align.LEFT, mono = true))
}

internal fun DrawScope.drawVorACirclingPlate(plate: ProcedurePlate, p: PlatePalette) {
    val w = size.width
    val h = size.height
    drawPlateFrame(plate, p, "VOR-A · CIRCLING", "NEG [C] EXP")

    // Runway 14/32 rotated visual hint + COK VOR
    val cx = w * 0.46f
    val cy = h * 0.42f
    drawCircle(p.navBlue.copy(alpha = 0.09f), radius = w * 0.24f, center = Offset(cx, cy))
    drawCircle(p.navBlue, radius = w * 0.24f, center = Offset(cx, cy), style = Stroke(2f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 6f))))
    drawCircle(p.navBlue, radius = 10f, center = Offset(cx, cy), style = Stroke(2.5f))
    drawCircle(p.navBlue, radius = 3.5f, center = Offset(cx, cy))
    drawContext.canvas.nativeCanvas.drawText("COK VOR · MAP", cx, cy - 18f, makePaint(p.navBlue, w * 0.020f, Paint.Align.CENTER, bold = true, mono = true))

    // Inbound 215° approach line from NE
    drawLine(p.ink, Offset(w * 0.68f, h * 0.24f), Offset(cx, cy), strokeWidth = 3.5f)
    drawContext.canvas.nativeCanvas.drawText("215° INBOUND", w * 0.67f, h * 0.23f, makePaint(p.ink, w * 0.019f, Paint.Align.CENTER, bold = true, mono = true))
    drawLine(p.danger, Offset(cx, cy), Offset(w * 0.24f, h * 0.56f), strokeWidth = 2.8f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f)))
    drawContext.canvas.nativeCanvas.drawText("R-215 → GULL 2000'", w * 0.26f, h * 0.585f, makePaint(p.danger, w * 0.018f, Paint.Align.CENTER, bold = true, mono = true))

    // Obstacle east
    drawContext.canvas.nativeCanvas.drawText("▲ 512' TWR", w * 0.74f, h * 0.48f, makePaint(p.warn, w * 0.021f, Paint.Align.CENTER, bold = true, mono = true))

    // Profile View
    drawLine(p.ink, Offset(w * 0.06f, h * 0.77f), Offset(w * 0.94f, h * 0.77f), strokeWidth = 2f)
    drawLine(p.navBlue, Offset(w * 0.14f, h * 0.66f), Offset(w * 0.44f, h * 0.66f), strokeWidth = 3.5f)
    drawLine(p.navBlue, Offset(w * 0.44f, h * 0.66f), Offset(w * 0.44f, h * 0.725f), strokeWidth = 3.5f)
    drawLine(p.navBlue, Offset(w * 0.44f, h * 0.725f), Offset(w * 0.78f, h * 0.725f), strokeWidth = 3.5f)
    drawContext.canvas.nativeCanvas.drawText("FAF 1800'", w * 0.28f, h * 0.646f, makePaint(p.ink, w * 0.020f, Paint.Align.CENTER, bold = true, mono = true))
    drawContext.canvas.nativeCanvas.drawText("NO STRAIGHT-IN · CIRCLE MDA 620'+", w * 0.62f, h * 0.710f, makePaint(p.accent, w * 0.019f, Paint.Align.CENTER, bold = true, mono = true))

    // Minimums table with negative [C] badge
    drawRoundRect(p.ink, Offset(w * 0.07f, h * 0.858f), Size(w * 0.048f, h * 0.032f), CornerRadius(6f, 6f))
    drawContext.canvas.nativeCanvas.drawText("C", w * 0.094f, h * 0.882f, makePaint(p.paper, w * 0.021f, Paint.Align.CENTER, bold = true))
    drawContext.canvas.nativeCanvas.drawText("CIRCLING      A         B         C         D", w * 0.14f, h * 0.84f, makePaint(p.muted, w * 0.020f, Paint.Align.LEFT, bold = true, mono = true))
    drawContext.canvas.nativeCanvas.drawText("MDA-VIS     620-1     680-1    740-1½     820-2", w * 0.14f, h * 0.882f, makePaint(p.accent, w * 0.020f, Paint.Align.LEFT, bold = true, mono = true))
    drawContext.canvas.nativeCanvas.drawText("EXP RAD     1.3 NM    1.7 NM   2.7 NM    3.6 NM", w * 0.14f, h * 0.922f, makePaint(p.ink, w * 0.019f, Paint.Align.LEFT, mono = true))
}

internal fun DrawScope.drawLowEnrouteL14Plate(plate: ProcedurePlate, p: PlatePalette) {
    val w = size.width
    val h = size.height
    drawPlateFrame(plate, p, "IFR LOW L-14", "OROCA 7200")

    // Subtle lat/lon OROCA box
    drawRect(p.grid.copy(alpha = 0.25f), Offset(w * 0.08f, h * 0.24f), Size(w * 0.84f, h * 0.34f), style = Stroke(1.5f))
    drawContext.canvas.nativeCanvas.drawText("72", w * 0.18f, h * 0.54f, makePaint(p.muted.copy(alpha = 0.55f), w * 0.075f, Paint.Align.CENTER, bold = true, mono = true))
    drawContext.canvas.nativeCanvas.drawText("OROCA", w * 0.18f, h * 0.568f, makePaint(p.muted, w * 0.018f, Paint.Align.CENTER, mono = true))

    // WEST VOR -> COP -> KNOTS -> EAST VOR on V23
    val west = Offset(w * 0.16f, h * 0.39f)
    val east = Offset(w * 0.86f, h * 0.39f)
    drawLine(p.ink, west, east, strokeWidth = 4f)
    // Blue T270 route curving below
    drawLine(p.navBlue, Offset(w * 0.16f, h * 0.44f), Offset(w * 0.86f, h * 0.52f), strokeWidth = 3f)
    drawContext.canvas.nativeCanvas.drawText("T270 (RNAV)", w * 0.52f, h * 0.515f, makePaint(p.navBlue, w * 0.020f, Paint.Align.CENTER, bold = true, mono = true))

    // VOR symbols
    listOf(west to "WEST VOR", east to "EAST VOR").forEach { (pt, lbl) ->
        drawCircle(p.paper, radius = 10f, center = pt)
        drawCircle(p.ink, radius = 10f, center = pt, style = Stroke(2.5f))
        drawContext.canvas.nativeCanvas.drawText(lbl, pt.x, pt.y - 18f, makePaint(p.ink, w * 0.020f, Paint.Align.CENTER, bold = true, mono = true))
    }

    // MEA / *MOCA block
    drawContext.canvas.nativeCanvas.drawText("V23 · 6000", w * 0.35f, h * 0.355f, makePaint(p.ink, w * 0.023f, Paint.Align.CENTER, bold = true, mono = true))
    drawContext.canvas.nativeCanvas.drawText("*4500", w * 0.35f, h * 0.432f, makePaint(p.accent, w * 0.021f, Paint.Align.CENTER, bold = true, mono = true))

    // COP bracket 22 / 18
    val copX = w * 0.54f
    drawLine(p.warn, Offset(copX, h * 0.36f), Offset(copX, h * 0.42f), strokeWidth = 3f)
    drawLine(p.warn, Offset(copX - 18f, h * 0.36f), Offset(copX, h * 0.36f), strokeWidth = 3f)
    drawLine(p.warn, Offset(copX, h * 0.42f), Offset(copX + 18f, h * 0.42f), strokeWidth = 3f)
    drawContext.canvas.nativeCanvas.drawText("22 | 18", copX, h * 0.340f, makePaint(p.warn, w * 0.019f, Paint.Align.CENTER, bold = true, mono = true))

    // Solid black triangle compulsory reporting point KNOTS + MRA flag
    val kx = w * 0.72f
    val ky = h * 0.39f
    val tri = Path().apply {
        moveTo(kx, ky - 11f)
        lineTo(kx - 10f, ky + 8f)
        lineTo(kx + 10f, ky + 8f)
        close()
    }
    drawPath(tri, p.ink)
    drawContext.canvas.nativeCanvas.drawText("KNOTS", kx, ky - 20f, makePaint(p.ink, w * 0.020f, Paint.Align.CENTER, bold = true, mono = true))
    drawContext.canvas.nativeCanvas.drawText("R 6500", kx, ky + 32f, makePaint(p.danger, w * 0.019f, Paint.Align.CENTER, bold = true, mono = true))

    // Legend band (middle)
    drawContext.canvas.nativeCanvas.drawText("ENROUTE CHART SYMBOLOGY", w * 0.07f, h * 0.655f, makePaint(p.muted, w * 0.020f, Paint.Align.LEFT, bold = true, mono = true))
    drawContext.canvas.nativeCanvas.drawText("MEA 6000 = Obstacle + full nav signal    *MOCA 4500 = Nav ≤22 NM", w * 0.07f, h * 0.698f, makePaint(p.ink, w * 0.019f, Paint.Align.LEFT, mono = true))
    drawContext.canvas.nativeCanvas.drawText("▲ Solid = Compulsory report (non-radar)   △ Open = On request", w * 0.07f, h * 0.736f, makePaint(p.ink, w * 0.019f, Paint.Align.LEFT, mono = true))
    drawContext.canvas.nativeCanvas.drawText("R 6500 = MRA (minimum reception altitude for cross-radial fix)", w * 0.07f, h * 0.774f, makePaint(p.danger, w * 0.019f, Paint.Align.LEFT, bold = true, mono = true))

    // Bottom Summary Box
    drawContext.canvas.nativeCanvas.drawText("OFF-ROUTE & GPS NOTES", w * 0.08f, h * 0.848f, makePaint(p.navBlue, w * 0.021f, Paint.Align.LEFT, bold = true, mono = true))
    drawContext.canvas.nativeCanvas.drawText("OROCA 7200': Obstacle clearance ONLY — no nav/comm guarantee.", w * 0.08f, h * 0.892f, makePaint(p.ink, w * 0.020f, Paint.Align.LEFT))
    drawContext.canvas.nativeCanvas.drawText("No COP printed? Switch VOR tuning halfway between stations.", w * 0.08f, h * 0.928f, makePaint(p.ink, w * 0.020f, Paint.Align.LEFT))
}
