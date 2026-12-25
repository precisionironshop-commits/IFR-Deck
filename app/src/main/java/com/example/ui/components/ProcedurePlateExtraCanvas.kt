package com.example.ui.components

import android.graphics.Paint
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import com.example.data.seed.ProcedurePlate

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
