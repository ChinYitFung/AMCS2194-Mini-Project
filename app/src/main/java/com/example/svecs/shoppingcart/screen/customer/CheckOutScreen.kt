package com.example.svecs.shoppingcart.screen.customer

import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardColors
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.example.svecs.order.logic.calculateGrandTotal
import com.example.svecs.order.logic.calculateSalesServiceTax
import com.example.svecs.order.logic.calculateSubtotal
import com.example.svecs.order.logic.displayPrice
import com.example.svecs.order.logic.displayTelephoneNum
import com.example.svecs.order.logic.isOrderValid
import com.example.svecs.payment.PaymentMethodPopup
import com.example.svecs.payment.logic.processPaymentAndCreateOrder
import com.example.svecs.product.logic.isProductOutOfStock
import com.example.svecs.screen.common.EmptyListScreen
import com.example.svecs.screen.common.LoadingScreen
import com.example.svecs.shoppingcart.logic.DeliveryDetail
import com.example.svecs.shoppingcart.logic.ShoppingCartItem
import com.example.svecs.shoppingcart.logic.fetchDeliveryDetailByCustomerId
import com.example.svecs.shoppingcart.logic.fetchShoppingCarts
import com.example.svecs.ui.theme.SingleVendorECommerceSystemTheme
import com.example.svecs.view.ProductListItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun CheckOutScreen(
    navController: NavHostController,
    customerId: Int,
    /*customerName: String,
    customerAddress: String,
    telephoneNum : String,
    emailAddress : String,*/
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
    // Sets a common Modifier
    val modifier = Modifier
        .fillMaxSize()
        .padding(8.dp)
    var fetchedShoppingCarts : List<ShoppingCartItem>? = remember {
        if(preview) JohnDoe.shoppingCartItems else null
    }
    var shoppingCarts : List<ShoppingCartItem>? = remember {
        if(preview) JohnDoe.shoppingCartItems else null
    }
    var deliveryDetail : DeliveryDetail? = remember {
        if(preview) JohnDoe.deliveryDetail else null
    }
    val scrollState = rememberScrollState()
    // For the list of shoppingCarts
    var isLoading by remember {mutableStateOf(false)}
    var errorTypeCustomerDetail : ErrorType? = remember {null}
    var exceptionCustomerDetail : Exception? = remember {null}
    var errorType_shoppingCarts : ErrorType? = remember {null}    // Just trigger error from here :P
    var exception_shoppingCarts : Exception? = remember {null}   // To display an error message
    //val selectedShoppingCartItems = remember {mutableListOf<ShoppingCartItem>()}
    var showConfirmOrderDialog by remember {mutableStateOf(false)}
    var showPaymentMethodPopup by remember {mutableStateOf(false)}
    // For validation
    var valid by remember {mutableStateOf(preview)} // to bypass
    var exceptionOrderValidation : Exception? = remember {null}
    // For invoice
    var subtotal by remember { mutableDoubleStateOf(0.0) }
    var sst by remember {mutableStateOf(0.0)}
    var grandTotal by remember {mutableStateOf(0.0)}
    // Lambda expressions for detecting whether the payment is successful
    /*var onPaymentSuccessfulRequest : (Boolean) -> Unit = {
        if(it) {
            navController.navigate("OrderProcessingScreen/{$customerId}")
        }
    }*/

    // Defines asynchronous functions
    suspend fun loadShoppingCarts() {
        if(connected) {
            // Shows the spinner
            isLoading = true
            // Retrieves a list of promotions from the cloud database as a background thread
            withContext(Dispatchers.Main) {
                // Add try...catch block to avoid crashes
                try {
                    deliveryDetail = fetchDeliveryDetailByCustomerId(
                        supabaseUrl = supabaseUrl,
                        supabaseKey = supabaseKey,
                        customerId = if(preview) 1 else customerId
                    )
                    errorTypeCustomerDetail = null
                    exceptionCustomerDetail = null
                } catch(e : Exception) {
                    errorTypeCustomerDetail = ErrorType.SUPABASE_ERROR
                    exceptionCustomerDetail = e
                }
                try {
                    fetchedShoppingCarts = fetchShoppingCarts(
                        supabaseUrl = supabaseUrl,
                        supabaseKey = supabaseKey,
                        customerId = if(preview) 1 else customerId
                    )
                    fetchedShoppingCarts?.let {fetchedShoppingCarts ->
                        // Converts to mutable list
                        val mutableShoppingCarts = fetchedShoppingCarts.toMutableList()
                        // Gets the iterator of the shopping carts list
                        val mutableShoppingCartsIterator = mutableShoppingCarts.listIterator()
                        // Excludes out out-of-stock items
                        while(mutableShoppingCartsIterator.hasNext()) {
                            // Records the current shopping cart item
                            val mutableShoppingCartsItem = mutableShoppingCartsIterator.next()
                            // Removes the shopping cart item if the product is empty
                            if(isProductOutOfStock(mutableShoppingCartsItem.product.quantity)) {
                                // Log
                                Log.e("OUT OF STOCK", "Product ${mutableShoppingCartsItem.product.productName} is out of stock, so it is removed.")
                                mutableShoppingCartsIterator.remove()
                            }
                        }
                        // Converts the modified shopping cart list back to fixed list
                        shoppingCarts = mutableShoppingCarts.toList()
                    }
                    // Sets all the variables that are related to the errors, to null.
                    // Clears all the errors if an attempt is successful
                    errorType_shoppingCarts = null
                    exception_shoppingCarts = null
                    // To trigger errors
                    /*errorType_shoppingCarts = ErrorType.SUPABASE_ERROR
                    exception_shoppingCarts = Exception("This is just a test. :)")*/
                } catch (e: Exception) {
                    exception_shoppingCarts = e   // e.printStackTrace().toString(): kotlin.Unit
                    errorType_shoppingCarts = ErrorType.SUPABASE_ERROR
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

    fun validateShoppingCartItems() {
        shoppingCarts?.let {
            try {
                valid = isOrderValid(it)
            } catch(e : Exception) {
                exceptionOrderValidation = e
            }
        }
    }

    fun calculateInvoice() {
        shoppingCarts?.let {
            if(valid) {
                subtotal = calculateSubtotal(it)
                sst = calculateSalesServiceTax(subtotal)
                grandTotal = calculateGrandTotal(subtotal, sst)
            }
        }
    }

    // Defines local functions
    fun onRetry() {
        // Use scope.launch which is the coroutine
        scope.launch {
            //errorType = null  // for debugging
            loadShoppingCarts()
            // Note: Put the following functions outside of this scope will cause the invoice fails to be generated
            //       at the first run since the shopping cart is still being fetched.
            // Validate every item in the order (a.k.a.: items in the shopping cart)
            validateShoppingCartItems()
            // Calculates invoice
            calculateInvoice()
            /*
             * java.lang.ArithmeticException: Rounding necessary
             */
        }
    }

    val networkCallback = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) {
            // Network is available for use.
            connected = true
            // Add this 'if' statement to prevent the list from being fetched multiple times
            if(shoppingCarts == null) {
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
                title = { Text("Place order") },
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
            BottomAppBar(
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.End
                ) {
                    Button(
                        onClick = {
                            navController.popBackStack()
                        },
                        colors = ButtonDefaults.filledTonalButtonColors(),
                        //enabled = !isLoading && product?.quantity != 0    // Disable the button when the product's details are being fetched.
                    ) {
                        Text("Cancel")
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Button(
                        onClick = {
                            showConfirmOrderDialog = true
                        },
                        // Disables the button if the product is unavailable
                        enabled = valid && deliveryDetail != null
                    ) {
                        Text("Proceed to pay")
                    }
                }
            }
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
                    when {
                        !connected && deliveryDetail == null ->
                            NetworkOfflineScreen(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .align(Alignment.CenterHorizontally)
                                    .padding(16.dp),
                                networkState = NetworkState.OFFLINE,
                                onRetry = {
                                    onRetry()
                                }
                            )
                        isLoading ->
                            LoadingScreen(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .align(Alignment.CenterHorizontally)
                                    .padding(16.dp)
                            )
                        !isLoading && exceptionCustomerDetail != null ->
                            ErrorScreen(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp)
                                    .align(Alignment.CenterHorizontally),
                                exception = exceptionCustomerDetail!!,
                                errorType = errorTypeCustomerDetail!!,
                                onRetry = { onRetry() }
                            )
                        !isLoading && deliveryDetail == null ->
                            EmptyListScreen(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp)
                                    .align(Alignment.CenterHorizontally),
                                title = "Your profile's details are empty",
                                subtitle = "Please update them and try again.",
                                onRefresh = {
                                    onRetry()
                                }
                            )
                        else -> deliveryDetail?.let {
                            DeliveryDetails(
                                modifier = Modifier.padding(16.dp),
                                customerName = it.customerName,
                                customerAddress = it.customerAddress,
                                telephoneNum = it.telephoneNumber,
                                emailAddress = it.emailAddress
                            )
                        }
                    }
                }

                Text(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    text = "Products",
                    fontSize = MaterialTheme.typography.headlineSmall.fontSize
                )

                /*Spacer(
                    modifier = Modifier
                        .height(8.dp)
                        .fillMaxWidth()
                )*/

                when {
                    isLoading -> LoadingScreen(
                        modifier = modifier
                    )

                    // If the shoppingCarts aren't fetched and the device is offline
                    !connected && shoppingCarts == null ->
                        NetworkOfflineScreen(
                            networkState = NetworkState.OFFLINE,
                            onRetry = { onRetry() },
                            modifier = modifier
                        )

                    exception_shoppingCarts != null -> ErrorScreen(
                        exception = exception_shoppingCarts!!,
                        errorType = errorType_shoppingCarts!!,
                        onRetry = { onRetry() },
                        modifier = modifier
                    )

                    // shoppingCarts.isNullOrEmpty is equivalent to shoppingCarts == null || shoppingCarts.isEmpty()
                    shoppingCarts.isNullOrEmpty() ->
                        EmptyListScreen(
                            modifier = modifier,
                            title = "Nothing is added yet.",
                            onRefresh = {
                                onRetry()
                            }
                        )

                    else ->
                        // Lists out all the shoppingCarts
                        shoppingCarts!!.forEach { // Note: Use items() instead of 'forEach'.
                                shoppingCart ->
                            ProductListItem(
                                productName = shoppingCart.product.productName,
                                quantity = shoppingCart.product.quantity,
                                productImage = shoppingCart.product.productImage,
                                promotion = shoppingCart.product.promotion,
                                price = shoppingCart.product.price,
                                cartQuantity = shoppingCart.quantity
                            )
                        }
                }

                Text(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    text = "Invoice",
                    fontSize = MaterialTheme.typography.headlineSmall.fontSize
                )

                when {
                    isLoading ->
                        LoadingScreen(
                            modifier = modifier
                        )
                    !isLoading && valid ->
                    Column(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        // Subtotal
                        InvoiceDetail(
                            title = "Subtotal",
                            value = subtotal
                        )
                        InvoiceDetail(
                            title = "Sales service tax (6%)",
                            value = sst
                        )
                        InvoiceDetail(
                            title = "Grand total",
                            value = grandTotal
                        )
                    }
                    else -> Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        colors = CardColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer,
                            contentColor = MaterialTheme.colorScheme.onErrorContainer,
                            disabledContainerColor = CardDefaults.cardColors().disabledContainerColor,
                            disabledContentColor = CardDefaults.cardColors().disabledContentColor
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp)/*,
                            verticalAlignment = Alignment.CenterVertically*/
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.outline_info_24),
                                contentDescription = "Extra information for contact details"
                            )
                            Spacer(
                                modifier = Modifier.width(8.dp)
                            )
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                            ) {
                                Text(
                                    fontWeight = MaterialTheme.typography.titleMedium.fontWeight,
                                    fontSize = MaterialTheme.typography.titleMedium.fontSize,
                                    text = "Invoice cannot be generated"
                                )
                                Text(
                                    text = exceptionOrderValidation?.message ?: "Your shopping cart is empty or has exactly one out-of-stock product."
                                )
                            }
                        }
                    }
                }
            }
        }
        deliveryDetail?.let {
            ConfirmOrderDialog(
                show = showConfirmOrderDialog,
                onDismissRequest = {
                    showConfirmOrderDialog = false
                },
                onConfirmationRequest = {
                    showConfirmOrderDialog = false
                    showPaymentMethodPopup = true
                },
                customerName = it.customerName,
                customerAddress = it.customerAddress,
                telephoneNum = it.telephoneNumber,
                emailAddress = it.emailAddress
            )
        }
        if (showPaymentMethodPopup) {
            PaymentMethodPopup(
                onDismissRequest = {
                    showPaymentMethodPopup = false
                },
                onConfirmation = {
                    showPaymentMethodPopup = false
                    scope.launch {
                        val cartList = shoppingCarts ?: emptyList()
                        val detail = deliveryDetail
                        if (detail != null && cartList.isNotEmpty()) {
                            val success = processPaymentAndCreateOrder(
                                supabaseUrl = supabaseUrl,
                                supabaseKey = supabaseKey,
                                customerId = customerId,
                                deliveryDetail = detail,
                                shoppingCarts = cartList,
                                subtotal = subtotal,
                                sst = sst,
                                grandTotal = grandTotal
                            )
                            if (success) {
                                Toast.makeText(context, "Payment successful! Order placed.", Toast.LENGTH_LONG).show()
                                navController.navigate("History") {
                                    popUpTo(navController.graph.startDestinationId) {
                                        inclusive = false
                                        saveState = false
                                    }
                                    launchSingleTop = true
                                }
                            } else {
                                Toast.makeText(context, "Payment failed. Please try again.", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                }
            )
        }
    }
}

@Composable
fun ConfirmOrderDialog(
    show : Boolean,
    onDismissRequest : () -> Unit,
    onConfirmationRequest : () -> Unit,
    customerName : String,
    customerAddress : String,
    telephoneNum: String,
    emailAddress: String
) {
    if(show) {
        AlertDialog(
            onDismissRequest = {
                onDismissRequest()
            },
            confirmButton = {
                Button(
                    onClick = {
                        onConfirmationRequest()
                    }
                ) {
                    Text("Confirm")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        onDismissRequest()
                    }
                ) {
                    Text("Cancel")
                }
            },
            title = {
                Text("Confirm delivery details")
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("You won't be able to change it after paying this order.")

                    Spacer(modifier = Modifier.height(16.dp))

                    HorizontalDivider(
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    DeliveryDetails(
                        customerName = customerName,
                        customerAddress = customerAddress,
                        telephoneNum = telephoneNum,
                        emailAddress = emailAddress
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    HorizontalDivider(
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        )
    }
}

@Composable
fun DeliveryDetails(
    modifier : Modifier = Modifier,
    customerName : String,
    customerAddress : String,
    telephoneNum: String,
    emailAddress: String
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
    ) {
        Text(
            fontWeight = MaterialTheme.typography.titleMedium.fontWeight,
            fontSize = MaterialTheme.typography.titleMedium.fontSize,
            text = "Name"
        )
        Text(
            text = customerName
        )
        Spacer(
            modifier = Modifier.height(8.dp)
        )
        Text(
            fontWeight = MaterialTheme.typography.titleMedium.fontWeight,
            fontSize = MaterialTheme.typography.titleMedium.fontSize,
            text = "Address"
        )
        Text(
            text = customerAddress
        )
        Spacer(
            modifier = Modifier.height(8.dp)
        )
        Text(
            fontWeight = MaterialTheme.typography.titleMedium.fontWeight,
            fontSize = MaterialTheme.typography.titleMedium.fontSize,
            text = "Telephone number"
        )
        Text(
            text = displayTelephoneNum(telephoneNum)
        )
        Spacer(
            modifier = Modifier.height(8.dp)
        )
        Text(
            fontWeight = MaterialTheme.typography.titleMedium.fontWeight,
            fontSize = MaterialTheme.typography.titleMedium.fontSize,
            text = "Email address"
        )
        Text(
            text = emailAddress
        )
        Spacer(
            modifier = Modifier.height(8.dp)
        )
    }
}

@Composable
fun InvoiceDetail(title : String, value : Double) {
    ListItem(
        modifier = Modifier
            .fillMaxWidth(),
        content = {
            Text(title)
        },
        trailingContent = {
            // displaySmall
            Text(
                fontSize = MaterialTheme.typography.headlineSmall.fontSize,
                text = displayPrice(
                    price = value
                )
            )
        }
    )
}

@Preview(showBackground = true, name = "Check-out screen (Light theme)")
@Composable
fun Preview_CheckOutScreen_LightTheme() {
    SingleVendorECommerceSystemTheme {
        CheckOutScreen(
            navController = rememberNavController(),
            customerId = JohnDoe.customer.customerId/*,
            customerName = JohnDoe.customer.customerName,
            customerAddress = JohnDoe.customer.customerAddress,
            telephoneNum = JohnDoe.customer.telephoneNum,
            emailAddress = JohnDoe.customer.emailAddress*/
        )
    }
}

@Preview(showBackground = true, name = "Check-out screen (Dark theme)")
@Composable
fun Preview_CheckOutScreen_DarkTheme() {
    SingleVendorECommerceSystemTheme(darkTheme = true) {
        CheckOutScreen(
            navController = rememberNavController(),
            customerId = JohnDoe.customer.customerId/*,
            customerName = JohnDoe.customer.customerName,
            customerAddress = JohnDoe.customer.customerAddress,
            telephoneNum = JohnDoe.customer.telephoneNum,
            emailAddress = JohnDoe.customer.emailAddress*/
        )
    }
}