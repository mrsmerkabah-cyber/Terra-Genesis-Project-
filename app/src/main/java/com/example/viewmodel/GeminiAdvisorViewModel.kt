package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.model.DISCHARGE_STAGE_LABELS
import com.example.model.DerivedTelemetry
import com.example.model.SimulationParams
import com.example.model.formatDistance
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "GeminiAdvisorVM"
private const val TEXT_MODEL_NAME = "gemini-3.8-flash"

data class AdvisorChatMessage(
  val id: Long,
  val isUser: Boolean,
  val text: String
)

data class SuggestedCalibration(
  val title: String,
  val rationale: String,
  val pN2: Double,
  val pHe: Double,
  val pO2: Double,
  val tempK: Double,
  val gravity: Double,
  val rotDays: Double,
  val arcCount: Int
)

sealed interface AdvisorUiState {
  data object Idle : AdvisorUiState
  data object Loading : AdvisorUiState
  data object Streaming : AdvisorUiState
  data class Error(val message: String) : AdvisorUiState
}

sealed interface CalibrationGenState {
  data object Idle : CalibrationGenState
  data object Loading : CalibrationGenState
  data class Success(val calibration: SuggestedCalibration) : CalibrationGenState
  data class Error(val message: String) : CalibrationGenState
}

class GeminiAdvisorViewModel : ViewModel() {

  private val chatModel by lazy {
    Firebase.ai.generativeModel(
      modelName = TEXT_MODEL_NAME,
      systemInstruction = content {
        text(
          "You are the scientific assistant for the Terraforming Genesis Protocol app " +
            "(Five-Phase Genesis Blueprint: Phase 1 Photon-Plasma Core, Phase 2 Oxyhedron Tesla Arc Shield, " +
            "Phase 3 Schumann Counterweight Resonance, Phase 4 9-Cycle Microbial Genesis, Phase 5 Tree of Life). " +
            "Distinguish clearly between speculative protocol concepts and textbook physics (Dalton's law, scale height, " +
            "geostationary orbital mechanics, respiratory pO2 limits). Keep answers concise, structured, and grounded in " +
            "the active telemetry values provided."
        )
      }
    )
  }

  private val calibrationSchema = Schema.obj(
    properties = mapOf(
      "title" to Schema.string(description = "Short descriptive name for this planetary calibration"),
      "rationale" to Schema.string(description = "Brief 1-2 sentence scientific rationale explaining the chosen gas mix and orbital setup"),
      "pN2" to Schema.double(description = "Nitrogen partial pressure in kPa between 0 and 150"),
      "pHe" to Schema.double(description = "Helium partial pressure in kPa between 0 and 150"),
      "pO2" to Schema.double(description = "Oxygen partial pressure in kPa between 0 and 40"),
      "tempK" to Schema.double(description = "Surface temperature in Kelvin between 200 and 320"),
      "gravity" to Schema.double(description = "Surface gravity in m/s^2 between 2.0 and 12.0"),
      "rotDays" to Schema.double(description = "Rotation period in days between 0.2 and 30.0"),
      "arcCount" to Schema.integer(description = "Number of Tesla arc nodes, either 6 or 12")
    )
  )

  private val calibrationModel by lazy {
    Firebase.ai.generativeModel(
      modelName = TEXT_MODEL_NAME,
      generationConfig = generationConfig {
        responseMimeType = "application/json"
        responseSchema = calibrationSchema
      }
    )
  }

  private val chat by lazy { chatModel.startChat() }
  private var nextId = 1L

  private val _messages = MutableStateFlow<List<AdvisorChatMessage>>(emptyList())
  val messages: StateFlow<List<AdvisorChatMessage>> = _messages.asStateFlow()

  private val _chatState = MutableStateFlow<AdvisorUiState>(AdvisorUiState.Idle)
  val chatState: StateFlow<AdvisorUiState> = _chatState.asStateFlow()

  private val _calibrationState = MutableStateFlow<CalibrationGenState>(CalibrationGenState.Idle)
  val calibrationState: StateFlow<CalibrationGenState> = _calibrationState.asStateFlow()

  fun sendMessage(
    prompt: String,
    params: SimulationParams,
    telemetry: DerivedTelemetry
  ) {
    val trimmed = prompt.trim()
    if (trimmed.isEmpty()) return

    val userMsg = AdvisorChatMessage(id = nextId++, isUser = true, text = trimmed)
    val assistantId = nextId++
    _messages.update { it + userMsg }

    val fullPrompt = buildString {
      appendLine(trimmed)
      appendLine()
      appendLine("[Active Simulation State]")
      appendLine("N2=${"%.2f".format(params.pN2)} kPa, He=${"%.3f".format(params.pHe)} kPa, O2=${"%.1f".format(params.pO2)} kPa, Ptot=${"%.2f".format(telemetry.pTot)} kPa (${"%.2f".format(telemetry.atm)} atm)")
      appendLine("T=${"%.0f".format(params.tempK)} K, g=${"%.2f".format(params.gravity)} m/s^2, H=${"%.1f".format(telemetry.scaleHeightKm)} km, rho=${"%.3f".format(telemetry.rho)} kg/m^3")
      appendLine("Mass=${"%.2f".format(params.massE24)}e24 kg, Rot=${"%.2f".format(params.rotDays)} d, GEO alt=${formatDistance(telemetry.geoAltM)}, Arcs=${params.arcCount}, Discharge=${DISCHARGE_STAGE_LABELS.getOrElse(params.dischargeStage) { "2" }} (${params.dischargePower}%)")
    }

    viewModelScope.launch {
      _chatState.value = AdvisorUiState.Loading
      val accumulated = StringBuilder()
      try {
        withTimeout(60_000L) {
          chat.sendMessageStream(fullPrompt).collect { chunk ->
            val piece = chunk.text.orEmpty()
            if (piece.isNotEmpty()) {
              accumulated.append(piece)
              val currentText = accumulated.toString()
              _chatState.value = AdvisorUiState.Streaming
              _messages.update { list ->
                val withoutPlaceholder = list.filterNot { it.id == assistantId }
                withoutPlaceholder + AdvisorChatMessage(id = assistantId, isUser = false, text = currentText)
              }
            }
          }
        }
        if (accumulated.isBlank()) {
          _chatState.value = AdvisorUiState.Error("Gemini returned an empty response.")
        } else {
          _chatState.value = AdvisorUiState.Idle
        }
      } catch (e: TimeoutCancellationException) {
        Log.e(TAG, "Gemini chat timed out", e)
        _chatState.value = AdvisorUiState.Error("Request timed out after 60 seconds. Please try again.")
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        Log.e(TAG, "Gemini chat failed", e)
        _chatState.value = AdvisorUiState.Error(e.localizedMessage ?: "Gemini request failed.")
      }
    }
  }

  fun generateCalibrationPreset(targetDescription: String) {
    val target = targetDescription.trim()
    if (target.isEmpty()) {
      _calibrationState.value = CalibrationGenState.Error("Enter a world or species target first.")
      return
    }

    val prompt = "Design a planetary atmospheric & orbital calibration for the Terraforming Genesis Protocol " +
      "tailored to this target: \"$target\". Keep pO2 safe (typically 16-23 kPa for Earth-like respiration unless " +
      "specifically adapted), choose N2 (0-150 kPa) and He (0-150 kPa) to balance pressure/shielding, tempK (200-320), " +
      "gravity (2-12), rotDays (0.2-30), and arcCount (6 or 12)."

    viewModelScope.launch {
      _calibrationState.value = CalibrationGenState.Loading
      try {
        val response = withTimeout(60_000L) {
          calibrationModel.generateContent(prompt)
        }
        val jsonText = response.text ?: throw IllegalStateException("Gemini returned empty JSON.")
        val json = JSONObject(jsonText)
        val parsed = SuggestedCalibration(
          title = json.getString("title"),
          rationale = json.getString("rationale"),
          pN2 = json.getDouble("pN2").coerceIn(0.0, 150.0),
          pHe = json.getDouble("pHe").coerceIn(0.0, 150.0),
          pO2 = json.getDouble("pO2").coerceIn(0.0, 40.0),
          tempK = json.getDouble("tempK").coerceIn(200.0, 320.0),
          gravity = json.getDouble("gravity").coerceIn(2.0, 12.0),
          rotDays = json.getDouble("rotDays").coerceIn(0.2, 30.0),
          arcCount = if (json.optInt("arcCount", 6) >= 12) 12 else 6
        )
        _calibrationState.value = CalibrationGenState.Success(parsed)
      } catch (e: TimeoutCancellationException) {
        Log.e(TAG, "Calibration generation timed out", e)
        _calibrationState.value = CalibrationGenState.Error("Calibration generation timed out after 60 seconds.")
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        Log.e(TAG, "Failed to generate calibration JSON", e)
        _calibrationState.value = CalibrationGenState.Error(e.localizedMessage ?: "Failed to generate calibration.")
      }
    }
  }

  fun clearCalibrationSuggestion() {
    _calibrationState.value = CalibrationGenState.Idle
  }
}
