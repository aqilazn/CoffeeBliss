package com.coffeebliss.app.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.coffeebliss.app.ui.screens.*
import com.coffeebliss.app.ui.viewmodel.MemberViewModel

@Composable
fun CoffeeBlissNavGraph(
    navController: NavHostController,
    viewModel: MemberViewModel
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route
    ) {
        composable(Screen.Splash.route) {
            SplashScreen(onNavigateToHome = {
                navController.navigate(Screen.Login.route) {
                    popUpTo(Screen.Splash.route) { inclusive = true }
                }
            })
        }

        composable(Screen.Login.route) {
            LoginScreen(
                viewModel = viewModel,
                onRegister = { navController.navigate(Screen.AddMember.route) },
                onLoginSuccess = { memberId ->
                    navController.navigate(Screen.MemberCard.createRoute(memberId)) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Home.route) {
            HomeScreen(
                viewModel = viewModel,
                onAddMember = { navController.navigate(Screen.AddMember.route) },
                onMemberClick = { memberId ->
                    navController.navigate(Screen.MemberCard.createRoute(memberId))
                }
            )
        }

        composable(Screen.AddMember.route) {
            AddMemberScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() },
                onMemberAdded = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.AddMember.route) { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = Screen.MemberCard.route,
            arguments = listOf(navArgument("memberId") { type = NavType.IntType })
        ) { backStackEntry ->
            val memberId = backStackEntry.arguments?.getInt("memberId") ?: return@composable
            MemberCardScreen(
                memberId = memberId,
                viewModel = viewModel,
                onNavigateBack = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.MemberCard.route) { inclusive = true }
                    }
                },
                onAddTransaction = { navController.navigate(Screen.Transaction.createRoute(memberId)) },
                onViewHistory = { navController.navigate(Screen.TransactionHistory.createRoute(memberId)) },
                onRedeemReward = { navController.navigate(Screen.Reward.createRoute(memberId)) },
                onViewRedeemHistory = { navController.navigate(Screen.RedeemHistory.createRoute(memberId)) },
                onEditProfile = { navController.navigate(Screen.EditProfile.createRoute(memberId)) }
            )
        }

        composable(
            route = Screen.EditProfile.route,
            arguments = listOf(navArgument("memberId") { type = NavType.IntType })
        ) { backStackEntry ->
            val memberId = backStackEntry.arguments?.getInt("memberId") ?: return@composable
            EditProfileScreen(
                memberId = memberId,
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() },
                onProfileUpdated = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.Transaction.route,
            arguments = listOf(navArgument("memberId") { type = NavType.IntType })
        ) { backStackEntry ->
            val memberId = backStackEntry.arguments?.getInt("memberId") ?: return@composable
            TransactionScreen(
                memberId = memberId,
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.TransactionHistory.route,
            arguments = listOf(navArgument("memberId") { type = NavType.IntType })
        ) { backStackEntry ->
            val memberId = backStackEntry.arguments?.getInt("memberId") ?: return@composable
            TransactionHistoryScreen(
                memberId = memberId,
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.Reward.route,
            arguments = listOf(navArgument("memberId") { type = NavType.IntType })
        ) { backStackEntry ->
            val memberId = backStackEntry.arguments?.getInt("memberId") ?: return@composable
            RewardScreen(
                memberId = memberId,
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() },
                onViewHistory = { navController.navigate(Screen.RedeemHistory.createRoute(memberId)) }
            )
        }

        composable(
            route = Screen.RedeemHistory.route,
            arguments = listOf(navArgument("memberId") { type = NavType.IntType })
        ) { backStackEntry ->
            val memberId = backStackEntry.arguments?.getInt("memberId") ?: return@composable
            RedeemHistoryScreen(
                memberId = memberId,
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
