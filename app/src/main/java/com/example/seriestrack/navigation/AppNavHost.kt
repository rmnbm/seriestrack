package com.example.seriestrack.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.seriestrack.ui.detail.ShowDetailScreen
import com.example.seriestrack.ui.list.ShowListScreen

@Composable
fun AppNavHost(modifier: Modifier = Modifier) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = ShowList,
        modifier = modifier
    ) {
        composable<ShowList> {
            ShowListScreen(
                onShowClick = { permalink ->
                    navController.navigate(ShowDetail(permalink))
                }
            )
        }
        composable<ShowDetail> {
            ShowDetailScreen(
                onBack = {
                    if (navController.previousBackStackEntry != null) {
                        navController.popBackStack()
                    }
                }
            )
        }
    }
}