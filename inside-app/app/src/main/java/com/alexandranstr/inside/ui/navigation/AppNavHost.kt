package com.alexandranstr.inside.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.alexandranstr.inside.ui.addproduct.AddProductScreen
import com.alexandranstr.inside.ui.auth.LoginScreen
import com.alexandranstr.inside.ui.auth.RegisterScreen
import com.alexandranstr.inside.ui.detail.ProductDetailScreen
import com.alexandranstr.inside.ui.routine.RoutineScreen

@Composable
fun AppNavHost(
    isLoggedIn: Boolean,
    navController: NavHostController = rememberNavController(),
) {
    NavHost(
        navController = navController,
        startDestination = if (isLoggedIn) Routine else Login,
    ) {
        composable<Login> {
            LoginScreen(
                onLoggedIn = { navController.openRoutineAfterAuth() },
                onRegisterClick = { navController.navigate(Register) { launchSingleTop = true } },
            )
        }
        composable<Register> {
            RegisterScreen(
                onRegistered = { navController.openRoutineAfterAuth() },
                onBack = { navController.popBackStack() },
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
                    navController.navigate(Login) {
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
        popUpTo<Login> { inclusive = true }
        launchSingleTop = true
    }
}
