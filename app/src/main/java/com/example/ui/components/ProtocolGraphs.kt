package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.DerivedTelemetry
import com.example.model.PhysicsConstants
import com.example.model.SimulationParams
import com.example.model.formatDistance
import com.example.ui.theme.AccentCyan
import com.example.ui.theme.AccentGold
import com.example.ui.theme.AccentViolet
import com.example.ui.theme.ArcMagenta
import com.example.ui.theme.CardBorder
import com.example.ui.theme.GasArgon
import com.example.ui.theme.GasHelium
import com.example.ui.theme.GasNitrogen
import com.example.ui.theme.GasOxygen
import com.example.ui.theme.GraphBg
import com.example.ui.theme.InterFont
import com.example.ui.theme.JetBrainsMonoFont
import com.example.ui.theme.SpaceBg
import com.example.ui.theme.StatusBad
import com.example.ui.theme.StatusOk
import com.example.ui.theme.StatusWarn
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.math.PI
import kotlin.math.cbrt
import kotlin.math.exp
import kotlin.math.log10
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin

private val AxisColor = Color(0xFF2B3A63)

@Composable
fun GraphFrame(
  modifier: Modifier = Modifier,
  onDraw: DrawScope.(TextMeasurer, TextStyle, TextStyle) -> Unit
) {
  val textMeasurer = rememberTextMeasurer()
  val axisStyle = remember {
    TextStyle(fontFamily = InterFont, fontSize = 10.sp, color = TextMuted)
  }
  val boldStyle = remember {
    TextStyle(
      fontFamily = JetBrainsMonoFont,
      fontSize = 10.sp,
      fontWeight = FontWeight.Bold,
      color = TextPrimary
    )
  }

  Box(
    modifier = modifier
      .fillMaxWidth()
      .aspectRatio(520f / 290f)
      .clip(RoundedCornerShape(12.dp))
      .background(GraphBg)
      .border(1.dp, Color(0xFF1B2748), RoundedCornerShape(12.dp))
  ) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      drawRect(color = GraphBg)
      onDraw(textMeasurer, axisStyle, boldStyle)
    }
  }
}

private fun DrawScope.drawAxes(
  tm: TextMeasurer,
  style: TextStyle,
  padL: Float,
  padR: Float,
  padT: Float,
  padB: Float,
  xLabel: String,
  yLabel: String
) {
  val w = size.width
  val h = size.height
  drawLine(AxisColor, Offset(padL, h - padB), Offset(w - padR, h - padB), strokeWidth = 2f)
  drawLine(AxisColor, Offset(padL, h - padB), Offset(padL, padT), strokeWidth = 2f)

  if (xLabel.isNotBlank()) {
    val xm = tm.measure(xLabel, style)
    drawText(xm, topLeft = Offset(w - padR - xm.size.width - 4f, h - xm.size.height - 6f))
  }
  if (yLabel.isNotBlank()) {
    val ym = tm.measure(yLabel, style)
    translate(left = 10f, top = padT + ym.size.width + 26f) {
      rotate(degrees = -90f, pivot = Offset.Zero) {
        drawText(ym, topLeft = Offset.Zero)
      }
    }
  }
}

@Composable
fun Phase1EnergyGraph(modifier: Modifier = Modifier) {
  GraphFrame(modifier) { tm, axisStyle, boldStyle ->
    val padL = 74f; val padR = 24f; val padT = 26f; val padB = 54f
    drawAxes(tm, axisStyle, padL, padR, padT, padB, "energy scale (log J)", "")

    val items = listOf(
      Triple("chemistry", 1e6, Color(0xFF64748B)),
      Triple("device yield", 1e18, AccentGold),
      Triple("brown dwarf", 1e32, GasHelium),
      Triple("star ignition", 1e34, StatusBad)
    )
    val xmin = 5.0
    val xmax = 35.0
    val plotW = size.width - padL - padR
    val plotH = size.height - padT - padB

    items.forEachIndexed { k, (name, v, col) ->
      val logV = log10(v)
      val px = padL + ((logV - xmin) / (xmax - xmin)).toFloat() * plotW
      val py = padT + 34f + k * (plotH / 4.3f)

      drawLine(CardBorder, Offset(px, padT + 8f), Offset(px, size.height - padB), strokeWidth = 1.5f)
      drawCircle(col, radius = 11f, center = Offset(px, py))

      val label = tm.measure("$name  10^${logV.toInt()} J", boldStyle)
      val tx = min(px + 18f, size.width - label.size.width - 12f)
      drawText(label, topLeft = Offset(tx, py - label.size.height / 2f))
    }

    val footer = tm.measure(
      "\"negated\" window: stellar energy without stellar mass",
      axisStyle.copy(color = AccentGold)
    )
    drawText(footer, topLeft = Offset(padL + 6f, size.height - padB + 8f))
  }
}

@Composable
fun DaltonStackGraph(
  params: SimulationParams,
  telemetry: DerivedTelemetry,
  modifier: Modifier = Modifier
) {
  GraphFrame(modifier) { tm, axisStyle, boldStyle ->
    val padL = 74f; val padR = 24f; val padT = 46f; val padB = 54f
    drawAxes(tm, axisStyle, padL, padR, padT, padB, "gas mix", "kPa")

    val groups = listOf(
      "Yours" to listOf(params.pN2, params.pHe, params.pO2, params.pAr),
      "Earth" to listOf(79.0, 0.0005, 21.2, 0.93)
    )
    val cols = listOf(GasNitrogen, GasHelium, GasOxygen, GasArgon)
    val names = listOf("N₂", "He", "O₂", "Ar")

    val maxV = max(telemetry.pTot, 101.3) * 1.12
    val plotW = size.width - padL - padR
    val plotH = size.height - padT - padB
    val bw = min(110f, plotW * 0.22f)
    val gx = listOf(padL + plotW * 0.30f, padL + plotW * 0.72f)

    groups.forEachIndexed { gi, (label, values) ->
      var y0 = size.height - padB
      val tot = values.sum()
      val scale = (plotH / maxV).toFloat()
      values.forEachIndexed { k, v ->
        val hBar = (v * scale).toFloat()
        if (hBar > 0.5f) {
          drawRect(
            color = cols[k],
            topLeft = Offset(gx[gi] - bw / 2f, y0 - hBar),
            size = Size(bw, hBar)
          )
        }
        y0 -= hBar
      }
      val lbl = tm.measure(label, boldStyle)
      drawText(lbl, topLeft = Offset(gx[gi] - lbl.size.width / 2f, size.height - padB + 8f))

      val totLbl = tm.measure("${"%.1f".format(tot)} kPa", axisStyle)
      drawText(
        totLbl,
        topLeft = Offset(gx[gi] - totLbl.size.width / 2f, max(padT, y0 - totLbl.size.height - 4f))
      )
    }

    names.forEachIndexed { k, n ->
      val lx = padL + 10f + k * 96f
      drawRect(cols[k], topLeft = Offset(lx, 12f), size = Size(14f, 14f))
      val nm = tm.measure(n, axisStyle.copy(color = TextSecondary))
      drawText(nm, topLeft = Offset(lx + 20f, 11f))
    }
  }
}

@Composable
fun GeoOrbitGraph(
  params: SimulationParams,
  telemetry: DerivedTelemetry,
  modifier: Modifier = Modifier
) {
  GraphFrame(modifier) { tm, axisStyle, _ ->
    val padL = 74f; val padR = 24f; val padT = 26f; val padB = 54f
    drawAxes(tm, axisStyle, padL, padR, padT, padB, "rotation (days)", "r (Mm)")

    val tDays = listOf(0.5, 1.0, 2.0, 4.0, 6.0, 10.0, 16.0, 25.0)
    val pts = tDays.map { d ->
      val tSec = d * 86400.0
      val rMm = cbrt(PhysicsConstants.G * params.massKg * tSec * tSec / (4.0 * PI * PI)) / 1e6
      d to rMm
    }
    val xmax = 25.0
    val ymax = max(10.0, (pts.maxOfOrNull { it.second } ?: 100.0) * 1.15)
    val plotW = size.width - padL - padR
    val plotH = size.height - padT - padB

    val path = Path()
    pts.forEachIndexed { i, (d, rMm) ->
      val px = padL + (d / xmax).toFloat() * plotW
      val py = size.height - padB - (rMm / ymax).toFloat() * plotH
      if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
    }
    drawPath(path, color = AccentCyan, style = Stroke(width = 3.5f))

    val dotX = padL + (min(25.0, params.rotDays) / xmax).toFloat() * plotW
    val dotY = size.height - padB - ((telemetry.geoRadiusM / 1e6) / ymax).toFloat() * plotH
    drawCircle(ArcMagenta, radius = 9f, center = Offset(dotX, dotY))

    val lbl = tm.measure("you: ${formatDistance(telemetry.geoRadiusM)}", axisStyle.copy(color = TextPrimary))
    val tx = min(dotX + 14f, size.width - lbl.size.width - 10f)
    val ty = max(padT, dotY - lbl.size.height - 6f)
    drawText(lbl, topLeft = Offset(tx, ty))
  }
}

@Composable
fun MicrobialMitosisGraph(modifier: Modifier = Modifier) {
  GraphFrame(modifier) { tm, axisStyle, boldStyle ->
    val padL = 74f; val padR = 28f; val padT = 26f; val padB = 54f
    drawAxes(tm, axisStyle, padL, padR, padT, padB, "mutation cycle", "titer (log)")

    val n0 = 1e2
    val kCap = 1e9
    val pts = (0..9).map { c ->
      val pow2 = 2.0.pow(c)
      var n = n0 * pow2 / (1.0 + (n0 / kCap) * (pow2 - 1.0))
      if (c == 9) n *= 40.0
      c to log10(n)
    }
    val ymin = 2.0
    val ymax = log10(kCap * 40.0)
    val plotW = size.width - padL - padR
    val plotH = size.height - padT - padB

    val path = Path()
    val coords = pts.mapIndexed { i, (c, yVal) ->
      val px = padL + (c / 9f) * plotW
      val py = size.height - padB - ((yVal - ymin) / (ymax - ymin)).toFloat() * plotH
      if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
      c to Offset(px, py)
    }
    drawPath(path, color = StatusOk, style = Stroke(width = 4f))

    coords.forEach { (c, pos) ->
      drawCircle(
        color = if (c == 9) ArcMagenta else StatusOk,
        radius = if (c == 9) 9f else 5.5f,
        center = pos
      )
    }

    val lastPos = coords.last().second
    val lbl = tm.measure("9: MITOSIS", boldStyle.copy(color = ArcMagenta))
    drawText(lbl, topLeft = Offset(lastPos.x - lbl.size.width - 8f, max(padT, lastPos.y - lbl.size.height - 8f)))
  }
}

@Composable
fun BloomFactorGraph(modifier: Modifier = Modifier) {
  GraphFrame(modifier) { tm, axisStyle, _ ->
    val padL = 74f; val padR = 24f; val padT = 26f; val padB = 54f
    drawAxes(tm, axisStyle, padL, padR, padT, padB, "years after seeding", "biomass (log)")

    val plotW = size.width - padL - padR
    val plotH = size.height - padT - padB

    val naturalPath = Path()
    val bloomPath = Path()
    for (i in 0..60) {
      val t = i / 60.0 * 40.0
      val px = padL + (t / 40.0).toFloat() * plotW
      val vNat = log10(1e3 * exp(t * 0.12))
      val pyNat = size.height - padB - ((vNat - 3.0) / 7.0).toFloat() * plotH
      if (i == 0) naturalPath.moveTo(px, pyNat) else naturalPath.lineTo(px, pyNat)

      val expB = exp(t * 0.55)
      val vBloom = log10(1e3 * expB / (1.0 + expB / 1e10))
      val pyBloom = size.height - padB - ((vBloom - 3.0) / 7.0).toFloat() * plotH
      if (i == 0) bloomPath.moveTo(px, pyBloom) else bloomPath.lineTo(px, pyBloom)
    }

    drawPath(
      naturalPath,
      color = Color(0xFF475569),
      style = Stroke(width = 2.5f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f))
    )
    drawPath(bloomPath, color = GasHelium, style = Stroke(width = 4f))

    drawText(
      tm.measure("engineered bloom", axisStyle.copy(color = GasHelium)),
      topLeft = Offset(padL + 18f, padT + 14f)
    )
    drawText(
      tm.measure("natural succession", axisStyle.copy(color = Color(0xFF94A3B8))),
      topLeft = Offset(padL + 18f, padT + 40f)
    )
  }
}

@Composable
fun AtmosphereProfileGraph(
  params: SimulationParams,
  telemetry: DerivedTelemetry,
  modifier: Modifier = Modifier
) {
  GraphFrame(modifier) { tm, axisStyle, _ ->
    val padL = 74f; val padR = 24f; val padT = 20f; val padB = 54f
    drawAxes(tm, axisStyle, padL, padR, padT, padB, "pressure (kPa, log)", "alt (km)")

    val comps = listOf(
      Triple("N₂", params.pN2 to PhysicsConstants.M_N2, GasNitrogen),
      Triple("He", params.pHe to PhysicsConstants.M_HE, GasHelium),
      Triple("O₂", params.pO2 to PhysicsConstants.M_O2, GasOxygen)
    )
    val zMax = max(30.0, telemetry.scaleHeightKm * 3.2)
    val maxPLog = log10(max(1.0, maxOf(params.pN2, params.pHe, params.pO2))) + 2.0
    val plotW = size.width - padL - padR
    val plotH = size.height - padT - padB

    comps.forEach { (_, pAndM, col) ->
      val (p0, mm) = pAndM
      if (p0 > 0.01) {
        val hi = (PhysicsConstants.R * max(100.0, params.tempK)) / (mm * max(0.5, params.gravity)) / 1000.0
        val path = Path()
        for (i in 0..80) {
          val z = zMax * i / 80.0
          val p = p0 * exp(-z / hi)
          val px = padL + ((log10(max(0.05, p)) + 2.0) / maxPLog).toFloat().coerceIn(0f, 1f) * plotW
          val py = size.height - padB - (z / zMax).toFloat() * plotH
          if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
        }
        drawPath(path, color = col, style = Stroke(width = 3.5f))
      }
    }

    val boxW = 215f
    val boxH = 92f
    val boxX = size.width - boxW - 14f
    val boxY = padT + 4f
    drawRect(GraphBg.copy(alpha = 0.92f), topLeft = Offset(boxX, boxY), size = Size(boxW, boxH))
    drawRect(AxisColor, topLeft = Offset(boxX, boxY), size = Size(boxW, boxH), style = Stroke(1.5f))

    comps.forEachIndexed { k, (name, pAndM, col) ->
      val hi = (PhysicsConstants.R * max(100.0, params.tempK)) / (pAndM.second * max(0.5, params.gravity)) / 1000.0
      val rowY = boxY + 14f + k * 26f
      drawRect(col, topLeft = Offset(boxX + 12f, rowY), size = Size(14f, 12f))
      val lbl = tm.measure("$name  H=${"%.1f".format(hi)} km", axisStyle.copy(color = TextSecondary))
      drawText(lbl, topLeft = Offset(boxX + 34f, rowY - 3f))
    }
  }
}

@Composable
fun ArcCoverageGraph(
  params: SimulationParams,
  modifier: Modifier = Modifier
) {
  GraphFrame(modifier) { tm, axisStyle, _ ->
    val padL = 74f; val padR = 24f; val padT = 26f; val padB = 54f
    drawAxes(tm, axisStyle, padL, padR, padT, padB, "arc count n", "max gap (°)")

    val plotW = size.width - padL - padR
    val plotH = size.height - padT - padB

    val path = Path()
    for (n in 2..16) {
      val gap = 360.0 / n
      val px = padL + ((n - 2) / 14f) * plotW
      val py = size.height - padB - (gap / 180.0).toFloat() * plotH
      if (n == 2) path.moveTo(px, py) else path.lineTo(px, py)
    }
    drawPath(path, color = AccentCyan, style = Stroke(width = 3.5f))

    listOf(6, 12).forEach { n ->
      val gap = 360.0 / n
      val px = padL + ((n - 2) / 14f) * plotW
      val py = size.height - padB - (gap / 180.0).toFloat() * plotH
      val active = n == params.arcCount
      drawCircle(if (active) ArcMagenta else TextMuted, radius = 9f, center = Offset(px, py))
      val lbl = tm.measure("$n arcs · ${gap.toInt()}°", axisStyle.copy(color = TextPrimary))
      drawText(
        lbl,
        topLeft = Offset(min(px + 12f, size.width - lbl.size.width - 10f), max(padT, py - lbl.size.height - 6f))
      )
    }
  }
}

@Composable
fun TeslaWaveformGraph(modifier: Modifier = Modifier) {
  GraphFrame(modifier) { tm, axisStyle, _ ->
    val padL = 74f; val padR = 24f; val padT = 26f; val padB = 54f
    drawAxes(tm, axisStyle, padL, padR, padT, padB, "sequence time", "field")

    val plotW = size.width - padL - padR
    val plotH = size.height - padT - padB
    val segs = listOf(
      Triple(0f, 0.25f, AccentViolet.copy(alpha = 0.14f) to "S1 pre-ion"),
      Triple(0.25f, 0.55f, ArcMagenta.copy(alpha = 0.14f) to "S2 HV burst"),
      Triple(0.55f, 1.0f, AccentCyan.copy(alpha = 0.14f) to "S3 lock")
    )

    segs.forEach { (s0, s1, colAndLabel) ->
      val x0 = padL + s0 * plotW
      val x1 = padL + s1 * plotW
      drawRect(colAndLabel.first, topLeft = Offset(x0, padT), size = Size(x1 - x0, plotH))
      drawText(tm.measure(colAndLabel.second, axisStyle), topLeft = Offset(x0 + 8f, padT + 8f))
    }

    val wavePath = Path()
    val midY = padT + plotH * 0.54f
    for (i in 0..260) {
      val t = i / 260.0
      val px = padL + (t * plotW).toFloat()
      val env: Double
      val freq: Double
      val ampScale: Double
      when {
        t < 0.25 -> {
          env = (t / 0.25) * 0.5 + 0.15; freq = 40.0; ampScale = 0.6
        }
        t < 0.55 -> {
          env = 1.0; freq = 160.0; ampScale = 1.0
        }
        else -> {
          env = 0.75; freq = 40.0; ampScale = 0.6
        }
      }
      val y = midY + sin(t * freq * 7.83 / 7.83).toFloat() * (env * plotH * 0.30 * ampScale).toFloat()
      if (i == 0) wavePath.moveTo(px, y) else wavePath.lineTo(px, y)
    }
    drawPath(wavePath, color = TextPrimary, style = Stroke(width = 2.5f))
  }
}

@Composable
fun HabitabilityWindowGraph(
  params: SimulationParams,
  modifier: Modifier = Modifier
) {
  GraphFrame(modifier) { tm, axisStyle, boldStyle ->
    val padL = 74f; val padR = 24f; val padT = 26f; val padB = 54f
    drawAxes(tm, axisStyle, padL, padR, padT, padB, "pO₂ (kPa)", "safety")

    val plotW = size.width - padL - padR
    val plotH = size.height - padT - padB
    val xmax = 40.0
    fun zx(v: Double) = padL + ((v / xmax).toFloat().coerceIn(0f, 1f)) * plotW

    drawRect(StatusBad.copy(alpha = 0.18f), Offset(zx(0.0), padT), Size(zx(16.0) - zx(0.0), plotH))
    drawRect(StatusOk.copy(alpha = 0.20f), Offset(zx(16.0), padT), Size(zx(23.0) - zx(16.0), plotH))
    drawRect(StatusWarn.copy(alpha = 0.18f), Offset(zx(23.0), padT), Size(zx(30.0) - zx(23.0), plotH))
    drawRect(StatusBad.copy(alpha = 0.28f), Offset(zx(30.0), padT), Size(zx(40.0) - zx(30.0), plotH))

    drawText(tm.measure("hypoxia", axisStyle), topLeft = Offset(zx(1.5), padT + 10f))
    drawText(tm.measure("SAFE", axisStyle.copy(color = StatusOk)), topLeft = Offset(zx(17.0), padT + 10f))
    drawText(tm.measure("caution", axisStyle), topLeft = Offset(zx(23.8), padT + 10f))
    drawText(tm.measure("toxic", axisStyle), topLeft = Offset(zx(32.0), padT + 10f))

    val mx = zx(min(40.0, params.pO2))
    drawLine(TextPrimary, Offset(mx, padT), Offset(mx, size.height - padB), strokeWidth = 3f)
    drawCircle(Color.White, radius = 13f, center = Offset(mx, padT + 46f))
    val youLbl = tm.measure("you", boldStyle.copy(color = SpaceBg, fontSize = 8.5.sp))
    drawText(youLbl, topLeft = Offset(mx - youLbl.size.width / 2f, padT + 46f - youLbl.size.height / 2f))
  }
}
