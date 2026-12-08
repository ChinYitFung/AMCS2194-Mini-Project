package com.example.svecs.payment

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults.topAppBarColors
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.example.svecs.navigation.AppBottomBar
import com.example.svecs.navigation.NavigationBarItem

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaymentHistory_old(navController : NavHostController) {
    val paymentHistory = listOf(
        "Apple",
        "Orange",
        "Banana",
        "Mango",
        "Grape",
        "Pineapple",
        "Strawberry",
        "Watermelon",
        "Peach",
        "Cherry",
        "Kiwi",
        "Pear"
    )

    Scaffold(
        topBar = {
            TopAppBar(
                colors = topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.primary,
                ),
                title = {
                    Text("Payment History")
                },
                navigationIcon = {
                    IconButton(
                        onClick = { /*TODO*/}
                    ) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        bottomBar = {
            AppBottomBar(
                navController = navController,
                selectedDestination = NavigationBarItem.HISTORY
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.padding(innerPadding)
        ) {
            items(paymentHistory) { paymentHistory ->
                Card(
                    onClick = { /* TODO: handle click later */ },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = paymentHistory,
                            style = MaterialTheme.typography.titleLarge,
                        )
                        Spacer(modifier = Modifier.weight(1f))
                        Text(
                            text = "(Grand total here)",
                            modifier = Modifier.padding(vertical = 6.dp)
                        )
                    }
                }
            }
        }
    }
}

@Preview
@Composable
fun PaymentHistoryOldPreview() {
    PaymentHistory_old(navController = rememberNavController())
}