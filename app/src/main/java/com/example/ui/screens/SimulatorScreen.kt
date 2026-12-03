package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.ui.theme.AccentPurple
import com.example.ui.theme.AccentSky
import com.example.R
import com.example.model.DerivedTelemetry
import com.example.model.PROTOCOL_SLIDES
import com.example.model.SimulationParams
import com.example.ui.components.DischargeControlsRow
import com.example.ui.components.GenesisPanel
import com.example.ui.components.GlobalParametersCard
import com.example.ui.components.LayerToggleCheck
import com.example.ui.components.LiveReadoutCard
import com.example.ui.components.PlanetLegendRow
import com.example.ui.components.PlanetSimulationCanvas
import com.example.ui.theme.AccentCyan
import com.example.ui.theme.CardBorder
import com.example.ui.theme.InnerTileBg
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.GenesisViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SimulatorScreen(
  params: SimulationParams,
  telemetry: DerivedTelemetry,
  currentSlideIndex: Int,
  viewModel: GenesisViewModel,
  onAskGeminiTelemetry: () -> Unit,
  modifier: Modifier = Modifier
) {
  val scrollState = rememberScrollState()
  val slideTitle = PROTOCOL_SLIDES.getOrNull(currentSlideIndex)?.shortTitle ?: "Phase 2"
  val dischargeTag = when (params.dischargeStage) {
    0 -> "dormant"
    1 -> "pre-ionization"
    2 -> "stratification"
    else -> "locked"
  }

  Column(
    modifier = modifier
      .fillMaxSize()
      .verticalScroll(scrollState)
      .padding(horizontal = 16.dp, vertical = 14.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp)
  ) {
    // Hero banner
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
      Text(
        text = stringResource(R.string.hero_kicker),
        style = MaterialTheme.typography.titleSmall,
        color = AccentCyan
      )
      Text(
        text = stringResource(R.string.hero_title),
        style = MaterialTheme.typography.displaySmall,
        color = TextPrimary
      )
      Text(
        text = stringResource(R.string.hero_subtitle),
        style = MaterialTheme.typography.bodyMedium,
        color = TextMuted
      )
      Spacer(modifier = Modifier.height(2.dp))
      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
      ) {
        listOf(
          "● Photon-Plasma Core (stellar-negated)",
          "● Tesla Arc Shield",
          "● 9-Cycle Genesis",
          "● Tree of Life"
        ).forEach { badge ->
          Text(
            text = badge,
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary,
            modifier = Modifier
              .clip(RoundedCornerShape(999.dp))
              .background(InnerTileBg)
              .border(1.dp, CardBorder, RoundedCornerShape(999.dp))
              .padding(horizontal = 10.dp, vertical = 5.dp)
          )
        }
      }
    }

    // Adaptive Grid: 2 columns on wide/tablet, stacked on phone
    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
      val isWide = maxWidth >= 820.dp
      if (isWide) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(14.dp),
          verticalAlignment = Alignment.Top
        ) {
          PlanetViewportPanel(
            params = params,
            telemetry = telemetry,
            phasePill = "$slideTitle · $dischargeTag",
            viewModel = viewModel,
            modifier = Modifier.weight(1.22f)
          )
          Column(
            modifier = Modifier.weight(0.95f),
            verticalArrangement = Arrangement.spacedBy(14.dp)
          ) {
            LiveReadoutCard(params = params, telemetry = telemetry)
            GeminiAuditButton(onClick = onAskGeminiTelemetry)
            GlobalParametersPanelWrapper(params = params, viewModel = viewModel)
          }
        }
      } else {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 640.dp)
            .align(Alignment.TopCenter),
          verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
          PlanetViewportPanel(
            params = params,
            telemetry = telemetry,
            phasePill = "$slideTitle · $dischargeTag",
            viewModel = viewModel
          )
          LiveReadoutCard(params = params, telemetry = telemetry)
          GeminiAuditButton(onClick = onAskGeminiTelemetry)
          GlobalParametersPanelWrapper(params = params, viewModel = viewModel)
        }
      }
    }

    Spacer(modifier = Modifier.height(12.dp))
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PlanetViewportPanel(
  params: SimulationParams,
  telemetry: DerivedTelemetry,
  phasePill: String,
  viewModel: GenesisViewModel,
  modifier: Modifier = Modifier
) {
  GenesisPanel(modifier = modifier) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Text(
        text = "SIMULATED MODEL — PLANET VIEW",
        style = MaterialTheme.typography.titleSmall,
        color = TextMuted
      )
      Text(
        text = phasePill,
        style = MaterialTheme.typography.bodySmall,
        color = AccentCyan,
        modifier = Modifier
          .clip(RoundedCornerShape(999.dp))
          .background(Color(0xFF0E2A3A))
          .border(1.dp, Color(0xFF1E4B63), RoundedCornerShape(999.dp))
          .padding(horizontal = 10.dp, vertical = 4.dp)
      )
    }

    Spacer(modifier = Modifier.height(8.dp))

    FlowRow(
      horizontalArrangement = Arrangement.spacedBy(6.dp),
      verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
      LayerToggleCheck("Arcs", params.showArcs, viewModel::toggleArcs, "toggle_arcs")
      LayerToggleCheck("Magnetosphere", params.showField, viewModel::toggleField, "toggle_field")
      LayerToggleCheck("Layers", params.showLayers, viewModel::toggleLayers, "toggle_layers")
      LayerToggleCheck("Animate", params.animate, viewModel::toggleAnimate, "toggle_animate")
    }

    Spacer(modifier = Modifier.height(8.dp))

    PlanetSimulationCanvas(
      params = params,
      telemetry = telemetry,
      contentDesc = stringResource(R.string.cd_planet_simulation)
    )

    Spacer(modifier = Modifier.height(10.dp))
    PlanetLegendRow()
    Spacer(modifier = Modifier.height(12.dp))

    DischargeControlsRow(
      params = params,
      onStageChange = viewModel::updateDischargeStage,
      onPowerChange = viewModel::updateDischargePower
    )
  }
}

@Composable
private fun GlobalParametersPanelWrapper(
  params: SimulationParams,
  viewModel: GenesisViewModel
) {
  GlobalParametersCard(
    params = params,
    onN2Change = viewModel::updatePN2,
    onHeChange = viewModel::updatePHe,
    onO2Change = viewModel::updatePO2,
    onTempChange = viewModel::updateTempK,
    onGravityChange = viewModel::updateGravity,
    onMassChange = viewModel::updateMassE24,
    onRotChange = viewModel::updateRotDays,
    onArcCountChange = viewModel::updateArcCount,
    onReset = viewModel::resetToArchive,
    onEarthCompare = viewModel::applyEarthCompare
  )
}

@Composable
private fun GeminiAuditButton(onClick: () -> Unit) {
  Box(
    contentAlignment = Alignment.Center,
    modifier = Modifier
      .fillMaxWidth()
      .heightIn(min = 50.dp)
      .clip(RoundedCornerShape(14.dp))
      .background(Brush.linearGradient(listOf(AccentSky, AccentPurple)))
      .clickable(onClick = onClick)
      .padding(horizontal = 16.dp, vertical = 12.dp)
      .testTag("simulator_ask_gemini_button")
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.Center
    ) {
      Icon(
        imageVector = Icons.Default.AutoAwesome,
        contentDescription = null,
        tint = Color.White,
        modifier = Modifier.size(18.dp)
      )
      Spacer(modifier = Modifier.width(8.dp))
      Text(
        text = "Audit Telemetry & Ask Gemini AI",
        style = MaterialTheme.typography.labelLarge,
        color = Color.White
      )
    }
  }
}
