package com.example.svecs.navigation

import com.example.svecs.R

enum class NavigationBarItem(val icon: Int, val label: String, val route: String) {
    HOME(icon = R.drawable.outline_home_24, label = "Home", route = "Home"),
    //SEARCH(icon = R.drawable.outline_search_24, label = "Search", route = "Search"),
    CART(icon = R.drawable.outline_shopping_cart_24, label = "Cart", route = "Cart"),
    ORDERS(icon = R.drawable.outline_package_2_24, label = "Orders", route = "Orders"),
    PROFILE(icon = R.drawable.outline_account_circle_24, label = "Profile", route = "Profile"),
    HISTORY(icon = android.R.drawable.ic_menu_help, label = "History", route = "History"),
    DASHBOARD(icon = android.R.drawable.ic_menu_help, label = "Dashboard", route = "Dashboard"),
    RECEIPT_DETAILS(icon = android.R.drawable.ic_menu_help, label = "Receipt Details", route = "ReceiptDetails"),
}
