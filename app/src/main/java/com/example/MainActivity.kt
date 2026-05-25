package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.ui.BusinessViewModel
import com.example.ui.Screen
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {

    private val viewModel: BusinessViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            MyApplicationTheme {
                val currentScreen by viewModel.currentScreen.collectAsState()

                Scaffold(
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        Crossfade(
                            targetState = currentScreen,
                            animationSpec = tween(400),
                            label = "screen_transitions"
                        ) { screen ->
                            when (screen) {
                                Screen.PRESENTATION -> {
                                    PresentationScreen(
                                        viewModel = viewModel,
                                        onViewPublicMenu = {
                                            // Open the public menu (read-only mode guest view)
                                            viewModel.navigateTo(Screen.PANEL_BAR)
                                        }
                                    )
                                }

                                Screen.INTRO_SPLASH -> {
                                    IntroSplashScreen(viewModel = viewModel)
                                }

                                Screen.LOGIN -> {
                                    LoginScreen(
                                        viewModel = viewModel,
                                        onBackToPresentation = {
                                            viewModel.navigateTo(Screen.PRESENTATION)
                                        }
                                    )
                                }

                                Screen.PROFILE_SETUP -> {
                                    ProfileSetupScreen(viewModel = viewModel)
                                }

                                Screen.PANEL_IT -> {
                                    PanelItScreen(
                                        viewModel = viewModel,
                                        onLogout = { viewModel.logout() }
                                    )
                                }

                                Screen.PANEL_BAR -> {
                                    // If currentUser is null, we are viewing the public guest read-only menu.
                                    // If currentUser is set, it's the waiter dashboard.
                                    val inactiveUser by viewModel.currentUser.collectAsState()
                                    val isReadOnly = (inactiveUser == null)

                                    PanelBarScreen(
                                        viewModel = viewModel,
                                        isReadOnly = isReadOnly,
                                        onBack = {
                                            if (isReadOnly) {
                                                viewModel.navigateTo(Screen.PRESENTATION)
                                            } else {
                                                viewModel.logout()
                                            }
                                        }
                                    )
                                }

                                Screen.PANEL_COOK -> {
                                    PanelCookScreen(
                                        viewModel = viewModel,
                                        onLogout = { viewModel.logout() }
                                    )
                                }

                                Screen.PANEL_MIXED -> {
                                    PanelMixedScreen(
                                        viewModel = viewModel,
                                        onLogout = { viewModel.logout() }
                                    )
                                }

                                Screen.PANEL_SUPER -> {
                                    PanelSuperScreen(
                                        viewModel = viewModel,
                                        onLogout = { viewModel.logout() }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
