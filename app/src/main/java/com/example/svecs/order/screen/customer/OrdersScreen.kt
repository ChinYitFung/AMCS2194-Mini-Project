package com.example.svecs.order.screen.customer

import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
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
import com.example.svecs.navigation.customer.AppBottomBar
import com.example.svecs.navigation.customer.NavigationBarItem
import com.example.svecs.network.enumerator.NetworkState
import com.example.svecs.network.screen.NetworkOfflineScreen
import com.example.svecs.order.logic.fetchOrdersByCustomerId
import com.example.svecs.order.model.Order
import com.example.svecs.screen.common.EmptyListScreen
import com.example.svecs.screen.common.LoadingScreen
import com.example.svecs.ui.theme.SingleVendorECommerceSystemTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun OrdersScreen(
    navController: NavHostController,
    customerId: Int,
    preview: Boolean = LocalInspectionMode.current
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
    val scrollState = rememberScrollState()
    // Sets a common Modifier
    val modifier = Modifier
        .fillMaxSize()
        .padding(8.dp)
        .verticalScroll(scrollState)
    var orders : List<Order>? = remember {
        if(preview) JohnDoe.orders else null
    }
    // For the list of orders
    var isLoading by remember {mutableStateOf(false)}
    var errorTypeOrders : ErrorType? = remember {null}    // Just trigger error from here :P
    var exceptionOrders : Exception? = remember {null}   // To display an error message
    //val selectedShoppingCartItems = remember {mutableListOf<ShoppingCartItem>()}

    // Defines asynchronous functions
    suspend fun loadShoppingCarts() {
        if(connected) {
            // Shows the spinner
            isLoading = true
            // Retrieves a list of promotions from the cloud database as a background thread
            withContext(Dispatchers.Main) {
                // Add try...catch block to avoid crashes
                try {
                    orders = fetchOrdersByCustomerId(
                        supabaseUrl = supabaseUrl,
                        supabaseKey = supabaseKey,
                        customerId = if(preview) 1 else customerId
                    )
                    // Sets all the variables that are related to the errors, to null.
                    // Clears all the errors if an attempt is successful
                    errorTypeOrders = null
                    exceptionOrders = null
                    // To trigger errors
                    /*errorTypeOrders = ErrorType.SUPABASE_ERROR
                    exceptionOrders = Exception("This is just a test. :)")*/
                } catch (e: Exception) {
                    exceptionOrders = e   // e.printStackTrace().toString(): kotlin.Unit
                    errorTypeOrders = ErrorType.SUPABASE_ERROR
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
            loadShoppingCarts()
        }
    }

    val networkCallback = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) {
            // Network is available for use.
            connected = true
            // Add this 'if' statement to prevent the list from being fetched multiple times
            if(orders == null) {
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
            LargeTopAppBar(
                title = { Text("Orders") },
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
        },
        bottomBar = {
            AppBottomBar(
                navController = navController,
                selectedDestination = NavigationBarItem.ORDERS
            )
        }
    ) {
            innerPadding ->
        PullToRefreshBox(
            modifier = Modifier
                //.fillMaxSize()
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

                // If the orders aren't fetched and the device is offline
                !connected && orders == null ->
                    NetworkOfflineScreen(
                        networkState = NetworkState.OFFLINE,
                        onRetry = { onRetry() },
                        modifier = modifier
                    )

                exceptionOrders != null -> ErrorScreen(
                    modifier = modifier,
                    exception = exceptionOrders!!,
                    errorType = errorTypeOrders!!,
                    onRetry = { onRetry() }
                )

                // orders.isNullOrEmpty is equivalent to orders == null || orders.isEmpty()
                orders.isNullOrEmpty() ->
                    EmptyListScreen(
                        modifier = modifier,
                        title = "Nothing is added yet.",
                        onRefresh = {
                            onRetry()
                        }
                    )

                else -> LazyColumn(
                    modifier = Modifier.fillMaxSize()
                ) {
                    orders?.let {
                        // Lists out all the orders
                        items(it) { // Note: Use items() instead of 'forEach'.
                                order ->
                            OrderListItem(
                                navController = navController,
                                order = order
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun OrderListItem(
    navController : NavHostController,
    order : Order
) {
    ListItem(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                enabled = true,
                onClick = {
                    navController.navigate("OrderDetailScreen/${order.orderId}")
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
                    painter = painterResource(R.drawable.outline_package_2_24),
                    contentDescription = "Order #${order.orderId}",
                    colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.onSecondaryContainer)
                )
            }
        },
        content = {
            Text("Order #${order.orderId}")
        },
        supportingContent = {
            Text(order.orderStatus)
        },
        trailingContent = {
            Icon(
                painter = painterResource(R.drawable.outline_chevron_right_24),
                contentDescription = "View order ${order.orderId}'s details"
            )
        }
    )
}

// For the previews of this screen
// Light theme
@Preview(showBackground = true, name = "Order screen (Light theme)")
@Composable
fun Preview_OrdersScreen_LightTheme() {
    SingleVendorECommerceSystemTheme {
        OrdersScreen(rememberNavController(), JohnDoe.customer.customerId)
    }
}
// Dark theme
@Preview(showBackground = true, name = "Order screen (Dark theme)")
@Composable
fun Preview_OrdersScreen_DarkTheme() {
    SingleVendorECommerceSystemTheme(darkTheme = true) {
        OrdersScreen(rememberNavController(), JohnDoe.customer.customerId)
    }
}