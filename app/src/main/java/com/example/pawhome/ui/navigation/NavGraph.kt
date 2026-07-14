package com.example.pawhome.ui.navigation

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.spring
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.pawhome.ui.screen.admin.AdminAdoptionScreen
import com.example.pawhome.ui.screen.admin.AdminDashboardScreen
import com.example.pawhome.ui.screen.admin.AdminPetManagementScreen
import com.example.pawhome.ui.screen.admin.AdminStatsScreen
import com.example.pawhome.ui.screen.admin.AdminSubmitPetScreen
import com.example.pawhome.ui.screen.admin.AdminUsersScreen
import com.example.pawhome.ui.screen.admin.AdminVerificationScreen
import com.example.pawhome.ui.screen.adopt.AdoptionFormScreen
import com.example.pawhome.ui.screen.auth.LoginScreen
import com.example.pawhome.ui.screen.auth.RegisterScreen
import com.example.pawhome.ui.screen.auth.SplashScreen
import com.example.pawhome.ui.screen.auth.WelcomeScreen
import com.example.pawhome.ui.screen.chat.ChatScreen
import com.example.pawhome.ui.screen.detail.PetDetailScreen
import com.example.pawhome.ui.screen.favorite.FavoriteScreen
import com.example.pawhome.ui.screen.home.HomeScreen
import com.example.pawhome.ui.screen.myprofile.EditPetScreen
import com.example.pawhome.ui.screen.myprofile.MyAdoptionsScreen
import com.example.pawhome.ui.screen.myprofile.MyUploadedPetsScreen
import com.example.pawhome.ui.screen.myprofile.PetApplicantsScreen
import com.example.pawhome.ui.screen.profile.ProfileScreen
import com.example.pawhome.ui.screen.search.SearchScreen
import com.example.pawhome.ui.screen.settings.AboutScreen
import com.example.pawhome.ui.screen.settings.ChangePasswordScreen
import com.example.pawhome.ui.screen.settings.EditProfileScreen
import com.example.pawhome.ui.screen.settings.HelpCenterScreen
import com.example.pawhome.ui.screen.settings.NotificationsScreen
import com.example.pawhome.ui.screen.settings.ReportIssueScreen
import com.example.pawhome.ui.screen.submit.SubmitPetScreen

@Composable
fun NavGraph(navController: NavHostController) {
    NavHost(navController = navController, startDestination = Routes.SPLASH) {

        composable(Routes.SPLASH) {
            SplashScreen(
                onNavigateToWelcome = {
                    navController.navigate(Routes.WELCOME) {
                        popUpTo(Routes.SPLASH) { inclusive = true }
                    }
                },
                onNavigateToHome = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.SPLASH) { inclusive = true }
                    }
                },
                onNavigateToAdmin = {
                    navController.navigate(Routes.ADMIN_DASHBOARD) {
                        popUpTo(Routes.SPLASH) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.WELCOME) {
            WelcomeScreen(
                onNavigateToLogin = { navController.navigate(Routes.LOGIN) },
                onNavigateToRegister = { navController.navigate(Routes.REGISTER) }
            )
        }

        composable(Routes.LOGIN) {
            LoginScreen(
                onNavigateToHome = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.WELCOME) { inclusive = true }
                    }
                },
                onNavigateToAdmin = {
                    navController.navigate(Routes.ADMIN_DASHBOARD) {
                        popUpTo(Routes.WELCOME) { inclusive = true }
                    }
                },
                onNavigateToRegister = { navController.navigate(Routes.REGISTER) },
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.REGISTER) {
            RegisterScreen(
                onNavigateToHome = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.WELCOME) { inclusive = true }
                    }
                },
                onNavigateToLogin = { navController.navigate(Routes.LOGIN) },
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            Routes.HOME,
            enterTransition = { fadeIn(animationSpec = tween(200)) + scaleIn(initialScale = 0.98f, animationSpec = tween(200)) },
            exitTransition = { fadeOut(animationSpec = tween(150)) + scaleOut(targetScale = 0.98f, animationSpec = tween(150)) },
            popEnterTransition = { fadeIn(animationSpec = tween(120)) },
            popExitTransition = { fadeOut(animationSpec = tween(120)) }
        ) {
            HomeScreen(
                onNavigateToSearch = { navController.navigate(Routes.SEARCH) },
                onNavigateToPetDetail = { petId -> navController.navigate(Routes.petDetail(petId)) },
                onNavigateToFavorite = { navController.navigate(Routes.FAVORITE) },
                onNavigateToProfile = { navController.navigate(Routes.PROFILE) },
                onNavigateToSubmit = { navController.navigate(Routes.SUBMIT_PET) },
                onNavigateToChat = { navController.navigate(Routes.COMMUNITY_CHAT) }
            )
        }

        composable(
            Routes.COMMUNITY_CHAT,
            enterTransition = { slideInHorizontally(initialOffsetX = { it }, animationSpec = spring()) + fadeIn(animationSpec = tween(200)) },
            exitTransition = { slideOutHorizontally(targetOffsetX = { it }, animationSpec = tween(200)) + fadeOut(animationSpec = tween(150)) },
            popEnterTransition = { fadeIn(animationSpec = tween(120)) },
            popExitTransition = { fadeOut(animationSpec = tween(120)) }
        ) {
            ChatScreen(onBack = { navController.popBackStack() })
        }

        composable(
            Routes.SEARCH,
            enterTransition = { fadeIn(animationSpec = tween(200)) + scaleIn(initialScale = 0.98f, animationSpec = tween(200)) },
            exitTransition = { fadeOut(animationSpec = tween(150)) + scaleOut(targetScale = 0.98f, animationSpec = tween(150)) },
            popEnterTransition = { fadeIn(animationSpec = tween(120)) },
            popExitTransition = { fadeOut(animationSpec = tween(120)) }
        ) {
            SearchScreen(
                onNavigateToPetDetail = { petId -> navController.navigate(Routes.petDetail(petId)) },
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Routes.PET_DETAIL,
            arguments = listOf(navArgument("petId") { type = NavType.StringType }),
            enterTransition = { slideInHorizontally(initialOffsetX = { it }, animationSpec = spring()) + fadeIn(animationSpec = tween(200)) },
            exitTransition = { slideOutHorizontally(targetOffsetX = { it }, animationSpec = tween(200)) + fadeOut(animationSpec = tween(150)) },
            popEnterTransition = { fadeIn(animationSpec = tween(120)) },
            popExitTransition = { fadeOut(animationSpec = tween(120)) }
        ) { backStackEntry ->
            val petId = backStackEntry.arguments?.getString("petId") ?: ""
            PetDetailScreen(
                petId = petId,
                onNavigateToAdopt = { navController.navigate(Routes.adopt(petId)) },
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Routes.ADOPT,
            arguments = listOf(navArgument("petId") { type = NavType.StringType })
        ) { backStackEntry ->
            val petId = backStackEntry.arguments?.getString("petId") ?: ""
            AdoptionFormScreen(
                petId = petId,
                onSubmitSuccess = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.HOME) { inclusive = false }
                    }
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            Routes.FAVORITE,
            enterTransition = { fadeIn(animationSpec = tween(200)) + scaleIn(initialScale = 0.98f, animationSpec = tween(200)) },
            exitTransition = { fadeOut(animationSpec = tween(150)) + scaleOut(targetScale = 0.98f, animationSpec = tween(150)) },
            popEnterTransition = { fadeIn(animationSpec = tween(120)) },
            popExitTransition = { fadeOut(animationSpec = tween(120)) }
        ) {
            FavoriteScreen(
                onNavigateToPetDetail = { petId -> navController.navigate(Routes.petDetail(petId)) },
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.PROFILE) {
            ProfileScreen(
                onLogout = {
                    navController.navigate(Routes.WELCOME) {
                        popUpTo(navController.graph.id) { inclusive = true }
                    }
                },
                onBack = { navController.popBackStack() },
                onNavigateToMyAdoptions = { navController.navigate(Routes.MY_ADOPTIONS) },
                onNavigateToMyUploadedPets = { navController.navigate(Routes.MY_UPLOADED_PETS) },
                onNavigateToEditProfile = { navController.navigate(Routes.EDIT_PROFILE) },
                onNavigateToNotifications = { navController.navigate(Routes.NOTIFICATIONS) },
                onNavigateToChangePassword = { navController.navigate(Routes.CHANGE_PASSWORD) },
                onNavigateToHelpCenter = { navController.navigate(Routes.HELP_CENTER) },
                onNavigateToAbout = { navController.navigate(Routes.ABOUT) }
            )
        }

        composable(Routes.MY_ADOPTIONS) {
            MyAdoptionsScreen(onBack = { navController.popBackStack() })
        }

        composable(Routes.MY_UPLOADED_PETS) {
            MyUploadedPetsScreen(
                onBack = { navController.popBackStack() },
                onEditPet = { petId -> navController.navigate(Routes.editPet(petId)) },
                onViewApplicants = { petId, petName ->
                    navController.navigate(Routes.petApplicants(petId, petName))
                }
            )
        }

        composable(
            route = Routes.PET_APPLICANTS,
            arguments = listOf(
                navArgument("petId") { type = NavType.StringType },
                navArgument("petName") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val petId = backStackEntry.arguments?.getString("petId") ?: ""
            val petNameEncoded = backStackEntry.arguments?.getString("petName") ?: ""
            val petName = try {
                java.net.URLDecoder.decode(petNameEncoded, "UTF-8")
            } catch (e: Exception) {
                petNameEncoded
            }
            PetApplicantsScreen(
                petId = petId,
                petName = petName,
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Routes.EDIT_PET,
            arguments = listOf(navArgument("petId") { type = NavType.StringType })
        ) { backStackEntry ->
            val petId = backStackEntry.arguments?.getString("petId") ?: ""
            EditPetScreen(
                petId = petId,
                onSaveSuccess = { navController.popBackStack() },
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            Routes.SUBMIT_PET,
            // Exit langsung/instan supaya surface MapView segera dibersihkan, mencegah ghost artifact
            exitTransition = { fadeOut(animationSpec = tween(0)) },
            popExitTransition = { fadeOut(animationSpec = tween(0)) }
        ) {
            SubmitPetScreen(
                onSubmitSuccess = { navController.popBackStack() },
                onBack = { navController.popBackStack() }
            )
        }

        // ── Settings routes ───────────────────────────────────────────────
        composable(Routes.EDIT_PROFILE) {
            EditProfileScreen(onBack = { navController.popBackStack() })
        }

        composable(Routes.NOTIFICATIONS) {
            NotificationsScreen(onBack = { navController.popBackStack() })
        }

        composable(Routes.CHANGE_PASSWORD) {
            ChangePasswordScreen(onBack = { navController.popBackStack() })
        }

        composable(Routes.HELP_CENTER) {
            HelpCenterScreen(
                onBack = { navController.popBackStack() },
                onNavigateToReportIssue = { navController.navigate(Routes.REPORT_ISSUE) }
            )
        }

        composable(Routes.REPORT_ISSUE) {
            ReportIssueScreen(onBack = { navController.popBackStack() })
        }

        composable(Routes.ABOUT) {
            AboutScreen(onBack = { navController.popBackStack() })
        }

        // ── Admin routes ──────────────────────────────────────────────────
        composable(Routes.ADMIN_DASHBOARD) {
            AdminDashboardScreen(
                onNavigateToPetManagement = { navController.navigate(Routes.ADMIN_PET_MANAGEMENT) },
                onNavigateToVerification  = { navController.navigate(Routes.ADMIN_VERIFICATION) },
                onNavigateToAdoptions     = { navController.navigate(Routes.ADMIN_ADOPTIONS) },
                onNavigateToUsers         = { navController.navigate(Routes.ADMIN_USERS) },
                onNavigateToStats         = { navController.navigate(Routes.ADMIN_STATS) },
                onNavigateToSubmitPet     = { navController.navigate(Routes.ADMIN_SUBMIT_PET) },
                onNavigateToCommunityChat = { navController.navigate(Routes.COMMUNITY_CHAT) },
                onLogout = {
                    // Clear entire back stack and go to Welcome
                    navController.navigate(Routes.WELCOME) {
                        popUpTo(navController.graph.id) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.ADMIN_VERIFICATION) {
            AdminVerificationScreen(onBack = { navController.popBackStack() })
        }

        composable(Routes.ADMIN_PET_MANAGEMENT) {
            AdminPetManagementScreen(onBack = { navController.popBackStack() })
        }

        composable(Routes.ADMIN_ADOPTIONS) {
            AdminAdoptionScreen(onBack = { navController.popBackStack() })
        }

        composable(Routes.ADMIN_USERS) {
            AdminUsersScreen(onBack = { navController.popBackStack() })
        }

        composable(Routes.ADMIN_STATS) {
            AdminStatsScreen(onBack = { navController.popBackStack() })
        }

        composable(
            Routes.ADMIN_SUBMIT_PET,
            exitTransition = { fadeOut(animationSpec = tween(0)) },
            popExitTransition = { fadeOut(animationSpec = tween(0)) }
        ) {
            AdminSubmitPetScreen(
                onSubmitSuccess = { navController.popBackStack() },
                onBack = { navController.popBackStack() }
            )
        }
    }
}