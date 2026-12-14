package com.example.shalatku

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.shalatku.ui.theme.ShalatkuTheme

private const val EXPANDED_WIDTH_DP = 840

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            ShalatkuTheme {
                ShalatKuApp()
            }
        }
    }
}

@Composable
fun ShalatKuApp(
    viewModel: SalatKuViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    val navController = rememberNavController()

    val entry by navController.currentBackStackEntryAsState()

    val destination = entry?.destination

    val prayerDetailRoute = PrayerDetail::class.qualifiedName.orEmpty()

    val showBottomBar =
        destination?.route?.startsWith(prayerDetailRoute) != true

    val expanded =
        LocalConfiguration.current.screenWidthDp >= EXPANDED_WIDTH_DP

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {

                    NavigationBarItem(
                        selected = destination?.route == Home::class.qualifiedName,
                        onClick = {
                            navController.navigateToTopLevel(Home)
                        },
                        icon = {
                            Icon(
                                Icons.Default.Home,
                                contentDescription = "Home"
                            )
                        },
                        label = { Text("Home") }
                    )

                    NavigationBarItem(
                        selected = destination?.route == Tracker::class.qualifiedName,
                        onClick = {
                            navController.navigateToTopLevel(Tracker)
                        },
                        icon = {
                            Icon(
                                Icons.Default.CheckCircle,
                                contentDescription = "Tracker"
                            )
                        },
                        label = { Text("Tracker") }
                    )

                    NavigationBarItem(
                        selected = destination?.route == Tasbih::class.qualifiedName,
                        onClick = {
                            navController.navigateToTopLevel(Tasbih)
                        },
                        icon = {
                            Icon(
                                Icons.Default.Add,
                                contentDescription = "Tasbih"
                            )
                        },
                        label = { Text("Tasbih") }
                    )

                    NavigationBarItem(
                        selected = destination?.route == Log::class.qualifiedName,
                        onClick = {
                            navController.navigateToTopLevel(Log)
                        },
                        icon = {
                            Icon(
                                Icons.Default.DateRange,
                                contentDescription = "Log"
                            )
                        },
                        label = { Text("Log") }
                    )
                }
            }
        }
    ) { innerPadding ->

        NavHost(
            navController = navController,
            startDestination = Home,
            modifier = Modifier.padding(innerPadding)
        ) {


            composable<Home> {
                HomeScreen(
                    prayers = uiState.prayers,
                    selectedDay = uiState.selectedDay,

                    onSelectDay = { index ->
                        viewModel.onEvent(
                            SalatKuEvent.DaySelected(index)
                        )
                    },

                    expanded = expanded,

                    isLoading = uiState.isLoading,
                    errorMessage = uiState.errorMessage,
                    reminder = uiState.reminder,

                    onLoad = {
                        viewModel.loadPrayers()
                    },

                    onLoadWithError = {
                        viewModel.loadPrayers(shouldFail = true)
                    },

                    onCancel = {
                        viewModel.cancelLoading()
                    }
                )
            }

            composable<Tracker> {
                TrackerScreen(
                    prayers = uiState.prayers,
                    donePrayers = uiState.donePrayers,
                    doneCount = uiState.doneCount,
                    onToggle = { name ->
                        viewModel.onEvent(
                            SalatKuEvent.PrayerToggled(name)
                        )
                    },
                    onClear = {
                        viewModel.onEvent(
                            SalatKuEvent.PrayersCleared
                        )
                    },
                    onPrayerClick = { name ->
                        navController.navigate(
                            PrayerDetail(name)
                        )
                    }
                )
            }

            composable<Tasbih> {
                TasbihScreen(
                    count = uiState.tasbihCount,
                    rounds = uiState.completedRounds,
                    roundSize = uiState.roundSize,
                    onIncrement = {
                        viewModel.onEvent(
                            SalatKuEvent.TasbihIncremented
                        )
                    },
                    onReset = {
                        viewModel.onEvent(
                            SalatKuEvent.TasbihReset
                        )
                    },
                    onSelectRoundSize = { size ->
                        viewModel.onEvent(
                            SalatKuEvent.RoundSizeSelected(size)
                        )
                    }
                )
            }

            composable<Log> {
                LogScreen(
                    cells = sampleLog
                )
            }

            composable<PrayerDetail> { backStackEntry ->

                val route = backStackEntry.toRoute<PrayerDetail>()

                val selectedPrayer = uiState.prayers.find {
                    it.name == route.name
                }

                PrayerDetailScreen(
                    prayer = selectedPrayer,
                    onBack = {
                        navController.popBackStack()
                    }
                )
            }
        }
    }
}

private fun NavController.navigateToTopLevel(route: Any) {
    navigate(route) {
        popUpTo<Home> {
            saveState = true
        }

        launchSingleTop = true
        restoreState = true
    }
}