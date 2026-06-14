package com.example.a221019_awatefzamri_sirnelson_project2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import ui.HomeScreen
import ui.InputScreen
import ui.SummaryScreen
import ui.DetailScreen
import ui.ImpactScreen
import ui.StoryScreen
import com.example.a221019_awatefzamri_sirnelson_project2.ui.GalleryScreen
import com.example.a221019_awatefzamri_sirnelson_project2.ui.CommunityScreen
import viewmodel.ActionViewModel
import com.example.a221019_awatefzamri_sirnelson_project2.theme.A221019_AWATEFZAMRI_SirNELSON_PROJECT2Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            A221019_AWATEFZAMRI_SirNELSON_PROJECT2Theme {
                // Navigation controller for moving between screens
                val navController = rememberNavController()
                // Shared ViewModel for app data and state
                val actionViewModel: ActionViewModel = viewModel()

                // App navigation routes
                NavHost(navController = navController, startDestination = "home") {
                    // Main dashboard screen
                    composable("home") {
                        HomeScreen(navController, actionViewModel)
                    }
                    // Form screen for custom action input
                    composable("input") {
                        InputScreen(navController, actionViewModel)
                    }
                    // History screen for logged actions
                    composable("summary") {
                        SummaryScreen(navController, actionViewModel)
                    }
                    // Detail screen for selected action
                    composable("detail") {
                        DetailScreen(navController, actionViewModel)
                    }
                    // Impact screen for seeds and plant progress
                    composable("impact") {
                        ImpactScreen(navController, actionViewModel)
                    }
                    // Eco story screen for learning content
                    composable("story") {
                        StoryScreen(navController, actionViewModel)
                    }
                    // Gallery screen for photo evidence
                    composable("gallery") {
                        GalleryScreen(navController, actionViewModel)
                    }
                    // Community screen for Firebase shared actions
                    composable("community") {
                        CommunityScreen(navController)
                    }
                }
            }
        }
    }
}