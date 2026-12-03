package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DocumentScanner
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.model.DerivedTelemetry
import com.example.model.SimulationParams
import com.example.ui.components.GenesisPanel
import com.example.ui.components.PanelTitle
import com.example.ui.theme.AccentCyan
import com.example.ui.theme.AccentPurple
import com.example.ui.theme.AccentSky
import com.example.ui.theme.CardBorder
import com.example.ui.theme.InnerTileBg
import com.example.ui.theme.SpaceBg
import com.example.ui.theme.StatusBad
import com.example.ui.theme.StatusOk
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.AnalysisPreset
import com.example.viewmodel.GeminiAdvisorViewModel
import com.example.viewmodel.VisionAnalysisViewModel
import com.example.viewmodel.VisionUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VisionLabScreen(
  params: SimulationParams,
  telemetry: DerivedTelemetry,
  visionViewModel: VisionAnalysisViewModel,
  advisorViewModel: GeminiAdvisorViewModel,
  onApplyCalibration: (Double, Double, Double, Double, Double, Double, Int) -> Unit,
  initialMode: Int = 0,
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  val selectedBitmap = visionViewModel.selectedBitmap.collectAsStateWithLifecycle().value
  val activePreset = visionViewModel.preset.collectAsStateWithLifecycle().value
  val customPrompt = visionViewModel.customPrompt.collectAsStateWithLifecycle().value
  val includeCalibration = visionViewModel.includeCalibration.collectAsStateWithLifecycle().value
  val uiState = visionViewModel.uiState.collectAsStateWithLifecycle().value
  var selectedMode by rememberSaveable(initialMode) { mutableIntStateOf(initialMode) }

  // Zero-permission Android Photo Picker
  val photoPickerLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.PickVisualMedia()
  ) { uri ->
    if (uri != null) {
      visionViewModel.loadImageFromUri(context, uri)
    }
  }

  val scrollState = rememberScrollState()

  Column(
    modifier = modifier
      .fillMaxSize()
      .verticalScroll(scrollState)
      .padding(horizontal = 16.dp, vertical = 14.dp),
    horizontalAlignment = Alignment.CenterHorizontally
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .widthIn(max = 760.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
      Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
          text = "GEMINI AI LAB // FIREBASE AI LOGIC",
          style = MaterialTheme.typography.titleSmall,
          color = AccentCyan
        )
        Text(
          text = "Genesis AI & Multimodal Vision",
          style = MaterialTheme.typography.headlineMedium,
          color = TextPrimary
        )
        Text(
          text = "Analyze uploaded photos with gemini-4-neon or synthesize custom planetary calibrations and stream scientific answers with gemini-3.8-flash.",
          style = MaterialTheme.typography.bodyMedium,
          color = TextMuted
        )
      }

      // Segmented Mode Switcher: Photo Scan vs Protocol AI
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(12.dp))
          .background(InnerTileBg)
          .border(1.dp, CardBorder, RoundedCornerShape(12.dp))
          .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
      ) {
        listOf(
          Triple(0, "Photo Scan", Icons.Default.DocumentScanner),
          Triple(1, "Protocol AI", Icons.Default.Chat)
        ).forEach { (idx, label, icon) ->
          val active = selectedMode == idx
          Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
              .weight(1f)
              .heightIn(min = 48.dp)
              .clip(RoundedCornerShape(10.dp))
              .background(
                if (active) Brush.linearGradient(listOf(AccentSky, AccentPurple))
                else Brush.linearGradient(listOf(Color.Transparent, Color.Transparent))
              )
              .clickable { selectedMode = idx }
              .testTag("gemini_mode_$idx")
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
              Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (active) Color.White else TextMuted,
                modifier = Modifier.size(18.dp)
              )
              Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (active) Color.White else TextSecondary
              )
            }
          }
        }
      }

      if (selectedMode == 1) {
        GeminiAdvisorPane(
          params = params,
          telemetry = telemetry,
          advisorViewModel = advisorViewModel,
          onApplyCalibration = onApplyCalibration
        )
      } else {

      // Photo Picker Card
      GenesisPanel {
        PanelTitle("1 · Source Photo")

        if (selectedBitmap != null) {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 200.dp, max = 320.dp)
              .clip(RoundedCornerShape(12.dp))
              .background(InnerTileBg)
              .border(1.dp, CardBorder, RoundedCornerShape(12.dp))
          ) {
            Image(
              bitmap = selectedBitmap.asImageBitmap(),
              contentDescription = stringResource(R.string.cd_selected_image),
              contentScale = ContentScale.Fit,
              modifier = Modifier.fillMaxSize()
            )
          }
          Spacer(modifier = Modifier.height(10.dp))
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
          ) {
            OutlinedButton(
              onClick = {
                photoPickerLauncher.launch(
                  PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                )
              },
              border = BorderStroke(1.dp, CardBorder),
              colors = ButtonDefaults.outlinedButtonColors(
                containerColor = InnerTileBg,
                contentColor = AccentCyan
              ),
              shape = RoundedCornerShape(10.dp),
              modifier = Modifier
                .weight(1f)
                .heightIn(min = 48.dp)
                .testTag("change_photo_button")
            ) {
              Icon(Icons.Default.PhotoLibrary, contentDescription = null)
              Spacer(modifier = Modifier.width(6.dp))
              Text("Replace Photo")
            }
            OutlinedButton(
              onClick = visionViewModel::clearSelection,
              border = BorderStroke(1.dp, CardBorder),
              colors = ButtonDefaults.outlinedButtonColors(
                containerColor = InnerTileBg,
                contentColor = TextMuted
              ),
              shape = RoundedCornerShape(10.dp),
              modifier = Modifier
                .heightIn(min = 48.dp)
                .testTag("clear_photo_button")
            ) {
              Icon(Icons.Default.Clear, contentDescription = "Clear selected image")
            }
          }
        } else {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(12.dp))
              .background(InnerTileBg)
              .border(1.dp, CardBorder, RoundedCornerShape(12.dp))
              .clickable {
                photoPickerLauncher.launch(
                  PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                )
              }
              .padding(vertical = 32.dp, horizontal = 16.dp)
              .testTag("upload_photo_area"),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
          ) {
            Icon(
              imageVector = Icons.Default.DocumentScanner,
              contentDescription = null,
              tint = AccentCyan,
              modifier = Modifier.size(44.dp)
            )
            Text(
              text = "Tap to upload a photo from your device",
              style = MaterialTheme.typography.titleMedium,
              color = TextPrimary
            )
            Text(
              text = "Uses Android Photo Picker — no storage permissions required",
              style = MaterialTheme.typography.bodySmall,
              color = TextMuted
            )
          }
        }
      }

      // Analysis Preset & Prompt Controls
      GenesisPanel {
        PanelTitle("2 · Analysis Mode & Calibration")
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
          modifier = Modifier.fillMaxWidth()
        ) {
          AnalysisPreset.entries.forEach { item ->
            val selected = item == activePreset
            Surface(
              shape = RoundedCornerShape(10.dp),
              color = if (selected) AccentCyan.copy(alpha = 0.16f) else InnerTileBg,
              border = BorderStroke(1.dp, if (selected) AccentCyan else CardBorder),
              modifier = Modifier
                .heightIn(min = 48.dp)
                .clickable { visionViewModel.selectPreset(item) }
                .testTag("preset_${item.name.lowercase()}")
            ) {
              Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
              ) {
                Text(
                  text = item.shortLabel,
                  style = MaterialTheme.typography.labelLarge,
                  color = if (selected) AccentCyan else TextSecondary
                )
              }
            }
          }
        }

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
          value = customPrompt,
          onValueChange = visionViewModel::updateCustomPrompt,
          label = { Text("Optional question or scientific focus") },
          placeholder = { Text("e.g., Assess atmospheric scattering or soil suitability...") },
          colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = AccentCyan,
            unfocusedBorderColor = CardBorder,
            focusedTextColor = TextPrimary,
            unfocusedTextColor = TextPrimary,
            focusedLabelColor = AccentCyan,
            unfocusedLabelColor = TextMuted
          ),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("vision_prompt_input")
        )

        Spacer(modifier = Modifier.height(10.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "Inject live Genesis calibration",
              style = MaterialTheme.typography.bodyMedium,
              color = TextPrimary
            )
            Text(
              text = "N₂ ${"%.1f".format(params.pN2)} · He ${"%.1f".format(params.pHe)} · O₂ ${"%.1f".format(params.pO2)} kPa (${"%.2f".format(telemetry.atm)} atm)",
              style = MaterialTheme.typography.labelSmall,
              color = TextMuted
            )
          }
          Switch(
            checked = includeCalibration,
            onCheckedChange = visionViewModel::toggleIncludeCalibration,
            colors = SwitchDefaults.colors(
              checkedThumbColor = SpaceBg,
              checkedTrackColor = AccentCyan
            ),
            modifier = Modifier.testTag("calibration_context_switch")
          )
        }

        Spacer(modifier = Modifier.height(12.dp))

        val isRunning = uiState is VisionUiState.Loading || uiState is VisionUiState.Streaming
        Box(
          contentAlignment = Alignment.Center,
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 50.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(
              if (selectedBitmap != null && !isRunning) {
                Brush.linearGradient(listOf(AccentSky, AccentPurple))
              } else {
                Brush.linearGradient(listOf(InnerTileBg, InnerTileBg))
              }
            )
            .then(
              if (selectedBitmap == null || isRunning) Modifier.border(1.dp, CardBorder, RoundedCornerShape(12.dp))
              else Modifier
            )
            .clickable(enabled = selectedBitmap != null && !isRunning) {
              visionViewModel.analyzeImage(params, telemetry)
            }
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .testTag("analyze_image_button")
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            if (isRunning) {
              CircularProgressIndicator(
                color = AccentCyan,
                strokeWidth = 2.dp,
                modifier = Modifier.size(18.dp)
              )
              Text(
                text = "Analyzing with gemini-4-neon...",
                style = MaterialTheme.typography.labelLarge,
                color = AccentCyan
              )
            } else {
              Icon(
                imageVector = Icons.Default.AutoAwesome,
                contentDescription = null,
                tint = if (selectedBitmap != null) Color.White else TextMuted
              )
              Text(
                text = if (selectedBitmap != null) "Analyze Photo with Gemini" else "Select a Photo Above First",
                style = MaterialTheme.typography.labelLarge,
                color = if (selectedBitmap != null) Color.White else TextMuted
              )
            }
          }
        }
      }

      // Result / Streaming / Error Card
      when (uiState) {
        is VisionUiState.Idle -> {
          GenesisPanel {
            PanelTitle("3 · Gemini Output")
            Text(
              text = "Upload an image and tap Analyze Photo with Gemini to inspect terrain, clouds, biology, or laboratory diagrams.",
              style = MaterialTheme.typography.bodyMedium,
              color = TextMuted
            )
          }
        }
        is VisionUiState.Loading -> {
          GenesisPanel {
            PanelTitle("3 · Gemini Output", trailing = "connecting...")
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
              CircularProgressIndicator(
                color = AccentCyan,
                strokeWidth = 2.5.dp,
                modifier = Modifier.size(20.dp)
              )
              Text(
                text = "Sending image payload to gemini-4-neon...",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
              )
            }
          }
        }
        is VisionUiState.Streaming -> {
          GenesisPanel(borderColor = AccentCyan) {
            PanelTitle("3 · Gemini Output", trailing = "streaming")
            Text(
              text = uiState.text,
              style = MaterialTheme.typography.bodyMedium,
              color = TextPrimary
            )
          }
        }
        is VisionUiState.Success -> {
          GenesisPanel(borderColor = StatusOk.copy(alpha = 0.6f)) {
            PanelTitle("3 · Gemini Output", color = StatusOk, trailing = "complete")
            Text(
              text = uiState.text,
              style = MaterialTheme.typography.bodyMedium,
              color = TextPrimary
            )
          }
        }
        is VisionUiState.Error -> {
          GenesisPanel(borderColor = StatusBad) {
            PanelTitle("3 · Analysis Error", color = StatusBad)
            Text(
              text = uiState.message,
              style = MaterialTheme.typography.bodyMedium,
              color = StatusBad
            )
          }
        }
      }
      } // end Photo Scan mode

      Spacer(modifier = Modifier.height(12.dp))
    }
  }
}
