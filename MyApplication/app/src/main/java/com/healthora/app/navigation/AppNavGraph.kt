package com.healthora.app.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.CoroutineScope
import com.healthora.app.screens.DashboardScreen
import com.healthora.app.screens.FirebaseTestScreen
import com.healthora.app.screens.InsightsScreen
import com.healthora.app.screens.LoginScreen
import com.healthora.app.screens.MessagesScreen
import com.healthora.app.screens.PartnerScreen
import com.healthora.app.screens.QuestionnaireScreen
import com.healthora.app.screens.RegisterScreen
import com.healthora.app.screens.SecretChatScreen
import com.healthora.app.screens.SplashScreen
import com.healthora.app.viewmodel.AuthViewModel
import com.healthora.app.viewmodel.DashboardViewModel

object Routes {
    const val SPLASH        = "splash"
    const val LOGIN         = "login"
    const val REGISTER      = "register"
    const val QUESTIONNAIRE = "questionnaire"
    const val HOME          = "home"
    const val FIREBASE_TEST = "firebase_test"
    // Steps 3-6
    const val INSIGHTS      = "insights"
    const val COMMUNITY     = "community"
    const val MESSAGES      = "messages"
    const val PARTNER       = "partner"
}

@Composable
fun AppNavGraph() {
    val navController          = rememberNavController()
    val context = androidx.compose.ui.platform.LocalContext.current
    
    val factory = viewModelFactory {
        initializer {
            AuthViewModel()
        }
    }
    val authViewModel: AuthViewModel = viewModel(factory = factory)
    
    val dashboardFactory = viewModelFactory {
        initializer {
            DashboardViewModel(context.applicationContext as android.app.Application)
        }
    }
    val dashboardViewModel: DashboardViewModel = viewModel(factory = dashboardFactory)

    NavHost(navController = navController, startDestination = Routes.SPLASH) {

        composable(Routes.SPLASH) {
            SplashScreen(onFinished = {
                navController.navigate(Routes.LOGIN) {
                    popUpTo(Routes.SPLASH) { inclusive = true }
                }
            })
        }

        composable(Routes.LOGIN) {
            LoginScreen(
                viewModel = authViewModel,
                onLoginSuccess = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                },
                onCreateAccount = { navController.navigate(Routes.REGISTER) }
            )
        }

        composable(Routes.REGISTER) {
            RegisterScreen(
                viewModel = authViewModel,
                onRegisterSuccess = {
                    navController.navigate(Routes.QUESTIONNAIRE) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                },
                onBackToLogin = { navController.popBackStack() }
            )
        }

        composable(Routes.QUESTIONNAIRE) {
            QuestionnaireScreen(
                viewModel = authViewModel,
                onComplete = {
                    // Navigate to home after questionnaire is completed
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.QUESTIONNAIRE) 
                    }
                },
                scope = authViewModel.viewModelScope
            )
        }

        composable(Routes.HOME) {
            DashboardScreen(
                authViewModel      = authViewModel,
                dashboardViewModel = dashboardViewModel,
                navController      = navController
            )
        }

        composable(Routes.FIREBASE_TEST) {
            FirebaseTestScreen(
                onBackToHome = { navController.popBackStack() }
            )
        }

        composable(Routes.INSIGHTS) {
            InsightsScreen(
                authViewModel = authViewModel,
                dashboardViewModel = dashboardViewModel,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.COMMUNITY) {
            SecretChatScreen(
                viewModel = dashboardViewModel,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.MESSAGES) {
            MessagesScreen(
                authViewModel = authViewModel,
                dashboardViewModel = dashboardViewModel,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.PARTNER) {
            PartnerScreen(
                authViewModel      = authViewModel,
                dashboardViewModel = dashboardViewModel,
                onBack             = { navController.popBackStack() }
            )
        }
    }
}
