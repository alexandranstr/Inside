package com.alexandranstr.inside.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.alexandranstr.inside.ui.screens.AddProductScreen
import com.alexandranstr.inside.ui.screens.LoginScreen
import com.alexandranstr.inside.ui.screens.ProductDetailScreen
import com.alexandranstr.inside.ui.screens.RegisterScreen
import com.alexandranstr.inside.ui.screens.RoutineScreen
import com.alexandranstr.inside.ui.screens.WelcomeScreen

@Composable
fun AppNavHost(
    isLoggedIn: Boolean,
    navController: NavHostController = rememberNavController(),
) {
    NavHost(
        navController = navController,
        startDestination = if (isLoggedIn) Routine else Welcome,
    ) {
        composable<Welcome> {
            WelcomeScreen(
                onLoginClick = { navController.navigate(Login()) { launchSingleTop = true } },
                onRegisterClick = { navController.navigate(Register) { launchSingleTop = true } },
            )
        }
        composable<Login> { backStackEntry ->
            LoginScreen(
                initialEmail = backStackEntry.toRoute<Login>().email,
                onLoggedIn = { navController.openRoutineAfterAuth() },
                onRegisterClick = {
                    navController.navigate(Register) {
                        popUpTo<Login> { inclusive = true }
                        launchSingleTop = true
                    }
                },
            )
        }
        composable<Register> {
            RegisterScreen(
                onRegistered = { navController.openRoutineAfterAuth() },
                onLoginClick = { email ->
                    navController.navigate(Login(email)) {
                        popUpTo<Register> { inclusive = true }
                        launchSingleTop = true
                    }
                },
            )
        }
        composable<Routine> {
            RoutineScreen(
                onAddProduct = { timeOfDay ->
                    navController.navigate(AddProduct(timeOfDay)) { launchSingleTop = true }
                },
                onOpenProduct = { productId ->
                    navController.navigate(ProductDetail(productId)) { launchSingleTop = true }
                },
                onLoggedOut = {
                    navController.navigate(Welcome) {
                        popUpTo<Routine> { inclusive = true }
                        launchSingleTop = true
                    }
                },
            )
        }
        composable<AddProduct> { backStackEntry ->
            val route = backStackEntry.toRoute<AddProduct>()
            AddProductScreen(
                timeOfDay = route.timeOfDay,
                onSaved = { navController.popBackStack() },
                onBack = { navController.popBackStack() },
            )
        }
        composable<ProductDetail> { backStackEntry ->
            val route = backStackEntry.toRoute<ProductDetail>()
            ProductDetailScreen(
                productId = route.productId,
                onDeleted = { navController.popBackStack() },
                onBack = { navController.popBackStack() },
            )
        }
    }
}

private fun NavHostController.openRoutineAfterAuth() {
    navigate(Routine) {
        popUpTo<Welcome> { inclusive = true }
        launchSingleTop = true
    }
}
