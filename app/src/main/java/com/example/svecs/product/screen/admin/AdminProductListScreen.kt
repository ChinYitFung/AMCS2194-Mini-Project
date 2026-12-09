package com.example.svecs.product.screen.admin

import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import com.example.svecs.data.SampleList
import com.example.svecs.error.enumerator.ErrorType
import com.example.svecs.error.screen.ErrorScreen
import com.example.svecs.navigation.AppBottomBar
import com.example.svecs.navigation.NavigationBarItem
import com.example.svecs.network.enumerator.NetworkState
import com.example.svecs.network.screen.NetworkOfflineScreen
import com.example.svecs.order.logic.displayPrice
import com.example.svecs.product.logic.deleteProduct
import com.example.svecs.product.logic.fetchAllProductsWithDetail
import com.example.svecs.product.logic.isProductOutOfStock
import com.example.svecs.productimage.style.outOfStockColorFilter
import com.example.svecs.screen.common.EmptyListScreen
import com.example.svecs.screen.common.LoadingScreen
import com.example.svecs.search.logic.SearchResult
import com.example.svecs.shoppingcart.screen.customer.SwipeToDismissBoxDelete
import com.example.svecs.ui.theme.SingleVendorECommerceSystemTheme
import com.example.svecs.view.Base64ImageViewer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun AdminProductListScreen(
    navController: NavHostController,
    preview: Boolean = LocalInspectionMode.current
) {
    // Declares network request
    val networkRequest = NetworkRequest.Builder()
        .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        .addTransportType(NetworkCapabilities.TRANSPORT_ETHERNET)
        .addTransportType(NetworkCapabilities.TRANSPORT_WIFI)
        .addTransportType(NetworkCapabilities.TRANSPORT_CELLULAR)
        .build()

    // Database
    val supabaseUrl = stringResource(R.string.supabase_db_name)
    val supabaseKey = stringResource(R.string.supabase_db_key)

    // Context & scope
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // Network status
    var connected by rememberSaveable { mutableStateOf(preview) }

    // GUI variables
    val scrollState = rememberScrollState()
    val modifier = Modifier
        .fillMaxSize()
        .padding(8.dp)
        .verticalScroll(scrollState)

    var products: List<SearchResult>? by remember {
        mutableStateOf(if (preview) SampleList.searchResults else null)
    }

    var isLoading by remember { mutableStateOf(false) }
    var errorTypeProducts: ErrorType? by remember { mutableStateOf(null) }
    var exceptionProducts: Exception? by remember { mutableStateOf(null) }
    var productToDelete: SearchResult? by remember { mutableStateOf(null) }

    // Defines asynchronous functions
    suspend fun loadProducts() {
        /*if (connected) {*/
            isLoading = true
            withContext(Dispatchers.Main) {
                try {
                    products = fetchAllProductsWithDetail(
                        supabaseUrl = supabaseUrl,
                        supabaseKey = supabaseKey
                    )
                    errorTypeProducts = null
                    exceptionProducts = null
                } catch (e: Exception) {
                    exceptionProducts = e
                    errorTypeProducts = ErrorType.SUPABASE_ERROR
                }
            }
            isLoading = false
        /*} else {
            Toast.makeText(context, "But, you're offline...", Toast.LENGTH_SHORT).show()
        }*/
    }

    fun onRetry() {
        scope.launch {
            loadProducts()
        }
    }

    // Network callback listener
    val networkCallback = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) {
            connected = true
            if (products == null) {
                onRetry()
            }
        }

        override fun onUnavailable() {
            connected = false
        }
    }

    val connectivityManager = context.getSystemService(ConnectivityManager::class.java)
    connectivityManager?.registerNetworkCallback(networkRequest, networkCallback)

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            LargeTopAppBar(
                title = { Text("Product Management") },
                navigationIcon = {
                    IconButton(
                        onClick = { navController.popBackStack() }
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.outline_arrow_back_24),
                            contentDescription = "Go back to the previous screen"
                        )
                    }
                }
            )
        },
        bottomBar = {
            AppBottomBar(
                navController = navController,
                selectedDestination = NavigationBarItem.DASHBOARD
            )
        },
        floatingActionButton = {
            if (!isLoading && (connected || products != null)) {
                FloatingActionButton(
                    onClick = {
                        navController.navigate("AdminAddEditProductScreen/0")
                    }
                ) {
                    Icon(
                        painter = painterResource(R.drawable.outline_add_24),
                        contentDescription = "Add new product"
                    )
                }
            }
        }
    ) { innerPadding ->
        PullToRefreshBox(
            modifier = Modifier.padding(innerPadding),
            isRefreshing = isLoading,
            onRefresh = { onRetry() }
        ) {
            when {
                isLoading -> LoadingScreen(modifier = modifier)

                !connected && products == null -> NetworkOfflineScreen(
                    networkState = NetworkState.OFFLINE,
                    onRetry = { onRetry() },
                    modifier = modifier
                )

                exceptionProducts != null -> ErrorScreen(
                    modifier = modifier,
                    exception = exceptionProducts!!,
                    errorType = errorTypeProducts!!,
                    onRetry = { onRetry() }
                )

                products.isNullOrEmpty() -> EmptyListScreen(
                    modifier = modifier,
                    title = "No products found.",
                    onRefresh = { onRetry() }
                )

                else -> Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(scrollState)
                ) {
                    products!!.forEach { product ->
                        AdminProductListItem(
                            navController = navController,
                            product = product,
                            onEditClick = {
                                navController.navigate("AdminAddEditProductScreen/${product.productId}")
                            },
                            onDeleteClick = {
                                productToDelete = product
                            }
                        )
                    }
                }
            }
        }

        // Delete confirmation dialog
        productToDelete?.let { product ->
            AlertDialog(
                onDismissRequest = { productToDelete = null },
                title = { Text("Delete Product") },
                text = { Text("Are you sure you want to delete '${product.productName}'?") },
                confirmButton = {
                    TextButton(
                        onClick = {
                            val targetId = product.productId
                            productToDelete = null
                            scope.launch {
                                try {
                                    val success = deleteProduct(
                                        supabaseUrl = supabaseUrl,
                                        supabaseKey = supabaseKey,
                                        productId = targetId
                                    )
                                    if (success) {
                                        Toast.makeText(context, "Product deleted successfully", Toast.LENGTH_SHORT).show()
                                        onRetry()
                                    }
                                } catch (e: Exception) {
                                    Toast.makeText(context, "Failed to delete product: ${e.message}", Toast.LENGTH_LONG).show()
                                }
                            }
                        }
                    ) {
                        Text("Delete", color = MaterialTheme.colorScheme.error)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { productToDelete = null }) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
}

@Composable
fun AdminProductListItem(
    navController: NavHostController,
    product: SearchResult,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val swipeToDismissBoxState = rememberSwipeToDismissBoxState()

    SwipeToDismissBox(
        state = swipeToDismissBoxState,
        modifier = Modifier.fillMaxWidth(),
        onDismiss = { dismissValue ->
            if (dismissValue == SwipeToDismissBoxValue.StartToEnd || dismissValue == SwipeToDismissBoxValue.EndToStart) {
                scope.launch {
                    swipeToDismissBoxState.reset()
                }
                onDeleteClick()
            }
        },
        backgroundContent = {
            when (swipeToDismissBoxState.dismissDirection) {
                SwipeToDismissBoxValue.StartToEnd -> SwipeToDismissBoxDelete(
                    productName = product.productName,
                    alignment = Alignment.CenterStart
                )
                SwipeToDismissBoxValue.EndToStart -> SwipeToDismissBoxDelete(
                    productName = product.productName,
                    alignment = Alignment.CenterEnd
                )
                else -> {}
            }
        }
    ) {
        ListItem(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onEditClick),
            leadingContent = {
                Base64ImageViewer(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(shape = MaterialTheme.shapes.medium),
                    imageBytes = product.productImage?.imageBytes,
                    colorFilter = if (isProductOutOfStock(product.quantity)) outOfStockColorFilter() else null,
                    contentScale = ContentScale.Crop
                )
            },
            content = {
                Text(
                    text = product.productName,
                    style = MaterialTheme.typography.titleMedium
                )
            },
            supportingContent = {
                Column {
                    Text(
                        text = if (isProductOutOfStock(product.quantity))
                            "Out of stock"
                        else
                            "Quantity: ${product.quantity}"
                    )
                    Text(
                        text = "Price: ${displayPrice(product.price)}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            },
            trailingContent = {
                Row(
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onEditClick) {
                        Icon(
                            painter = painterResource(R.drawable.outline_edit_24),
                            contentDescription = "Edit ${product.productName}"
                        )
                    }
                    IconButton(onClick = onDeleteClick) {
                        Icon(
                            painter = painterResource(R.drawable.outline_delete_24),
                            contentDescription = "Delete ${product.productName}",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        )
    }
}

@Preview(showBackground = true, name = "Admin Product List Screen - Light Theme")
@Composable
fun Preview_AdminProductListScreen_LightTheme() {
    SingleVendorECommerceSystemTheme {
        AdminProductListScreen(
            navController = rememberNavController()
        )
    }
}

@Preview(showBackground = true, name = "Admin Product List Screen - Dark Theme")
@Composable
fun Preview_AdminProductListScreen_DarkTheme() {
    SingleVendorECommerceSystemTheme(darkTheme = true) {
        AdminProductListScreen(
            navController = rememberNavController()
        )
    }
}
