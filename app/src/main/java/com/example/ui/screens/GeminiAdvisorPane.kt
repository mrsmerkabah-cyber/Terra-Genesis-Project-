package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.DerivedTelemetry
import com.example.model.SimulationParams
import com.example.ui.components.GenesisPanel
import com.example.ui.components.PanelTitle
import com.example.ui.theme.AccentCyan
import com.example.ui.theme.AccentPurple
import com.example.ui.theme.AccentSky
import com.example.ui.theme.CardBorder
import com.example.ui.theme.InnerTileBg
import com.example.ui.theme.StatusBad
import com.example.ui.theme.StatusOk
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.AdvisorUiState
import com.example.viewmodel.CalibrationGenState
import com.example.viewmodel.GeminiAdvisorViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GeminiAdvisorPane(
  params: SimulationParams,
  telemetry: DerivedTelemetry,
  advisorViewModel: GeminiAdvisorViewModel,
  onApplyCalibration: (Double, Double, Double, Double, Double, Double, Int) -> Unit,
  modifier: Modifier = Modifier
) {
  val messages by advisorViewModel.messages.collectAsStateWithLifecycle()
  val chatState by advisorViewModel.chatState.collectAsStateWithLifecycle()
  val calibrationState by advisorViewModel.calibrationState.collectAsStateWithLifecycle()

  var chatInput by remember { mutableStateOf("") }
  var targetInput by remember { mutableStateOf("") }
  var appliedNotice by remember { mutableStateOf<String?>(null) }

  val quickPrompts = listOf(
    "Audit current atmosphere & habitability",
    "Optimize O₂ for ~2 atm Heliox",
    "Explain Phase 2 Oxyhedron arc shield",
    "Adapt parameters for high-lift avian biosphere"
  )

  Column(
    modifier = modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(14.dp)
  ) {
    // 1. Structured Calibration Generator
    GenesisPanel {
      PanelTitle("1 · AI World Calibration Generator", trailing = "structured JSON")
      Text(
        text = "Describe a target species or planetary biome and Gemini will synthesize custom gas pressures, gravity, rotation, and arc lattice parameters.",
        style = MaterialTheme.typography.bodySmall,
        color = TextMuted
      )
      Spacer(modifier = Modifier.height(8.dp))
      OutlinedTextField(
        value = targetInput,
        onValueChange = { targetInput = it },
        label = { Text("Target species or world profile") },
        placeholder = { Text("e.g., High-gravity ocean world for bioluminescent fauna") },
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
          .testTag("gemini_target_input")
      )
      Spacer(modifier = Modifier.height(10.dp))

      val isGenerating = calibrationState is CalibrationGenState.Loading
      Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
          .fillMaxWidth()
          .heightIn(min = 48.dp)
          .clip(RoundedCornerShape(12.dp))
          .background(
            if (!isGenerating) Brush.linearGradient(listOf(AccentSky, AccentPurple))
            else Brush.linearGradient(listOf(InnerTileBg, InnerTileBg))
          )
          .clickable(enabled = !isGenerating) {
            appliedNotice = null
            advisorViewModel.generateCalibrationPreset(targetInput)
          }
          .padding(horizontal = 16.dp, vertical = 12.dp)
          .testTag("generate_calibration_button")
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          if (isGenerating) {
            CircularProgressIndicator(
              color = AccentCyan,
              strokeWidth = 2.dp,
              modifier = Modifier.size(18.dp)
            )
            Text("Synthesizing calibration...", style = MaterialTheme.typography.labelLarge, color = AccentCyan)
          } else {
            Icon(Icons.Default.Tune, contentDescription = null, tint = Color.White)
            Text("Generate Calibration Preset", style = MaterialTheme.typography.labelLarge, color = Color.White)
          }
        }
      }

      when (val state = calibrationState) {
        is CalibrationGenState.Success -> {
          val cal = state.calibration
          Spacer(modifier = Modifier.height(10.dp))
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(12.dp))
              .background(InnerTileBg)
              .border(1.dp, AccentCyan.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
              .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
          ) {
            Text(text = cal.title, style = MaterialTheme.typography.titleMedium, color = AccentCyan)
            Text(text = cal.rationale, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            Text(
              text = "N₂ ${"%.1f".format(cal.pN2)} kPa · He ${"%.1f".format(cal.pHe)} kPa · O₂ ${"%.1f".format(cal.pO2)} kPa · T ${"%.0f".format(cal.tempK)} K · g ${"%.2f".format(cal.gravity)} m/s² · Rot ${"%.2f".format(cal.rotDays)} d · ${cal.arcCount} arcs",
              style = MaterialTheme.typography.labelSmall,
              color = TextPrimary
            )
            Spacer(modifier = Modifier.height(4.dp))
            OutlinedButton(
              onClick = {
                onApplyCalibration(
                  cal.pN2,
                  cal.pHe,
                  cal.pO2,
                  cal.tempK,
                  cal.gravity,
                  cal.rotDays,
                  cal.arcCount
                )
                appliedNotice = "Applied \"${cal.title}\" to live Simulator."
              },
              border = BorderStroke(1.dp, StatusOk),
              colors = ButtonDefaults.outlinedButtonColors(
                containerColor = StatusOk.copy(alpha = 0.14f),
                contentColor = StatusOk
              ),
              shape = RoundedCornerShape(10.dp),
              modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("apply_calibration_button")
            ) {
              Icon(Icons.Default.CheckCircle, contentDescription = null)
              Spacer(modifier = Modifier.width(6.dp))
              Text("Apply to Live Simulator")
            }
            if (appliedNotice != null) {
              Text(
                text = appliedNotice.orEmpty(),
                style = MaterialTheme.typography.bodySmall,
                color = StatusOk
              )
            }
          }
        }
        is CalibrationGenState.Error -> {
          Spacer(modifier = Modifier.height(8.dp))
          Text(text = state.message, style = MaterialTheme.typography.bodySmall, color = StatusBad)
        }
        else -> Unit
      }
    }

    // 2. Streaming Multi-Turn Protocol Assistant
    GenesisPanel {
      PanelTitle("2 · Protocol Scientific Chat", trailing = "gemini-3.8-flash")
      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth()
      ) {
        quickPrompts.forEachIndexed { idx, qp ->
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = InnerTileBg,
            border = BorderStroke(1.dp, CardBorder),
            modifier = Modifier
              .heightIn(min = 48.dp)
              .clickable(enabled = chatState !is AdvisorUiState.Loading && chatState !is AdvisorUiState.Streaming) {
                advisorViewModel.sendMessage(qp, params, telemetry)
              }
              .testTag("quick_prompt_$idx")
          ) {
            Box(
              contentAlignment = Alignment.Center,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
            ) {
              Text(text = qp, style = MaterialTheme.typography.bodySmall, color = AccentCyan)
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      if (messages.isEmpty()) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(InnerTileBg)
            .border(1.dp, CardBorder, RoundedCornerShape(12.dp))
            .padding(14.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
          Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = AccentCyan)
          Text(
            text = "Ask Gemini about any Genesis phase, Dalton gas mix, orbital counterweight, or habitability check.",
            style = MaterialTheme.typography.bodySmall,
            color = TextMuted
          )
        }
      } else {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          messages.forEach { msg ->
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(if (msg.isUser) AccentSky.copy(alpha = 0.14f) else InnerTileBg)
                .border(
                  1.dp,
                  if (msg.isUser) AccentCyan.copy(alpha = 0.45f) else CardBorder,
                  RoundedCornerShape(12.dp)
                )
                .padding(10.dp)
            ) {
              Text(
                text = if (msg.isUser) "YOU" else "GEMINI",
                style = MaterialTheme.typography.labelSmall,
                color = if (msg.isUser) AccentCyan else AccentPurple
              )
              Spacer(modifier = Modifier.height(3.dp))
              Text(
                text = msg.text,
                style = MaterialTheme.typography.bodyMedium,
                color = TextPrimary
              )
            }
          }
        }
      }

      if (chatState is AdvisorUiState.Loading) {
        Spacer(modifier = Modifier.height(8.dp))
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          CircularProgressIndicator(color = AccentCyan, strokeWidth = 2.dp, modifier = Modifier.size(16.dp))
          Text("Querying Gemini...", style = MaterialTheme.typography.bodySmall, color = TextMuted)
        }
      } else if (chatState is AdvisorUiState.Error) {
        Spacer(modifier = Modifier.height(8.dp))
        Text(
          text = (chatState as AdvisorUiState.Error).message,
          style = MaterialTheme.typography.bodySmall,
          color = StatusBad
        )
      }

      Spacer(modifier = Modifier.height(10.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        OutlinedTextField(
          value = chatInput,
          onValueChange = { chatInput = it },
          placeholder = { Text("Ask Gemini with live telemetry...") },
          colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = AccentCyan,
            unfocusedBorderColor = CardBorder,
            focusedTextColor = TextPrimary,
            unfocusedTextColor = TextPrimary,
            unfocusedPlaceholderColor = TextMuted
          ),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier
            .weight(1f)
            .testTag("gemini_chat_input")
        )
        val canSend = chatInput.isNotBlank() &&
          chatState !is AdvisorUiState.Loading &&
          chatState !is AdvisorUiState.Streaming
        Box(
          contentAlignment = Alignment.Center,
          modifier = Modifier
            .size(52.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(
              if (canSend) Brush.linearGradient(listOf(AccentSky, AccentPurple))
              else Brush.linearGradient(listOf(InnerTileBg, InnerTileBg))
            )
            .border(1.dp, if (canSend) Color.Transparent else CardBorder, RoundedCornerShape(12.dp))
            .clickable(enabled = canSend) {
              val q = chatInput
              chatInput = ""
              advisorViewModel.sendMessage(q, params, telemetry)
            }
            .testTag("gemini_chat_send")
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Filled.Send,
            contentDescription = "Send prompt to Gemini",
            tint = if (canSend) Color.White else TextMuted
          )
        }
      }
    }
  }
}
