package com.droid.freetunnel.navigation

import androidx.annotation.StringRes
import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.ui.unit.dp
import com.droid.freetunnel.core.designsystem.components.NavItem
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import com.droid.freetunnel.R
import androidx.compose.ui.text.font.FontWeight
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navOptions
import com.droid.freetunnel.core.datastore.AppPreferences
import com.droid.freetunnel.core.designsystem.theme.OG
import com.droid.freetunnel.feature.home.navigation.HomeDestination
import com.droid.freetunnel.feature.home.navigation.homeDestination
import com.droid.freetunnel.feature.home.navigation.navigateToHome
import com.droid.freetunnel.feature.onboarding.navigation.OnboardingDestination
import com.droid.freetunnel.feature.onboarding.navigation.onboardingDestination
import com.droid.freetunnel.feature.servers.navigation.ServersDestination
import com.droid.freetunnel.feature.servers.navigation.ServersRefreshAction
import com.droid.freetunnel.feature.servers.navigation.navigateToServers
import com.droid.freetunnel.feature.servers.navigation.serversDestination
import com.droid.freetunnel.feature.settings.navigation.SettingsDestination
import com.droid.freetunnel.feature.settings.navigation.navigateToSettings
import com.droid.freetunnel.feature.settings.navigation.settingsDestination
import org.koin.compose.koinInject

private enum class Tab(@StringRes val label: Int, @StringRes val title: Int, val icon: ImageVector?, val destination: Any) {
    Connect(R.string.action_connect, R.string.app_name, null /* the app logo */, HomeDestination),
    Servers(R.string.tab_servers, R.string.tab_servers, Icons.Outlined.Public, ServersDestination),
    Settings(R.string.tab_settings, R.string.tab_settings, Icons.Outlined.Settings, SettingsDestination),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FreeTunnelNavHost(navController: NavHostController = rememberNavController()) {
    val preferences = koinInject<AppPreferences>()
    val start: Any = remember { if (preferences.onboardingAccepted.value) HomeDestination else OnboardingDestination }
    val backStackEntry by navController.currentBackStackEntryAsState()
    // Null on onboarding, which has no top or bottom bar.
    val current = Tab.entries.find { backStackEntry?.destination?.hasRoute(it.destination::class) == true }

    Scaffold(
        containerColor = OG.Bg,
        topBar = {
            if (current != null) TopAppBar(
                title = { Text(stringResource(current.title), fontWeight = FontWeight.SemiBold) },
                actions = {
                    val entry = backStackEntry
                    if (current == Tab.Servers && entry != null) ServersRefreshAction(entry)
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = OG.Bg),
            )
        },
        bottomBar = {
            if (current != null) Row(
                Modifier.fillMaxWidth().background(OG.Surface).navigationBarsPadding().padding(vertical = 6.dp)
                    .selectableGroup(),
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                Tab.entries.forEach { tab ->
                    val icon = tab.icon ?: ImageVector.vectorResource(R.drawable.ic_logo)
                    NavItem(icon, stringResource(tab.label), active = tab == current, onClick = { navController.openTab(tab) })
                }
            }
        },
    ) { padding ->
        NavHost(navController, startDestination = start, Modifier.padding(padding).consumeWindowInsets(padding)) {
            onboardingDestination(onAccepted = {
                navController.navigateToHome(navOptions { popUpTo<OnboardingDestination> { inclusive = true } })
            })
            homeDestination(onPickServer = { navController.openTab(Tab.Servers) })
            serversDestination(onServerSelected = { navController.openTab(Tab.Connect) })
            settingsDestination()
        }
    }
}

/** Keeps one copy of each tab, and Back from any tab returns to Home. */
private fun NavHostController.openTab(tab: Tab) {
    val options = navOptions {
        popUpTo<HomeDestination> { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
    when (tab) {
        Tab.Connect -> navigateToHome(options)
        Tab.Servers -> navigateToServers(options)
        Tab.Settings -> navigateToSettings(options)
    }
}
