package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DocumentScanner
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.outlined.DocumentScanner
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.firebase.configureAppCheck
import com.example.ui.screens.ProtocolDeckScreen
import com.example.ui.screens.SimulatorScreen
import com.example.ui.screens.VisionLabScreen
import com.example.ui.theme.AccentCyan
import com.example.ui.theme.CardSurface
import com.example.ui.theme.GenesisProtocolTheme
import com.example.ui.theme.SpaceBg
import com.example.ui.theme.SpaceBg2
import com.example.ui.theme.SpaceBgGlow
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.viewmodel.AppSection
import com.example.viewmodel.GeminiAdvisorViewModel
import com.example.viewmodel.GenesisViewModel
import com.example.viewmodel.VisionAnalysisViewModel

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)

    // STEP 1: Configure Firebase App Check with launch intent before any UI or ViewModels.
    configureAppCheck(this, intent)

    enableEdgeToEdge()
    setContent {
      GenesisProtocolTheme {
        GenesisProtocolApp()
      }
    }
  }
}

private data class NavDestination(
  val section: AppSection,
  val labelRes: Int,
  val activeIcon: ImageVector,
  val inactiveIcon: ImageVector,
  val tag: String
)

private val NAV_DESTINATIONS = listOf(
  NavDestination(
    section = AppSection.SIMULATOR,
    labelRes = R.string.nav_simulator,
    activeIcon = Icons.Filled.Public,
    inactiveIcon = Icons.Outlined.Public,
    tag = "nav_simulator"
  ),
  NavDestination(
    section = AppSection.DECK,
    labelRes = R.string.nav_deck,
    activeIcon = Icons.Filled.MenuBook,
    inactiveIcon = Icons.Outlined.MenuBook,
    tag = "nav_deck"
  ),
  NavDestination(
    section = AppSection.VISION_LAB,
    labelRes = R.string.nav_vision,
    activeIcon = Icons.Filled.DocumentScanner,
    inactiveIcon = Icons.Outlined.DocumentScanner,
    tag = "nav_vision"
  )
)

@Composable
fun GenesisProtocolApp(
  genesisViewModel: GenesisViewModel = viewModel(),
  visionViewModel: VisionAnalysisViewModel = viewModel(),
  advisorViewModel: GeminiAdvisorViewModel = viewModel()
) {
  val params by genesisViewModel.params.collectAsStateWithLifecycle()
  val telemetry by genesisViewModel.telemetry.collectAsStateWithLifecycle()
  val currentSlideIndex by genesisViewModel.currentSlideIndex.collectAsStateWithLifecycle()
  val isPresentMode by genesisViewModel.isPresentMode.collectAsStateWithLifecycle()
  val activeSection by genesisViewModel.activeSection.collectAsStateWithLifecycle()
  var geminiInitialMode by remember { mutableIntStateOf(0) }

  if (activeSection != AppSection.SIMULATOR && !isPresentMode) {
    BackHandler {
      genesisViewModel.selectSection(AppSection.SIMULATOR)
    }
  }

  val bgBrush = Brush.radialGradient(
    colors = listOf(SpaceBgGlow, SpaceBg),
    center = Offset(540f, -80f),
    radius = 1400f
  )

  val openGeminiTelemetryAudit: () -> Unit = {
    geminiInitialMode = 1
    genesisViewModel.selectSection(AppSection.VISION_LAB)
    advisorViewModel.sendMessage(
      "Audit my current atmospheric & orbital calibration for safety, shielding, and habitability.",
      params,
      telemetry
    )
  }

  BoxWithConstraints(
    modifier = Modifier
      .fillMaxSize()
      .background(SpaceBg)
      .background(bgBrush)
  ) {
    val useRail = maxWidth >= 720.dp

    if (useRail) {
      Row(
        modifier = Modifier
          .fillMaxSize()
          .statusBarsPadding()
          .navigationBarsPadding()
      ) {
        if (!isPresentMode) {
          NavigationRail(
            containerColor = SpaceBg2,
            contentColor = TextPrimary,
            modifier = Modifier.fillMaxHeight()
          ) {
            Spacer(modifier = Modifier.weight(1f))
            NAV_DESTINATIONS.forEach { dest ->
              val selected = activeSection == dest.section
              val label = stringResource(dest.labelRes)
              NavigationRailItem(
                selected = selected,
                onClick = { genesisViewModel.selectSection(dest.section) },
                icon = {
                  Icon(
                    imageVector = if (selected) dest.activeIcon else dest.inactiveIcon,
                    contentDescription = label
                  )
                },
                label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                colors = NavigationRailItemDefaults.colors(
                  selectedIconColor = SpaceBg,
                  selectedTextColor = AccentCyan,
                  indicatorColor = AccentCyan,
                  unselectedIconColor = TextMuted,
                  unselectedTextColor = TextMuted
                ),
                modifier = Modifier.testTag(dest.tag)
              )
            }
            Spacer(modifier = Modifier.weight(1f))
          }
        }
        Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
          SectionContent(
            activeSection = activeSection,
            params = params,
            telemetry = telemetry,
            currentSlideIndex = currentSlideIndex,
            isPresentMode = isPresentMode,
            geminiInitialMode = geminiInitialMode,
            genesisViewModel = genesisViewModel,
            visionViewModel = visionViewModel,
            advisorViewModel = advisorViewModel,
            onAskGeminiTelemetry = openGeminiTelemetryAudit
          )
        }
      }
    } else {
      Scaffold(
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets.safeDrawing,
        bottomBar = {
          if (!isPresentMode) {
            NavigationBar(
              containerColor = CardSurface.copy(alpha = 0.96f),
              contentColor = TextPrimary
            ) {
              NAV_DESTINATIONS.forEach { dest ->
                val selected = activeSection == dest.section
                val label = stringResource(dest.labelRes)
                NavigationBarItem(
                  selected = selected,
                  onClick = { genesisViewModel.selectSection(dest.section) },
                  icon = {
                    Icon(
                      imageVector = if (selected) dest.activeIcon else dest.inactiveIcon,
                      contentDescription = label
                    )
                  },
                  label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                  colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = SpaceBg,
                    selectedTextColor = AccentCyan,
                    indicatorColor = AccentCyan,
                    unselectedIconColor = TextMuted,
                    unselectedTextColor = TextMuted
                  ),
                  modifier = Modifier.testTag(dest.tag)
                )
              }
            }
          }
        }
      ) { innerPadding ->
        Box(
          modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
        ) {
          SectionContent(
            activeSection = activeSection,
            params = params,
            telemetry = telemetry,
            currentSlideIndex = currentSlideIndex,
            isPresentMode = isPresentMode,
            geminiInitialMode = geminiInitialMode,
            genesisViewModel = genesisViewModel,
            visionViewModel = visionViewModel,
            advisorViewModel = advisorViewModel,
            onAskGeminiTelemetry = openGeminiTelemetryAudit
          )
        }
      }
    }
  }
}

@Composable
private fun SectionContent(
  activeSection: AppSection,
  params: com.example.model.SimulationParams,
  telemetry: com.example.model.DerivedTelemetry,
  currentSlideIndex: Int,
  isPresentMode: Boolean,
  geminiInitialMode: Int,
  genesisViewModel: GenesisViewModel,
  visionViewModel: VisionAnalysisViewModel,
  advisorViewModel: GeminiAdvisorViewModel,
  onAskGeminiTelemetry: () -> Unit
) {
  when (activeSection) {
    AppSection.SIMULATOR -> SimulatorScreen(
      params = params,
      telemetry = telemetry,
      currentSlideIndex = currentSlideIndex,
      viewModel = genesisViewModel,
      onAskGeminiTelemetry = onAskGeminiTelemetry
    )
    AppSection.DECK -> ProtocolDeckScreen(
      params = params,
      telemetry = telemetry,
      currentSlideIndex = currentSlideIndex,
      isPresentMode = isPresentMode,
      viewModel = genesisViewModel
    )
    AppSection.VISION_LAB -> VisionLabScreen(
      params = params,
      telemetry = telemetry,
      visionViewModel = visionViewModel,
      advisorViewModel = advisorViewModel,
      onApplyCalibration = genesisViewModel::applyCalibration,
      initialMode = geminiInitialMode
    )
  }
}
