package com.example.svecs.shoppingcart.screen.customer

//import androidx.compose.runtime.LaunchedEffect
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.rememberSwipeToDismissBoxState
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
import com.example.svecs.product.logic.isProductLowInStock
import com.example.svecs.product.logic.isProductOutOfStock
import com.example.svecs.productimage.style.outOfStockColorFilter
import com.example.svecs.screen.common.EmptyListScreen
import com.example.svecs.screen.common.LoadingScreen
import com.example.svecs.shoppingcart.form.customer.CartQuantityForm
import com.example.svecs.shoppingcart.logic.ShoppingCartItem
import com.example.svecs.shoppingcart.logic.fetchShoppingCarts
import com.example.svecs.ui.theme.SingleVendorECommerceSystemTheme
import com.example.svecs.view.Base64ImageViewer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun ShoppingCartScreen(
    navController : NavHostController,
    customerId : Int,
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
    val scrollState = rememberScrollState()
    // Sets a common Modifier
    val modifier = Modifier
        .fillMaxSize()
        .padding(8.dp)
        .verticalScroll(scrollState)
    var shoppingCarts : List<ShoppingCartItem>? = remember {
        if(preview) JohnDoe.shoppingCartItems else null
    }
    // For the search bar
    /*val searchBarState = rememberSearchBarState()
    val searchCriteria = rememberTextFieldState()
    var expanded by rememberSaveable {mutableStateOf(false)}*/
    // For the list of shoppingCarts
    var isLoading by remember {mutableStateOf(false)}
    var errorType_shoppingCarts : ErrorType? = remember {null}    // Just trigger error from here :P
    var exception_shoppingCarts : Exception? = remember {null}   // To display an error message
    //val selectedShoppingCartItems = remember {mutableListOf<ShoppingCartItem>()}
    var showCartEmptyDialog by remember {mutableStateOf(false)}

    // Defines asynchronous functions
    suspend fun loadShoppingCarts() {
        if(connected) {
            // Shows the spinner
            isLoading = true
            // Retrieves a list of promotions from the cloud database as a background thread
            withContext(Dispatchers.Main) {
                // Add try...catch block to avoid crashes
                try {
                    shoppingCarts = fetchShoppingCarts(
                        supabaseUrl = supabaseUrl,
                        supabaseKey = supabaseKey,
                        customerId = if(preview) 1 else customerId
                    )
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
            if(shoppingCarts == null) {
                onRetry()
            }
        }

        // Network capabilities have changed for the network.
        /*override fun onCapabilitiesChanged(
            network: Network,
            networkCapabilities: NetworkCapabilities
        ) {
            val unmetered =
                networkCapabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_METERED)
            /*if (!unmetered) {
                // Reduce data usage, or delay it until the network is unmetered.
            }*/
        }*/

        // WARNING: Use 'onLost' will cause the error screen to display after one or two minutes!

        /*override fun onLost(network: Network) {
            // Lost network connection.
            // Display an error screen when the list is not loaded
            connected = false
        }*/

        override fun onUnavailable() {
            connected = false
        }
    }
    val connectivityManager = context.getSystemService(ConnectivityManager::class.java)
    connectivityManager.registerNetworkCallback(networkRequest, networkCallback)

    // Retrieves a list of shoppingCarts for the first time
    /*LaunchedEffect(Unit) {
        if(!preview) getShoppingCarts()
    }*/

    // Local functions

    // GUI
    Scaffold(
        modifier = Modifier
            .fillMaxSize(),
        topBar = {
            LargeTopAppBar(
                title = { Text("Shopping cart") },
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
                selectedDestination = NavigationBarItem.CART
            )
        },
        floatingActionButton = {
            when {
                isLoading || (!connected && shoppingCarts == null) -> {}  // Nothing
                else ->
                // If the user has chosen some items on the shopping cart
                FloatingActionButton(
                    onClick = {
                        // if the shopping cart is empty
                        if (shoppingCarts.isNullOrEmpty()) {
                            showCartEmptyDialog = true
                        } else {
                            // Proceed to check-out
                            /*val customerName = JohnDoe.customer.customerName
                            val customerAddress = JohnDoe.customer.customerAddress
                            val telephoneNum = JohnDoe.customer.telephoneNum
                            val emailAddress = JohnDoe.customer.emailAddress*/
                            //navController.navigate("CheckOutScreen/$customerId/$customerName/$customerAddress/$telephoneNum/$emailAddress")
                            navController.navigate("CheckOutScreen/$customerId")
                        }
                    }
                ) {
                    Icon(
                        painter = painterResource(R.drawable.outline_shopping_cart_checkout_24),
                        contentDescription = "Proceed to check-out"
                    )
                }
            }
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
            /*SearchBar(
                    state = searchBarState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    inputField = {
                        InputField(
                            query = searchCriteria.text.toString(),
                            onQueryChange = {
                                searchCriteria.edit { replace(0, length, it) }
                            },
                            onSearch = {
                                expanded = false
                                // Navigates the user to the search result screen when he or she hits the 'Enter' key
                                //navController.navigate("SearchResultScreen?searchCriteria=${searchCriteria.text}&shoppingCartId=null/false")
                            },
                            expanded = expanded,
                            onExpandedChange = { expanded = it },
                            placeholder = { Text("Search something here...") },
                            leadingIcon = {
                                Icon(
                                    painter = painterResource(R.drawable.outline_search_24),
                                    contentDescription = "Search"
                                )
                            },
                            trailingIcon = {
                                IconButton(
                                    enabled = searchCriteria.text.isNotBlank(),
                                    onClick = { searchCriteria.clearText() }
                                ) {
                                    Icon(
                                        painter = painterResource(R.drawable.outline_close_24),
                                        contentDescription = "Start over"
                                    )
                                }
                            }

                        )
                    }
                )*/

            /*Text(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                text = "ShoppingCarts",
                fontSize = MaterialTheme.typography.headlineSmall.fontSize
            )

            Spacer(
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
                    modifier = modifier,
                    exception = exception_shoppingCarts!!,
                    errorType = errorType_shoppingCarts!!,
                    onRetry = { onRetry() }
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

                else -> Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(scrollState)
                ) {
                    // Lists out all the shoppingCarts
                    shoppingCarts!!.forEach { // Note: Use items() instead of 'forEach'.
                            shoppingCart ->
                        ShoppingCartItem(
                            navController = navController,
                            shoppingCart = shoppingCart,
                            onRetry = { onRetry() },
                            /*onChecked = {
                                checked, shoppingCartItem ->
                                if(checked)
                                    selectedShoppingCartItems.add(shoppingCartItem)
                                else
                                    selectedShoppingCartItems.remove(shoppingCartItem)
                            }*/
                        )
                    }
                }
            }
        }
        if(showCartEmptyDialog) {
            AlertDialog(
                onDismissRequest = { showCartEmptyDialog = false },
                confirmButton = {
                    TextButton(
                        onClick = {
                            showCartEmptyDialog = false
                        }
                    ) {
                        Text("Close")
                    }
                },
                title = { Text("Cart is empty") },
                text = {
                    Text("You need to add at least one item before you may check-out.")
                }
            )
        }
    }
}

@Composable
fun ShoppingCartItem(
    navController : NavHostController,
    shoppingCart : ShoppingCartItem,
    onRetry : () -> Unit/*,
    onChecked : ((Boolean, ShoppingCartItem) -> Unit)*/
) {
    // Coroutine scope
    val scope = rememberCoroutineScope()
    // Variables
    //var checked by remember {mutableStateOf(false)}
    // For editing a shopping cart
    var editShoppingCartItem by remember {mutableStateOf(false)}
    var deleteShoppingCartItem by remember {mutableStateOf(false)}
    // Swipe to dismiss box
    val swipeToDismissBoxState = rememberSwipeToDismissBoxState()
    SwipeToDismissBox(
        state = swipeToDismissBoxState,
        modifier = Modifier
            .fillMaxWidth(),
        onDismiss = {
            if(it == SwipeToDismissBoxValue.StartToEnd) {
                // resets the swiping state
                scope.launch {
                    swipeToDismissBoxState.reset()
                }
                deleteShoppingCartItem = true
            }
            else if(it == SwipeToDismissBoxValue.EndToStart) {
                // resets the swiping state
                scope.launch {
                    swipeToDismissBoxState.reset()
                }
                //editShoppingCartItem = true
                deleteShoppingCartItem = true
            }
        },
        backgroundContent = {
            when(swipeToDismissBoxState.dismissDirection) {
                SwipeToDismissBoxValue.StartToEnd -> SwipeToDismissBoxDelete(
                    productName = shoppingCart.product.productName,
                    alignment = Alignment.CenterStart
                )
                SwipeToDismissBoxValue.EndToStart -> SwipeToDismissBoxDelete(
                    productName = shoppingCart.product.productName,
                    alignment = Alignment.CenterEnd
                )/*Box(
                    modifier = Modifier
                        .fillMaxSize()
                        /*.wrapContentSize(Alignment.CenterEnd)
                        .drawBehind {
                            lerp(
                                materialThemeSecondaryContainer,
                                materialThemeSecondaryContainer,
                                swipeToDismissBoxState.progress
                            )
                        }*/
                        .background(MaterialTheme.colorScheme.secondaryContainer),
                    contentAlignment = Alignment.CenterEnd
                ) {
                    Icon(
                        modifier = Modifier.padding(12.dp),
                        painter = painterResource(R.drawable.outline_edit_24),
                        contentDescription = "Edit ${shoppingCart.product.productName}",
                        tint = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }*/
                else -> {}
            }
        }
    ) {
        ListItem(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(
                    enabled = true,
                    onClick = {
                        navController.navigate("ProductScreen/${shoppingCart.productId}/1")
                    }
                ),
            leadingContent = {
                Base64ImageViewer(
                    modifier = Modifier
                        .height(64.dp)
                        .clip(shape = MaterialTheme.shapes.medium),
                    imageBytes = shoppingCart.product.productImage?.imageBytes,
                    colorFilter = if(isProductOutOfStock(shoppingCart.product.quantity))
                        outOfStockColorFilter() else
                            null
                )
            },
            content = {
                // Title of a product
                Text(
                    text = shoppingCart.product.productName
                )
            },
            supportingContent = {
                Text(
                    text = if(isProductOutOfStock(shoppingCart.product.quantity))
                        "Out of stock"
                    else if(isProductLowInStock(shoppingCart.product.quantity))
                        "Buy: ${shoppingCart.quantity}, Only ${shoppingCart.product.quantity} left!"
                    else
                        "Buy: ${shoppingCart.quantity}, Available: ${shoppingCart.product.quantity}"
                )
            },
            trailingContent = {
                /*Checkbox(
                    checked = checked,
                    onCheckedChange = {
                        checked = it
                        onChecked(checked, shoppingCart)
                    }
                )*/
                IconButton(
                    onClick = {
                        editShoppingCartItem = true
                    }
                ) {
                    Icon(
                        painter = painterResource(R.drawable.outline_edit_24),
                        contentDescription = "Edit"
                    )
                }
            }
        )
    }
    // A dialog that edits a shopping cart
    CartQuantityForm(
        navController = navController,
        productQuantity = shoppingCart.product.quantity,
        cartQuantity = if(deleteShoppingCartItem) 0 else shoppingCart.quantity,
        show = editShoppingCartItem || deleteShoppingCartItem,
        buy = false,
        productId = shoppingCart.productId,
        customerId = shoppingCart.customer.customerId,
        onDismissSuccess = {
            editShoppingCartItem = false
            onRetry()
        },
        onDismissRequest = {
            editShoppingCartItem = false
            deleteShoppingCartItem = false
        }
    )
}

@Composable
fun SwipeToDismissBoxDelete(
    productName : String,
    alignment : Alignment
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            /*.drawBehind {
                drawRect(
                    lerp(
                        materialThemeTertiaryContainer,
                        materialThemeTertiaryContainer,
                        swipeToDismissBoxState.progress
                    )
                )
            }*/
            //.wrapContentSize(Alignment.CenterStart)
            .background(MaterialTheme.colorScheme.tertiaryContainer),
        contentAlignment = alignment
    ){
        Icon(
            modifier = Modifier.padding(12.dp),
            painter = painterResource(R.drawable.outline_delete_24),
            contentDescription = "Delete $productName",
            tint = MaterialTheme.colorScheme.onTertiaryContainer
        )
    }
}

@Preview(showBackground = true, name = "Search screen - Light theme")
@Composable
fun Preview_ShoppingCartScreen_LightTheme() {
    SingleVendorECommerceSystemTheme {
        ShoppingCartScreen(
            navController = rememberNavController(),
            customerId = 1
        )
    }
}

@Preview(showBackground = true, name = "Search screen - Dark theme")
@Composable
fun Preview_ShoppingCartScreen_DarkTheme() {
    SingleVendorECommerceSystemTheme {
        ShoppingCartScreen(
            navController = rememberNavController(),
            customerId = 1
        )
    }
}