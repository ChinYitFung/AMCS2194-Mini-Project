package com.example.svecs.catalogue.screen.customer

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.example.svecs.R
import com.example.svecs.navigation.NavigationBarItem
import com.example.svecs.navigation.AppBottomBar
import com.example.svecs.ui.theme.SingleVendorECommerceSystemTheme

/* Why does this home screen look simplified?
 * 1. In Jetpack Compose, a graphical user interface (GUI) should not have. Otherwise, it will throw
 *    'IllegalScrollState' (an exception that looks something like this) exception.
 * 2. Reduce cognitive overload. Too many details, such as promotions and new arrivals which contain
 *    title and description, can cause a human to take mental effort for processing them at the same
 *    time.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(navController : NavHostController) {
    // Declares and initialises necessary variables
    // Variables for GUI
    val scrollState = rememberScrollState()

    // The graphical user interface (GUI) of this screen
    Scaffold(
        modifier = Modifier
            .fillMaxSize(),
        topBar = {
            LargeTopAppBar(
                title = { Text("Welcome, User! 👋🏻") }
            )
        },
        bottomBar = {
            AppBottomBar(
                navController = navController,
                selectedDestination = NavigationBarItem.HOME
            )
        }
    ) {
        innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                //.padding(16.dp)
                .verticalScroll(scrollState)
        ) {
            // Displays the ___
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                // Displays nothing
            }
            // Displays a list of options
            ListItem(
                modifier = Modifier.clickable(enabled = true) {
                    navController.navigate("SearchResultScreen?searchCriteria=null&categoryId=null/true")
                },
                leadingContent = {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(shape = CircleShape)
                            .background(MaterialTheme.colorScheme.secondaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(R.drawable.outline_percent_discount_24),
                            contentDescription = "Promotions",
                            colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.onSecondaryContainer)
                        )
                    }
                },
                headlineContent = {Text("Promotions")},
                trailingContent = {
                    Icon(
                        painter = painterResource(R.drawable.outline_chevron_right_24),
                        contentDescription = "View ongoing promotions"
                    )
                }
            )
        }
    //Column(
        /*LazyColumn(
            modifier = Modifier
                .padding(innerPadding)
                .padding(16.dp)
                //.verticalScroll(state = scrollState),
        ) {
            /*Text(
                fontSize = MaterialTheme.typography.titleLarge.fontSize,
                text = "Promotions"
            )
            TextButton(
                onClick = {}
            ) {
                Text("View all...")
            }*/
            // List of promotions
            items(promotions) {
                promotion -> PromotionCard(promotion)
            }
        }*/
    }
}

// For the previews of this screen
// Light theme
@Preview(showBackground = true, name = "Home screen (Light theme)")
@Composable
fun Preview_HomeScreen_LightTheme() {
    SingleVendorECommerceSystemTheme {
        HomeScreen(rememberNavController())
    }
}
// Dark theme
@Preview(showBackground = true, name = "Home screen (Dark theme)")
@Composable
fun Preview_HomeScreen_DarkTheme() {
    SingleVendorECommerceSystemTheme(darkTheme = true) {
        HomeScreen(rememberNavController())
    }
}