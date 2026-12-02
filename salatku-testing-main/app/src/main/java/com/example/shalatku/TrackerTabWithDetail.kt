package com.example.shalatku

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
// TODO: sesuaikan import berikut dengan package asli di proyekmu
// (hapus baris yang tidak perlu kalau class-nya sudah di package com.example.shalatku;
//  TrackerScreen juga perlu di-import kalau ada di package lain)
// import com.example.shalatku.ui.screens.TrackerScreen
// import com.example.shalatku.ui.SalatKuViewModel
// import com.example.shalatku.ui.SalatKuUiState
// import com.example.shalatku.ui.SalatKuEvent

/** Helper: cari Prayer berdasarkan nama dari uiState saat ini. */
fun getPrayerByName(uiState: SalatKuUiState, name: String): Prayer? =
    uiState.prayers.find { it.name == name }

@Composable
fun TrackerTabWithDetail(
    viewModel: SalatKuViewModel,
    uiState: SalatKuUiState,
    modifier: Modifier = Modifier
) {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = Home, modifier = modifier) {
        composable<Home> {
            TrackerScreen(
                prayers = uiState.prayers,
                donePrayers = uiState.donePrayers,
                doneCount = uiState.doneCount,
                onToggle = { viewModel.onEvent(SalatKuEvent.PrayerToggled(it)) },
                onClear = { viewModel.onEvent(SalatKuEvent.PrayersCleared) },
                onPrayerClick = { name -> navController.navigate(PrayerDetail(name)) },
                modifier = Modifier
            )
        }
        composable<PrayerDetail> { backStackEntry ->
            val route = backStackEntry.toRoute<PrayerDetail>()
            PrayerDetailScreen(
                prayer = getPrayerByName(uiState, route.name),
                onBack = { navController.popBackStack() }
            )
        }
    }
}
