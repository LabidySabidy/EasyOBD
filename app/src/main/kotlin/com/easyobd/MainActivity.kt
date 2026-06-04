package com.easyobd

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.Spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import android.content.Context
import com.easyobd.core.designsystem.theme.EasyOBDTheme
import com.easyobd.feature.channels.ChannelSetScreen
import com.easyobd.feature.charts.ChartExplorerScreen
import com.easyobd.feature.dtc.DtcScreen
import com.easyobd.feature.garage.GarageScreen
import com.easyobd.feature.onboarding.OnboardingScreen
import com.easyobd.feature.onboarding.OnboardingViewModel
import com.easyobd.feature.recording.RecordingScreen
import com.easyobd.feature.sessiondetail.SessionDetailScreen
import com.easyobd.feature.sessions.SessionsScreen
import com.easyobd.feature.settings.RulesScreen
import com.easyobd.feature.settings.SettingsScreen
import com.easyobd.feature.trends.TrendsScreen
import com.easyobd.navigation.EasyOBDTabs
import androidx.lifecycle.viewmodel.compose.viewModel
import dagger.hilt.android.AndroidEntryPoint

// ── Navigation destinations ──
sealed class Screen {
    data object Onboarding : Screen()
    data object Tabs : Screen()
    data class SessionDetail(val sessionId: Long) : Screen()
    data class ChartExplorer(val sessionId: Long, val compareSessionId: Long? = null) : Screen()
    data class Dtc(val sessionId: Long) : Screen()
    data object ChannelSet : Screen()
    data object Recording : Screen()
    data object Rules : Screen()
}

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            EasyOBDTheme {
                EasyOBDNavHost()
            }
        }
    }
}

@Composable
fun EasyOBDNavHost() {
    var currentTab by remember { mutableStateOf(EasyOBDTabs.Garage) }
    // Start on onboarding; after completion, move to Tabs
    var currentScreen by remember { mutableStateOf<Screen>(Screen.Onboarding) }

    val showBottomBar = currentScreen is Screen.Tabs

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    EasyOBDTabs.entries.forEach { tab ->
                        NavigationBarItem(
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label) },
                            selected = currentTab == tab,
                            onClick = { currentTab = tab }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        // Full-screen overlays (hide tabs)
        when (val screen = currentScreen) {
            is Screen.Onboarding -> {
                OnboardingScreen(
                    viewModel = viewModel(),
                    onComplete = { currentScreen = Screen.Tabs }
                )
            }
            is Screen.SessionDetail -> {
                SessionDetailScreen(
                    sessionId = screen.sessionId,
                    onBack = { currentScreen = Screen.Tabs },
                    onChartExplorer = { currentScreen = Screen.ChartExplorer(screen.sessionId) },
                    onDtc = { currentScreen = Screen.Dtc(screen.sessionId) },
                    onCompare = { compareId -> currentScreen = Screen.ChartExplorer(screen.sessionId, compareId) }
                )
            }
            is Screen.ChartExplorer -> {
                ChartExplorerScreen(
                    sessionId = screen.sessionId,
                    compareSessionId = screen.compareSessionId,
                    onBack = { currentScreen = Screen.SessionDetail(screen.sessionId) }
                )
            }
            is Screen.Dtc -> {
                DtcScreen(
                    sessionId = screen.sessionId,
                    onBack = { currentScreen = Screen.SessionDetail(screen.sessionId) }
                )
            }
            is Screen.ChannelSet -> {
                ChannelSetScreen(
                    onBack = { currentScreen = Screen.Tabs },
                    onStartRecording = { currentScreen = Screen.Recording }
                )
            }
            is Screen.Recording -> {
                RecordingScreen(
                    onBack = { currentScreen = Screen.Tabs },
                    onStop = { sessionId -> currentScreen = Screen.SessionDetail(sessionId) }
                )
            }
            is Screen.Rules -> {
                RulesScreen(onBack = { currentScreen = Screen.Tabs })
            }
            is Screen.Tabs -> {
                when (currentTab) {
                    EasyOBDTabs.Garage -> {
                        AnimatedContent(currentTab, transitionSpec = {
                            fadeIn(spring()) togetherWith fadeOut(spring(stiffness = Spring.StiffnessHigh))
                        }) {
                            GarageScreen(
                                onConnectAndRecord = { currentScreen = Screen.ChannelSet },
                                onVehicleSelected = {
                                    currentTab = EasyOBDTabs.Sessions
                                }
                            )
                        }
                    }
                    EasyOBDTabs.Sessions -> {
                        AnimatedContent(currentTab, transitionSpec = {
                            fadeIn(spring()) togetherWith fadeOut(spring(stiffness = Spring.StiffnessHigh))
                        }) {
                            SessionsScreen(
                                onSessionSelected = { id -> currentScreen = Screen.SessionDetail(id) },
                                onStartRecording = { currentScreen = Screen.Recording }
                            )
                        }
                    }
                    EasyOBDTabs.Trends -> {
                        AnimatedContent(currentTab, transitionSpec = {
                            fadeIn(spring()) togetherWith fadeOut(spring(stiffness = Spring.StiffnessHigh))
                        }) {
                            TrendsScreen()
                        }
                    }
                    EasyOBDTabs.Settings -> {
                        AnimatedContent(currentTab, transitionSpec = {
                            fadeIn(spring()) togetherWith fadeOut(spring(stiffness = Spring.StiffnessHigh))
                        }) {
                            SettingsScreen(onRules = { currentScreen = Screen.Rules })
                        }
                    }
                }
            }
        }
    }
}
