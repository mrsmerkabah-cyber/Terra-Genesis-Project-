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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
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
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.DerivedTelemetry
import com.example.model.SimulationParams
import com.example.model.formatDistance
import com.example.ui.theme.AccentCyan
import com.example.ui.theme.AccentViolet
import com.example.ui.theme.ArcMagenta
import com.example.ui.theme.CanvasBg
import com.example.ui.theme.CoreGlowGold
import com.example.ui.theme.GasHelium
import com.example.ui.theme.GasNitrogen
import com.example.ui.theme.GasOxygen
import com.example.ui.theme.InterFont
import com.example.ui.theme.JetBrainsMonoFont
import com.example.ui.theme.MoonSlate
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

@Composable
fun PlanetSimulationCanvas(
  params: SimulationParams,
  telemetry: DerivedTelemetry,
  contentDesc: String,
  modifier: Modifier = Modifier
) {
  var elapsedSec by remember { mutableFloatStateOf(0f) }
  var rotAngle by remember { mutableFloatStateOf(0f) }

  LaunchedEffect(params.animate) {
    var lastNanos = 0L
    while (params.animate) {
      withFrameNanos { frameTime ->
        if (lastNanos != 0L) {
          val dt = ((frameTime - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
          elapsedSec += dt
          rotAngle += dt * 0.10f
        }
        lastNanos = frameTime
      }
    }
  }

  val textMeasurer = rememberTextMeasurer()
  val labelStyle = remember {
    TextStyle(
      fontFamily = InterFont,
      fontSize = 10.5.sp,
      color = TextMuted
    )
  }
  val moonLabelStyle = remember {
    TextStyle(
      fontFamily = InterFont,
      fontSize = 10.5.sp,
      color = MoonSlate
    )
  }
  val telemetryStyle = remember {
    TextStyle(
      fontFamily = JetBrainsMonoFont,
      fontSize = 10.5.sp,
      color = TextPrimary.copy(alpha = 0.88f)
    )
  }

  val starLabel = remember(textMeasurer) {
    textMeasurer.measure("TRAPPIST-1 (red dwarf)", labelStyle)
  }
  val cwLabel = remember(textMeasurer) {
    textMeasurer.measure("counterweight", moonLabelStyle)
  }
  val footerText = remember(telemetry, params) {
    val altTxt = if (telemetry.geoAltM < 0) "n/a" else formatDistance(telemetry.geoAltM)
    "Ptot ${"%.0f".format(telemetry.pTot)} kPa · O₂ ${"%.1f".format(telemetry.yO2 * 100)}% · GEO alt $altTxt"
  }
  val footerMeasured = remember(footerText, textMeasurer) {
    textMeasurer.measure(footerText, telemetryStyle)
  }

  Box(
    modifier = modifier
      .fillMaxWidth()
      .aspectRatio(640f / 500f)
      .clip(RoundedCornerShape(12.dp))
      .background(CanvasBg)
      .border(1.dp, Color(0xFF1B2748), RoundedCornerShape(12.dp))
      .semantics { contentDescription = contentDesc }
  ) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val w = size.width
      val h = size.height
      val t = elapsedSec

      // Background
      drawRect(color = CanvasBg)

      // Starfield
      for (i in 0 until 120) {
        val sx = ((i * 97.3f) % w)
        val sy = ((i * 57.7f) % h)
        val tw = 0.3f + 0.7f * abs(sin(t * 0.8f + i))
        drawRect(
          color = Color.White.copy(alpha = 0.28f * tw),
          topLeft = Offset(sx, sy),
          size = Size(2.2f, 2.2f)
        )
      }

      // Host star glow (TRAPPIST-1)
      val starCenter = Offset(w * 0.11f, h * 0.17f)
      val glowR = min(w, h) * 0.24f
      drawCircle(
        brush = Brush.radialGradient(
          colors = listOf(Color(0xE6FF7850), Color(0x00FF503C)),
          center = starCenter,
          radius = glowR
        ),
        radius = glowR,
        center = starCenter
      )
      drawCircle(
        color = Color(0xFFFF9A70),
        radius = min(w, h) * 0.032f,
        center = starCenter
      )
      drawText(
        textLayoutResult = starLabel,
        topLeft = Offset(starCenter.x + min(w, h) * 0.045f, starCenter.y - starLabel.size.height / 2f)
      )

      val cx = w * 0.50f
      val cy = h * 0.56f
      val rp = min(w, h) * 0.255f

      // Magnetosphere field loops
      if (params.showField) {
        val fieldAlpha = (0.25f + params.dischargePower / 400f).coerceIn(0.15f, 0.65f)
        val fieldColor = AccentCyan.copy(alpha = fieldAlpha)
        for (k in -2..2) {
          val rr = rp * (1.55f + abs(k) * 0.26f)
          drawOval(
            color = fieldColor,
            topLeft = Offset(cx - rr * 1.26f, cy - rr * 0.60f + k * 5f),
            size = Size(rr * 2.52f, rr * 1.20f),
            style = Stroke(width = 2.2f)
          )
        }
      }

      // Orbital path + counterweight moon
      val orbR = rp * 1.88f
      val orbW = orbR * 1.26f
      val orbH = orbR * 0.60f
      drawOval(
        color = MoonSlate.copy(alpha = 0.35f),
        topLeft = Offset(cx - orbW, cy - orbH),
        size = Size(orbW * 2f, orbH * 2f),
        style = Stroke(
          width = 2f,
          pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
        )
      )

      val ma = t * 0.25f + 1.2f
      val mx = cx + cos(ma) * orbW
      val my = cy + sin(ma) * orbH
      val moonCenter = Offset(mx, my)
      val moonR = (rp * 0.075f).coerceAtLeast(8f)

      if (params.dischargeStage == 3) {
        drawLine(
          color = AccentCyan.copy(alpha = 0.7f),
          start = moonCenter,
          end = Offset(cx, cy),
          strokeWidth = 2.4f
        )
      }

      drawCircle(color = MoonSlate, radius = moonR, center = moonCenter)
      drawCircle(
        color = Color(0xFF64748B),
        radius = moonR * 0.45f,
        center = Offset(mx - moonR * 0.32f, my - moonR * 0.32f)
      )
      drawText(
        textLayoutResult = cwLabel,
        topLeft = Offset(
          (mx + moonR + 8f).coerceAtMost(w - cwLabel.size.width - 8f),
          my - cwLabel.size.height / 2f
        )
      )

      // Atmospheric shells
      if (params.showLayers) {
        val heW = (1.22f + (params.pHe.toFloat() / 220f) * 0.30f).coerceIn(1.16f, 1.56f)
        val o2Alpha = (0.08f + params.pO2.toFloat() / 100f).coerceIn(0.05f, 0.40f)
        drawCircle(color = GasHelium.copy(alpha = 0.16f), radius = rp * heW, center = Offset(cx, cy))
        drawCircle(color = GasNitrogen.copy(alpha = 0.30f), radius = rp * 1.18f, center = Offset(cx, cy))
        drawCircle(color = GasOxygen.copy(alpha = o2Alpha), radius = rp * 1.08f, center = Offset(cx, cy))
      }

      // Planet body
      drawCircle(
        brush = Brush.radialGradient(
          colors = listOf(Color(0xFF3B5A8F), Color(0xFF16233F), Color(0xFF0A1122)),
          center = Offset(cx - rp * 0.38f, cy - rp * 0.38f),
          radius = rp * 1.25f
        ),
        radius = rp,
        center = Offset(cx, cy)
      )

      // Photon-plasma core glow
      val pulse = 0.6f + 0.4f * sin(t * 2.2f)
      drawCircle(
        brush = Brush.radialGradient(
          colors = listOf(
            CoreGlowGold.copy(alpha = (0.85f * pulse + 0.15f).coerceIn(0f, 1f)),
            Color(0x59FF9650),
            Color(0x00FF783C)
          ),
          center = Offset(cx, cy),
          radius = rp * 0.56f
        ),
        radius = rp * 0.56f,
        center = Offset(cx, cy)
      )

      // Rotating surface texture bands clipped to sphere
      val sphereClip = Path().apply {
        addOval(androidx.compose.ui.geometry.Rect(cx - rp, cy - rp, cx + rp, cy + rp))
      }
      clipPath(sphereClip) {
        for (k in 0 until 7) {
          val yy = cy - rp + k * rp / 3.2f
          val bandPath = Path()
          for (a in 0..48) {
            val xx = cx - rp + (a / 48f) * rp * 2f
            val wob = sin(a * 0.4f + rotAngle * 40f + k) * 6f
            if (a == 0) bandPath.moveTo(xx, yy + wob) else bandPath.lineTo(xx, yy + wob)
          }
          drawPath(
            path = bandPath,
            color = Color(0x2E78A0DC),
            style = Stroke(width = 2f)
          )
        }
      }

      // Tesla arc pyramid nodes & tri-phase discharge beams
      val n = params.arcCount
      val beamAlpha = when (params.dischargeStage) {
        0 -> 0f
        1 -> 0.25f + 0.20f * sin(t * 3f)
        else -> 0.60f + 0.40f * (params.dischargePower / 100f)
      }

      if (params.showArcs) {
        for (i in 0 until n) {
          val angleRad = rotAngle * 2f + (i.toFloat() / n.toFloat()) * (2f * PI.toFloat())
          val bx = cx + cos(angleRad) * rp
          val by = cy + sin(angleRad) * rp * 0.98f

          // Pyramid silhouette
          val deg = Math.toDegrees(angleRad.toDouble()).toFloat() + 90f
          translate(left = bx, top = by) {
            rotate(degrees = deg, pivot = Offset.Zero) {
              val tri = Path().apply {
                moveTo(0f, -13f)
                lineTo(8f, 6f)
                lineTo(-8f, 6f)
                close()
              }
              drawPath(path = tri, color = ArcMagenta)
            }
          }

          if (params.dischargeStage >= 1) {
            val topTarget = when (params.dischargeStage) {
              2 -> Offset(cx, cy - rp * 1.60f)
              3 -> moonCenter
              else -> Offset(bx + (cx - bx) * 0.30f, by - 48f)
            }
            val beamColor = when (params.dischargeStage) {
              1 -> AccentViolet
              2 -> ArcMagenta
              else -> AccentCyan
            }
            val startPt = Offset(bx, by)
            val grad = Brush.linearGradient(
              colors = listOf(
                beamColor.copy(alpha = (0.85f * beamAlpha + 0.10f).coerceIn(0f, 1f)),
                beamColor.copy(alpha = 0f)
              ),
              start = startPt,
              end = topTarget
            )
            if (params.dischargeStage == 3) {
              val beamPath = Path().apply {
                moveTo(bx, by)
                quadraticTo((bx + mx) / 2f + 30f, (by + my) / 2f - 30f, mx, my)
              }
              drawPath(
                path = beamPath,
                brush = grad,
                style = Stroke(width = 3f, cap = StrokeCap.Round)
              )
            } else {
              drawLine(
                brush = grad,
                start = startPt,
                end = topTarget,
                strokeWidth = if (params.dischargeStage == 2) 4f else 2.8f,
                cap = StrokeCap.Round
              )
            }

            drawCircle(
              color = beamColor.copy(alpha = (0.90f * beamAlpha + 0.10f).coerceIn(0f, 1f)),
              radius = 3.5f + 3.5f * beamAlpha,
              center = startPt
            )
          }
        }
      }

      // Pre-ionization violet wash
      if (params.dischargeStage == 1) {
        drawCircle(
          color = AccentViolet.copy(alpha = 0.10f + 0.05f * sin(t * 3f)),
          radius = rp * 1.30f,
          center = Offset(cx, cy)
        )
      }

      // Harmonic hum rings on centrifuge lock
      if (params.dischargeStage == 3) {
        for (k in 0..2) {
          val phase = ((t * 0.4f + k / 3f) % 1f)
          val rr = rp * (1.30f + phase * 0.50f)
          drawOval(
            color = AccentCyan.copy(alpha = (0.42f * (1f - phase)).coerceIn(0f, 1f)),
            topLeft = Offset(cx - rr * 1.26f, cy - rr * 0.60f),
            size = Size(rr * 2.52f, rr * 1.20f),
            style = Stroke(width = 2.2f)
          )
        }
      }

      // Bottom telemetry strip
      drawText(
        textLayoutResult = footerMeasured,
        topLeft = Offset(
          (w - footerMeasured.size.width) / 2f,
          h - footerMeasured.size.height - 10f
        )
      )
    }
  }
}
