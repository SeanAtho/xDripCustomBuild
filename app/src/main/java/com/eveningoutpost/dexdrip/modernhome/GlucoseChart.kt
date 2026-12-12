package com.eveningoutpost.dexdrip.modernhome

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.eveningoutpost.dexdrip.glucomate.data.model.Injection
import com.eveningoutpost.dexdrip.glucomate.ui.theme.GlucoMateTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Fork: the new home screen's glucose chart. Draws the user's target range as a band, each
 * reading as a dot coloured by range, and insulin (purple, top) and carbs (blue, bottom) as
 * markers, so a glance shows where glucose has been and why.
 */
@Composable
fun GlucoseChart(
    points: List<ChartPoint>,
    treatments: List<Injection>,
    hours: Int,
    snapshot: HomeSnapshot,
    modifier: Modifier = Modifier,
) {
    val c = GlucoMateTheme.colors
    val measurer = rememberTextMeasurer()
    val now = snapshot.loadedAt
    val start = now - hours * 3_600_000L
    val shown = remember(points, hours, now) { points.filter { it.t >= start } }
    val inWindow = remember(treatments, hours, now) { treatments.filter { it.timestamp in start..now } }
    val yMin = 40.0
    val yMax = maxOf(250.0, snapshot.highMgdl + 30, (shown.maxOfOrNull { it.mgdl } ?: 0.0) + 20).coerceAtMost(420.0)
    val labelStyle = TextStyle(fontSize = 10.sp, color = c.textDim)
    val context = LocalContext.current
    val timeFormat = remember { SimpleDateFormat(if (android.text.format.DateFormat.is24HourFormat(context)) "HH:mm" else "h a", Locale.getDefault()) }

    val description = if (shown.isEmpty()) "Glucose chart: no readings in the last $hours hours"
    else "Glucose chart for the last $hours hours: lowest ${snapshot.format(shown.minOf { it.mgdl })}, " +
            "highest ${snapshot.format(shown.maxOf { it.mgdl })} ${snapshot.unitLabel}"

    Canvas(modifier.fillMaxWidth().height(200.dp).semantics { contentDescription = description }) {
        val left = 34.dp.toPx(); val right = size.width - 6.dp.toPx()
        val top = 14.dp.toPx(); val bottom = size.height - 22.dp.toPx()
        fun x(t: Long) = left + (right - left) * ((t - start).toFloat() / (now - start).toFloat())
        fun y(mgdl: Double) = (bottom - (bottom - top) * ((mgdl.coerceIn(yMin, yMax) - yMin) / (yMax - yMin))).toFloat()

        // Target band and its edges
        val bandTop = y(snapshot.highMgdl); val bandBottom = y(snapshot.lowMgdl)
        drawRect(c.inRangeDim, topLeft = Offset(left, bandTop), size = Size(right - left, bandBottom - bandTop))
        val dash = PathEffect.dashPathEffect(floatArrayOf(6f, 6f))
        for (mark in listOf(snapshot.lowMgdl, snapshot.highMgdl)) {
            drawLine(c.inRange.copy(alpha = 0.5f), Offset(left, y(mark)), Offset(right, y(mark)), strokeWidth = 1.dp.toPx(), pathEffect = dash)
            val text = measurer.measure(snapshot.format(mark), labelStyle)
            drawText(text, topLeft = Offset(left - text.size.width - 4.dp.toPx(), y(mark) - text.size.height / 2f))
        }

        // Time grid and labels
        val step = when { hours <= 3 -> 1; hours <= 6 -> 2; hours <= 12 -> 3; else -> 6 } * 3_600_000L
        var tick = (start / step + 1) * step
        while (tick < now) {
            val tx = x(tick)
            drawLine(c.border, Offset(tx, top), Offset(tx, bottom), strokeWidth = 1f)
            val text = measurer.measure(timeFormat.format(Date(tick)), labelStyle)
            drawText(text, topLeft = Offset(tx - text.size.width / 2f, bottom + 4.dp.toPx()))
            tick += step
        }
        drawLine(c.textDim, Offset(right, top), Offset(right, bottom), strokeWidth = 1.dp.toPx()) // now

        // Readings
        val radius = if (hours <= 6) 3.dp.toPx() else 2.dp.toPx()
        for (p in shown) {
            val color = rangeColor(HomeFormat.range(p.mgdl, snapshot.lowMgdl, snapshot.highMgdl), c)
            drawCircle(color, radius, Offset(x(p.t), y(p.mgdl)))
        }

        // Treatments: insulin as a downward triangle at the top, carbs as a dot at the bottom
        for (t in inWindow) {
            val tx = x(t.timestamp)
            if (t.units > 0) {
                val s = 5.dp.toPx()
                val path = Path().apply { moveTo(tx - s, top - s); lineTo(tx + s, top - s); lineTo(tx, top + s * 0.6f); close() }
                drawPath(path, c.insulin)
            }
            if (t.carbsWithBolus > 0) {
                drawCircle(c.food, 4.dp.toPx(), Offset(tx, bottom - 4.dp.toPx()))
            }
        }
    }
}
