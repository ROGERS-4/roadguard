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
                onOpenUsage = { navController.navigate(Routes.USAGE) },
                onOpenNetwork = { navController.navigate(Routes.NETWORK) }, // <-- THIS WAS MISSING
                onOpenExclusions = { navController.navigate(Routes.EXCLUSIONS) },
                onOpenSettings = { navController.navigate(Routes.SETTINGS) },
                onOpenAbout = { navController.navigate(Routes.ABOUT) }
            )
        }

        composable(Routes.GAMING) { GamingScreen(onBack = { navController.popBackStack() }) }
        composable(Routes.ABOUT) { AboutScreen(onBack = { navController.popBackStack() }) }
        composable(Routes.SETTINGS) { SettingsScreen(onBack = { navController.popBackStack() }) }
        composable(Routes.STATISTICS) { StatisticsScreen(onBack = { navController.popBackStack() }) }
        composable(Routes.DNS) { DnsScreen(onBack = { navController.popBackStack() }) }
        composable(Routes.WHITELIST) { WhitelistScreen(onBack = { navController.popBackStack() }) }
        composable(Routes.BLOCKLISTS) { BlocklistsScreen(onBack = { navController.popBackStack() }) }
        composable(Routes.EXCLUSIONS) { FirewallScreen(onBack = { navController.popBackStack() }) }
        composable(Routes.USAGE) { UsageScreen(onBack = { navController.popBackStack() }) }
        composable(Routes.NETWORK) { NetworkMonitorScreen(onBack = { navController.popBackStack() }) }
    }
}