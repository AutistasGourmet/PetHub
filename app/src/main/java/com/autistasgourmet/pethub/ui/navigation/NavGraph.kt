package com.autistasgourmet.pethub.ui.navigation

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.autistasgourmet.pethub.ui.features.adopt.AdoptPetScreen
import com.autistasgourmet.pethub.ui.features.adopt.adoptDetail.PetDetailScreen
import com.autistasgourmet.pethub.ui.features.profile.completeProfile.CompleteAdopterProfileScreen
import com.autistasgourmet.pethub.ui.features.profile.completeProfile.CompleteAdopterProfileViewModel
import com.autistasgourmet.pethub.ui.features.chat.ChatScreen
import com.autistasgourmet.pethub.ui.features.home.HomeScreen
import com.autistasgourmet.pethub.ui.features.login.LoginScreen
import com.autistasgourmet.pethub.ui.features.login.LoginViewModel
import com.autistasgourmet.pethub.ui.features.profile.ProfileScreen
import com.autistasgourmet.pethub.ui.features.login.register.RegisterScreen
import com.autistasgourmet.pethub.ui.features.login.register.RegisterViewModel
import com.autistasgourmet.pethub.ui.features.matches.MatchesScreen
import com.autistasgourmet.pethub.ui.features.matches.candidateDetail.CandidateProfileScreen
import com.autistasgourmet.pethub.ui.features.registerPet.RegisterPetScreen
import com.autistasgourmet.pethub.ui.features.streetAnimals.StreetAnimalsScreen
import com.autistasgourmet.pethub.ui.features.streetAnimals.StreetAnimalsViewModel
import com.autistasgourmet.pethub.ui.features.streetAnimals.report.ReportStreetAnimalScreen
import com.autistasgourmet.pethub.ui.features.streetAnimals.reportDetail.ReportDetailScreen

@Composable
fun AppNavHost(
    navController: NavHostController,
    paddingValues: PaddingValues
) {
    NavHost(
        navController = navController,
        startDestination = Route.Login,
        modifier = Modifier.padding(paddingValues)
    ) {
        composable<Route.Login> {
            val viewModel: LoginViewModel = hiltViewModel()
            LoginScreen(
                viewModel = viewModel,
                onLoginSuccess = {
                    navController.navigate(MainRoute.Home) {
                        popUpTo(Route.Login) { inclusive = true }
                    }
                },
                onNavigateToRegister = {
                    navController.navigate(Route.Register)
                }
            )
        }

        composable<Route.Register> {
            val viewModel: RegisterViewModel = hiltViewModel()
            RegisterScreen(
                viewModel = viewModel,
                onRegisterSuccess = {
                    navController.popBackStack(Route.Login, inclusive = false)
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable<MainRoute.Home> {
            HomeScreen(
                onNavigateToAdopt = { navController.navigate(MainRoute.Adopt) },
                onNavigateToPublish = { navController.navigate(MainRoute.Publish) },
                onNavigateToMatches = { navController.navigate(MainRoute.Matches) },
                onNavigateToStreetAnimals = { navController.navigate(MainRoute.StreetAnimals) }
            )
        }

        composable<MainRoute.Adopt> {
            AdoptPetScreen(
                onNavigateToDetail = { petId, petName ->
                    navController.navigate(MainRoute.PetDetail(petId, petName))
                }
            )
        }

        composable<MainRoute.PetDetail> { backStackEntry ->
            val detail: MainRoute.PetDetail = backStackEntry.toRoute()
            PetDetailScreen(
                petId = detail.petId
            )
        }

        composable<MainRoute.Publish> {
            RegisterPetScreen(
                onRegisterPetSuccess = {
                    navController.popBackStack(MainRoute.Home, inclusive = false)
                }
            )
        }

        composable<MainRoute.Profile> {
            ProfileScreen(
                onNavigateToCompleteProfile = {
                    navController.navigate(MainRoute.CompleteAdopterProfile)
                }
            )
        }

        composable<MainRoute.CompleteAdopterProfile> {
            val viewModel: CompleteAdopterProfileViewModel = hiltViewModel()
            CompleteAdopterProfileScreen(
                viewModel = viewModel,
                onSaveSuccess = {
                    navController.popBackStack()
                }
            )
        }

        composable<MainRoute.Matches> {
            val viewModel: com.autistasgourmet.pethub.ui.features.matches.MatchesViewModel = hiltViewModel()
            MatchesScreen(
                viewModel = viewModel,
                petRepository = viewModel.petRepository,
                onNavigateToProfile = { userId, petName ->
                    navController.navigate(MainRoute.CandidateProfile(userId, petName))
                },
                onNavigateToChat = { matchId, userName, petName, petPhotoId ->
                    navController.navigate(MainRoute.Chat(matchId, userName, petName, petPhotoId))
                }
            )
        }

        composable<MainRoute.Chat> { backStackEntry ->
            val chatArgs: MainRoute.Chat = backStackEntry.toRoute()
            ChatScreen(
                userName = chatArgs.userName,
                petName = chatArgs.petName,
                petPhotoId = chatArgs.petPhotoId,
                onBack = { navController.popBackStack() }
            )
        }

        composable<MainRoute.CandidateProfile> { backStackEntry ->
            val detail: MainRoute.CandidateProfile = backStackEntry.toRoute()
            CandidateProfileScreen(
                petName = detail.petName,
                onBack = { navController.popBackStack() }
            )
        }

        composable<MainRoute.StreetAnimals> {
            val viewModel: StreetAnimalsViewModel = hiltViewModel()
            StreetAnimalsScreen(
                onNavigateToDetail = { reportId ->
                    navController.navigate(MainRoute.StreetAnimalReportDetail(reportId))
                },
                onNavigateToReport = { navController.navigate(MainRoute.ReportStreetAnimal) },
                viewModel = viewModel
            )
        }

        composable<MainRoute.StreetAnimalReportDetail> { backStackEntry ->
            val args: MainRoute.StreetAnimalReportDetail = backStackEntry.toRoute()
            ReportDetailScreen(
                reportId = args.reportId,
                onBack = { navController.popBackStack() }
            )
        }

        composable<MainRoute.ReportStreetAnimal> {
            ReportStreetAnimalScreen(
                onReportSuccess = { navController.popBackStack() },
                onBack = { navController.popBackStack() }
            )
        }
    }
}
