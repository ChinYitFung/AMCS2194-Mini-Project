package com.example.svecs.search.screen.customer

//import androidx.compose.material3.CircularProgressIndicator
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.example.svecs.R
import com.example.svecs.data.SampleList
import com.example.svecs.error.enumerator.ErrorType
import com.example.svecs.error.screen.ErrorScreen
import com.example.svecs.network.enumerator.NetworkState
import com.example.svecs.network.screen.NetworkOfflineScreen
import com.example.svecs.product.model.Product
import com.example.svecs.screen.common.EmptyListScreen
import com.example.svecs.search.card.customer.SearchResultCard
import com.example.svecs.search.logic.SearchResult
import com.example.svecs.search.logic.searchProducts
import com.example.svecs.ui.theme.SingleVendorECommerceSystemTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate

@Composable
// Note: The 'preview' flag is true when this screen is being previed on Android emulator.
fun SearchResultScreen(
    navController: NavHostController,
    preview : Boolean = LocalInspectionMode.current,
    searchCriteria: String? = null,
    categoryId: Int? = null,
    findPromotion: Boolean = false
) {
    // Declares variables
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

    // Saves the parameters into mutable states
    /*var searchCriteriaState by remember {mutableStateOf(searchCriteria)}
    val categoryIdState = remember {categoryId}
    val findPromotionState by remember {mutableStateOf(findPromotion)}*/

    // Getting the current context
    val context = LocalContext.current
    // Kotlin's Coroutine scope
    val scope = rememberCoroutineScope()
    // Remember the scrolling state
    val scrollState = rememberScrollState()
    // Sets a common Modifier for all parts of the screens
    val modifier = Modifier
        .fillMaxSize()
        .padding(8.dp)
    // For detecting the state of the Internet connection
    var connected by rememberSaveable {mutableStateOf(if(preview) true else false)}
    // Note: Must use 'by remember'. Otherwise, the GUI won't work at alL!
    // Search results
    // If searchResults == null, then the search results are not fetched yet.
    var searchResults : List<SearchResult>? = remember {if(preview) SampleList.searchResults else null}
    var isLoading by remember {mutableStateOf(false)}   // To show the circular progress indicator
    var errorType : ErrorType? = remember {null}    // Just trigger error from here :P
    /*var isError by remember {mutableStateOf(false)}  // To indicate there is an error*/
    var exception : Exception? = remember {null}   // To display an error message
    val currentDate = remember {
        LocalDate.now()
    }

    // Defines asynchronous functions
    suspend fun fetchResults() {
        // Checks whether the device is connected to an Internet connection and the list of
        // promotions is not fetched yet.
        if(connected) {
            // Shows the spinner
            isLoading = true
            // Retrieves a list of promotions from the cloud database as a background thread
            withContext(Dispatchers.Main) {
                // Add try...catch block to avoid crashes
                try {
                    // Initlalises a variable for the list of promotions
                    //var promotions : List<Promotion>

                    // if the customer is looking for promotions
                    if(findPromotion){
                        searchResults = searchProducts(
                            supabaseUrl = supabaseUrl,
                            supabaseKey = supabaseKey,
                            searchCriteriaState = null,
                            categoryIdState = null,
                            findPromotionState = true
                        )
                    }
                    // if a category has been selected
                    else if(categoryId != null) {
                        searchResults = searchProducts(
                            supabaseUrl = supabaseUrl,
                            supabaseKey = supabaseKey,
                            searchCriteriaState = null,
                            categoryIdState = categoryId,
                            findPromotionState = false
                        )
                    } else if(searchCriteria != null) {
                        searchResults = searchProducts(
                            supabaseUrl = supabaseUrl,
                            supabaseKey = supabaseKey,
                            searchCriteriaState = searchCriteria,
                            categoryIdState = null,
                            findPromotionState = false
                        )
                    } else {
                        // Does nothing
                        searchResults = listOf()
                    }
                    // Sets all the variables that are related to the errors, to null.
                    // Clears all the errors if an attempt is successful
                    errorType = null
                    exception = null
                } catch (e: Exception) {
                    exception = e   // e.printStackTrace().toString(): kotlin.Unit
                    errorType = ErrorType.SUPABASE_ERROR
                    //isError = true
                    isLoading = false
                }
            }
            isLoading = false
        } else {
            // Displays a message to indicate that the device has no Internet connection.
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
            fetchResults()
        }
    }

    val networkCallback = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) {
            // Network is available for use.
            connected = true
            // Add this 'if' statement to prevent the list from being fetched multiple times
            if(searchResults == null) {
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

    // Retrieves a list of promotions for the first time
    /*LaunchedEffect(Unit) {
        if(!preview) fetchResults()
    }*/

    // Graphical user interface (GUI)
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    when {
                        searchCriteria != null -> Text("Search for '$searchCriteria'")
                        // Note: Int! can sometimes equal to 0 for some reason.
                        categoryId != null && categoryId != 0 -> Text("Search by category")
                        findPromotion -> Text("Promotions")
                        else -> Text("Search")
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = {navController.popBackStack()}
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.outline_arrow_back_24),
                            contentDescription = "Go back to the previous screen"
                        )
                    }
                }
            )
        }
    ) {
        innerPadding ->
        PullToRefreshBox(
            modifier = Modifier
                .padding(innerPadding),
                //.padding(8.dp)
            isRefreshing = isLoading,
            onRefresh = {
                onRetry()
            }
        ) {
            when {
                isLoading ->
                    Column(
                        modifier = modifier
                            .verticalScroll(scrollState),
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Center,
                            text = "Please wait..."
                        )
                    }
                /* Checks whether the device is disconnected and the list of promotions is not loaded yet
                 * Otherwise, the offline screen will show up even after the list is loaded.
                 */
                !connected ->
                    NetworkOfflineScreen(
                        networkState = NetworkState.OFFLINE,
                        onRetry = { onRetry() },
                        modifier = modifier
                            .verticalScroll(scrollState)
                    )
                exception != null ->
                    ErrorScreen(
                        modifier = modifier
                            .verticalScroll(scrollState),
                        exception = exception!!,
                        errorType = errorType!!,  // !! stands for non-null asserted call
                        onRetry = { onRetry() }
                    )
                searchResults == null || searchResults!!.isEmpty() ->
                    EmptyListScreen (
                        modifier = modifier
                            .verticalScroll(rememberScrollState()),
                        title = if(findPromotion) "No promotions available." else "No products match.",
                        subtitle = "Do refresh to see if there is any.",
                        onRefresh = { onRetry() }
                    )
                else ->
                    LazyColumn(
                        modifier = modifier
                    ) {
                        // Lists out all the search results
                        items(searchResults!!) { // Note: Use items() instead of 'forEach'.
                                result ->  // result
                            SearchResultCard(
                                product = Product(
                                    productId = result.productId,
                                    productName = result.productName,
                                    productDescription = result.productDescription,
                                    categoryId = result.category.categoryId,
                                    quantity = result.quantity,
                                    price = result.price
                                ),
                                category = result.category,
                                promotion = result.promotion,
                                productImage = result.productImage,
                                currentDate = currentDate,
                                onClick = {
                                    navController.navigate(
                                        route = "ProductScreen/${result.productId}/1"
                                    )
                                }
                            )
                        }
                    }
            }
        }
    }
}

// For previewing on Android Studio
@Preview(showBackground = true, name = "Promotions - Light theme")
@Composable
fun Preview_SearchResultScreen_LightTheme() {
    SingleVendorECommerceSystemTheme {
        SearchResultScreen(rememberNavController())
    }
}

@Preview(showBackground = true, name = "Promotions - Dark theme")
@Composable
fun Preview_SearchResultScreen_DarkTheme() {
    SingleVendorECommerceSystemTheme(darkTheme = true) {
        SearchResultScreen(rememberNavController())
    }
}