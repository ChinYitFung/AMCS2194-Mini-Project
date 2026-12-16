package com.example.svecs.payment

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults.topAppBarColors
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.launch
import com.example.svecs.R
import com.example.svecs.UserRole
import com.example.svecs.navigation.AppBottomBar
import com.example.svecs.navigation.NavigationBarItem
import com.example.svecs.order.logic.calculateTotalPrice
import com.example.svecs.orderdetail.logic.OrderDetailItem
import com.example.svecs.orderdetail.logic.fetchOrderDetailsByOrderId
import com.example.svecs.payment.model.Receipt
import com.example.svecs.promotion.model.Promotion
import kotlinx.datetime.toKotlinLocalDate
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReceiptDetails(
    receiptId: Int = 0,
    userRole: UserRole = UserRole.CUSTOMER,
    navController: NavHostController,
    preview: Boolean = LocalInspectionMode.current
) {
    val supabaseUrl = stringResource(R.string.supabase_db_name)
    val supabaseKey = stringResource(R.string.supabase_db_key)

    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val scope = rememberCoroutineScope()

    var receipt by remember { mutableStateOf<Receipt?>(null) }
    var orderDetails by remember { mutableStateOf<List<OrderDetailItem>?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var remark by remember { mutableStateOf("") }

    LaunchedEffect(receiptId) {
        if (!preview && receiptId > 0) {
            isLoading = true
            receipt = getReceiptByReceiptId(supabaseUrl, supabaseKey, receiptId)
            receipt?.orderId?.let { oId ->
                orderDetails = fetchOrderDetailsByOrderId(supabaseUrl, supabaseKey, oId)
            }
            remark = receipt?.customerRemarks ?: ""
            isLoading = false
        } else {
            isLoading = false
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                colors = topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.primary
                ),
                title = { Text("Receipt Details") },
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
        PullToRefreshBox(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            isRefreshing = isLoading,
            onRefresh = {
                scope.launch {
                    if (!preview && receiptId > 0) {
                        isLoading = true
                        receipt = getReceiptByReceiptId(supabaseUrl, supabaseKey, receiptId)
                        receipt?.orderId?.let { oId ->
                            orderDetails = fetchOrderDetailsByOrderId(supabaseUrl, supabaseKey, oId)
                        }
                        remark = receipt?.customerRemarks ?: ""
                        isLoading = false
                    }
                }
            }
        ) {
            val r = receipt
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    modifier = Modifier.padding(vertical = 20.dp, horizontal = 15.dp),
                    text = if (r != null) "Grand Total: RM ${String.format(java.util.Locale.ENGLISH, "%.2f", r.grandTotal)}" else "Grand Total: N/A",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                HorizontalDivider(color = Color.LightGray, thickness = 1.dp)

                val detailsList = listOf(
                    "Subtotal" to if (r != null) "RM ${String.format(java.util.Locale.ENGLISH, "%.2f", r.subtotal)}" else "N/A",
                    "SST (6%)" to if (r != null) "RM ${String.format(java.util.Locale.ENGLISH, "%.2f", r.salesServiceTax)}" else "N/A",
                    "Payment Status" to (r?.paymentStatus ?: "N/A"),
                    "Payment Date" to (r?.paymentDateTime?.take(10) ?: "N/A")
                )

                detailsList.forEach { (label, value) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp, horizontal = 15.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = value,
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                    HorizontalDivider(color = Color.LightGray, thickness = 1.dp)
                }

                if (!orderDetails.isNullOrEmpty()) {
                    Column(modifier = Modifier.padding(15.dp)) {
                        Text(
                            text = "Purchased Items",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        orderDetails?.forEach { item ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "${item.product.productName} (x${item.quantity})",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Text(
                                    text = "RM ${String.format("%.2f",
                                        calculateTotalPrice(item.price, item.quantity, if(item.discountPercentage != null) Promotion(
                                            productId = item.productId,
                                            discountPercentage = item.discountPercentage,
                                            startDate = LocalDate.now().toKotlinLocalDate(),
                                            endDate = LocalDate.now().toKotlinLocalDate()
                                        ) else null)    // Promotion is null since the price is already discounted
                                    )}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                    HorizontalDivider(color = Color.LightGray, thickness = 1.dp)
                }

                Column(
                    modifier = Modifier.padding(vertical = 15.dp, horizontal = 15.dp)
                ) {
                    Text(
                        text = "Customer Remark",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = remark,
                        onValueChange = { remark = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Enter remark...") },
                        minLines = 3,
                        maxLines = 6
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = {
                            focusManager.clearFocus()
                            scope.launch {
                                val success = updateReceiptCustomerRemark(supabaseUrl, supabaseKey, receiptId, remark)
                                if (success) {
                                    Toast.makeText(context, "Remark saved successfully!", Toast.LENGTH_SHORT).show()
                                } else {
                                    Toast.makeText(context, "Failed to save remark.", Toast.LENGTH_SHORT).show()
                                }
                            }
                        },
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        Text("Save Remark")
                    }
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
