package com.example.svecs.payment

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults.topAppBarColors
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.example.svecs.UserRole
import com.example.svecs.navigation.AppBottomBar
import com.example.svecs.navigation.NavigationBarItem


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReceiptDetails(
    userRole: UserRole = UserRole.CUSTOMER,
    navController : NavHostController
) {
    val paymentDetails = listOf("Item", "Quantity", "Payment\nMethod ", "Subtotal ", "SST ", "Date ", "Time ", "Status ")
    var remark by remember { mutableStateOf("") }
    
    Scaffold(
        topBar = {
            TopAppBar(
                colors = topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.primary
                ),
                title = { Text("Details") },
                navigationIcon = {
                    IconButton(
                        onClick = { navController.popBackStack() }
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
        Column(
            modifier = Modifier
                .padding(innerPadding)
        ) {
            Text(
                modifier = Modifier.padding(vertical = 20.dp, horizontal = 15.dp),
                text = "(Grand total here)",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            paymentDetails.forEach { detail ->
                HorizontalDivider(
                    color = Color.LightGray,
                    thickness = 1.dp
                )
                Row(
                    modifier = Modifier
                        .padding(
                            vertical = 10.dp,
                            horizontal = 15.dp
                        )
                ) {
                    Text(
                        text = detail,
                        style = MaterialTheme.typography.titleMedium,
                    )
                }
            }
            HorizontalDivider(
                color = Color.LightGray,
                thickness = 1.dp
            )
            Column(
                modifier = Modifier
                    .padding(
                        vertical = 10.dp,
                        horizontal = 15.dp
                    )
            ) {
                Text(
                    text = "Admin Remark ",
                    style = MaterialTheme.typography.titleMedium
                )

                if (userRole == UserRole.ADMIN) {
                    OutlinedTextField(
                        value = remark,
                        onValueChange = { remark = it },
                        modifier = Modifier
                            .padding(
                                vertical = 10.dp,
                                horizontal = 0.dp
                            )
                            .fillMaxWidth(),
                        placeholder = { Text("Enter Remark") },
                        minLines = 3,
                        maxLines = 8
                    )
                } else {
                    Text("No remark yet")
                }
            }
        }
    }
}

@Preview
@Composable
fun ReceiptDetails_Preview() {
    ReceiptDetails(navController = rememberNavController())
}