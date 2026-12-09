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
import com.example.svecs.customerManagement.customerUI.CustomerProfileScreen
import com.example.svecs.customerManagement.customerUI.CustomerViewModel
import com.example.svecs.customerManagement.customerUI.RegisterAccountScreen
import com.example.svecs.UserRole.CUSTOMER
import com.example.svecs.screen.master.customer.HomeScreen
import com.example.svecs.product.screen.customer.ProductScreen
import com.example.svecs.product.screen.admin.AdminProductListScreen
import com.example.svecs.product.screen.admin.AdminAddEditProductScreen
import com.example.svecs.category.screen.admin.AdminCategoryListScreen
import com.example.svecs.category.screen.admin.AdminAddEditCategoryScreen
import com.example.svecs.search.screen.customer.SearchResultScreen
//import com.example.svecs.catalogue.screen.customer.SearchScreen
import com.example.svecs.customerManagement.customerManagement.customerUI.CustomerProfileScreen
import com.example.svecs.customerManagement.customerManagement.customerUI.CustomerViewModel
import com.example.svecs.customerManagement.customerManagement.customerUI.RegisterAccountScreen
import com.example.svecs.customerManagement.customerManagement.customerUI.SignInScreen
import com.example.svecs.order.screen.customer.OrderDetailScreen
import com.example.svecs.order.screen.customer.OrdersScreen
import com.example.svecs.payment.PaymentHistory
import com.example.svecs.payment.ReceiptDetails
import com.example.svecs.product.screen.customer.ProductScreen
import com.example.svecs.productReview.ProductReviewScreen
import com.example.svecs.shoppingcart.screen.customer.CheckOutScreen
import com.example.svecs.shoppingcart.screen.customer.ShoppingCartScreen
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

            composable("Cart") {
                ShoppingCartScreen(navController, 1)
            }

            composable(
                route = "CheckOutScreen/{customerId}",
                arguments = listOf(
                    navArgument("customerId") {
                        type = NavType.IntType
                    }
                )
            ) { backStackEntry ->
                val args = backStackEntry.arguments
                CheckOutScreen(
                    navController = navController,
                    customerId = args?.getInt("customerId") ?: 0
                )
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
                route = "ProductScreen/{productId}/{customerId}",
                arguments = listOf(
                    navArgument("productId") {
                        type = NavType.IntType
                    },
                    navArgument("customerId") {
                        type = NavType.IntType
                    }
                )
            ) { backStackEntry ->
                val args = backStackEntry.arguments
                ProductScreen(
                    navController = navController,
                    productId = args?.getInt("productId") ?: 0,
                    customerId = args?.getInt("customerId") ?: 0
                )
            }

            composable(route = "Orders") {
                OrdersScreen(
                    navController = navController,
                    customerId = 1
                )
            }

            composable(
                route = "OrderDetailScreen/{orderId}",
                arguments = listOf(
                    navArgument("orderId") {
                        type = NavType.IntType
                    }
                )
            ) { backStackEntry ->
                val args = backStackEntry.arguments
                OrderDetailScreen(
                    navController = navController,
                    orderId = args?.getInt("orderId") ?: 0
                )
            }

            composable(route = "Profile") {
                var authScreenState by remember { mutableIntStateOf(0) }
    NavHost(
        navController = navController,
        startDestination = "Home"
    ) {
        composable("Home") {
            HomeScreen(navController)
        }
        /*composable("Search") {
            SearchScreen(navController)
        }*/
        composable("Cart") {
            ShoppingCartScreen(navController, customerViewModel.currentCustomer?.customerId ?: 0)
        }
        composable(
            /*route = "CheckOutScreen/{customerId}/{customerName}/{customerAddress}/{telephoneNum}/{emailAddress}",*/
            route = "CheckOutScreen",
            /*arguments = listOf(
                navArgument("customerId") {
                    type = NavType.IntType
                }/*,
                navArgument("customerName") {
                    type = NavType.StringType
                },
                navArgument("customerAddress") {
                    type = NavType.StringType
                },
                navArgument("telephoneNum") {
                    type = NavType.StringType
                },
                navArgument("emailAddress") {
                    type = NavType.StringType
                }*/
            )*/
        ) {
            /*    backStackEntry ->
            // Gets the arguments
            val args = backStackEntry.arguments*/

            CheckOutScreen(
                navController = navController,
                customerId = customerViewModel.currentCustomer?.customerId ?: 0/*,
                customerName = args?.getString("customerName") ?: "",
                customerAddress = args?.getString("customerAddress") ?: "",
                telephoneNum = args?.getString("telephoneNum") ?: "",
                emailAddress = args?.getString("emailAddress") ?: ""*/
            )
        }
        /*
        * Note:
        * - '/' means that the arguments must be passed and cannot be null
        * - java.lang.IllegalArgumentException: integer does not allow nullable values
        * */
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
            )) { backStackEntry ->
            // Gets the arguments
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
                }/*,
                navArgument("customerId") {
                    type = NavType.IntType
                }*/
            )
        ) {
                backStackEntry ->
            // Gets the arguments
            val args = backStackEntry.arguments

            ProductScreen(
                navController = navController,
                productId = args?.getInt("productId") ?: 0,
                customerId = customerViewModel.currentCustomer?.customerId ?: 0
            )
        }
        composable(
            route = "Orders"
        ) {
            OrdersScreen(
                navController = navController,
                customerId = customerViewModel.currentCustomer?.customerId ?: 0
            )
        }
        composable(
            route = "OrderDetailScreen/{orderId}",
            arguments = listOf(
                navArgument("orderId") {
                    type = NavType.IntType
                }
            )
        ) {
                backStackEntry ->
            val args = backStackEntry.arguments

            OrderDetailScreen(
                navController = navController,
                orderId = args?.getInt("orderId") ?: 0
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
                                    onSignInSuccess = {},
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
                PaymentHistory(
                    onNavigateToReceiptDetails = { navController.navigate("ReceiptDetails") },
                    navController = navController
                )
            }

            composable(route = "ReceiptDetails") {
                ReceiptDetails(userRole = UserRole.CUSTOMER, navController = navController)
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
        composable(route = "Dashboard") {
            AdminProductListScreen(navController = navController)
        }

        composable(route = "AdminProductListScreen") {
            AdminProductListScreen(navController = navController)
        }

        composable(
            route = "AdminAddEditProductScreen/{productId}",
            arguments = listOf(
                navArgument("productId") {
                    type = NavType.IntType
                    defaultValue = 0
                }
            )
        ) { backStackEntry ->
            val productId = backStackEntry.arguments?.getInt("productId") ?: 0
            AdminAddEditProductScreen(
                navController = navController,
                productId = productId
            )
        }

        composable(route = "AdminCategoryListScreen") {
            AdminCategoryListScreen(navController = navController)
        }

        composable(
            route = "AdminAddEditCategoryScreen/{categoryId}",
            arguments = listOf(
                navArgument("categoryId") {
                    type = NavType.IntType
                    defaultValue = 0
                }
            )
        ) { backStackEntry ->
            val categoryId = backStackEntry.arguments?.getInt("categoryId") ?: 0
            AdminAddEditCategoryScreen(
                navController = navController,
                categoryId = categoryId
            )
        }

        composable(route = "Reviews") {
            ProductReviewScreen(navController = navController)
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
