package com.roytech.roadguard.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.roytech.roadguard.ui.screens.*

@Composable
fun RoadGuardNavGraph(
    navController: NavHostController,
    onRequestVpnPermission: () -> Unit,
    protectionEnabled: Boolean,
    onToggleProtection: () -> Unit,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = Routes.SPLASH,
        modifier = modifier
    ) {
        composable(Routes.SPLASH) {
            SplashScreen(
                onTimeout = {
                    navController.navigate(Routes.DASHBOARD) {
                        popUpTo(Routes.SPLASH) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.DASHBOARD) {
            DashboardScreen(
                protectionEnabled = protectionEnabled,
                onToggleProtection = onToggleProtection,
                onOpenGaming = { navController.navigate(Routes.GAMING) },
                onOpenStatistics = { navController.navigate(Routes.STATISTICS) },
                onOpenBlocklists = { navController.navigate(Routes.BLOCKLISTS) },
                onOpenWhitelist = { navController.navigate(Routes.WHITELIST) },
                onOpenDns = { navController.navigate(Routes.DNS) },
                onOpenExclusions = { navController.navigate(Routes.EXCLUSIONS) },
                onOpenSettings = { navController.navigate(Routes.SETTINGS) },
                onOpenAbout = { navController.navigate(Routes.ABOUT) }
            )
        }

        // Real Screens
        composable(Routes.ABOUT) {
            AboutScreen(onBack = { navController.popBackStack() })
        }
        composable(Routes.SETTINGS) {
            SettingsScreen(onBack = { navController.popBackStack() })
        }

        // Placeholders for future phases
        composable(Routes.GAMING) { PlaceholderScreen("GAMING PROTECTION", "Delivered in Phase 6", onBack = { navController.popBackStack() }) }
        composable(Routes.STATISTICS) { PlaceholderScreen("STATISTICS", "Delivered in Phase 7", onBack = { navController.popBackStack() }) }
        composable(Routes.BLOCKLISTS) { PlaceholderScreen("BLOCKLISTS", "Delivered in Phase 4", onBack = { navController.popBackStack() }) }
        composable(Routes.WHITELIST) { PlaceholderScreen("WHITELIST", "Delivered in Phase 4", onBack = { navController.popBackStack() }) }
        composable(Routes.DNS) { PlaceholderScreen("DNS SETTINGS", "Delivered in Phase 3", onBack = { navController.popBackStack() }) }
        composable(Routes.EXCLUSIONS) { PlaceholderScreen("APP EXCLUSIONS", "Delivered in Phase 6", onBack = { navController.popBackStack() }) }
    }
}