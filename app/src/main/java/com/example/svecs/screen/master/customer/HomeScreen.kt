package com.example.svecs.screen.master.customer

import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.example.svecs.R
import com.example.svecs.category.logic.CategoryImage
import com.example.svecs.category.logic.fetchCategoriesWithImage
import com.example.svecs.error.enumerator.ErrorType
import com.example.svecs.error.screen.ErrorScreen
import com.example.svecs.navigation.AppBottomBar
import com.example.svecs.navigation.NavigationBarItem
import com.example.svecs.network.enumerator.NetworkState
import com.example.svecs.network.screen.NetworkOfflineScreen
import com.example.svecs.product.model.Product
import com.example.svecs.screen.common.EmptyListScreen
import com.example.svecs.screen.common.LoadingScreen
import com.example.svecs.search.card.customer.SearchResultCard
import com.example.svecs.search.logic.SearchResult
import com.example.svecs.search.logic.searchProducts
import com.example.svecs.ui.theme.SingleVendorECommerceSystemTheme
import com.example.svecs.view.Base64ImageViewer
import com.example.svecs.view.PromotionListItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate

@Composable
fun HomeScreen(navController : NavHostController, preview : Boolean = LocalInspectionMode.current) {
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
    /*
    * Note:
    * 'remember' -> for recomposition (changing the contents on the screen)
    * 'rememberSaveable' -> for preserving the states on the graphical user interface
    *                       (such as the users' inputs and during changes to the screen's
    *                        orientation).
    * */
    var connected by rememberSaveable {mutableStateOf(false)}

    // Records the current date
    val currentDate = remember {LocalDate.now()}
    // Variables for GUI
    // Sets a common Modifier
    val modifier = Modifier
        .fillMaxSize()
        .padding(8.dp)
    var promotions : List<SearchResult>? = remember {null}
    var categories : List<CategoryImage>? = remember {null}
    val scrollState = rememberScrollState()
    // For the search bar
    /*val searchBarState = rememberSearchBarState()
    val searchCriteria = rememberTextFieldState()
    var expanded by rememberSaveable {mutableStateOf(false)}*/
    // For the list of categories
    var isLoading by remember {mutableStateOf(false)}
    var errorTypePromotions : ErrorType? = remember {null}    // Just trigger error from here :P
    var exceptionPromotions : Exception? = remember {null}   // To display an error message
    var errorType_categories : ErrorType? = remember {null}    // Just trigger error from here :P
    var exception_categories : Exception? = remember {null}   // To display an error message

    // Defines asynchronous functions
    suspend fun loadCategories() {
        /*if(connected) {*/ // without checking 'connecting' magically fixes the problem
        // Shows the spinner
        isLoading = true
        // Retrieves a list of promotions from the cloud database as a background thread
        withContext(Dispatchers.Main) {
            try {
                promotions = searchProducts(
                    supabaseUrl = supabaseUrl,
                    supabaseKey = supabaseKey,
                    findPromotionState = true,
                    numRows = 3
                )
                errorTypePromotions = null
                exceptionPromotions = null
            } catch (e : Exception) {
                exceptionPromotions = e   // e.printStackTrace().toString(): kotlin.Unit
                errorTypePromotions = ErrorType.SUPABASE_ERROR
            }
            // Add try...catch block to avoid crashes
            try {
                categories = fetchCategoriesWithImage(
                    supabaseUrl = supabaseUrl,
                    supabaseKey = supabaseKey
                )
                // Sets all the variables that are related to the errors, to null.
                // Clears all the errors if an attempt is successful
                errorType_categories = null
                exception_categories = null
                // To trigger errors
                /*errorType_categories = ErrorType.SUPABASE_ERROR
                exception_categories = Exception("This is just a test. :)")*/
            } catch (e: Exception) {
                exception_categories = e   // e.printStackTrace().toString(): kotlin.Unit
                errorType_categories = ErrorType.SUPABASE_ERROR
                //isError = true
                //isLoading = false
            }
        }
        isLoading = false
        /*} else {
            Toast
                .makeText(
                    context,
                    "But, you're offline...",
                    Toast.LENGTH_SHORT)
                .show()
        }*/
    }

    // Defines local functions
    fun onRetry() {
        // Use scope.launch which is the coroutine
        scope.launch {
            //errorType = null  // for debugging
            loadCategories()
        }
    }

    val networkCallback = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) {
            // Network is available for use.
            connected = true
            // Add this 'if' statement to prevent the list from being fetched multiple times
            if(promotions == null && categories == null) {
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

    // Retrieves a list of categories for the first time
    // Without LaunchedEffect, I won't know why the categories won't load for the first time at the home screen :(
    /*LaunchedEffect(Unit) {
        loadCategories()
    }*/

    // The graphical user interface (GUI) of this screen
    Scaffold(
        modifier = Modifier
            .fillMaxSize(),
        topBar = {
            LargeTopAppBar(
                title = { Text("Home") /*Text("Hi there! 👋🏻")*/ }
            )
            /*LargeTopAppBar(
                title = { Text("Search") },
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
            )*/
        },
        bottomBar = {
            AppBottomBar(
                navController = navController,
                selectedDestination = NavigationBarItem.HOME
            )
            /*AppBottomBar(
                navController = navController,
                selectedDestination = NavigationBarItem.SEARCH
            )*/
        }
    ) {
        innerPadding ->
        PullToRefreshBox(
            modifier = Modifier
                .fillMaxSize()
                //.padding(16.dp)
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
                                navController.navigate("SearchResultScreen?searchCriteria=${searchCriteria.text}&categoryId=null/false")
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

                Text(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    text = "Promotions",
                    fontSize = MaterialTheme.typography.headlineSmall.fontSize
                )

                when {
                    isLoading -> LoadingScreen(
                        modifier = modifier
                    )

                    // If the categories aren't fetched and the device is offline
                    !connected && promotions == null ->
                        NetworkOfflineScreen(
                            networkState = NetworkState.OFFLINE,
                            onRetry = { onRetry() },
                            modifier = modifier
                        )

                    exceptionPromotions != null -> ErrorScreen(
                        exception = exceptionPromotions!!,
                        errorType = errorTypePromotions!!,
                        onRetry = { onRetry() }
                    )

                    promotions.isNullOrEmpty() ->
                        EmptyListScreen(
                            modifier = modifier,
                            title = "No promotions available.",
                            onRefresh = {
                                onRetry()
                            }
                        )
                    else ->
                        // Lists out all the categories
                        promotions!!.forEach { // Note: Use items() instead of 'forEach'.
                                promotion ->
                            SearchResultCard(
                                product = Product(
                                    productId = promotion.productId,
                                    productName = promotion.productName,
                                    productDescription = promotion.productDescription,
                                    quantity = promotion.quantity,
                                    price = promotion.price,
                                    categoryId = promotion.category.categoryId,
                                ),
                                category = promotion.category,
                                promotion = promotion.promotion,
                                productImage = promotion.productImage,
                                currentDate = currentDate,
                                onClick = {
                                    navController.navigate("ProductScreen/${promotion.productId}/1")
                                }
                            )
                        }
                }

                // Displays the 'View more' button if there are more than or equal to three promotions
                promotions?.let {
                    if (it.size >= 3) {
                        TextButton(
                            onClick = {
                                navController.navigate("SearchResultScreen?searchCriteria=null&categoryId=null/true")
                            },
                            modifier = Modifier
                                .padding(16.dp)
                                .fillMaxWidth()
                        ) {
                            Text("View more")
                        }
                    }
                }

                // From the home screen
                // Displays a list of options
                /*ListItem(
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
                    trailingContent = {
                                        Icon(
                                            painter = painterResource(R.drawable.outline_chevron_right_24),
                                            contentDescription = "View ongoing promotions"
                                        )
                                    },
                    content = {Text("Promotions")},
                )*/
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

                // Continues here

                Text(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    text = "Categories",
                    fontSize = MaterialTheme.typography.headlineSmall.fontSize
                )

                when {
                    isLoading -> LoadingScreen(
                        modifier = modifier
                    )

                    // If the categories aren't fetched and the device is offline
                    !connected && categories == null ->
                        NetworkOfflineScreen(
                            networkState = NetworkState.OFFLINE,
                            onRetry = { onRetry() },
                            modifier = modifier
                        )

                    exception_categories != null -> ErrorScreen(
                        exception = exception_categories!!,
                        errorType = errorType_categories!!,
                        onRetry = { onRetry() },
                        modifier = modifier
                    )

                    // categories.isNullOrEmpty is equivalent to categories == null || categories.isEmpty()
                    categories.isNullOrEmpty() ->
                        EmptyListScreen(
                            modifier = modifier,
                            title = "No categories available.",
                            onRefresh = {
                                onRetry()
                            }
                        )
                    else ->
                        // Lists out all the categories
                        categories!!.forEach { // Note: Use items() instead of 'forEach'.
                                category ->
                            CategoryItem(
                                navController = navController,
                                category = category
                            )
                        }
                }
            }
        }
    }
}

@Composable
fun CategoryItem(navController : NavHostController, category : CategoryImage) {
    ListItem(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                enabled = true,
                onClick = {
                    navController.navigate("SearchResultScreen?searchCriteria=null&categoryId=${category.categoryId}/false")
                }
            ),
        leadingContent = {
            /*Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(shape = CircleShape)
                    .background(MaterialTheme.colorScheme.secondaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(R.drawable.outline_category_24),
                    contentDescription = category.categoryName,
                    colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.onSecondaryContainer)
                )
            }*/
            Base64ImageViewer(
                modifier = Modifier
                    .size(96.dp)
                    .clip(shape = MaterialTheme.shapes.medium),
                imageBytes = if(category.product.size == 0) null else category.product[0]?.productImage?.imageBytes,
                contentScale = ContentScale.Crop
            )
        },
        content = {
            // Title of a product
            Text(
                text = category.categoryName
            )
        },
        supportingContent = {
            Text("${category.product.size} product${if(category.product.size == 1) "" else "s"}")
        },
        trailingContent = {
            Icon(
                painterResource(R.drawable.outline_chevron_right_24),
                contentDescription = "View ${category.categoryName}"
            )
        }
    )
}

@Preview(showBackground = true, name = "Search screen - Light theme")
@Composable
fun Preview_HomeScreen_LightTheme() {
    SingleVendorECommerceSystemTheme {
        HomeScreen(rememberNavController())
    }
}

@Preview(showBackground = true, name = "Search screen - Dark theme")
@Composable
fun Preview_HomeScreen_DarkTheme() {
    SingleVendorECommerceSystemTheme {
        HomeScreen(rememberNavController())
    }
}