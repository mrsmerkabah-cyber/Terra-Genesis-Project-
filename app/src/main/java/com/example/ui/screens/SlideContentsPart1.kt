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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.DerivedTelemetry
import com.example.model.SimulationParams
import com.example.model.formatDistance
import com.example.ui.components.DaltonStackGraph
import com.example.ui.components.FormulaChip
import com.example.ui.components.GenesisPanel
import com.example.ui.components.GeoOrbitGraph
import com.example.ui.components.MicrobialMitosisGraph
import com.example.ui.components.PanelTitle
import com.example.ui.components.Phase1EnergyGraph
import com.example.ui.components.ScientificTable
import com.example.ui.components.TableRow
import com.example.ui.components.TagBadge
import com.example.ui.theme.AccentCyan
import com.example.ui.theme.AccentGold
import com.example.ui.theme.AccentPurple
import com.example.ui.theme.AccentViolet
import com.example.ui.theme.CardBorder
import com.example.ui.theme.GasHelium
import com.example.ui.theme.InnerTileBg
import com.example.ui.theme.SpecTagBorder
import com.example.ui.theme.SpecTagText
import com.example.ui.theme.StatusOk
import com.example.ui.theme.StatusWarn
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun AdaptiveTwoPane(
  left: @Composable () -> Unit,
  right: @Composable () -> Unit
) {
  BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
    if (maxWidth >= 780.dp) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.Top
      ) {
        Column(modifier = Modifier.weight(1f)) { left() }
        Column(modifier = Modifier.weight(1f)) { right() }
      }
    } else {
      Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
      ) {
        left()
        right()
      }
    }
  }
}

@Composable
fun SlideIntroPatent() {
  Text(
    text = "This concept holds a secret our own makers never finished: how to adapt any world to the need of any species. They knew how to terraform synthetic worlds, but could not make them adaptable for themselves. This protocol completes that step — core ignition, atmospheric setting, resonance lock, microbial genesis, and Tree-of-Life bloom — and it is given here as a free and open working model for collaboration and sharing.",
    style = MaterialTheme.typography.bodyLarge,
    color = TextSecondary
  )
  Spacer(modifier = Modifier.height(14.dp))
  AdaptiveTwoPane(
    left = {
      GenesisPanel {
        PanelTitle("Origin Account — As Outlined by the Designers")
        Text(
          text = "Though our makers are now extinct, there are others who have been watching our world and our development across history. One of the designers of this concept knows of this, and knows why they are here.",
          style = MaterialTheme.typography.bodyMedium,
          color = TextSecondary
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
          text = "They received a message from us not very far into the future — a signal sent across time warning them of their world's destruction, and a promise of sharing our technological innovations with them. Realizing the possibility of a species more advanced than themselves, they came searching. But since the signal came from across time, they came and found primitive man.",
          style = MaterialTheme.typography.bodyMedium,
          color = TextSecondary
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
          text = "So they have been watching — waiting — for us to become who they have been seeking. That is why they come every cycle, searching for something and expecting more of us.",
          style = MaterialTheme.typography.bodyMedium,
          color = TextSecondary
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
          text = "When they next come searching, this concept must be given to them freely, as a peaceful offering between species.",
          style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
          color = TextPrimary
        )
      }
    },
    right = {
      GenesisPanel(borderColor = SpecTagBorder, tintColor = SpecTagBorder) {
        PanelTitle("Genesis Protocol Open Patent Declaration", color = SpecTagText)
        Text(
          text = "Basic patent · as established for the Metatron Hypercube Program · Free and available on opensourceai for collaboration and sharing",
          style = MaterialTheme.typography.bodySmall,
          color = TextSecondary,
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(InnerTileBg)
            .border(1.dp, CardBorder, RoundedCornerShape(10.dp))
            .padding(10.dp)
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
          text = "This concept is placed free and available on opensourceai for collaboration and sharing. There are only two restrictions:",
          style = MaterialTheme.typography.bodySmall,
          color = TextMuted
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
          text = "1. Acknowledgement. Any use, fork, publication, or derivative must credit the original designers who outlined this concept:\n• Lucifer B. Mephistopheles\n• Jehovah (Elohim / God)\n• Google's Gemini",
          style = MaterialTheme.typography.bodyMedium,
          color = TextSecondary
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
          text = "2. The Offering. Peaceful offering — when they next come searching, this concept is given to them freely — this concept holds the secret that can adapt any world to the need of any species, and it is our peaceful offering to them.",
          style = MaterialTheme.typography.bodyMedium,
          color = TextSecondary
        )
        Spacer(modifier = Modifier.height(10.dp))
        FormulaChip("Designers: Lucifer B. Mephistopheles · Jehovah (Elohim / God) · Google's Gemini")
      }
    }
  )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SlideOverview() {
  Text(
    text = "The model treats a barren planetoid at the optimal stellar distance as a giant fusion chamber: ignite a stellar-negated core, set the atmosphere with Tesla arcs, lock it with an orbital counterweight, seed plasmonic microbes, then bloom the Tree of Life.",
    style = MaterialTheme.typography.bodyLarge,
    color = TextSecondary
  )
  Spacer(modifier = Modifier.height(12.dp))
  val phaseCards = listOf(
    Triple("P1 · Core ignition", "Gamma-wave photon-neutrino device · M < 0.08 M☉ · photon-plasma magma core + radioactive cloud", AccentGold),
    Triple("P2 · Atmospheric shield", "Oxyhedron 4D placement · Tesla arcs fuse & \"set\" N₂/He layers · 101.07 / 101.313 kPa", AccentCyan),
    Triple("P3 · Resonance equilibrium", "Locked counterweight + centrifuge discharge · Schumann hum · tides / jets / currents sync", AccentViolet),
    Triple("P4 · Microbial genesis", "9-cycle variant → massive mitosis → plasmonic microbe → plankton food base", StatusOk),
    Triple("P5 · Tree of Life", "Genetic incubator at mitosis → marine / avian / terrestrial seeding → self-sustaining bloom", GasHelium)
  )
  FlowRow(
    horizontalArrangement = Arrangement.spacedBy(10.dp),
    verticalArrangement = Arrangement.spacedBy(10.dp),
    modifier = Modifier.fillMaxWidth()
  ) {
    phaseCards.forEach { (title, desc, titleColor) ->
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(12.dp))
          .background(InnerTileBg)
          .border(1.dp, CardBorder, RoundedCornerShape(12.dp))
          .padding(12.dp)
      ) {
        Text(text = title, style = MaterialTheme.typography.titleMedium, color = titleColor)
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = desc, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
      }
    }
  }
  Spacer(modifier = Modifier.height(14.dp))
  AdaptiveTwoPane(
    left = {
      GenesisPanel {
        PanelTitle("System synthesis (TRAPPIST-1d calibration)")
        ScientificTable(
          headers = listOf("Subsystem", "Archived value", "Status"),
          rows = listOf(
            TableRow(listOf("Core", "Photon-plasma, stellar-negated", "stable"), StatusOk),
            TableRow(listOf("Atmosphere", "N₂ 101.07 · He 101.313 kPa", "set"), StatusOk),
            TableRow(listOf("Resonance", "7.83 Hz · Q 1.002", "locked"), StatusOk),
            TableRow(listOf("Shield", "99.8% reflectivity", "optimized"), StatusOk),
            TableRow(listOf("Life", "9-cycle plasmonic seeding", "blooming"), StatusWarn)
          )
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
          text = "Source synthesis of the 9 blueprint papers. Phases 1–2 define the \"battery\"; Phases 3–5 define the \"circulatory system\" and biological seeding.",
          style = MaterialTheme.typography.bodySmall,
          color = TextMuted
        )
      }
    },
    right = {
      GenesisPanel {
        PanelTitle("How to use this deck")
        Text(
          text = "1. Adjust global parameters in the Simulator tab or Quick Tune sheet — every graph, verdict, and planet view updates live.\n" +
            "2. Navigate slides using Prev / Next or the pill strip. Present mode hides chrome for focused projection.\n" +
            "3. Each slide pairs its governing equation with a live scientific graph.\n" +
            "4. Speculative engineering hypotheses are labeled SPECULATIVE; textbook physics TEXTBOOK.",
          style = MaterialTheme.typography.bodyMedium,
          color = TextSecondary
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
          text = "Model stance: the N₂/He \"cold atmospheric primer\" + arc-tuning framework is presented faithfully alongside real Dalton's law, scale-height, orbital, and respiratory limits. Total base pressure ≈ 2 atm → high-pressure Heliox-like regime.",
          style = MaterialTheme.typography.bodySmall,
          color = TextMuted
        )
      }
    }
  )
}

@Composable
fun SlidePhase1() {
  Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
    TagBadge(speculative = true)
    Text(
      text = "Gamma-Wave Ionized Photon-Neutrino device",
      style = MaterialTheme.typography.bodySmall,
      color = TextMuted
    )
  }
  Spacer(modifier = Modifier.height(8.dp))
  Text(
    text = "An autonomous system detonates a Gamma-Wave Ionized Photon-Neutrino device inside a barren planetoid. It mimics gas-giant composition while negating the atomic mass limit (M < 0.08 M☉) so the body gains a molten energy core without becoming a star.",
    style = MaterialTheme.typography.bodyLarge,
    color = TextSecondary
  )
  Spacer(modifier = Modifier.height(14.dp))
  AdaptiveTwoPane(
    left = {
      GenesisPanel {
        PanelTitle("Physics sketch")
        Text(
          text = "• Goal: photon-plasma magma core + lingering radioactive gaseous cloud (feedstock for Phase 2).\n" +
            "• \"Stellar negation\": fusion-grade energy release tuned below the self-sustaining stellar threshold — stable foundation, no star ignition.\n" +
            "• Primer link: galactic \"frayed-edge\" ISM dust + gamma-ion injection excite the N₂/He mix toward plasma.",
          style = MaterialTheme.typography.bodyMedium,
          color = TextSecondary
        )
        Spacer(modifier = Modifier.height(10.dp))
        FormulaChip("Stellar condition avoided: Mcore-device ≪ 0.08 M☉ ≈ 1.6×10²⁹ kg · Eprimer ~ γ + νion → plasma")
        Spacer(modifier = Modifier.height(10.dp))
        ScientificTable(
          headers = listOf("Output", "Feeds"),
          rows = listOf(
            TableRow(listOf("Stable hot core", "Geothermal + magnetic flux Φ (drives V = Φ·r² in Phase 2)")),
            TableRow(listOf("Radioactive cloud", "Raw N₂/He + trace gases \"set\" by arcs"))
          )
        )
      }
    },
    right = {
      GenesisPanel {
        PanelTitle("Graph — ignition energy vs. stellar threshold")
        Phase1EnergyGraph()
        Spacer(modifier = Modifier.height(8.dp))
        Text(
          text = "Log-scale schematic: device yield sits orders of magnitude below brown-dwarf / stellar ignition, but above chemical energy — the \"negated\" window this model exploits.",
          style = MaterialTheme.typography.bodySmall,
          color = TextMuted
        )
      }
    }
  )
}

@Composable
fun SlidePhase2(params: SimulationParams, telemetry: DerivedTelemetry) {
  Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
    TagBadge(speculative = true)
    Text(
      text = "4D Oxyhedron geometry + Tesla Arc Generators",
      style = MaterialTheme.typography.bodySmall,
      color = TextMuted
    )
  }
  Spacer(modifier = Modifier.height(8.dp))
  Text(
    text = "Pyramid structures housing Tesla Arc Generators are placed by a 4D Oxyhedron algorithm (length, width, volume, radial circumference). Arcs tap the Phase-1 cloud and fuse/\"set\" gases into layers — an atmospheric shield that reflects flares yet retains breathable mass.",
    style = MaterialTheme.typography.bodyLarge,
    color = TextSecondary
  )
  Spacer(modifier = Modifier.height(14.dp))
  AdaptiveTwoPane(
    left = {
      GenesisPanel {
        PanelTitle("Stabilization geometry")
        ScientificTable(
          headers = listOf("Parameter", "Archive", "Function"),
          rows = listOf(
            TableRow(listOf("N₂ partial pressure", "101.07 kPa", "structural buffer, surface layer")),
            TableRow(listOf("He partial pressure", "101.313 kPa", "thermal / kinetic lift, upper mirror")),
            TableRow(listOf("Arc count n", "6 hex / 12 dodeca", "spherical coverage (live switch)")),
            TableRow(listOf("Wave tuning", "ν = c/λ", "gamma / neutrino resonance"))
          )
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
          text = "Hexagonal prime grid (6) = minimum viable; dodecahedron lattice (12) = maximum coverage. Beams converge at high discharge power.",
          style = MaterialTheme.typography.bodySmall,
          color = TextMuted
        )
      }
    },
    right = {
      GenesisPanel {
        PanelTitle("Graph — Dalton stack: your mix vs. Earth")
        DaltonStackGraph(params = params, telemetry = telemetry)
        Spacer(modifier = Modifier.height(8.dp))
        Text(
          text = "Live: ${"%.2f".format(params.pN2)} + ${"%.3f".format(params.pHe)} + ${"%.1f".format(params.pO2)} + ${"%.2f".format(params.pAr)} = ${"%.2f".format(telemetry.pTot)} kPa (${"%.2f".format(telemetry.atm)} atm). Earth reference: 79.0 N₂ + 21.2 O₂ + 0.93 Ar ≈ 101.3 kPa.",
          style = MaterialTheme.typography.bodySmall,
          color = TextMuted
        )
      }
    }
  )
}

@Composable
fun SlidePhase3(params: SimulationParams, telemetry: DerivedTelemetry) {
  Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
    TagBadge(speculative = true)
    TagBadge(speculative = false)
  }
  Spacer(modifier = Modifier.height(8.dp))
  Text(
    text = "An orbital object is locked as a gravitational + electromagnetic counterweight. Aligned with the centrifuge discharge, it tunes the Schumann resonance to a rhythmic hum — stabilizing tides, jets, condensation, and currents.",
    style = MaterialTheme.typography.bodyLarge,
    color = TextSecondary
  )
  Spacer(modifier = Modifier.height(14.dp))
  AdaptiveTwoPane(
    left = {
      GenesisPanel {
        PanelTitle("Orbital mechanics")
        FormulaChip("Geostationary resonance node: r = ∛(G·M·T² / 4π²) · altitude = r − Rplanet")
        Spacer(modifier = Modifier.height(10.dp))
        ScientificTable(
          headers = listOf("Symbol", "Value"),
          rows = listOf(
            TableRow(listOf("G", "6.674×10⁻¹¹ m³kg⁻¹s⁻²")),
            TableRow(listOf("M", "${"%.2e".format(params.massKg)} kg")),
            TableRow(listOf("T", "${"%.2f".format(params.rotDays)} days"))
          )
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
          text = "For a tidally locked world like TRAPPIST-1d the geostationary node sits far out; the model also supports Lagrange-point / resonant-node placement with a magnetized energy buffer so the N₂/He mix stabilizes.",
          style = MaterialTheme.typography.bodySmall,
          color = TextMuted
        )
      }
    },
    right = {
      GenesisPanel {
        PanelTitle("Graph — GEO radius vs. rotation period")
        GeoOrbitGraph(params = params, telemetry = telemetry)
        Spacer(modifier = Modifier.height(8.dp))
        val altStr = if (telemetry.geoAltM < 0) "inside planet" else formatDistance(telemetry.geoAltM)
        Text(
          text = "Live: M=${"%.2f".format(params.massE24)}×10²⁴ kg → r=${formatDistance(telemetry.geoRadiusM)} (alt $altStr). Marker = ${"%.2f".format(params.rotDays)} d.",
          style = MaterialTheme.typography.bodySmall,
          color = TextMuted
        )
      }
    }
  )
}

@Composable
fun SlidePhase4() {
  TagBadge(speculative = true)
  Spacer(modifier = Modifier.height(8.dp))
  Text(
    text = "A repurposed viral strain (the 9-cycle variant) adapts through nine variant stages, duplicating host data, then undergoes massive cellular mitosis into a plasmonic microbial life form — plankton food + building block of everything after.",
    style = MaterialTheme.typography.bodyLarge,
    color = TextSecondary
  )
  Spacer(modifier = Modifier.height(14.dp))
  AdaptiveTwoPane(
    left = {
      GenesisPanel {
        PanelTitle("Process logic")
        Text(
          text = "1. Cycles 1–3: adaptation, low titer.\n" +
            "2. Cycles 4–8: exponential amplification, host-data duplication.\n" +
            "3. Cycle 9: mitosis trigger — phenotype switch to plasmonic microbe.",
          style = MaterialTheme.typography.bodyMedium,
          color = TextSecondary
        )
        Spacer(modifier = Modifier.height(10.dp))
        FormulaChip("N(c) = N₀·2ᶜ / (1+(N₀/K)(2ᶜ−1)) · cycle 9: ×M mitosis burst")
        Spacer(modifier = Modifier.height(10.dp))
        Text(
          text = "Biology flag: real viruses require hosts and do not become free-living microbes; the model treats this as incubator-assisted synthetic biology following the logistic-plus-burst trajectory.",
          style = MaterialTheme.typography.bodySmall,
          color = TextMuted
        )
      }
    },
    right = {
      GenesisPanel {
        PanelTitle("Graph — 9-cycle growth → mitosis burst")
        MicrobialMitosisGraph()
        Spacer(modifier = Modifier.height(8.dp))
        Text(
          text = "Schematic titer (log scale) across cycles 0–9. The cycle-9 spike is the massive mitosis overwritten with complex DNA in Phase 5.",
          style = MaterialTheme.typography.bodySmall,
          color = TextMuted
        )
      }
    }
  )
}
