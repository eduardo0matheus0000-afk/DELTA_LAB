package com.deltalab.app

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.deltalab.core.designsystem.DeltaLime
import com.deltalab.modules.features.FeatureCatalog
import com.deltalab.modules.features.FeatureDetailScreen
import com.deltalab.app.screens.AboutScreen
import com.deltalab.app.screens.DashboardScreen
import com.deltalab.app.screens.ResearchScreen
import com.deltalab.app.screens.SettingsScreen
import com.deltalab.app.screens.SplashScreen
import com.deltalab.app.modules.ApkAnalyzerScreen
import com.deltalab.app.modules.arsenal.ArsenalScreen

object Destinations {
    const val Splash = "splash"
    const val Dashboard = "dashboard"
    const val Module = "module/{moduleId}"
    const val Research = "research"
    const val Settings = "settings"
    const val About = "about"
    const val ModuleIdArgument = "moduleId"

    fun module(moduleId: String) = "module/$moduleId"
}

private data class BottomDestination(
    val route: String,
    val label: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
)

private val bottomDestinations = listOf(
    BottomDestination(Destinations.Dashboard, "Início", Icons.Outlined.Home),
    BottomDestination(Destinations.Research, "Pesquisa", Icons.Outlined.Science),
    BottomDestination(Destinations.Settings, "Ajustes", Icons.Outlined.Settings),
    BottomDestination(Destinations.About, "Sobre", Icons.Outlined.Info),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeltaLabApp(
    darkTheme: Boolean,
    onThemeChanged: (Boolean) -> Unit,
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val route = backStackEntry?.destination?.route ?: Destinations.Splash
    val moduleId = backStackEntry?.arguments?.getString(Destinations.ModuleIdArgument)
    val isSplash = route == Destinations.Splash
    val pageTitle = when (route) {
        Destinations.Dashboard -> "DELTA LAB"
        Destinations.Research -> "Research Center"
        Destinations.Settings -> "Configurações"
        Destinations.About -> "Sobre"
        Destinations.Module -> FeatureCatalog.find(moduleId.orEmpty())?.title ?: "Módulo"
        else -> ""
    }

    Scaffold(
        topBar = {
            if (!isSplash) {
                TopAppBar(
                    title = { Text(pageTitle, style = MaterialTheme.typography.titleMedium) },
                    navigationIcon = {
                        if (route == Destinations.Module) {
                            IconButton(onClick = { navController.popBackStack() }) {
                                Icon(
                                    imageVector = Icons.Outlined.ArrowBack,
                                    contentDescription = "Voltar",
                                    tint = DeltaLime,
                                )
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background,
                    ),
                )
            }
        },
        bottomBar = {
            if (!isSplash) {
                NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                    bottomDestinations.forEach { destination ->
                        val selected = backStackEntry?.destination?.hierarchy
                            ?.any { it.route == destination.route } == true
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(destination.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                Icon(
                                    destination.icon,
                                    contentDescription = destination.label,
                                )
                            },
                            label = { Text(destination.label) },
                        )
                    }
                }
            }
        },
    ) { contentPadding ->
        NavHost(
            navController = navController,
            startDestination = Destinations.Splash,
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding),
        ) {
            composable(Destinations.Splash) {
                SplashScreen(
                    onContinue = {
                        navController.navigate(Destinations.Dashboard) {
                            popUpTo(Destinations.Splash) { inclusive = true }
                        }
                    },
                )
            }
            composable(Destinations.Dashboard) {
                DashboardScreen(
                    modifier = Modifier.fillMaxSize(),
                    onFeatureClick = { feature ->
                        when (feature.id) {
                            "research-center" -> navController.navigate(Destinations.Research)
                            "settings" -> navController.navigate(Destinations.Settings)
                            else -> navController.navigate(Destinations.module(feature.id))
                        }
                    },
                )
            }
            composable(
                route = Destinations.Module,
                arguments = listOf(navArgument(Destinations.ModuleIdArgument) {
                    type = NavType.StringType
                }),
            ) { entry ->
                val feature = FeatureCatalog.find(
                    entry.arguments?.getString(Destinations.ModuleIdArgument).orEmpty(),
                )
                if (feature == null) {
                    Text(
                        text = "Módulo não encontrado.",
                        modifier = Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                } else if (feature.id == "apk-analyzer") {
                    ApkAnalyzerScreen(modifier = Modifier.fillMaxSize())
                } else if (feature.id == "weapon-lab") {
                    ArsenalScreen(modifier = Modifier.fillMaxSize())
                } else {
                    FeatureDetailScreen(feature, modifier = Modifier.fillMaxSize())
                }
            }
            composable(Destinations.Research) {
                ResearchScreen(modifier = Modifier.fillMaxSize())
            }
            composable(Destinations.Settings) {
                SettingsScreen(
                    darkTheme = darkTheme,
                    onThemeChanged = onThemeChanged,
                    modifier = Modifier.fillMaxSize(),
                )
            }
            composable(Destinations.About) {
                AboutScreen(modifier = Modifier.fillMaxSize())
            }
        }
    }
}
