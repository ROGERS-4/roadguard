package com.roytech.roadguard.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.roytech.roadguard.ui.screens.DashboardScreen
import com.roytech.roadguard.ui.screens.PlaceholderScreen

/**
 * Main navigation graph for ROADGUARD.
 * Phase 1 uses PlaceholderScreen for all destinations except the dashboard.
 * Each phase replaces a placeholder with its real screen.
 */
@Composable
fun RoadGuardNavGraph(
    navController: NavHostController,
    onRequestVpnPermission: () -> Unit,
    protectionEnabled: Boolean,
    onToggleProtection: () -> Unit
) {
    NavHost(
        navController = navController,
        startDestination = Routes.DASHBOARD
    ) {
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

        composable(Routes.GAMING) {
            PlaceholderScreen(
                title = "GAMING PROTECTION",
                subtitle = "Delivered in Phase 6",
                onBack = { navController.popBackStack() }
            )
        }
        composable(Routes.STATISTICS) {
            PlaceholderScreen(
                title = "STATISTICS",
                subtitle = "Delivered in Phase 7",
                onBack = { navController.popBackStack() }
            )
        }
        composable(Routes.BLOCKLISTS) {
            PlaceholderScreen(
                title = "BLOCKLISTS",
                subtitle = "Delivered in Phase 4",
                onBack = { navController.popBackStack() }
            )
        }
        composable(Routes.WHITELIST) {
            PlaceholderScreen(
                title = "WHITELIST",
                subtitle = "Delivered in Phase 4",
                onBack = { navController.popBackStack() }
            )
        }
        composable(Routes.DNS) {
            PlaceholderScreen(
                title = "DNS SETTINGS",
                subtitle = "Delivered in Phase 3",
                onBack = { navController.popBackStack() }
            )
        }
        composable(Routes.EXCLUSIONS) {
            PlaceholderScreen(
                title = "APP EXCLUSIONS",
                subtitle = "Delivered in Phase 6",
                onBack = { navController.popBackStack() }
            )
        }
        composable(Routes.SETTINGS) {
            PlaceholderScreen(
                title = "SETTINGS",
                subtitle = "Delivered in Phase 8",
                onBack = { navController.popBackStack() }
            )
        }
        composable(Routes.ABOUT) {
            PlaceholderScreen(
                title = "ABOUT ROADGUARD",
                subtitle = "Delivered in Phase 8",
                onBack = { navController.popBackStack() }
            )
        }
    }
}