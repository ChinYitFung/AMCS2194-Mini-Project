package com.example.svecs.order.screen.customer

import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.example.svecs.R
import com.example.svecs.data.JohnDoe
import com.example.svecs.error.enumerator.ErrorType
import com.example.svecs.error.screen.ErrorScreen
import com.example.svecs.network.enumerator.NetworkState
import com.example.svecs.network.screen.NetworkOfflineScreen
import com.example.svecs.order.logic.fetchOrderByOrderId
import com.example.svecs.order.model.Order
import com.example.svecs.orderdetail.logic.OrderDetailItem
import com.example.svecs.orderdetail.logic.fetchOrderDetailsByOrderId
import com.example.svecs.payment.getReceiptByOrderId
import com.example.svecs.promotion.model.Promotion
import com.example.svecs.screen.common.EmptyListScreen
import com.example.svecs.screen.common.LoadingScreen
import com.example.svecs.shoppingcart.screen.customer.DeliveryDetails
import com.example.svecs.ui.theme.SingleVendorECommerceSystemTheme
import com.example.svecs.view.ProductListItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.datetime.toKotlinLocalDate
import java.time.LocalDate

@Composable
fun OrderDetailScreen(
    navController : NavHostController,
    orderId : Int,
    preview : Boolean = LocalInspectionMode.current
) {
    // Declares and initialises necessary variables
    // Declares a network request
    val networkRequest = NetworkRequest.Builder()
        .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        .addTransportType(NetworkCapabilities.TRANSPORT_ETHERNET)
        .addTransportType(NetworkCapabilities.TRANSPORT_WIFI)
        .addTransportType(NetworkCapabilities.TRANSPORT_CELLULAR)
        .build()

    // Database
    val supabaseUrl = stringResource(R.string.supabase_db_name)
    val supabaseKey = stringResource(R.string.supabase_db_key)

    // Getting the current context
    val context = LocalContext.current

    // Kotlin's Coroutine scope
    val scope = rememberCoroutineScope()

    // For detecting the state of the Internet connection
    var connected by rememberSaveable {mutableStateOf(if(preview) true else false)}

    // For GUI
    // Sets a common Modifier
    val modifier = Modifier
        .fillMaxSize()
        .padding(8.dp)
    var order : Order? = remember {
        if(preview) JohnDoe.orders[0] else null
    }
    var orderDetails : List<OrderDetailItem>? = remember { if(preview) JohnDoe.orderDetail1 else null }
    var showSelectProductDialog by remember { mutableStateOf(false) }
    val scrollState = rememberScrollState()
    // For the list of shoppingCarts
    var isLoading by remember {mutableStateOf(false)}
    var errorTypeOrder : ErrorType? = remember {null}    // Just trigger error from here :P
    var exceptionOrder : Exception? = remember {null}   // To display an error message

    // Defines asynchronous functions
    suspend fun loadOrder() {
        if(connected) {
            // Shows the spinner
            isLoading = true
            // Retrieves a list of promotions from the cloud database as a background thread
            withContext(Dispatchers.Main) {
                // Add try...catch block to avoid crashes
                try {
                    order = fetchOrderByOrderId(
                        supabaseUrl = supabaseUrl,
                        supabaseKey = supabaseKey,
                        orderId = orderId
                    )
                    if(order != null) {
                        orderDetails = fetchOrderDetailsByOrderId(
                            supabaseUrl = supabaseUrl,
                            supabaseKey = supabaseKey,
                            orderId = orderId
                        )
                    }
                    // Sets all the variables that are related to the errors, to null.
                    // Clears all the errors if an attempt is successful
                    errorTypeOrder = null
                    exceptionOrder = null
                    // To trigger errors
                    /*errorType_shoppingCarts = ErrorType.SUPABASE_ERROR
                    exception_shoppingCarts = Exception("This is just a test. :)")*/
                } catch (e: Exception) {
                    exceptionOrder = e   // e.printStackTrace().toString(): kotlin.Unit
                    errorTypeOrder = ErrorType.SUPABASE_ERROR
                    //isError = true
                    isLoading = false
                }
            }
            isLoading = false
        } else {
            Toast
                .makeText(
                    context,
                    "But, you're offline...",
                    Toast.LENGTH_SHORT)
                .show()
        }
    }

    // Defines local functions
    fun onRetry() {
        // Use scope.launch which is the coroutine
        scope.launch {
            //errorType = null  // for debugging
            loadOrder()
        }
    }

    val networkCallback = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) {
            // Network is available for use.
            connected = true
            // Add this 'if' statement to prevent the list from being fetched multiple times
            if(order == null) {
                onRetry()
            }
        }
        override fun onUnavailable() {
            connected = false
        }
    }
    val connectivityManager = context.getSystemService(ConnectivityManager::class.java)
    connectivityManager.registerNetworkCallback(networkRequest, networkCallback)

    // GUI
    Scaffold(
        modifier = Modifier
            .fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("Order") },
                navigationIcon = {
                    IconButton(
                        onClick = {
                            navController.popBackStack()
                        }
                    ) {
                        Icon(
                            painter = painterResource(
                                R.drawable.outline_arrow_back_24
                            ),
                            contentDescription = "Go back to the previous screen"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        PullToRefreshBox(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            isRefreshing = isLoading,
            onRefresh = {
                onRetry()
            }
        ) {
            when {
                isLoading -> LoadingScreen(
                    modifier = modifier
                )

                // If the shoppingCarts aren't fetched and the device is offline
                !connected && order == null ->
                    NetworkOfflineScreen(
                        networkState = NetworkState.OFFLINE,
                        onRetry = { onRetry() },
                        modifier = modifier
                    )

                exceptionOrder != null -> ErrorScreen(
                    exception = exceptionOrder!!,
                    errorType = errorTypeOrder!!,
                    onRetry = { onRetry() },
                    modifier = modifier
                )

                order == null ->
                    EmptyListScreen(
                        modifier = modifier,
                        title = "Nothing is added yet.",
                        onRefresh = {
                            onRetry()
                        }
                    )

                else ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(scrollState)
                        //.padding(8.dp)
                    ) {
                        Text(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            text = "Delivery details",
                            fontSize = MaterialTheme.typography.headlineSmall.fontSize
                        )

                        OutlinedCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp)
                        ) {
                            DeliveryDetails(
                                modifier = Modifier.padding(16.dp),
                                customerName = order!!.customerName,
                                customerAddress = order!!.customerAddress,
                                telephoneNum = order!!.telephoneNum,
                                emailAddress = order!!.emailAddress
                            )
                        }

                        Text(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            text = "Status",
                            fontSize = MaterialTheme.typography.headlineSmall.fontSize
                        )

                        Text(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            text = order!!.orderStatus
                        )

                        Text(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            text = "Products",
                            fontSize = MaterialTheme.typography.headlineSmall.fontSize
                        )

                        orderDetails?.forEach { // Note: Use items() instead of 'forEach'.
                                orderDetail ->
                            ProductListItem(
                                cartQuantity = orderDetail.quantity,
                                quantity = orderDetail.quantity,    // to bypass
                                productName = orderDetail.product.productName,
                                price = orderDetail.price,
                                productImage = orderDetail.product.productImage,
                                promotion = if(orderDetail.discountPercentage == null) null else Promotion(
                                    orderDetail.productId,
                                    orderDetail.discountPercentage,
                                    LocalDate.now().toKotlinLocalDate(),
                                    LocalDate.now().toKotlinLocalDate()
                                )   // to bypass
                            )
                        }

                        Text(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            text = "Actions",
                            fontSize = MaterialTheme.typography.headlineSmall.fontSize
                        )

                        ListItem(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(
                                    enabled = true,
                                    onClick = {
                                        scope.launch {
                                            val receipt = getReceiptByOrderId(supabaseUrl, supabaseKey, orderId)
                                            if (receipt != null) {
                                                navController.navigate("ReceiptDetails/${receipt.receiptId}")
                                            } else {
                                                Toast.makeText(context, "No receipt found for this order.", Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                    }
                                ),
                            leadingContent = {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(shape = CircleShape)
                                        .background(MaterialTheme.colorScheme.secondaryContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Image(
                                        painter = painterResource(R.drawable.outline_receipt_long_24),
                                        contentDescription = "View your receipt",
                                        colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.onSecondaryContainer)
                                    )
                                }
                            },
                            content = {
                                Text(
                                    text = "View your receipt"
                                )
                            }
                        )
                        ListItem(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(
                                    enabled = true,
                                    onClick = {
                                        showSelectProductDialog = true
                                    }
                                ),
                            leadingContent = {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(shape = CircleShape)
                                        .background(MaterialTheme.colorScheme.secondaryContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Image(
                                        painter = painterResource(R.drawable.ic_launcher_write_review_foreground),
                                        contentDescription = "Leave a review",
                                        colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.onSecondaryContainer)
                                    )
                                }
                            },
                            content = {
                                Text(
                                    text = "Leave a review"
                                )
                            }
                        )
                        if (showSelectProductDialog) {
                            AlertDialog(
                                onDismissRequest = { showSelectProductDialog = false },
                                title = {
                                    Text(
                                        text = "Select a Product to Review",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                },
                                text = {
                                    Column(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        if (orderDetails.isNullOrEmpty()) {
                                            Text("No products available in this order.")
                                        } else {
                                            orderDetails?.forEach { orderDetail ->
                                                ListItem(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .clickable {
                                                            showSelectProductDialog = false
                                                            navController.navigate("ProductScreen/${orderDetail.productId}")
                                                        },
                                                    headlineContent = {
                                                        Text(orderDetail.product.productName)
                                                    },
                                                    supportingContent = {
                                                        Text("Quantity: ${orderDetail.quantity}")
                                                    }
                                                )
                                            }
                                        }
                                    }
                                },
                                confirmButton = {},
                                dismissButton = {
                                    TextButton(onClick = { showSelectProductDialog = false }) {
                                        Text("Cancel")
                                    }
                                }
                            )
                        }
                    }
            }
        }
    }
}

@Preview(showBackground = true, name = "Order detail screen (Light theme)")
@Composable
fun Preview_OrderDetailScreen_LightTheme() {
    SingleVendorECommerceSystemTheme {
        OrderDetailScreen(
            navController = rememberNavController(),
            orderId = 1
        )
    }
}

@Preview(showBackground = true, name = "Order detail screen (Dark theme)")
@Composable
fun Preview_OrderDetailScreen_DarkTheme() {
    SingleVendorECommerceSystemTheme(darkTheme = true) {
        OrderDetailScreen(
            navController = rememberNavController(),
            orderId = 1
        )
    }
}