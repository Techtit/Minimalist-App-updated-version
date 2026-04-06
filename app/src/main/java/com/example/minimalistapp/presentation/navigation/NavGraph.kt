package com.example.minimalistapp.presentation.navigation

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.minimalistapp.presentation.alarm.SmartAlarmSettingsScreen
import com.example.minimalistapp.presentation.apps.AppsScreen
import com.example.minimalistapp.presentation.auth.AuthScreen
import com.example.minimalistapp.presentation.home.HomeScreen
import com.example.minimalistapp.presentation.settings.SettingsScreen
import com.example.minimalistapp.presentation.wellness.SleepAnalyticsScreen
import com.example.minimalistapp.presentation.wellness.WellnessScreen

/** Route constants used throughout navigation. */
object Routes {
    const val AUTH             = "auth"
    const val HOME            = "home"
    const val WELLNESS        = "wellness"
    const val APPS            = "apps"
    const val SETTINGS        = "settings"
    const val SLEEP_ANALYTICS = "sleep_analytics"
    const val SMART_ALARM     = "smart_alarm"
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun NavGraph(
    navController: NavHostController,
    innerPadding: PaddingValues,
    startRoute: String = Routes.AUTH,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = startRoute,
        modifier = modifier.padding(innerPadding)
    ) {
        composable(Routes.AUTH) {
            AuthScreen(
                onAuthSuccess = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.AUTH) { inclusive = true }
                    }
                }
            )
        }
        composable(Routes.HOME) {
            HomeScreen(
                onWellnessClick = { navController.navigate(Routes.WELLNESS) },
                modifier = Modifier
            )
        }
        composable(Routes.WELLNESS) {
            WellnessScreen(
                modifier = Modifier,
                onSleepCardClick = {
                    navController.navigate(Routes.SLEEP_ANALYTICS)
                }
            )
        }
        composable(Routes.APPS) {
            AppsScreen(modifier = Modifier)
        }
        composable(Routes.SETTINGS) {
            SettingsScreen(
                modifier = Modifier,
                onNavigateToAlarm = { navController.navigate(Routes.SMART_ALARM) }
            )
        }
        composable(Routes.SLEEP_ANALYTICS) {
            SleepAnalyticsScreen(
                onBack = { navController.popBackStack() },
                modifier = Modifier
            )
        }
        composable(Routes.SMART_ALARM) {
            SmartAlarmSettingsScreen(
                onBack = { navController.popBackStack() },
                modifier = Modifier
            )
        }
    }
}
