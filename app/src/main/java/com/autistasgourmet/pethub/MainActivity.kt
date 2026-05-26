package com.autistasgourmet.pethub

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScaffoldDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.autistasgourmet.pethub.ui.components.commons.AppBottomBar
import com.autistasgourmet.pethub.ui.components.commons.AppTopBar
import com.autistasgourmet.pethub.ui.navigation.AppNavHost
import com.autistasgourmet.pethub.ui.navigation.MainRoute
import com.autistasgourmet.pethub.ui.navigation.NavigationViewModel
import com.autistasgourmet.pethub.ui.navigation.Route
import com.autistasgourmet.pethub.ui.theme.PetHubTheme
import com.autistasgourmet.pethub.ui.util.SnackbarManager
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PetHubTheme {
                val navController = rememberNavController()
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val destination = navBackStackEntry?.destination

                val authViewModel: AuthViewModel = hiltViewModel()
                val navigationViewModel: NavigationViewModel = hiltViewModel()
                val currentUser by authViewModel.currentUser.collectAsState(initial = null)

                LaunchedEffect(currentUser) {
                    if (currentUser == null) {
                        navController.navigate(Route.Login) {
                            popUpTo(0)
                        }
                    }
                }

                val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()

                val currentTitle = when {
                    destination?.hasRoute<MainRoute.Home>() == true -> "PetHub"
                    destination?.hasRoute<MainRoute.Adopt>() == true -> "Adoptar"
                    destination?.hasRoute<MainRoute.Publish>() == true -> "Publicar"
                    destination?.hasRoute<MainRoute.Profile>() == true -> "Perfil"
                    destination?.hasRoute<MainRoute.CompleteAdopterProfile>() == true -> "Editar Perfil"
                    destination?.hasRoute<MainRoute.PetDetail>() == true -> {
                        val route = navBackStackEntry?.toRoute<MainRoute.PetDetail>()
                        route?.let { "Perfil de ${it.petName}" } ?: "Detalle"
                    }
                    destination?.hasRoute<MainRoute.Matches>() == true -> "Matches"
                    destination?.hasRoute<MainRoute.CandidateProfile>() == true -> "Perfil de Adoptante"
                    destination?.hasRoute<MainRoute.Chat>() == true -> {
                        val route = navBackStackEntry?.toRoute<MainRoute.Chat>()
                        route?.userName ?: "Chat"
                    }
                    destination?.hasRoute<MainRoute.StreetAnimals>() == true -> "Animales Callejeros"
                    destination?.hasRoute<MainRoute.StreetAnimalReportDetail>() == true -> "Publicación"
                    destination?.hasRoute<MainRoute.ReportStreetAnimal>() == true -> "Reporta un animal"
                    else -> ""
                }

                val currentSubtitle = when {
                    destination?.hasRoute<MainRoute.Chat>() == true -> {
                        val route = navBackStackEntry?.toRoute<MainRoute.Chat>()
                        route?.petName
                    }
                    else -> null
                }

                val isMainRoute = destination?.let {
                    !it.hasRoute<Route.Login>() && !it.hasRoute<Route.Register>() && !it.hasRoute<MainRoute.Chat>()
                } ?: false

                val showBackButton = isMainRoute && destination?.let {
                    !it.hasRoute<MainRoute.Home>() &&
                    !it.hasRoute<MainRoute.Adopt>() &&
                    !it.hasRoute<MainRoute.Publish>() &&
                    !it.hasRoute<MainRoute.Profile>() &&
                    !it.hasRoute<MainRoute.Matches>() &&
                    !it.hasRoute<MainRoute.StreetAnimals>()
                } ?: false

                val snackbarHostState = remember { SnackbarHostState() }

                LaunchedEffect(Unit) {
                    SnackbarManager.messages.collectLatest { message ->
                        snackbarHostState.showSnackbar(message)
                    }
                }

                val showTopBar = isMainRoute && destination?.let {
                    !it.hasRoute<MainRoute.Chat>()
                } ?: false

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = MaterialTheme.colorScheme.background,
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    topBar = {
                        if (showTopBar) {
                            AppTopBar(
                                title = currentTitle,
                                onBackClick = if (showBackButton) {
                                    { navController.popBackStack() }
                                } else null
                            )
                        }
                    },
                    bottomBar = {
                        val showBottomBar = isMainRoute && destination?.let {
                            !it.hasRoute<MainRoute.Chat>()
                        } ?: false

                        if (showBottomBar) {
                            AppBottomBar(
                                currentDestination = destination,
                                onNavigate = { route ->
                                    if (route is MainRoute.Adopt) {
                                        navigationViewModel.validateAdoptionAccess {
                                            navController.navigate(route) {
                                                popUpTo(navController.graph.startDestinationId) {
                                                    saveState = true
                                                }
                                                launchSingleTop = true
                                                restoreState = true
                                            }
                                        }
                                    } else {
                                        navController.navigate(route) {
                                            popUpTo(navController.graph.startDestinationId) {
                                                saveState = true
                                            }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    }
                                }
                            )
                        }
                    },
                    contentWindowInsets = WindowInsets(0, 0, 0, 0)
                ) { innerPadding ->
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.background
                    ) {
                        AppNavHost(
                            navController = navController,
                            paddingValues = innerPadding
                        )
                    }
                }
            }
        }
    }
}
