package com.jysusale.hyrulecompendium

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowInsetsControllerCompat
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.jysusale.hyrulecompendium.ui.CompendiumCategory
import com.jysusale.hyrulecompendium.ui.screens.EntryDetailScreen
import com.jysusale.hyrulecompendium.ui.screens.EntriesScreen
import com.jysusale.hyrulecompendium.ui.screens.HomeScreen
import com.jysusale.hyrulecompendium.ui.screens.LoginScreen
import com.jysusale.hyrulecompendium.ui.theme.HyruleCompendiumTheme
import kotlinx.serialization.Serializable

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        WindowInsetsControllerCompat(window, window.decorView).isAppearanceLightNavigationBars = false
        setContent {
            HyruleCompendiumTheme {
                val navController = rememberNavController()
                // Only the demo session flag is restored; a fresh task starts signed out.
                var isAuthenticated by rememberSaveable { mutableStateOf(false) }
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = LoginDestination,
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        composable<LoginDestination> {
                            if (isAuthenticated) {
                                LaunchedEffect(isAuthenticated) {
                                    navController.navigate(HomeDestination) {
                                        popUpTo<LoginDestination> { inclusive = true }
                                        launchSingleTop = true
                                    }
                                }
                                Redirecting()
                            } else {
                                LoginScreen(onSignInSuccess = { isAuthenticated = true })
                            }
                        }
                        composable<HomeDestination> {
                            if (isAuthenticated) {
                                HomeScreen(
                                    onCategorySelected = { categoryKey ->
                                        navController.navigate(EntriesDestination(categoryKey))
                                    },
                                    onSignOut = { isAuthenticated = false }
                                )
                            } else {
                                LaunchedEffect(isAuthenticated) {
                                    navController.navigate(LoginDestination) {
                                        popUpTo<HomeDestination> { inclusive = true }
                                        launchSingleTop = true
                                    }
                                }
                                Redirecting()
                            }
                        }
                        composable<EntriesDestination> { backStackEntry ->
                            if (!isAuthenticated) {
                                LaunchedEffect(Unit) {
                                    navController.navigate(LoginDestination) {
                                        popUpTo(navController.graph.id)
                                        launchSingleTop = true
                                    }
                                }
                                Redirecting()
                            } else {
                                val route = backStackEntry.toRoute<EntriesDestination>()
                                val category = CompendiumCategory.values()
                                    .firstOrNull { it.apiKey == route.categoryKey }
                                if (category == null) {
                                    LaunchedEffect(route.categoryKey) {
                                        navController.popBackStack()
                                    }
                                    Redirecting()
                                } else {
                                    EntriesScreen(
                                        category = category,
                                        onBack = { navController.popBackStack() },
                                        onEntrySelected = { entryId ->
                                            navController.navigate(EntryDetailDestination(entryId)) {
                                                launchSingleTop = true
                                            }
                                        }
                                    )
                                }
                            }
                        }
                        composable<EntryDetailDestination> { backStackEntry ->
                            if (!isAuthenticated) {
                                LaunchedEffect(Unit) {
                                    navController.navigate(LoginDestination) {
                                        popUpTo(navController.graph.id)
                                        launchSingleTop = true
                                    }
                                }
                                Redirecting()
                            } else {
                                val route = backStackEntry.toRoute<EntryDetailDestination>()
                                EntryDetailScreen(
                                    entryId = route.entryId,
                                    onBack = { navController.popBackStack() }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Redirecting() {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        CircularProgressIndicator()
        Text(
            text = stringResource(R.string.session_redirecting),
            modifier = Modifier.padding(top = 12.dp)
        )
    }
}

@Serializable
private data object LoginDestination

@Serializable
private data object HomeDestination

@Serializable
private data class EntriesDestination(val categoryKey: String)

@Serializable
private data class EntryDetailDestination(val entryId: Int)
