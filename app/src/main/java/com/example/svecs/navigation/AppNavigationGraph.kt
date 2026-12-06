package com.example.svecs.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.svecs.UserRole
import com.example.svecs.adminManagement.adminUI.AdminDashboardScreen
import com.example.svecs.auth.SignInScreen
import com.example.svecs.catalogue.screen.customer.HomeScreen
import com.example.svecs.catalogue.screen.customer.ProductScreen
import com.example.svecs.catalogue.screen.customer.SearchResultScreen
import com.example.svecs.catalogue.screen.customer.SearchScreen
import com.example.svecs.customerManagement.customerManagement.customerUI.CustomerProfileScreen
import com.example.svecs.customerManagement.customerManagement.customerUI.CustomerViewModel
import com.example.svecs.customerManagement.customerManagement.customerUI.RegisterAccountScreen
import com.example.svecs.payment.PaymentHistory
import com.example.svecs.ui.theme.SingleVendorECommerceSystemTheme

@Composable
fun AppNavigationGraph(
    customerViewModel: CustomerViewModel = viewModel()
) {
    val navController = rememberNavController()
    val currentRole = customerViewModel.currentUser?.role ?: UserRole.CUSTOMER

    CompositionLocalProvider(LocalUserRole provides currentRole) {
        NavHost(
            navController = navController,
            startDestination = "Home"
        ) {
            composable("Home") {
                HomeScreen(navController)
            }

            composable("Search") {
                SearchScreen(navController)
            }

            composable(
                route = "SearchResultScreen?searchCriteria={searchCriteria}&categoryId={categoryId}/{findPromotion}",
                arguments = listOf(
                    navArgument("searchCriteria") {
                        type = NavType.StringType
                        nullable = true
                    },
                    navArgument("categoryId") {
                        defaultValue = 0
                        type = NavType.IntType
                    },
                    navArgument("findPromotion") {
                        type = NavType.BoolType
                    }
                )
            ) { backStackEntry ->
                val args = backStackEntry.arguments

                SearchResultScreen(
                    navController = navController,
                    searchCriteria = args?.getString("searchCriteria"),
                    categoryId = args?.getInt("categoryId"),
                    findPromotion = args?.getBoolean("findPromotion") ?: false
                )
            }

            composable(
                route = "ProductScreen/{productId}",
                arguments = listOf(
                    navArgument("productId") {
                        type = NavType.IntType
                    }
                )
            ) { backStackEntry ->
                val args = backStackEntry.arguments

                ProductScreen(
                    navController = navController,
                    productId = args?.getInt("productId") ?: 0
                )
            }

            composable(route = "Profile") {
                var authScreenState by remember { mutableIntStateOf(0) }

                Scaffold(
                    bottomBar = {
                        AppBottomBar(
                            navController = navController,
                            selectedDestination = NavigationBarItem.PROFILE
                        )
                    }
                ) { innerPadding ->
                    Surface(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                        color = MaterialTheme.colorScheme.background
                    ) {
                        if (!customerViewModel.isLoggedIn) {
                            when (authScreenState) {
                                0 -> SignInScreen(
                                    viewModel = customerViewModel,
                                    onSignInSuccess = {
                                        // Logged in successfully -> Profile view renders automatically
                                    },
                                    onNavigateToRegister = {
                                        customerViewModel.clearMessages()
                                        authScreenState = 1
                                    }
                                )
                                1 -> RegisterAccountScreen(
                                    viewModel = customerViewModel,
                                    onNavigateToLoginOrProfile = {
                                        customerViewModel.clearMessages()
                                        authScreenState = 0
                                    }
                                )
                            }
                        } else {
                            CustomerProfileScreen(
                                viewModel = customerViewModel,
                                onNavigateToRegister = {
                                    authScreenState = 1
                                },
                                onNavigateToSignIn = {
                                    authScreenState = 0
                                }
                            )
                        }
                    }
                }
            }

            composable(route = "History") {
                PaymentHistory(navController)
            }

            composable(route = "Dashboard") {
                Scaffold(
                    bottomBar = {
                        AppBottomBar(
                            navController = navController,
                            selectedDestination = NavigationBarItem.Dashboard
                        )
                    }
                ) { innerPadding ->
                    Surface(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                        color = MaterialTheme.colorScheme.background
                    ) {
                        AdminDashboardScreen()
                    }
                }
            }
        }
    }
}

// For previews
@Preview(showBackground = true, name = "App navigation graph (Light theme)")
@Composable
fun Preview_AppNavigationGraph_LightTheme() {
    SingleVendorECommerceSystemTheme {
        AppNavigationGraph()
    }
}

@Preview(showBackground = true, name = "App navigation graph (Dark theme)")
@Composable
fun Preview_AppNavigationGraph_DarkTheme() {
    SingleVendorECommerceSystemTheme(darkTheme = true) {
        AppNavigationGraph()
    }
}
