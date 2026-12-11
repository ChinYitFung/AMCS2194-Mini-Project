package com.example.svecs.category.screen.admin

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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import com.example.svecs.category.logic.deleteCategory
import com.example.svecs.category.logic.fetchCategories
import com.example.svecs.category.model.Category
import com.example.svecs.data.SampleList
import com.example.svecs.error.enumerator.ErrorType
import com.example.svecs.error.screen.ErrorScreen
import com.example.svecs.navigation.AppBottomBar
import com.example.svecs.navigation.NavigationBarItem
import com.example.svecs.network.enumerator.NetworkState
import com.example.svecs.network.screen.NetworkOfflineScreen
import com.example.svecs.screen.common.EmptyListScreen
import com.example.svecs.screen.common.LoadingScreen
import com.example.svecs.shoppingcart.screen.customer.SwipeToDismissBoxDelete
import com.example.svecs.ui.theme.SingleVendorECommerceSystemTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun AdminCategoryListScreen(
    navController: NavHostController,
    preview: Boolean = LocalInspectionMode.current
) {
    val networkRequest = NetworkRequest.Builder()
        .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        .addTransportType(NetworkCapabilities.TRANSPORT_ETHERNET)
        .addTransportType(NetworkCapabilities.TRANSPORT_WIFI)
        .addTransportType(NetworkCapabilities.TRANSPORT_CELLULAR)
        .build()

    val supabaseUrl = stringResource(R.string.supabase_db_name)
    val supabaseKey = stringResource(R.string.supabase_db_key)

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var connected by rememberSaveable { mutableStateOf(preview) }

    val scrollState = rememberScrollState()
    val modifier = Modifier
        .fillMaxSize()
        .padding(8.dp)
        .verticalScroll(scrollState)

    var categories: List<Category>? by remember {
        mutableStateOf(if (preview) SampleList.categories else null)
    }

    var isLoading by remember { mutableStateOf(false) }
    var errorTypeCategories: ErrorType? by remember { mutableStateOf(null) }
    var exceptionCategories: Exception? by remember { mutableStateOf(null) }
    var categoryToDelete: Category? by remember { mutableStateOf(null) }

    suspend fun loadCategories() {
        /*if (connected) {*/
            isLoading = true
            withContext(Dispatchers.Main) {
                try {
                    categories = fetchCategories(
                        supabaseUrl = supabaseUrl,
                        supabaseKey = supabaseKey
                    )
                    errorTypeCategories = null
                    exceptionCategories = null
                } catch (e: Exception) {
                    exceptionCategories = e
                    errorTypeCategories = ErrorType.SUPABASE_ERROR
                }
            }
            isLoading = false
        /*} else {
            Toast.makeText(context, "But, you're offline...", Toast.LENGTH_SHORT).show()
        }*/
    }

    fun onRetry() {
        scope.launch {
            loadCategories()
        }
    }

    val networkCallback = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) {
            connected = true
            if (categories == null) {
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
                title = { Text("Categories") },
                navigationIcon = {
                    IconButton(
                        onClick = { navController.popBackStack() }
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.outline_arrow_back_24),
                            contentDescription = "Go back"
                        )
                    }
                }
            )
        },
        bottomBar = {
            AppBottomBar(
                navController = navController,
                selectedDestination = NavigationBarItem.ADMINCATEGORYLISTSCREEN
            )
        },
        floatingActionButton = {
            if (!isLoading && (connected || categories != null)) {
                FloatingActionButton(
                    onClick = {
                        navController.navigate("AdminAddEditCategoryScreen/0")
                    }
                ) {
                    Icon(
                        painter = painterResource(R.drawable.outline_add_24),
                        contentDescription = "Add new category"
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

                !connected && categories == null -> NetworkOfflineScreen(
                    networkState = NetworkState.OFFLINE,
                    onRetry = { onRetry() },
                    modifier = modifier
                )

                exceptionCategories != null -> ErrorScreen(
                    modifier = modifier,
                    exception = exceptionCategories!!,
                    errorType = errorTypeCategories!!,
                    onRetry = { onRetry() }
                )

                categories.isNullOrEmpty() -> EmptyListScreen(
                    modifier = modifier,
                    title = "No categories found.",
                    onRefresh = { onRetry() }
                )

                else -> LazyColumn(
                    modifier = Modifier.fillMaxSize()
                ) {
                    categories?.let { list ->
                        items(list) { category ->
                            CategoryListItem(
                                navController = navController,
                                category = category,
                                onEditClick = {
                                    navController.navigate("AdminAddEditCategoryScreen/${category.categoryId}")
                                },
                                onDeleteClick = {
                                    categoryToDelete = category
                                }
                            )
                        }
                    }
                }
            }
        }

        // Delete Confirmation Dialog
        categoryToDelete?.let { category ->
            AlertDialog(
                onDismissRequest = { categoryToDelete = null },
                title = { Text("Delete Category") },
                text = { Text("Are you sure you want to delete category '${category.categoryName}'?") },
                confirmButton = {
                    TextButton(
                        onClick = {
                            val targetId = category.categoryId
                            categoryToDelete = null
                            scope.launch {
                                try {
                                    val success = deleteCategory(
                                        supabaseUrl = supabaseUrl,
                                        supabaseKey = supabaseKey,
                                        categoryId = targetId
                                    )
                                    if (success) {
                                        Toast.makeText(context, "Category deleted successfully", Toast.LENGTH_SHORT).show()
                                        onRetry()
                                    }
                                } catch (e: Exception) {
                                    Toast.makeText(context, "Failed to delete category: ${e.message}", Toast.LENGTH_LONG).show()
                                }
                            }
                        }
                    ) {
                        Text("Delete", color = MaterialTheme.colorScheme.error)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { categoryToDelete = null }) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
}

@Composable
fun CategoryListItem(
    navController: NavHostController,
    category: Category,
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
                    productName = category.categoryName,
                    alignment = Alignment.CenterStart
                )
                SwipeToDismissBoxValue.EndToStart -> SwipeToDismissBoxDelete(
                    productName = category.categoryName,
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
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(shape = CircleShape)
                        .background(MaterialTheme.colorScheme.secondaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(R.drawable.outline_category_24),
                        contentDescription = "Category ${category.categoryName}",
                        colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.onSecondaryContainer)
                    )
                }
            },
            content = {
                Text(
                    text = category.categoryName,
                    style = MaterialTheme.typography.titleMedium
                )
            },
            supportingContent = {
                Text(text = "Category ID: #${category.categoryId}")
            },
            trailingContent = {
                Row(
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onEditClick) {
                        Icon(
                            painter = painterResource(R.drawable.outline_edit_24),
                            contentDescription = "Edit ${category.categoryName}"
                        )
                    }
                    IconButton(onClick = onDeleteClick) {
                        Icon(
                            painter = painterResource(R.drawable.outline_delete_24),
                            contentDescription = "Delete ${category.categoryName}",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        )
    }
}

@Preview(showBackground = true, name = "Admin Category List Screen - Light Theme")
@Composable
fun Preview_AdminCategoryListScreen_LightTheme() {
    SingleVendorECommerceSystemTheme {
        AdminCategoryListScreen(
            navController = rememberNavController()
        )
    }
}

@Preview(showBackground = true, name = "Admin Category List Screen - Dark Theme")
@Composable
fun Preview_AdminCategoryListScreen_DarkTheme() {
    SingleVendorECommerceSystemTheme(darkTheme = true) {
        AdminCategoryListScreen(
            navController = rememberNavController()
        )
    }
}
