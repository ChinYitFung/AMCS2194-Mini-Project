package com.example.svecs.navigation.customer

import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarDefaults
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.painterResource
import androidx.navigation.NavHostController

@Composable
fun AppBottomBar(navController : NavHostController, selectedDestination : NavigationBarItem = NavigationBarItem.HOME) {
    // Declares and initialises necessary variables for GUI
    var selectedDestination by rememberSaveable { mutableIntStateOf(selectedDestination.ordinal)}

    NavigationBar(windowInsets = NavigationBarDefaults.windowInsets) {
        NavigationBarItem.entries.forEachIndexed { index, item ->
            NavigationBarItem(
                selected = selectedDestination == index,
                onClick = {
                    navController.navigate(route = item.route)
                    //selectedDestination = index
                },
                icon = {
                    Icon(
                        painter = painterResource(item.icon),
                        contentDescription = item.label
                    )
                },
                label = {Text(item.label)}
            )
        }
    }
}