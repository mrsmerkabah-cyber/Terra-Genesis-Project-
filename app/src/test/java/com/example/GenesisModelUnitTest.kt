package com.example

import com.example.model.SimulationParams
import com.example.model.VerdictSeverity
import com.example.model.computeTelemetry
import com.example.model.formatDistance
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GenesisModelUnitTest {

  @Test
  fun archiveDefaults_computeExpectedDaltonAndAtmosphere() {
    val telemetry = computeTelemetry(SimulationParams())
    assertEquals(224.313, telemetry.pTot, 0.01)
    assertEquals(2.21, telemetry.atm, 0.02)
    assertTrue(telemetry.scaleHeightKm > 15.0)
    assertTrue(telemetry.geoAltM > 0.0)
    assertTrue(telemetry.verdicts.any { it.badge == "O₂ NOMINAL" && it.severity == VerdictSeverity.OK })
    assertTrue(telemetry.verdicts.any { it.badge == "HIGH-PRESSURE" && it.severity == VerdictSeverity.WARN })
  }

  @Test
  fun lowAndHighOxygen_triggerExpectedVerdicts() {
    val hypoxic = computeTelemetry(SimulationParams(pO2 = 10.0))
    assertTrue(hypoxic.verdicts.any { it.badge == "HYPOXIA" && it.severity == VerdictSeverity.BAD })

    val toxic = computeTelemetry(SimulationParams(pO2 = 34.0))
    assertTrue(toxic.verdicts.any { it.badge == "O₂ TOXIC" && it.severity == VerdictSeverity.BAD })
  }

  @Test
  fun earthCompare_matchesStandardAtmosphere() {
    val earth = computeTelemetry(
      SimulationParams(
        pN2 = 79.0,
        pHe = 0.0005,
        pO2 = 21.2,
        pAr = 0.93,
        tempK = 288.0,
        gravity = 9.81
      )
    )
    assertEquals(101.13, earth.pTot, 0.05)
    assertEquals(1.00, earth.atm, 0.02)
    assertEquals(8.4, earth.scaleHeightKm, 0.4)
  }

  @Test
  fun formatDistance_scalesUnitsCleanly() {
    assertEquals("42.50 km", formatDistance(42_500.0))
    assertEquals("12.30 Mm", formatDistance(12_300_000.0))
    assertEquals("1.50 Gm", formatDistance(1_500_000_000.0))
  }
}
