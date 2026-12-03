package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.DISCHARGE_STAGE_LABELS
import com.example.model.DerivedTelemetry
import com.example.model.SimulationParams
import com.example.model.VerdictSeverity
import com.example.model.formatDistance
import com.example.ui.theme.AccentCyan
import com.example.ui.theme.AccentPurple
import com.example.ui.theme.AccentSky
import com.example.ui.theme.ArcMagenta
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CoreGlowGold
import com.example.ui.theme.GasHelium
import com.example.ui.theme.GasNitrogen
import com.example.ui.theme.GasOxygen
import com.example.ui.theme.InnerTileBg
import com.example.ui.theme.JetBrainsMonoFont
import com.example.ui.theme.MoonSlate
import com.example.ui.theme.RealTagBg
import com.example.ui.theme.RealTagBorder
import com.example.ui.theme.RealTagText
import com.example.ui.theme.SpecTagBg
import com.example.ui.theme.SpecTagBorder
import com.example.ui.theme.SpecTagText
import com.example.ui.theme.StatusBad
import com.example.ui.theme.StatusOk
import com.example.ui.theme.StatusWarn
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.math.roundToInt

@Composable
fun GenesisPanel(
  modifier: Modifier = Modifier,
  borderColor: Color = CardBorder,
  tintColor: Color? = null,
  content: @Composable ColumnScope.() -> Unit
) {
  val bgBrush = if (tintColor != null) {
    Brush.verticalGradient(listOf(tintColor.copy(alpha = 0.14f), CardSurface))
  } else {
    Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.03f), CardSurface))
  }
  Column(
    modifier = modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(16.dp))
      .background(bgBrush)
      .border(1.dp, borderColor, RoundedCornerShape(16.dp))
      .padding(14.dp),
    content = content
  )
}

@Composable
fun PanelTitle(
  text: String,
  color: Color = AccentCyan,
  trailing: String? = null
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .padding(bottom = 8.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically
  ) {
    Text(
      text = text.uppercase(),
      style = MaterialTheme.typography.titleSmall,
      color = color
    )
    if (trailing != null) {
      Text(
        text = trailing,
        style = MaterialTheme.typography.bodySmall,
        color = TextMuted
      )
    }
  }
}

@Composable
fun FormulaChip(text: String, modifier: Modifier = Modifier) {
  Text(
    text = text,
    style = MaterialTheme.typography.labelMedium.copy(
      fontFamily = JetBrainsMonoFont,
      fontSize = 11.5.sp,
      lineHeight = 17.sp
    ),
    color = TextMuted,
    modifier = modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(10.dp))
      .background(InnerTileBg)
      .border(1.dp, CardBorder, RoundedCornerShape(10.dp))
      .padding(horizontal = 10.dp, vertical = 8.dp)
  )
}

@Composable
fun TagBadge(speculative: Boolean) {
  val bg = if (speculative) SpecTagBg else RealTagBg
  val border = if (speculative) SpecTagBorder else RealTagBorder
  val fg = if (speculative) SpecTagText else RealTagText
  val label = if (speculative) "SPECULATIVE" else "TEXTBOOK"

  Text(
    text = label,
    style = MaterialTheme.typography.labelSmall.copy(
      fontWeight = FontWeight.Bold,
      letterSpacing = 0.9.sp
    ),
    color = fg,
    modifier = Modifier
      .clip(RoundedCornerShape(999.dp))
      .background(bg)
      .border(1.dp, border, RoundedCornerShape(999.dp))
      .padding(horizontal = 8.dp, vertical = 3.dp)
  )
}

@Composable
fun LayerToggleCheck(
  label: String,
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
  tag: String
) {
  Row(
    verticalAlignment = Alignment.CenterVertically,
    modifier = Modifier
      .minimumInteractiveComponentSize()
      .clip(RoundedCornerShape(8.dp))
      .clickable { onCheckedChange(!checked) }
      .padding(horizontal = 4.dp)
      .testTag(tag)
  ) {
    Checkbox(
      checked = checked,
      onCheckedChange = null,
      colors = CheckboxDefaults.colors(
        checkedColor = AccentCyan,
        uncheckedColor = TextMuted,
        checkmarkColor = InnerTileBg
      ),
      modifier = Modifier.size(20.dp)
    )
    Spacer(modifier = Modifier.width(6.dp))
    Text(text = label, style = MaterialTheme.typography.bodySmall, color = TextMuted)
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PlanetLegendRow() {
  val items = listOf(
    "Photon-plasma core" to CoreGlowGold,
    "N₂ dense layer" to GasNitrogen,
    "He thermosphere" to GasHelium,
    "O₂ bio tint" to GasOxygen,
    "Arc nodes (6/12)" to ArcMagenta,
    "Counterweight" to MoonSlate
  )
  FlowRow(
    horizontalArrangement = Arrangement.spacedBy(12.dp),
    verticalArrangement = Arrangement.spacedBy(6.dp),
    modifier = Modifier.fillMaxWidth()
  ) {
    items.forEach { (label, dotColor) ->
      Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
          modifier = Modifier
            .size(9.dp)
            .clip(CircleShape)
            .background(dotColor)
        )
        Spacer(modifier = Modifier.width(5.dp))
        Text(text = label, style = MaterialTheme.typography.bodySmall, color = TextMuted)
      }
    }
  }
}

@Composable
fun LiveReadoutCard(
  params: SimulationParams,
  telemetry: DerivedTelemetry,
  modifier: Modifier = Modifier
) {
  GenesisPanel(modifier = modifier) {
    PanelTitle("Live Model Readout")

    val metrics = listOf(
      "P total" to "${"%.2f".format(telemetry.pTot)} kPa (${"%.2f".format(telemetry.atm)} atm)",
      "O₂ fraction" to "${"%.1f".format(telemetry.yO2 * 100)}% · ${"%.1f".format(params.pO2)} kPa",
      "Mean molar mass" to "${"%.2f".format(telemetry.mBar * 1000)} g/mol",
      "Density (surface)" to "${"%.3f".format(telemetry.rho)} kg/m³",
      "Scale height" to "${"%.1f".format(telemetry.scaleHeightKm)} km",
      "GEO radius / alt" to "${formatDistance(telemetry.geoRadiusM)} / ${if (telemetry.geoAltM < 0) "inside" else formatDistance(telemetry.geoAltM)}",
      "Schumann" to "${"%.2f".format(telemetry.fSchumann)} Hz · Q 1.002",
      "Arc voltage ∝" to "Φ·r² ∝ ${"%.2f".format(telemetry.arcVoltageFactor)} Φ"
    )

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
      metrics.chunked(2).forEach { pair ->
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          pair.forEach { (label, value) ->
            Column(
              modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(10.dp))
                .background(InnerTileBg)
                .border(1.dp, CardBorder, RoundedCornerShape(10.dp))
                .padding(horizontal = 10.dp, vertical = 8.dp)
            ) {
              Text(text = label, style = MaterialTheme.typography.bodySmall, color = TextMuted)
              Spacer(modifier = Modifier.height(2.dp))
              Text(
                text = value,
                style = MaterialTheme.typography.labelMedium,
                color = TextPrimary
              )
            }
          }
        }
      }
    }

    Spacer(modifier = Modifier.height(10.dp))

    Column(
      modifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(10.dp))
        .background(InnerTileBg)
        .border(1.dp, CardBorder, RoundedCornerShape(10.dp))
        .padding(10.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
      telemetry.verdicts.forEach { item ->
        val badgeColor = when (item.severity) {
          VerdictSeverity.OK -> StatusOk
          VerdictSeverity.WARN -> StatusWarn
          VerdictSeverity.BAD -> StatusBad
        }
        Row(
          verticalAlignment = Alignment.Top,
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          Text(
            text = item.badge,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = badgeColor,
            modifier = Modifier
              .clip(RoundedCornerShape(6.dp))
              .background(badgeColor.copy(alpha = 0.14f))
              .padding(horizontal = 6.dp, vertical = 2.dp)
          )
          Text(
            text = item.detail,
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary,
            modifier = Modifier.weight(1f)
          )
        }
      }
    }

    Spacer(modifier = Modifier.height(8.dp))
    FormulaChip("Ptotal=ΣPi · ρ=PM̄/RT · H=RT/M̄g · r=∛(GMT²/4π²) · ν=c/λ · V=Φ·r²")
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GlobalParametersCard(
  params: SimulationParams,
  onN2Change: (Double) -> Unit,
  onHeChange: (Double) -> Unit,
  onO2Change: (Double) -> Unit,
  onTempChange: (Double) -> Unit,
  onGravityChange: (Double) -> Unit,
  onMassChange: (Double) -> Unit,
  onRotChange: (Double) -> Unit,
  onArcCountChange: (Int) -> Unit,
  onReset: () -> Unit,
  onEarthCompare: () -> Unit,
  modifier: Modifier = Modifier
) {
  GenesisPanel(modifier = modifier) {
    PanelTitle("Global Parameters", trailing = "drive every tab + graph")

    ParamSliderRow(
      label = "N₂ partial pressure",
      valueText = "${"%.2f".format(params.pN2)} kPa",
      value = params.pN2.toFloat(),
      range = 0f..150f,
      accent = GasNitrogen,
      tag = "slider_n2",
      onValueChange = { onN2Change(it.toDouble()) }
    )
    ParamSliderRow(
      label = "He partial pressure",
      valueText = "${"%.3f".format(params.pHe)} kPa",
      value = params.pHe.toFloat(),
      range = 0f..150f,
      accent = GasHelium,
      tag = "slider_he",
      onValueChange = { onHeChange(it.toDouble()) }
    )
    ParamSliderRow(
      label = "O₂ partial pressure",
      valueText = "${"%.1f".format(params.pO2)} kPa",
      value = params.pO2.toFloat(),
      range = 0f..40f,
      accent = GasOxygen,
      tag = "slider_o2",
      onValueChange = { onO2Change(it.toDouble()) }
    )
    ParamSliderRow(
      label = "Surface Temperature",
      valueText = "${"%.0f".format(params.tempK)} K",
      value = params.tempK.toFloat(),
      range = 200f..320f,
      accent = AccentCyan,
      tag = "slider_temp",
      onValueChange = { onTempChange(it.roundToInt().toDouble()) }
    )
    ParamSliderRow(
      label = "Surface Gravity",
      valueText = "${"%.2f".format(params.gravity)} m/s²",
      value = params.gravity.toFloat(),
      range = 2f..12f,
      accent = AccentCyan,
      tag = "slider_gravity",
      onValueChange = { onGravityChange(it.toDouble()) }
    )
    ParamSliderRow(
      label = "Planet Mass (×10²⁴ kg)",
      valueText = "${"%.2f".format(params.massE24)}",
      value = params.massE24.toFloat(),
      range = 0.1f..10f,
      accent = AccentSky,
      tag = "slider_mass",
      onValueChange = { onMassChange(it.toDouble()) }
    )
    ParamSliderRow(
      label = "Rotation Period",
      valueText = "${"%.2f".format(params.rotDays)} days",
      value = params.rotDays.toFloat(),
      range = 0.2f..30f,
      accent = AccentPurple,
      tag = "slider_rotation",
      onValueChange = { onRotChange(it.toDouble()) }
    )

    Spacer(modifier = Modifier.height(6.dp))
    Text(
      text = "Arc Lattice Geometry",
      style = MaterialTheme.typography.bodySmall,
      color = TextMuted
    )
    Spacer(modifier = Modifier.height(6.dp))
    FlowRow(
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
      modifier = Modifier.fillMaxWidth()
    ) {
      listOf(6 to "6 · hexagonal", 12 to "12 · dodecahedron").forEach { (count, label) ->
        val selected = params.arcCount == count
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = if (selected) AccentCyan.copy(alpha = 0.16f) else InnerTileBg,
          border = BorderStroke(1.dp, if (selected) AccentCyan else CardBorder),
          modifier = Modifier
            .heightIn(min = 48.dp)
            .clickable { onArcCountChange(count) }
            .testTag("arc_option_$count")
        ) {
          Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
          ) {
            Text(
              text = label,
              style = MaterialTheme.typography.labelLarge,
              color = if (selected) AccentCyan else TextSecondary
            )
          }
        }
      }
    }

    Spacer(modifier = Modifier.height(12.dp))
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      OutlinedButton(
        onClick = onReset,
        border = BorderStroke(1.dp, CardBorder),
        colors = ButtonDefaults.outlinedButtonColors(
          containerColor = InnerTileBg,
          contentColor = TextPrimary
        ),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier
          .weight(1f)
          .heightIn(min = 48.dp)
          .testTag("reset_archive_button")
      ) {
        Text("Reset to archive")
      }
      OutlinedButton(
        onClick = onEarthCompare,
        border = BorderStroke(1.dp, CardBorder),
        colors = ButtonDefaults.outlinedButtonColors(
          containerColor = InnerTileBg,
          contentColor = AccentCyan
        ),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier
          .weight(1f)
          .heightIn(min = 48.dp)
          .testTag("earth_compare_button")
      ) {
        Text("Earth compare")
      }
    }
  }
}

@Composable
private fun ParamSliderRow(
  label: String,
  valueText: String,
  value: Float,
  range: ClosedFloatingPointRange<Float>,
  accent: Color,
  tag: String,
  onValueChange: (Float) -> Unit
) {
  Column(modifier = Modifier.fillMaxWidth()) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Text(text = label, style = MaterialTheme.typography.bodySmall, color = TextMuted)
      Text(
        text = valueText,
        style = MaterialTheme.typography.labelMedium,
        color = TextPrimary
      )
    }
    Slider(
      value = value.coerceIn(range.start, range.endInclusive),
      onValueChange = onValueChange,
      valueRange = range,
      colors = SliderDefaults.colors(
        thumbColor = accent,
        activeTrackColor = accent,
        inactiveTrackColor = CardBorder
      ),
      modifier = Modifier.testTag(tag)
    )
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DischargeControlsRow(
  params: SimulationParams,
  onStageChange: (Int) -> Unit,
  onPowerChange: (Int) -> Unit
) {
  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    Text(
      text = "Discharge sequence:",
      style = MaterialTheme.typography.bodySmall,
      color = TextMuted
    )
    FlowRow(
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
      modifier = Modifier.fillMaxWidth()
    ) {
      DISCHARGE_STAGE_LABELS.forEachIndexed { idx, label ->
        val selected = params.dischargeStage == idx
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = if (selected) AccentSky.copy(alpha = 0.22f) else InnerTileBg,
          border = BorderStroke(1.dp, if (selected) AccentCyan else CardBorder),
          modifier = Modifier
            .heightIn(min = 48.dp)
            .clickable { onStageChange(idx) }
            .testTag("discharge_stage_$idx")
        ) {
          Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
          ) {
            Text(
              text = label,
              style = MaterialTheme.typography.bodySmall.copy(
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
              ),
              color = if (selected) AccentCyan else TextSecondary
            )
          }
        }
      }
    }

    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      Text(
        text = "Arc power",
        style = MaterialTheme.typography.bodySmall,
        color = TextMuted
      )
      Slider(
        value = params.dischargePower.toFloat(),
        onValueChange = { onPowerChange(it.roundToInt()) },
        valueRange = 0f..100f,
        colors = SliderDefaults.colors(
          thumbColor = AccentCyan,
          activeTrackColor = AccentCyan,
          inactiveTrackColor = CardBorder
        ),
        modifier = Modifier
          .weight(1f)
          .testTag("discharge_power_slider")
      )
      Text(
        text = "${params.dischargePower}%",
        style = MaterialTheme.typography.labelMedium,
        color = TextPrimary
      )
    }
  }
}

data class TableRow(val cells: List<String>, val statusColor: Color? = null)

@Composable
fun ScientificTable(
  headers: List<String>,
  rows: List<TableRow>,
  modifier: Modifier = Modifier
) {
  Column(modifier = modifier.fillMaxWidth()) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(vertical = 6.dp),
      horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      headers.forEachIndexed { idx, h ->
        Text(
          text = h.uppercase(),
          style = MaterialTheme.typography.labelSmall.copy(
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.8.sp
          ),
          color = TextMuted,
          modifier = Modifier.weight(if (idx == 0) 1.0f else 1.25f)
        )
      }
    }
    HorizontalDivider(color = CardBorder)
    rows.forEach { row ->
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(vertical = 7.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        row.cells.forEachIndexed { idx, cell ->
          val isLast = idx == row.cells.lastIndex
          Text(
            text = cell,
            style = if (idx == 1) MaterialTheme.typography.labelMedium else MaterialTheme.typography.bodySmall,
            color = if (isLast && row.statusColor != null) row.statusColor else TextSecondary,
            fontWeight = if (isLast && row.statusColor != null) FontWeight.Bold else FontWeight.Normal,
            modifier = Modifier.weight(if (idx == 0) 1.0f else 1.25f)
          )
        }
      }
      HorizontalDivider(color = CardBorder.copy(alpha = 0.6f))
    }
  }
}
