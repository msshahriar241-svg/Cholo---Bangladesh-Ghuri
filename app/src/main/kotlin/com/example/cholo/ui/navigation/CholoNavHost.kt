package com.example.cholo.ui.navigation

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.cholo.core.i18n.CholoStrings
import com.example.cholo.core.security.SessionManager
import com.example.cholo.ui.auth.WelcomeAuthScreen
import com.example.cholo.ui.explore.ExploreScreen
import com.example.cholo.ui.itinerary.ItineraryScreen
import com.example.cholo.ui.saved.SavedScreen
import com.example.cholo.ui.theme.CholoCardSurface
import com.example.cholo.ui.theme.CholoMintSurface
import com.example.cholo.ui.theme.CholoOnSurfaceVariant
import com.example.cholo.ui.theme.CholoOutlineVariant
import com.example.cholo.ui.theme.CholoPrimary
import com.example.cholo.ui.theme.CholoSurface

private data class BottomNavItem(
    val route: String,
    val label: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
)

@Composable
fun CholoNavHost() {
    val context = LocalContext.current
    val sessionManager = remember(context) { SessionManager(context) }
    val lang by sessionManager.languageFlow.collectAsStateWithLifecycle()

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val showBottomBar = currentRoute in setOf(
        CholoRoutes.EXPLORE,
        CholoRoutes.ITINERARY,
        CholoRoutes.SAVED,
    )

    val bottomNavItems = remember(lang) {
        listOf(
            BottomNavItem(CholoRoutes.EXPLORE, CholoStrings.navExplore(lang), Icons.Outlined.Explore),
            BottomNavItem(CholoRoutes.ITINERARY, CholoStrings.navItinerary(lang), Icons.Outlined.Map),
            BottomNavItem(CholoRoutes.SAVED, CholoStrings.navSaved(lang), Icons.Outlined.BookmarkBorder),
        )
    }

    Scaffold(
        containerColor = CholoSurface,
        bottomBar = {
            if (showBottomBar) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    shape = RoundedCornerShape(22.dp),
                    color = CholoCardSurface,
                    border = BorderStroke(1.dp, CholoOutlineVariant),
                    shadowElevation = 8.dp,
                ) {
                    NavigationBar(
                        containerColor = Color.Transparent,
                        tonalElevation = 0.dp,
                    ) {
                        bottomNavItems.forEach { item ->
                            val selected = currentRoute == item.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    navController.navigate(item.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = { Icon(item.icon, contentDescription = item.label) },
                                label = { Text(item.label) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = CholoPrimary,
                                    selectedTextColor = CholoPrimary,
                                    indicatorColor = CholoMintSurface,
                                    unselectedIconColor = CholoOnSurfaceVariant,
                                    unselectedTextColor = CholoOnSurfaceVariant,
                                ),
                            )
                        }
                    }
                }
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = CholoRoutes.AUTH,
            modifier = Modifier.padding(innerPadding),
            enterTransition = { EnterTransition.None },
            exitTransition = { ExitTransition.None },
            popEnterTransition = { EnterTransition.None },
            popExitTransition = { ExitTransition.None },
        ) {
            composable(CholoRoutes.AUTH) {
                WelcomeAuthScreen(
                    onAuthSuccess = {
                        navController.navigate(CholoRoutes.EXPLORE) {
                            popUpTo(CholoRoutes.AUTH) { inclusive = true }
                            launchSingleTop = true
                        }
                    },
                )
            }

            composable(CholoRoutes.EXPLORE) {
                ExploreScreen(
                    onTripGenerated = {
                        navController.navigate(CholoRoutes.ITINERARY) {
                            launchSingleTop = true
                        }
                    },
                    onLoggedOut = {
                        navController.navigate(CholoRoutes.AUTH) {
                            popUpTo(0) { inclusive = true }
                            launchSingleTop = true
                        }
                    },
                )
            }

            composable(CholoRoutes.ITINERARY) {
                ItineraryScreen()
            }

            composable(CholoRoutes.SAVED) {
                SavedScreen(
                    onOpenTrip = {
                        navController.navigate(CholoRoutes.ITINERARY) {
                            launchSingleTop = true
                        }
                    },
                )
            }
        }
    }
}