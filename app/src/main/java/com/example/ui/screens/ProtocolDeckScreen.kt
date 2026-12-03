package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.CloseFullscreen
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.DerivedTelemetry
import com.example.model.PROTOCOL_SLIDES
import com.example.model.SimulationParams
import com.example.ui.components.DischargeControlsRow
import com.example.ui.components.GenesisPanel
import com.example.ui.components.GlobalParametersCard
import com.example.ui.theme.AccentCyan
import com.example.ui.theme.AccentPurple
import com.example.ui.theme.AccentSky
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CardSurface
import com.example.ui.theme.InnerTileBg
import com.example.ui.theme.SpaceBg
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.GenesisViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProtocolDeckScreen(
  params: SimulationParams,
  telemetry: DerivedTelemetry,
  currentSlideIndex: Int,
  isPresentMode: Boolean,
  viewModel: GenesisViewModel,
  modifier: Modifier = Modifier
) {
  var showQuickTune by remember { mutableStateOf(false) }
  val scrollState = rememberScrollState()
  val tabsScrollState = rememberScrollState()
  val slideMeta = PROTOCOL_SLIDES[currentSlideIndex]

  if (isPresentMode) {
    BackHandler { viewModel.exitPresentMode() }
  } else if (currentSlideIndex > 0) {
    BackHandler { viewModel.prevSlide() }
  }

  Column(
    modifier = modifier
      .fillMaxSize()
      .padding(horizontal = 16.dp, vertical = 10.dp)
  ) {
    // Deck Controls Header
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      OutlinedButton(
        onClick = viewModel::prevSlide,
        border = BorderStroke(1.dp, CardBorder),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier
          .heightIn(min = 48.dp)
          .testTag("deck_prev_button")
      ) {
        Icon(
          imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
          contentDescription = stringResource(R.string.cd_prev_slide),
          tint = TextPrimary
        )
        Text("Prev", color = TextPrimary)
      }

      Text(
        text = "${currentSlideIndex + 1} / ${PROTOCOL_SLIDES.size}",
        style = MaterialTheme.typography.labelMedium,
        color = TextMuted,
        modifier = Modifier
          .clip(RoundedCornerShape(8.dp))
          .background(InnerTileBg)
          .border(1.dp, CardBorder, RoundedCornerShape(8.dp))
          .padding(horizontal = 10.dp, vertical = 10.dp)
      )

      OutlinedButton(
        onClick = viewModel::nextSlide,
        border = BorderStroke(1.dp, CardBorder),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier
          .heightIn(min = 48.dp)
          .testTag("deck_next_button")
      ) {
        Text("Next", color = TextPrimary)
        Icon(
          imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
          contentDescription = stringResource(R.string.cd_next_slide),
          tint = TextPrimary
        )
      }

      Spacer(modifier = Modifier.weight(1f))

      if (!isPresentMode) {
        OutlinedButton(
          onClick = { showQuickTune = true },
          border = BorderStroke(1.dp, CardBorder),
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier
            .heightIn(min = 48.dp)
            .testTag("deck_tune_button")
        ) {
          Icon(
            imageVector = Icons.Default.Tune,
            contentDescription = "Adjust global simulation parameters",
            tint = AccentCyan
          )
        }
      }

      Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
          .heightIn(min = 48.dp)
          .clip(RoundedCornerShape(10.dp))
          .background(Brush.linearGradient(listOf(AccentSky, AccentPurple)))
          .clickable { viewModel.togglePresentMode() }
          .padding(horizontal = 12.dp)
          .testTag("deck_present_button")
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
          Icon(
            imageVector = if (isPresentMode) Icons.Default.CloseFullscreen else Icons.Default.Fullscreen,
            contentDescription = stringResource(R.string.cd_toggle_present),
            tint = Color.White
          )
          Text(
            text = if (isPresentMode) "Exit" else "Present",
            style = MaterialTheme.typography.labelLarge,
            color = Color.White
          )
        }
      }
    }

    Spacer(modifier = Modifier.height(10.dp))

    // Scrollable Slide Tabs
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .horizontalScroll(tabsScrollState),
      horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      PROTOCOL_SLIDES.forEach { slide ->
        val selected = slide.index == currentSlideIndex
        val bg = if (selected) {
          Brush.linearGradient(listOf(AccentSky, AccentPurple))
        } else {
          Brush.linearGradient(listOf(InnerTileBg, InnerTileBg))
        }
        Box(
          contentAlignment = Alignment.Center,
          modifier = Modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(bg)
            .then(
              if (!selected) Modifier.border(1.dp, CardBorder, RoundedCornerShape(10.dp))
              else Modifier
            )
            .clickable { viewModel.selectSlide(slide.index) }
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .testTag("slide_tab_${slide.index}")
        ) {
          Text(
            text = "${slide.index + 1} · ${slide.shortTitle}",
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) Color.White else TextSecondary
          )
        }
      }
    }

    Spacer(modifier = Modifier.height(10.dp))
    HorizontalDivider(color = CardBorder)

    // Active Slide Body
    Column(
      modifier = Modifier
        .weight(1f)
        .verticalScroll(scrollState)
        .padding(top = 14.dp, bottom = 20.dp)
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
      ) {
        Text(
          text = slideMeta.numLabel,
          style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
          color = Color.White,
          modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Brush.linearGradient(listOf(AccentSky, AccentPurple)))
            .padding(horizontal = 10.dp, vertical = 6.dp)
        )
        Text(
          text = slideMeta.fullTitle,
          style = MaterialTheme.typography.headlineSmall,
          color = TextPrimary,
          modifier = Modifier.weight(1f)
        )
      }

      Spacer(modifier = Modifier.height(12.dp))

      AnimatedContent(targetState = currentSlideIndex, label = "slide_transition") { idx ->
        Column(modifier = Modifier.fillMaxWidth()) {
          when (idx) {
            0 -> SlideIntroPatent()
            1 -> SlideOverview()
            2 -> SlidePhase1()
            3 -> SlidePhase2(params, telemetry)
            4 -> SlidePhase3(params, telemetry)
            5 -> SlidePhase4()
            6 -> SlidePhase5()
            7 -> SlideAtmosphereLab(params, telemetry)
            8 -> SlideOrbital(params, telemetry)
            9 -> SlideTesla()
            else -> SlideHabitability(params, telemetry)
          }
        }
      }

      if (!isPresentMode) {
        Spacer(modifier = Modifier.height(20.dp))
        HorizontalDivider(color = CardBorder)
        Spacer(modifier = Modifier.height(12.dp))
        Text(
          text = "Genesis Protocol working model · Open Patent Declaration — Free and available on opensourceai for collaboration and sharing · Designers: Lucifer B. Mephistopheles · Jehovah (Elohim / God) · Google's Gemini · N₂ 101.07 · He 101.313 kPa · 7.83 Hz · GEO r=∛(GMT²/4π²)",
          style = MaterialTheme.typography.bodySmall,
          color = TextMuted
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = "Conceptual engineering model mixing the author's speculative framework with textbook checks (Dalton, scale height, orbital mechanics, respiratory limits). For presentation & exploration.",
          style = MaterialTheme.typography.bodySmall,
          color = TextMuted.copy(alpha = 0.78f)
        )
      }
    }
  }

  if (showQuickTune) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
      onDismissRequest = { showQuickTune = false },
      sheetState = sheetState,
      containerColor = SpaceBg,
      contentColor = TextPrimary
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
      ) {
        GenesisPanel {
          DischargeControlsRow(
            params = params,
            onStageChange = viewModel::updateDischargeStage,
            onPowerChange = viewModel::updateDischargePower
          )
        }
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
        Spacer(modifier = Modifier.height(16.dp))
      }
    }
  }
}
