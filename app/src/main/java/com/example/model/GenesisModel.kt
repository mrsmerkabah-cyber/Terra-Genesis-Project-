package com.example.model

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cbrt
import kotlin.math.max
import kotlin.math.pow
import kotlin.math.sqrt

object PhysicsConstants {
  const val R = 8.314
  const val G = 6.674e-11
  const val M_N2 = 28.0134e-3
  const val M_HE = 4.0026e-3
  const val M_O2 = 31.9988e-3
  const val M_AR = 39.948e-3
}

data class SimulationParams(
  val pN2: Double = 101.07,
  val pHe: Double = 101.313,
  val pO2: Double = 21.0,
  val pAr: Double = 0.93,
  val tempK: Double = 288.0,
  val gravity: Double = 6.1,
  val massE24: Double = 1.97,
  val planetRadiusM: Double = 4.91e6,
  val rotDays: Double = 4.05,
  val arcCount: Int = 6,
  val dischargeStage: Int = 2,
  val dischargePower: Int = 72,
  val showArcs: Boolean = true,
  val showField: Boolean = true,
  val showLayers: Boolean = true,
  val animate: Boolean = true
) {
  val massKg: Double get() = massE24 * 1e24
}

enum class VerdictSeverity { OK, WARN, BAD }

data class VerdictItem(
  val badge: String,
  val detail: String,
  val severity: VerdictSeverity
)

data class DerivedTelemetry(
  val pTot: Double,
  val atm: Double,
  val yN2: Double,
  val yHe: Double,
  val yO2: Double,
  val yAr: Double,
  val mBar: Double,
  val rho: Double,
  val scaleHeightKm: Double,
  val geoRadiusM: Double,
  val geoAltM: Double,
  val fSchumann: Double,
  val arcVoltageFactor: Double,
  val verdicts: List<VerdictItem>
)

fun computeTelemetry(p: SimulationParams): DerivedTelemetry {
  val rawTot = p.pN2 + p.pHe + p.pO2 + p.pAr
  val pTot = max(0.001, rawTot)
  val yN2 = p.pN2 / pTot
  val yHe = p.pHe / pTot
  val yO2 = p.pO2 / pTot
  val yAr = p.pAr / pTot

  val mBar = yN2 * PhysicsConstants.M_N2 +
    yHe * PhysicsConstants.M_HE +
    yO2 * PhysicsConstants.M_O2 +
    yAr * PhysicsConstants.M_AR

  val safeT = max(100.0, p.tempK)
  val safeG = max(0.5, p.gravity)
  val safeMBar = max(1e-4, mBar)

  val rho = (pTot * 1000.0) * safeMBar / (PhysicsConstants.R * safeT)
  val scaleHeightKm = (PhysicsConstants.R * safeT) / (safeMBar * safeG) / 1000.0

  val tRotSec = max(0.05, p.rotDays) * 86400.0
  val geoRadiusM = cbrt(
    PhysicsConstants.G * p.massKg * tRotSec * tRotSec / (4.0 * PI * PI)
  )
  val geoAltM = geoRadiusM - p.planetRadiusM
  val atm = pTot / 101.325
  val fSchumann = 7.83 * sqrt(max(0.3, 101.325 / pTot)) * sqrt(288.0 / max(150.0, safeT))
  val arcVoltageFactor = (geoRadiusM / 1e7).pow(2.0)

  val verdicts = buildList {
    when {
      p.pO2 < 16.0 -> add(
        VerdictItem(
          "HYPOXIA",
          "pO₂ ${"%.1f".format(p.pO2)} kPa < 16 — unconsciousness risk.",
          VerdictSeverity.BAD
        )
      )
      p.pO2 <= 23.0 -> add(
        VerdictItem(
          "O₂ NOMINAL",
          "pO₂ in 16–23 kPa — Earth-like alveolar window.",
          VerdictSeverity.OK
        )
      )
      p.pO2 <= 30.0 -> add(
        VerdictItem(
          "O₂ HIGH",
          "Prolonged ${"%.1f".format(p.pO2)} kPa — toxicity on long exposure.",
          VerdictSeverity.WARN
        )
      )
      else -> add(
        VerdictItem(
          "O₂ TOXIC",
          "${"%.1f".format(p.pO2)} kPa — CNS/pulmonary toxicity.",
          VerdictSeverity.BAD
        )
      )
    }

    if (atm > 1.6) {
      add(
        VerdictItem(
          "HIGH-PRESSURE",
          "${"%.2f".format(atm)} atm — Heliox-like; N₂ narcosis suppressed by He, voice pitch ↑, dense feel.",
          VerdictSeverity.WARN
        )
      )
    } else {
      add(
        VerdictItem(
          "PRESSURE OK",
          "${"%.2f".format(atm)} atm.",
          VerdictSeverity.OK
        )
      )
    }

    when {
      scaleHeightKm < 4.0 -> add(
        VerdictItem(
          "THIN SCALE",
          "H=${"%.1f".format(scaleHeightKm)} km — tight atmosphere.",
          VerdictSeverity.WARN
        )
      )
      scaleHeightKm > 25.0 -> add(
        VerdictItem(
          "PUFFY",
          "H=${"%.1f".format(scaleHeightKm)} km — extended He envelope.",
          VerdictSeverity.WARN
        )
      )
      else -> add(
        VerdictItem(
          "SCALE OK",
          "H=${"%.1f".format(scaleHeightKm)} km.",
          VerdictSeverity.OK
        )
      )
    }

    if (geoAltM < 0.0) {
      add(
        VerdictItem(
          "GEO INSIDE PLANET",
          "Use Lagrange/resonant nodes instead of geostationary altitude.",
          VerdictSeverity.BAD
        )
      )
    } else {
      val gridLabel = if (p.arcCount == 6) "hexagonal" else "dodecahedron"
      add(
        VerdictItem(
          "RESONANCE NODE",
          "GEO node at ${formatDistance(geoAltM)} alt · ${p.arcCount}-node $gridLabel grid.",
          VerdictSeverity.OK
        )
      )
    }
  }

  return DerivedTelemetry(
    pTot = pTot,
    atm = atm,
    yN2 = yN2,
    yHe = yHe,
    yO2 = yO2,
    yAr = yAr,
    mBar = safeMBar,
    rho = rho,
    scaleHeightKm = scaleHeightKm,
    geoRadiusM = geoRadiusM,
    geoAltM = geoAltM,
    fSchumann = fSchumann,
    arcVoltageFactor = arcVoltageFactor,
    verdicts = verdicts
  )
}

fun formatDistance(valueMeters: Double, decimals: Int = 2): String {
  if (!valueMeters.isFinite()) return "—"
  val a = abs(valueMeters)
  val fmt = "%.${decimals}f"
  return when {
    a >= 1e9 -> "${fmt.format(valueMeters / 1e9)} Gm"
    a >= 1e6 -> "${fmt.format(valueMeters / 1e6)} Mm"
    a >= 1e3 -> "${fmt.format(valueMeters / 1e3)} km"
    else -> "${fmt.format(valueMeters)} m"
  }
}

data class SlideMeta(
  val index: Int,
  val numLabel: String,
  val shortTitle: String,
  val fullTitle: String
)

val PROTOCOL_SLIDES = listOf(
  SlideMeta(0, "00", "Intro · Patent", "Introduction — an adaptable world for any species"),
  SlideMeta(1, "01", "Overview", "Overview — from battery to biosphere"),
  SlideMeta(2, "02", "P1 · Core Ignition", "Phase 1 — Core ignition & stellar negation"),
  SlideMeta(3, "03", "P2 · Arc Shield", "Phase 2 — Atmospheric shielding (Oxyhedron + Tesla arcs)"),
  SlideMeta(4, "04", "P3 · Resonance", "Phase 3 — Resonance equilibrium (Schumann counterweight)"),
  SlideMeta(5, "05", "P4 · Microbial Genesis", "Phase 4 — Microbial genesis (9-cycle mutation)"),
  SlideMeta(6, "06", "P5 · Tree of Life", "Phase 5 — Ecological integration & the Tree of Life"),
  SlideMeta(7, "07", "Atmosphere Lab", "Atmosphere lab — Dalton, density & scale height"),
  SlideMeta(8, "08", "Orbital Mechanics", "Orbital mechanics — arc nodes & RCE grid"),
  SlideMeta(9, "09", "Tesla Sequence", "Tesla arc discharge — \"Resonant Veil\" (tri-phase)"),
  SlideMeta(10, "10", "Habitability", "Habitability — can a human breathe it?")
)

val DISCHARGE_STAGE_LABELS = listOf(
  "0 · Dormant cloud",
  "1 · Pre-ionization (7.83 Hz)",
  "2 · Stratification (HV layering)",
  "3 · Centrifuge lock (toroidal)"
)
