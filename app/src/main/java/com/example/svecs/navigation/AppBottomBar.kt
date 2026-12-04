package com.example.svecs.navigation

import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarDefaults
import androidx.compose.material3.NavigationBarItem as M3NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.NavHostController

@Composable
fun AppBottomBar(navController : NavHostController, selectedDestination : NavigationBarItem = NavigationBarItem.HOME) {
    // Declares and initialises necessary variables for GUI

    // changed var selectedDestination to var selectedIndex
    var selectedIndex by rememberSaveable { mutableIntStateOf(selectedDestination.ordinal) }

    NavigationBar(windowInsets = NavigationBarDefaults.windowInsets) {
        NavigationBarItem.entries.forEachIndexed { index, item ->
            M3NavigationBarItem(
                selected = selectedIndex == index,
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