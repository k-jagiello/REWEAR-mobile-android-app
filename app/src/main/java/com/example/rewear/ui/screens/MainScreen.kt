package com.example.rewear.ui.screens

import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.rewear.ui.components.AppRoutes
import com.example.rewear.ui.components.BottomNavigation
import com.example.rewear.ui.components.BottomTab
import androidx.navigation.NavType
import androidx.navigation.navArgument

@Composable
fun MainScreen() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    // Dopasowanie aktualnej trasy z NavHosta do enum BottomTab
    val currentTab = BottomTab.entries.find { it.route == currentRoute }

    Scaffold(
        bottomBar = {
            BottomNavigation(
                currentTab = currentTab,
                onTabSelected = { tab ->
                    navController.navigate(tab.route) {
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                modifier = Modifier.navigationBarsPadding()
            )
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = BottomTab.PROFILE.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(BottomTab.WARDROBE.route) {
                WardrobeScreen(
                    onClothingItemClick = {clothingId -> navController.navigate(AppRoutes.clothingDetails(clothingId))}
                )
            }
            composable(BottomTab.CREATOR.route) {
                OutfitCreatorScreen()
            }
            composable(BottomTab.ASSISTANT.route) {
                AssistantScreen()
            }
            composable(BottomTab.MAP.route) {
                MapScreen(
                    onAddLocationClick = {navController.navigate(AppRoutes.LOCATION_CREATOR)},
                    onLocationClick = {locationId -> navController.navigate(AppRoutes.locationDetails(locationId))}
                )
            }
            composable(BottomTab.PROFILE.route) {
                ProfileScreen()
            }
            composable(AppRoutes.LOCATION_CREATOR) {
                LocationCreatorScreen(onBackClick = {navController.popBackStack()})
            }
            composable(
                route = AppRoutes.LOCATION_DETAILS,
                arguments = listOf(
                    navArgument("locationId") { type = NavType.LongType }
                )
            ) { backStackEntry ->
                val locationId = backStackEntry.arguments?.getLong("locationId") ?: return@composable

                LocationDetailsScreen(
                    locationId = locationId,
                    onBackClick = { navController.popBackStack() }
                )
            }
            composable(
                route = AppRoutes.CLOTHING_DETAILS,
                arguments = listOf(
                    navArgument("clothingId") { type = NavType.LongType }
                )
            ) { backStackEntry ->
                val clothingId = backStackEntry.arguments?.getLong("clothingId") ?: return@composable

                ClothingDetailsScreen(
                    clothingId = clothingId,
                    onBackClick = { navController.popBackStack() },
                    onEditClick = {navController.navigate(AppRoutes.editClothing(clothingId))}
                )
            }
            composable(
                route = AppRoutes.EDIT_CLOTHING,
                arguments = listOf(
                    navArgument("clothingId") { type = NavType.LongType }
                )
            ) { backStackEntry ->
                val clothingId = backStackEntry.arguments?.getLong("clothingId") ?: return@composable

                EditClothingScreen(
                    clothingId = clothingId,
                    onSaveClick = { navController.popBackStack() }
                )
            }
        }
    }
}