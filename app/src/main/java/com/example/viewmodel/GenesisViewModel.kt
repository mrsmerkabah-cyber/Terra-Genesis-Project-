package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.model.DerivedTelemetry
import com.example.model.PROTOCOL_SLIDES
import com.example.model.SimulationParams
import com.example.model.computeTelemetry
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

enum class AppSection {
  SIMULATOR,
  DECK,
  VISION_LAB
}

class GenesisViewModel : ViewModel() {

  private val _params = MutableStateFlow(SimulationParams())
  val params: StateFlow<SimulationParams> = _params.asStateFlow()

  val telemetry: StateFlow<DerivedTelemetry> = _params
    .map(::computeTelemetry)
    .stateIn(
      scope = viewModelScope,
      started = SharingStarted.Eagerly,
      initialValue = computeTelemetry(SimulationParams())
    )

  private val _currentSlideIndex = MutableStateFlow(0)
  val currentSlideIndex: StateFlow<Int> = _currentSlideIndex.asStateFlow()

  private val _isPresentMode = MutableStateFlow(false)
  val isPresentMode: StateFlow<Boolean> = _isPresentMode.asStateFlow()

  private val _activeSection = MutableStateFlow(AppSection.SIMULATOR)
  val activeSection: StateFlow<AppSection> = _activeSection.asStateFlow()

  fun selectSection(section: AppSection) {
    _activeSection.value = section
    if (section != AppSection.DECK && _isPresentMode.value) {
      _isPresentMode.value = false
    }
  }

  fun selectSlide(index: Int) {
    val total = PROTOCOL_SLIDES.size
    _currentSlideIndex.value = ((index % total) + total) % total
  }

  fun nextSlide() = selectSlide(_currentSlideIndex.value + 1)

  fun prevSlide() = selectSlide(_currentSlideIndex.value - 1)

  fun togglePresentMode() {
    _isPresentMode.update { !it }
  }

  fun exitPresentMode() {
    _isPresentMode.value = false
  }

  fun updatePN2(v: Double) = _params.update { it.copy(pN2 = v.coerceIn(0.0, 150.0)) }
  fun updatePHe(v: Double) = _params.update { it.copy(pHe = v.coerceIn(0.0, 150.0)) }
  fun updatePO2(v: Double) = _params.update { it.copy(pO2 = v.coerceIn(0.0, 40.0)) }
  fun updateTempK(v: Double) = _params.update { it.copy(tempK = v.coerceIn(200.0, 320.0)) }
  fun updateGravity(v: Double) = _params.update { it.copy(gravity = v.coerceIn(2.0, 12.0)) }
  fun updateMassE24(v: Double) = _params.update { it.copy(massE24 = v.coerceIn(0.1, 10.0)) }
  fun updateRotDays(v: Double) = _params.update { it.copy(rotDays = v.coerceIn(0.2, 30.0)) }
  fun updateArcCount(count: Int) = _params.update { it.copy(arcCount = if (count == 12) 12 else 6) }
  fun updateDischargeStage(stage: Int) = _params.update { it.copy(dischargeStage = stage.coerceIn(0, 3)) }
  fun updateDischargePower(power: Int) = _params.update { it.copy(dischargePower = power.coerceIn(0, 100)) }

  fun toggleArcs(enabled: Boolean) = _params.update { it.copy(showArcs = enabled) }
  fun toggleField(enabled: Boolean) = _params.update { it.copy(showField = enabled) }
  fun toggleLayers(enabled: Boolean) = _params.update { it.copy(showLayers = enabled) }
  fun toggleAnimate(enabled: Boolean) = _params.update { it.copy(animate = enabled) }

  fun resetToArchive() {
    _params.update {
      SimulationParams(
        dischargeStage = it.dischargeStage,
        dischargePower = it.dischargePower,
        showArcs = it.showArcs,
        showField = it.showField,
        showLayers = it.showLayers,
        animate = it.animate
      )
    }
  }

  fun applyEarthCompare() {
    _params.update {
      it.copy(
        pN2 = 79.0,
        pHe = 0.0005,
        pO2 = 21.2,
        pAr = 0.93,
        tempK = 288.0,
        gravity = 9.81
      )
    }
  }

  fun applyCalibration(
    pN2: Double,
    pHe: Double,
    pO2: Double,
    tempK: Double,
    gravity: Double,
    rotDays: Double,
    arcCount: Int
  ) {
    _params.update {
      it.copy(
        pN2 = pN2.coerceIn(0.0, 150.0),
        pHe = pHe.coerceIn(0.0, 150.0),
        pO2 = pO2.coerceIn(0.0, 40.0),
        tempK = tempK.coerceIn(200.0, 320.0),
        gravity = gravity.coerceIn(2.0, 12.0),
        rotDays = rotDays.coerceIn(0.2, 30.0),
        arcCount = if (arcCount >= 12) 12 else 6
      )
    }
  }
}
