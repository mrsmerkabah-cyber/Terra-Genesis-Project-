package com.example.viewmodel

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.model.DerivedTelemetry
import com.example.model.DISCHARGE_STAGE_LABELS
import com.example.model.SimulationParams
import com.example.model.formatDistance
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.content
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import java.io.ByteArrayOutputStream
import kotlin.math.max

private const val TAG = "VisionAnalysisVM"
private const val MODEL_NAME = "gemini-4-neon"
private const val MAX_IMAGE_DIM = 1440
private const val MAX_INLINE_BYTES = 18 * 1024 * 1024

enum class AnalysisPreset(val title: String, val shortLabel: String, val instruction: String) {
  TERRAFORM_SCAN(
    title = "Planetary & Terrain Scan",
    shortLabel = "Terrain",
    instruction = "Evaluate the surface morphology, mineral/geological cues, thermal indicators, and suitability as a candidate world or biome for the Five-Phase Genesis Protocol."
  ),
  ATMOSPHERE_BIOSIGNATURE(
    title = "Atmosphere & Biosphere",
    shortLabel = "Biosphere",
    instruction = "Inspect cloud/sky scattering, fluid condensation, pigmentation, or biological/ecological forms and assess compatibility with the active N2/He/O2 calibration."
  ),
  HARDWARE_DIAGRAM(
    title = "Lab / Spectral Diagram",
    shortLabel = "Diagram",
    instruction = "Read and interpret any apparatus, charts, waveforms, geometric lattices, or schematic labels in this image, relating them to orbital nodes or atmospheric layering."
  ),
  CUSTOM(
    title = "Custom Inquiry",
    shortLabel = "Custom",
    instruction = "Provide a thorough, precise visual analysis of this photo."
  )
}

sealed interface VisionUiState {
  data object Idle : VisionUiState
  data object Loading : VisionUiState
  data class Streaming(val text: String) : VisionUiState
  data class Success(val text: String) : VisionUiState
  data class Error(val message: String) : VisionUiState
}

class VisionAnalysisViewModel : ViewModel() {

  private val model by lazy {
    Firebase.ai.generativeModel(modelName = MODEL_NAME)
  }

  private val _selectedBitmap = MutableStateFlow<Bitmap?>(null)
  val selectedBitmap: StateFlow<Bitmap?> = _selectedBitmap.asStateFlow()

  private val _preset = MutableStateFlow(AnalysisPreset.TERRAFORM_SCAN)
  val preset: StateFlow<AnalysisPreset> = _preset.asStateFlow()

  private val _customPrompt = MutableStateFlow("")
  val customPrompt: StateFlow<String> = _customPrompt.asStateFlow()

  private val _includeCalibration = MutableStateFlow(true)
  val includeCalibration: StateFlow<Boolean> = _includeCalibration.asStateFlow()

  private val _uiState = MutableStateFlow<VisionUiState>(VisionUiState.Idle)
  val uiState: StateFlow<VisionUiState> = _uiState.asStateFlow()

  fun selectPreset(preset: AnalysisPreset) {
    _preset.value = preset
  }

  fun updateCustomPrompt(text: String) {
    _customPrompt.value = text
  }

  fun toggleIncludeCalibration(enabled: Boolean) {
    _includeCalibration.value = enabled
  }

  fun clearSelection() {
    _selectedBitmap.value = null
    _uiState.value = VisionUiState.Idle
  }

  fun loadImageFromUri(context: Context, uri: Uri) {
    viewModelScope.launch {
      try {
        val decoded = withContext(Dispatchers.IO) {
          decodeScaledBitmap(context, uri)
        }
        if (decoded != null) {
          _selectedBitmap.value = decoded
          _uiState.value = VisionUiState.Idle
        } else {
          _uiState.value = VisionUiState.Error("Unable to decode the selected image.")
        }
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        Log.e(TAG, "Failed to load selected image", e)
        _uiState.value = VisionUiState.Error(
          e.localizedMessage ?: "Failed to read the selected photo."
        )
      }
    }
  }

  fun analyzeImage(params: SimulationParams, telemetry: DerivedTelemetry) {
    val bitmap = _selectedBitmap.value
    if (bitmap == null) {
      _uiState.value = VisionUiState.Error("Select a photo first to run Gemini image analysis.")
      return
    }

    val promptText = buildPrompt(params, telemetry)

    viewModelScope.launch {
      _uiState.value = VisionUiState.Loading
      val accumulated = StringBuilder()
      try {
        withTimeout(60_000L) {
          val inputContent = content {
            image(bitmap)
            text(promptText)
          }
          model.generateContentStream(inputContent).collect { chunk ->
            val piece = chunk.text.orEmpty()
            if (piece.isNotEmpty()) {
              accumulated.append(piece)
              _uiState.value = VisionUiState.Streaming(accumulated.toString())
            }
          }
        }
        val finalResult = accumulated.toString().trim()
        if (finalResult.isNotEmpty()) {
          _uiState.value = VisionUiState.Success(finalResult)
        } else {
          _uiState.value = VisionUiState.Error("Gemini returned an empty analysis.")
        }
      } catch (e: TimeoutCancellationException) {
        Log.e(TAG, "Image analysis timed out", e)
        _uiState.value = VisionUiState.Error(
          "Image analysis timed out after 60 seconds. Please try again."
        )
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        Log.e(TAG, "Gemini image analysis failed", e)
        _uiState.value = VisionUiState.Error(
          e.localizedMessage ?: "Gemini image analysis failed."
        )
      }
    }
  }

  private fun buildPrompt(params: SimulationParams, telemetry: DerivedTelemetry): String {
    val activePreset = _preset.value
    val userNote = _customPrompt.value.trim()
    val stageName = DISCHARGE_STAGE_LABELS.getOrElse(params.dischargeStage) { "2 · Stratification" }

    return buildString {
      appendLine("You are the scientific vision analyzer inside the Terraforming Genesis Protocol model.")
      appendLine("Analysis focus: ${activePreset.title}")
      appendLine(activePreset.instruction)
      if (userNote.isNotEmpty()) {
        appendLine("User question / focus: $userNote")
      }
      if (_includeCalibration.value) {
        appendLine()
        appendLine("Active simulation calibration for reference:")
        appendLine("- N2: ${"%.2f".format(params.pN2)} kPa | He: ${"%.3f".format(params.pHe)} kPa | O2: ${"%.1f".format(params.pO2)} kPa")
        appendLine("- P_total: ${"%.2f".format(telemetry.pTot)} kPa (${"%.2f".format(telemetry.atm)} atm) | O2 fraction: ${"%.1f".format(telemetry.yO2 * 100)}%")
        appendLine("- Temp: ${"%.0f".format(params.tempK)} K | Gravity: ${"%.2f".format(params.gravity)} m/s^2 | Scale height: ${"%.1f".format(telemetry.scaleHeightKm)} km")
        appendLine("- Resonance: ${"%.2f".format(telemetry.fSchumann)} Hz | Arc nodes: ${params.arcCount} | Discharge: $stageName (${params.dischargePower}%) | GEO alt: ${formatDistance(telemetry.geoAltM)}")
      }
      appendLine()
      appendLine("Respond with clear, structured plain text sections (Observed Visual Features, Scientific & Model Interpretation, Habitability / Calibration Notes). Be honest about what is visible in the image and avoid fabricated claims.")
    }
  }

  private fun decodeScaledBitmap(context: Context, uri: Uri): Bitmap? {
    val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    context.contentResolver.openInputStream(uri)?.use { stream ->
      BitmapFactory.decodeStream(stream, null, boundsOpts)
    } ?: return null

    val srcW = boundsOpts.outWidth
    val srcH = boundsOpts.outHeight
    if (srcW <= 0 || srcH <= 0) return null

    var sampleSize = 1
    while (max(srcW / sampleSize, srcH / sampleSize) > MAX_IMAGE_DIM) {
      sampleSize *= 2
    }

    val decodeOpts = BitmapFactory.Options().apply {
      inSampleSize = sampleSize
      inPreferredConfig = Bitmap.Config.ARGB_8888
    }

    val decoded = context.contentResolver.openInputStream(uri)?.use { stream ->
      BitmapFactory.decodeStream(stream, null, decodeOpts)
    } ?: return null

    // Resize precisely if still above MAX_IMAGE_DIM and ensure payload fits safely under 20MB.
    val maxSide = max(decoded.width, decoded.height)
    val resized = if (maxSide > MAX_IMAGE_DIM) {
      val scale = MAX_IMAGE_DIM.toFloat() / maxSide.toFloat()
      val targetW = max(1, (decoded.width * scale).toInt())
      val targetH = max(1, (decoded.height * scale).toInt())
      Bitmap.createScaledBitmap(decoded, targetW, targetH, true).also {
        if (it !== decoded) decoded.recycle()
      }
    } else {
      decoded
    }

    // Verify compressed JPEG byte footprint is comfortably below 20MB.
    val baos = ByteArrayOutputStream()
    resized.compress(Bitmap.CompressFormat.JPEG, 88, baos)
    if (baos.size() > MAX_INLINE_BYTES) {
      val smaller = Bitmap.createScaledBitmap(resized, resized.width / 2, resized.height / 2, true)
      if (smaller !== resized) resized.recycle()
      return smaller
    }
    return resized
  }
}
