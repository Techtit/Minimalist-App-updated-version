package com.example.minimalistapp

import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.example.minimalistapp.presentation.navigation.BottomNavBar
import com.example.minimalistapp.presentation.navigation.NavGraph
import com.example.minimalistapp.presentation.navigation.Routes
import com.example.minimalistapp.presentation.theme.LocalPhase
import com.example.minimalistapp.presentation.theme.MinimalistAppTheme
import com.example.minimalistapp.presentation.theme.PhaseBackground
import com.example.minimalistapp.presentation.theme.PhaseManager
import com.example.minimalistapp.tracking.BehaviorTrackingService
import dagger.hilt.android.AndroidEntryPoint
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import javax.inject.Inject
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.unit.dp

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var phaseManager: PhaseManager

    @Inject
    lateinit var supabaseClient: SupabaseClient

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val serviceIntent = Intent(this, BehaviorTrackingService::class.java)
        startForegroundService(serviceIntent)

        enableEdgeToEdge()

        setContent {
            val phase by phaseManager.currentPhase.collectAsState()

            // Check if user is already authenticated → skip auth screen
            val startRoute = if (supabaseClient.auth.currentUserOrNull() != null)
                Routes.HOME else Routes.AUTH

            CompositionLocalProvider(LocalPhase provides phase) {
                MinimalistAppTheme(phase = phase) {
                    val navController = rememberNavController()

                    // Hide bottom nav on auth screen
                    val currentRoute by remember {
                        derivedStateOf {
                            navController.currentBackStackEntry?.destination?.route
                        }
                    }

                    PhaseBackground(phase = phase) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            NavGraph(
                                navController = navController,
                                innerPadding = PaddingValues(0.dp),
                                startRoute = startRoute,
                                modifier = Modifier.fillMaxSize()
                            )

                            if (currentRoute != Routes.AUTH) {
                                BottomNavBar(
                                    navController = navController,
                                    modifier = Modifier.align(Alignment.BottomCenter)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
