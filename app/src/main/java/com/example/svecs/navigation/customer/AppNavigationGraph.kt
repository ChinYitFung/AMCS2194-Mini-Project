package com.example.svecs.navigation.customer

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.svecs.order.screen.customer.OrderDetailScreen
import com.example.svecs.order.screen.customer.OrdersScreen
import com.example.svecs.product.screen.customer.ProductScreen
import com.example.svecs.screen.master.customer.HomeScreen
import com.example.svecs.search.screen.customer.SearchResultScreen
import com.example.svecs.shoppingcart.screen.customer.CheckOutScreen
import com.example.svecs.shoppingcart.screen.customer.ShoppingCartScreen
import com.example.svecs.ui.theme.SingleVendorECommerceSystemTheme

@Composable
fun AppNavigationGraph() {
    val navController = rememberNavController()
    NavHost(
        navController = navController,
        startDestination = "Home"
    ) {
        composable("Home") {
            //HomeScreen(navController)
            HomeScreen(navController)
        }
        /*composable("Search") {
            SearchScreen(navController)
        }*/
        composable("Cart") {
            ShoppingCartScreen(navController, 1)
        }
        composable(
            /*route = "CheckOutScreen/{customerId}/{customerName}/{customerAddress}/{telephoneNum}/{emailAddress}",*/
            route = "CheckOutScreen/{customerId}",
            arguments = listOf(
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
            )
        ) {
                backStackEntry ->
            // Gets the arguments
            val args = backStackEntry.arguments

            CheckOutScreen(
                navController = navController,
                customerId = args?.getInt("customerId") ?: 0/*,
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
            route = "ProductScreen/{productId}/{customerId}",
            arguments = listOf(
                navArgument("productId") {
                    type = NavType.IntType
                },
                navArgument("customerId") {
                    type = NavType.IntType
                }
            )
        ) {
            backStackEntry ->
            // Gets the arguments
            val args = backStackEntry.arguments

            ProductScreen(
                navController = navController,
                productId = args?.getInt("productId") ?: 0,
                customerId = args?.getInt("customerId") ?: 0
            )
        }
        composable(
            route = "Orders"
        ) {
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
        ) {
            backStackEntry ->
            val args = backStackEntry.arguments

            OrderDetailScreen(
                navController = navController,
                orderId = args?.getInt("orderId") ?: 0
            )
        }
        composable("Profile") {
            // TODO: Put the profile screen here.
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