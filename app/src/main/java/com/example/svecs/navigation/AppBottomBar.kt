package com.example.svecs.navigation

import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarDefaults
import androidx.compose.material3.NavigationBarItem as M3NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.painterResource
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.svecs.UserRole

val LocalUserRole = compositionLocalOf { UserRole.CUSTOMER }

@Composable
fun AppBottomBar(
    navController: NavHostController,
    selectedDestination: NavigationBarItem = NavigationBarItem.HOME,
    userRole: UserRole = LocalUserRole.current
) {
    // Dynamically filter bottom bar navigation items based on UserRole
    val items = if (userRole == UserRole.ADMIN) {
        listOf(
            NavigationBarItem.HOME,
            NavigationBarItem.PRODUCTS,
            NavigationBarItem.ADMINORDERSSCREEN,
            NavigationBarItem.ADMINCATEGORYLISTSCREEN,
//            NavigationBarItem.SEARCH,
            NavigationBarItem.PROFILE,
            NavigationBarItem.DASHBOARD
        )
    } else {
        listOf(
            NavigationBarItem.HOME,
            NavigationBarItem.CART,
//            NavigationBarItem.SEARCH,
            NavigationBarItem.ORDERS,
            NavigationBarItem.PROFILE,
            NavigationBarItem.HISTORY
        )
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val currentItemIndex = items.indexOfFirst { it.route == currentRoute }
    val selectedIndex = if (currentItemIndex >= 0) currentItemIndex else items.indexOf(selectedDestination).coerceAtLeast(0)

    NavigationBar(windowInsets = NavigationBarDefaults.windowInsets) {
        items.forEachIndexed { index, item ->
            M3NavigationBarItem(
                selected = selectedIndex == index,
                onClick = {
                    navController.navigate(route = item.route) {
                        popUpTo(navController.graph.startDestinationId) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = (item.route != "Home")
                    }
                },
                icon = {
                    Icon(
                        painter = painterResource(item.icon),
                        contentDescription = item.label
                    )
                },
                label = { Text(item.label) }
            )
        }
    }
}
