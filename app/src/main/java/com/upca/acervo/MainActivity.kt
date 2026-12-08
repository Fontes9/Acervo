package com.upca.acervo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.upca.acervo.ui.components.ArtworkActions
import com.upca.acervo.ui.components.BottomBarItem
import com.upca.acervo.ui.components.MyBottomBar
import com.upca.acervo.ui.components.MyTopBar
import com.upca.acervo.ui.favorites.FavoritesView
import com.upca.acervo.ui.home.ArtworkDetailView
import com.upca.acervo.ui.home.ArtworkListView
import com.upca.acervo.ui.home.ArtworkViewModel
import com.upca.acervo.ui.theme.AcervoTheme

sealed class Screen(val route: String) {
    object Gallery : Screen("gallery")
    object Favorites : Screen("favorites")
    object ArtworkDetail : Screen("artwork/{artworkId}") {
        fun routeFor(id: Int) = "artwork/$id"
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AcervoTheme {
                AcervoApp()
            }
        }
    }
}

@Composable
fun AcervoApp() {
    val navController = rememberNavController()
    val viewModel: ArtworkViewModel = viewModel()
    val context = LocalContext.current
    val state by viewModel.uiState.collectAsState()

    val currentRoute = navController.currentBackStackEntryAsState()
        .value?.destination?.route

    val isBaseScreen = currentRoute == Screen.Gallery.route ||
        currentRoute == Screen.Favorites.route

    val title = when (currentRoute) {
        Screen.Gallery.route -> "Acervo"
        Screen.Favorites.route -> "Favoritos"
        Screen.ArtworkDetail.route -> state.selected?.title ?: "Obra"
        else -> "Acervo"
    }

    val tabs = listOf(
        BottomBarItem("Obras", Screen.Gallery.route, Icons.Filled.Home),
        BottomBarItem("Favoritos", Screen.Favorites.route, Icons.Filled.Favorite)
    )

    val artwork = if (isBaseScreen) null else state.selected
    val isFavorite = artwork != null && state.favorites.any { it.id == artwork.id }

    Scaffold(
        topBar = {
            MyTopBar(
                title = title,
                isBaseScreen = isBaseScreen,
                onBack = { navController.popBackStack() },
                actions = {
                    ArtworkActions(
                        artwork = artwork,
                        isFavorite = isFavorite,
                        onShare = { artwork?.let { shareArtwork(context, it.id) } },
                        onToggleFavorite = { artwork?.let(viewModel::toggleFavorite) }
                    )
                }
            )
        },
        bottomBar = {
            if (isBaseScreen) {
                MyBottomBar(
                    navController = navController,
                    items = tabs
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Gallery.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Gallery.route) {
                ArtworkListView(
                    viewModel = viewModel,
                    onArtworkClick = { clicked ->
                        navController.navigate(Screen.ArtworkDetail.routeFor(clicked.id))
                    }
                )
            }

            composable(Screen.Favorites.route) {
                FavoritesView(
                    viewModel = viewModel,
                    onArtworkClick = { clicked ->
                        navController.navigate(Screen.ArtworkDetail.routeFor(clicked.id))
                    },
                    onExplore = {
                        navController.navigate(Screen.Gallery.route) {
                            popUpTo(Screen.Gallery.route)
                            launchSingleTop = true
                        }
                    }
                )
            }

            composable(
                route = Screen.ArtworkDetail.route,
                arguments = listOf(navArgument("artworkId") { type = NavType.IntType })
            ) { entry ->
                val artworkId = entry.arguments?.getInt("artworkId") ?: 0
                ArtworkDetailView(
                    artworkId = artworkId,
                    viewModel = viewModel
                )
            }
        }
    }
}
