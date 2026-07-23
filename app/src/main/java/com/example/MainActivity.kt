package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.ui.RakshaViewModel
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.FakeCallScreen
import com.example.ui.screens.FirstLaunchDisclaimerDialog
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LiveLocationScreen
import com.example.ui.screens.LocationHistoryScreen
import com.example.ui.screens.PoliceStationsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SirenScreen
import com.example.ui.screens.TrustedContactsScreen
import com.example.ui.screens.VehicleJourneyScreen
import com.example.ui.theme.RakshaTheme

class MainActivity : ComponentActivity() {
    private val viewModel: RakshaViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val themeMode by viewModel.themeMode.collectAsState()
            val useDarkTheme = when (themeMode) {
                "LIGHT" -> false
                "DARK" -> true
                else -> isSystemInDarkTheme()
            }

            RakshaTheme(darkTheme = useDarkTheme) {
                val disclaimerAgreed by viewModel.disclaimerAgreed.collectAsState()
                val isLoggedIn by viewModel.isLoggedIn.collectAsState()

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    val navController = rememberNavController()
                    val startRoute = if (!isLoggedIn) "auth" else "home"

                    NavHost(
                        navController = navController,
                        startDestination = startRoute,
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        composable("auth") {
                            AuthScreen(
                                onLoginSuccess = { phone, name ->
                                    viewModel.loginWithPhone(phone, name)
                                    navController.navigate("home") {
                                        popUpTo("auth") { inclusive = true }
                                    }
                                }
                            )
                        }

                        composable("home") {
                            HomeScreen(
                                viewModel = viewModel,
                                onNavigateToLiveLocation = { navController.navigate("live_location") },
                                onNavigateToVehicleJourney = { navController.navigate("vehicle_journey") },
                                onNavigateToContacts = { navController.navigate("trusted_contacts") },
                                onNavigateToPoliceStations = { navController.navigate("police_stations") },
                                onNavigateToFakeCall = { navController.navigate("fake_call") },
                                onNavigateToSiren = { navController.navigate("siren") },
                                onNavigateToHistory = { navController.navigate("history") },
                                onNavigateToSettings = { navController.navigate("settings") }
                            )
                        }

                        composable("live_location") {
                            LiveLocationScreen(
                                viewModel = viewModel,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable("vehicle_journey") {
                            VehicleJourneyScreen(
                                viewModel = viewModel,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable("trusted_contacts") {
                            TrustedContactsScreen(
                                viewModel = viewModel,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable("police_stations") {
                            PoliceStationsScreen(
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable("fake_call") {
                            FakeCallScreen(
                                viewModel = viewModel,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable("siren") {
                            SirenScreen(
                                viewModel = viewModel,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable("history") {
                            LocationHistoryScreen(
                                viewModel = viewModel,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable("settings") {
                            SettingsScreen(
                                viewModel = viewModel,
                                onBack = { navController.popBackStack() }
                            )
                        }
                    }

                    // Mandatory First Launch Safety Disclaimer
                    if (!disclaimerAgreed) {
                        FirstLaunchDisclaimerDialog(
                            onAgree = { viewModel.agreeToDisclaimer() }
                        )
                    }
                }
            }
        }
    }
}
