package com.example.svecs.payment

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.example.svecs.R
import com.example.svecs.navigation.AppBottomBar
import com.example.svecs.navigation.NavigationBarItem
import com.example.svecs.payment.model.Receipt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaymentHistory(
    customerId: Int = 0,
    onNavigateToReceiptDetails: (Int) -> Unit,
    navController : NavHostController
) {
    val supabaseUrl = stringResource(R.string.supabase_db_name)
    val supabaseKey = stringResource(R.string.supabase_db_key)

    var receipts by remember { mutableStateOf<List<Receipt>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(customerId) {
        receipts = if (customerId > 0) {
            getReceiptsByCustomerId(supabaseUrl, supabaseKey, customerId)
        } else {
            getReceipts(supabaseUrl, supabaseKey)
        }
        isLoading = false
    }

    if (isLoading) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
    } else {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Receipt History") }
                )
            },
            bottomBar = {
                AppBottomBar(
                    navController = navController,
                    selectedDestination = NavigationBarItem.HISTORY
                )
            }
        ) { innerPadding ->
            if (receipts.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No payments yet",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                    items(receipts) { receipt ->
                        Card(
                            onClick = {
                                onNavigateToReceiptDetails(receipt.receiptId)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = "Receipt",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                                )
                                Text(text = "Total: RM ${String.format(java.util.Locale.ENGLISH, "%.2f", receipt.grandTotal)}")
                                Text(text = "Status: ${receipt.paymentStatus}")
                                Text(text = "Date: ${receipt.paymentDateTime.take(10)}")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview
@Composable
fun RHS_Preview() {
    PaymentHistory(customerId = 1, onNavigateToReceiptDetails = {}, navController = rememberNavController())
}