package com.example.svecs.catalogue.screen.customer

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
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SearchBar
import androidx.compose.material3.SearchBarDefaults.InputField
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.rememberSearchBarState
import androidx.compose.runtime.Composable
//import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.example.svecs.R
import com.example.svecs.catalogue.error.ErrorType
import com.example.svecs.catalogue.logic.getCategories
import com.example.svecs.catalogue.model.Category
import com.example.svecs.catalogue.screen.ErrorScreen
import com.example.svecs.catalogue.screen.LoadingScreen
import com.example.svecs.catalogue.screen.NetworkOfflineScreen
import com.example.svecs.navigation.AppBottomBar
import com.example.svecs.navigation.NavigationBarItem
import com.example.svecs.network.NetworkState
import com.example.svecs.ui.theme.SingleVendorECommerceSystemTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(navController : NavHostController, preview : Boolean = LocalInspectionMode.current) {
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

    // For GUI
    // Sets a common Modifier
    val modifier = Modifier
        .fillMaxSize()
        .padding(8.dp)
    var categories : List<Category>? = remember {null}
    val scrollState = rememberScrollState()
    // For the search bar
    val searchBarState = rememberSearchBarState()
    val searchCriteria = rememberTextFieldState()
    var expanded by rememberSaveable {mutableStateOf(false)}
    // For the list of categories
    var isLoading by remember {mutableStateOf(false)}
    var errorType_categories : ErrorType? = remember {null}    // Just trigger error from here :P
    var exception_categories : Exception? = remember {null}   // To display an error message

    // Defines asynchronous functions
    suspend fun loadCategories() {
        if(connected) {
            // Shows the spinner
            isLoading = true
            // Retrieves a list of promotions from the cloud database as a background thread
            withContext(Dispatchers.Main) {
                // Add try...catch block to avoid crashes
                try {
                    categories = getCategories(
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
            loadCategories()
        }
    }

    val networkCallback = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) {
            // Network is available for use.
            connected = true
            // Add this 'if' statement to prevent the list from being fetched multiple times
            if(categories == null) {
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
    /*LaunchedEffect(Unit) {
        if(!preview) getCategories()
    }*/

    // GUI
    Scaffold(
        modifier = Modifier
            .fillMaxSize(),
        topBar = {
            LargeTopAppBar(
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
            )
        },
        bottomBar = {
            AppBottomBar(
                navController = navController,
                selectedDestination = NavigationBarItem.SEARCH
            )
        }
    ) {
        innerPadding ->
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
                SearchBar(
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
                )

                Text(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    text = "Categories",
                    fontSize = MaterialTheme.typography.headlineSmall.fontSize
                )

                when {
                    isLoading -> LoadingScreen()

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
                        onRetry = { onRetry() }
                    )

                    // categories.isNullOrEmpty is equivalent to categories == null || categories.isEmpty()
                    categories.isNullOrEmpty() ->
                        Column(
                            modifier = modifier,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth(),
                                text = "No promotions available."
                            )
                        }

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
fun CategoryItem(navController : NavHostController, category : Category) {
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
            Box(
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
            }
        },
        headlineContent = {
            // Title of a product
            Text(
                text = category.categoryName
            )
        }
    )
}

@Preview(showBackground = true, name = "Search screen - Light theme")
@Composable
fun Preview_SearchScreen_LightTheme() {
    SingleVendorECommerceSystemTheme {
        SearchScreen(rememberNavController())
    }
}

@Preview(showBackground = true, name = "Search screen - Dark theme")
@Composable
fun Preview_SearchScreen_DarkTheme() {
    SingleVendorECommerceSystemTheme {
        SearchScreen(rememberNavController())
    }
}