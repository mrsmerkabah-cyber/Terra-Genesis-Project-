package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.example.model.DerivedTelemetry
import com.example.model.SimulationParams
import com.example.model.formatDistance
import com.example.ui.components.ArcCoverageGraph
import com.example.ui.components.AtmosphereProfileGraph
import com.example.ui.components.BloomFactorGraph
import com.example.ui.components.FormulaChip
import com.example.ui.components.GenesisPanel
import com.example.ui.components.HabitabilityWindowGraph
import com.example.ui.components.PanelTitle
import com.example.ui.components.ScientificTable
import com.example.ui.components.TableRow
import com.example.ui.components.TagBadge
import com.example.ui.components.TeslaWaveformGraph
import com.example.ui.theme.AccentCyan
import com.example.ui.theme.CardBorder
import com.example.ui.theme.InnerTileBg
import com.example.ui.theme.StatusBad
import com.example.ui.theme.StatusOk
import com.example.ui.theme.StatusWarn
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSecondary

@Composable
fun SlidePhase5() {
  TagBadge(speculative = true)
  Spacer(modifier = Modifier.height(8.dp))
  Text(
    text = "A genetic incubator (nano inoculation) fires during the cycle-9 mitosis, overwriting the plastic microbial slate with Earth-sample DNA — blooming outward from the arc nodes as the Tree-of-Life conduit.",
    style = MaterialTheme.typography.bodyLarge,
    color = TextSecondary
  )
  Spacer(modifier = Modifier.height(14.dp))
  AdaptiveTwoPane(
    left = {
      GenesisPanel {
        PanelTitle("Seeding branches")
        ScientificTable(
          headers = listOf("Zone", "Seeded type", "Status"),
          rows = listOf(
            TableRow(listOf("Oceanic", "Plasmonic plankton → apex aquatics (tuned to He density)", "seeded"), StatusOk),
            TableRow(listOf("Atmospheric", "High-lift avian + aero-bacteria (thick N₂/He, stabilized jets)", "seeded"), StatusOk),
            TableRow(listOf("Terrestrial", "Resonant flora + mammals (human-support)", "integrating"), StatusWarn)
          )
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
          text = "Design note: avian wing area ↑ and gas-exchange efficiency ↑ for the denser, higher-pitched He mix; marine base hyper-oxygenates to support larger fauna.",
          style = MaterialTheme.typography.bodySmall,
          color = TextMuted
        )
      }
    },
    right = {
      GenesisPanel {
        PanelTitle("Graph — bloom factor (engineered vs. natural)")
        BloomFactorGraph()
        Spacer(modifier = Modifier.height(8.dp))
        Text(
          text = "Exponential-bloom schematic: pre-stabilized environment + incubator → colonization far faster than natural succession.",
          style = MaterialTheme.typography.bodySmall,
          color = TextMuted
        )
      }
    }
  )
}

@Composable
fun SlideAtmosphereLab(params: SimulationParams, telemetry: DerivedTelemetry) {
  TagBadge(speculative = false)
  Spacer(modifier = Modifier.height(8.dp))
  Text(
    text = "Dalton's law, mean molar mass, density, and scale height from your global sliders. The baseline is a ~2 atm N₂/He base before oxygen — a planetary Heliox.",
    style = MaterialTheme.typography.bodyLarge,
    color = TextSecondary
  )
  Spacer(modifier = Modifier.height(14.dp))
  AdaptiveTwoPane(
    left = {
      GenesisPanel {
        PanelTitle("Live thermodynamics")
        FormulaChip("ρ = P·M̄ / (R·T) · H = R·T / (M̄·g) · M̄ = Σ(yᵢMᵢ)")
        Spacer(modifier = Modifier.height(10.dp))
        ScientificTable(
          headers = listOf("Gas", "kPa", "mol %"),
          rows = listOf(
            TableRow(listOf("N₂", "%.2f".format(params.pN2), "${"%.1f".format(telemetry.yN2 * 100)}%")),
            TableRow(listOf("He", "%.3f".format(params.pHe), "${"%.1f".format(telemetry.yHe * 100)}%")),
            TableRow(listOf("O₂", "%.1f".format(params.pO2), "${"%.1f".format(telemetry.yO2 * 100)}%")),
            TableRow(listOf("Ar", "%.2f".format(params.pAr), "${"%.1f".format(telemetry.yAr * 100)}%")),
            TableRow(listOf("Total", "%.2f".format(telemetry.pTot), "${"%.2f".format(telemetry.atm)} atm"), AccentCyan),
            TableRow(listOf("ρ surface", "${"%.3f".format(telemetry.rho)} kg/m³", "Earth ~1.225")),
            TableRow(listOf("Scale height", "${"%.1f".format(telemetry.scaleHeightKm)} km", "Earth ~8.5"))
          )
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
          text = "Molar masses: N₂ 28.01 · He 4.00 · O₂ 32.00 · Ar 39.95 g/mol. Heavier N₂ hugs the surface; light He extends high (reflective thermosphere).",
          style = MaterialTheme.typography.bodySmall,
          color = TextMuted
        )
      }
    },
    right = {
      GenesisPanel {
        PanelTitle("Graph — pressure vs. altitude (your mix)")
        AtmosphereProfileGraph(params = params, telemetry = telemetry)
        Spacer(modifier = Modifier.height(8.dp))
        Text(
          text = "H̄ = ${"%.1f".format(telemetry.scaleHeightKm)} km at ${"%.0f".format(params.tempK)} K, g=${"%.2f".format(params.gravity)} m/s², M̄=${"%.2f".format(telemetry.mBar * 1000)} g/mol. He decays slower → He-enriched upper sky.",
          style = MaterialTheme.typography.bodySmall,
          color = TextMuted
        )
      }
    }
  )
}

@Composable
fun SlideOrbital(params: SimulationParams, telemetry: DerivedTelemetry) {
  Text(
    text = "Kinetic arc structures must hold resonance nodes so the atmosphere neither collapses nor reaches runaway fusion. Geometry: 6-arc hexagonal grid or 12-arc dodecahedron lattice + magnetized buffer.",
    style = MaterialTheme.typography.bodyLarge,
    color = TextSecondary
  )
  Spacer(modifier = Modifier.height(14.dp))
  AdaptiveTwoPane(
    left = {
      GenesisPanel {
        PanelTitle("Node calculator (live)")
        ScientificTable(
          headers = listOf("Quantity", "Value"),
          rows = listOf(
            TableRow(listOf("Co-rotation radius r", formatDistance(telemetry.geoRadiusM, 1))),
            TableRow(
              listOf(
                "Altitude over surface",
                if (telemetry.geoAltM < 0) "— inside planet" else formatDistance(telemetry.geoAltM, 1)
              )
            ),
            TableRow(listOf("Arc grid", "${params.arcCount} nodes · mean gap ${360 / params.arcCount}°")),
            TableRow(listOf("Buffer field", "magnetized RCE lattice"))
          )
        )
        Spacer(modifier = Modifier.height(10.dp))
        FormulaChip("r = ∛(G·M·T²/4π²) · Varc = Φ·r² · ν = c/λ")
        Spacer(modifier = Modifier.height(8.dp))
        Text(
          text = "\"Radial Circumstance Equilibrium\": arcs at resonant nodes emit the buffer field; spacing follows the Oxyhedron 4D mapping (length/width/volume/radial circumference).",
          style = MaterialTheme.typography.bodySmall,
          color = TextMuted
        )
      }
    },
    right = {
      GenesisPanel {
        PanelTitle("Graph — coverage vs. arc count")
        ArcCoverageGraph(params = params)
        Spacer(modifier = Modifier.height(8.dp))
        Text(
          text = "Mean angular gap ≈ 360°/n with overlap from beam divergence. 12 nodes roughly halve the max gap vs. 6 — the dodecahedron advantage.",
          style = MaterialTheme.typography.bodySmall,
          color = TextMuted
        )
      }
    }
  )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SlideTesla() {
  Text(
    text = "Not one blast but tri-phase harmonic modulation: pre-ionize → stratify → centrifuge-lock. This stretches the cloud into troposphere-through-exosphere layers.",
    style = MaterialTheme.typography.bodyLarge,
    color = TextSecondary
  )
  Spacer(modifier = Modifier.height(12.dp))
  val stages = listOf(
    "S1 · Pre-ionization" to "Six arcs (Alpha–Zeta) emit Oxyhedron-modulated 7.83 Hz wave · violet N₂ glow · path of least resistance",
    "S2 · Stratification" to "HV photon-neutrino stream · N₂ 101.07 kPa pressed low · He 101.313 kPa lofted high · V = Φ·r²",
    "S3 · Centrifuge lock" to "Counterweight centrifuge bends streams toroidal · 365-strand helix in field lines · \"rhythmic hum\""
  )
  FlowRow(
    horizontalArrangement = Arrangement.spacedBy(10.dp),
    verticalArrangement = Arrangement.spacedBy(10.dp),
    modifier = Modifier.fillMaxWidth()
  ) {
    stages.forEach { (title, desc) ->
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(12.dp))
          .background(InnerTileBg)
          .border(1.dp, CardBorder, RoundedCornerShape(12.dp))
          .padding(12.dp)
      ) {
        Text(text = title, style = MaterialTheme.typography.titleMedium, color = AccentCyan)
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = desc, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
      }
    }
  }
  Spacer(modifier = Modifier.height(14.dp))
  AdaptiveTwoPane(
    left = {
      GenesisPanel {
        PanelTitle("Archive discharge specs")
        ScientificTable(
          headers = listOf("Metric", "Value"),
          rows = listOf(
            TableRow(listOf("Pulse duration", "45 min surface saturation")),
            TableRow(listOf("Resonance stability", "Q 1.002")),
            TableRow(listOf("Shield reflectivity", "99.8% (TRAPPIST-1 flares)")),
            TableRow(listOf("Layering precision", "±0.02 kPa"))
          )
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
          text = "Switch the Discharge sequence in the Simulator or Quick Tune sheet to replay dormant → violet pre-glow → HV beams → toroidal lock.",
          style = MaterialTheme.typography.bodySmall,
          color = TextMuted
        )
      }
    },
    right = {
      GenesisPanel {
        PanelTitle("Graph — tri-phase waveform (schematic)")
        TeslaWaveformGraph()
        Spacer(modifier = Modifier.height(8.dp))
        Text(
          text = "7.83 Hz carrier with three envelopes: low pre-pulse, HV stratification burst, locked centrifuge sustain.",
          style = MaterialTheme.typography.bodySmall,
          color = TextMuted
        )
      }
    }
  )
}

@Composable
fun SlideHabitability(params: SimulationParams, telemetry: DerivedTelemetry) {
  Text(
    text = "Short answer from the design docs: yes, with tuning — it is high-pressure habitability (~2 atm). Heavier air, higher voices (He), flare-proof sky — provided O₂ partial pressure is held near Earth-normal.",
    style = MaterialTheme.typography.bodyLarge,
    color = TextSecondary
  )
  Spacer(modifier = Modifier.height(14.dp))
  AdaptiveTwoPane(
    left = {
      GenesisPanel {
        PanelTitle("Respiratory balance (live)")
        val po2Verdict = when {
          params.pO2 < 16.0 -> "hypoxic" to StatusBad
          params.pO2 <= 23.0 -> "safe" to StatusOk
          else -> "toxic risk" to StatusBad
        }
        val o2FracVerdict = if (telemetry.yO2 > 0.16) {
          "too rich — lower %" to StatusWarn
        } else {
          "Heliox-like" to StatusOk
        }
        val pressVerdict = if (telemetry.atm > 1.6) {
          "high-pressure habituated" to StatusWarn
        } else {
          "near-Earth" to StatusOk
        }
        ScientificTable(
          headers = listOf("Check", "Your value", "Verdict"),
          rows = listOf(
            TableRow(listOf("pO₂", "${"%.1f".format(params.pO2)} kPa", po2Verdict.first), po2Verdict.second),
            TableRow(
              listOf("O₂ % of total", "${"%.1f".format(telemetry.yO2 * 100)}% (tune ~10% @ 2 atm)", o2FracVerdict.first),
              o2FracVerdict.second
            ),
            TableRow(listOf("Total pressure", "${"%.2f".format(telemetry.atm)} atm", pressVerdict.first), pressVerdict.second),
            TableRow(listOf("Flare shielding", "99.8% · thick N₂/He", "optimized"), StatusOk)
          )
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
          text = "Earth needs pO₂ ≈ 16–21 kPa alveolar-safe. At ~2 atm total, 21% O₂ gives ~42+ kPa → oxygen toxicity. Phase-5 incubator tunes biogenic O₂ to ~10% so partial pressure stays ~21 kPa.",
          style = MaterialTheme.typography.bodySmall,
          color = TextMuted
        )
      }
    },
    right = {
      GenesisPanel {
        PanelTitle("Graph — O₂ safety window")
        HabitabilityWindowGraph(params = params)
        Spacer(modifier = Modifier.height(8.dp))
        Text(
          text = "Marker at pO₂=${"%.1f".format(params.pO2)} kPa (${"%.1f".format(telemetry.yO2 * 100)}% of ${"%.0f".format(telemetry.pTot)} kPa total). Green = 16–23 kPa.",
          style = MaterialTheme.typography.bodySmall,
          color = TextMuted
        )
      }
    }
  )
  Spacer(modifier = Modifier.height(14.dp))
  GenesisPanel {
    PanelTitle("Stage verdicts")
    ScientificTable(
      headers = listOf("Stage", "Requirement", "Your design"),
      rows = listOf(
        TableRow(listOf("Respiration", "pO₂ ≈ 21 kPa", "Needs Phase-5 tuning (see graph)")),
        TableRow(listOf("Pressure", "adapt to ~2 atm", "Phase-3 resonance managed; expect denser feel + He voice")),
        TableRow(listOf("Radiation", "survive red-dwarf flares", "Phase-2 shield optimized (99.8%, thick N₂/He buffer)")),
        TableRow(listOf("Sustainability", "self-renewing O₂ cycle", "Phase-4 microbial base ready"))
      )
    )
  }
}
