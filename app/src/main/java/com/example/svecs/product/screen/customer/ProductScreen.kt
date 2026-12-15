package com.example.svecs.product.screen.customer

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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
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
import com.example.svecs.UserRole
import com.example.svecs.navigation.LocalUserRole
import com.example.svecs.category.logic.fetchCategory
import com.example.svecs.category.model.Category
import com.example.svecs.data.ChiliSauceA
import com.example.svecs.error.enumerator.ErrorType
import com.example.svecs.error.screen.ErrorScreen
import com.example.svecs.network.enumerator.NetworkState
import com.example.svecs.network.screen.NetworkOfflineScreen
import com.example.svecs.product.exception.DuplicateDataException
import com.example.svecs.product.logic.fetchProduct
import com.example.svecs.product.logic.isProductOutOfStock
import com.example.svecs.product.model.Product
import com.example.svecs.productReview.EditReviewDialog
import com.example.svecs.productReview.ProductReview
import com.example.svecs.productReview.ProductReviewPopup
import com.example.svecs.productReview.deleteProductReview
import com.example.svecs.productReview.getProductReviewByCustomerAndProduct
import com.example.svecs.productReview.submitProductReview
import com.example.svecs.productReview.updateProductReview
import com.example.svecs.productimage.logic.fetchProductImage
import com.example.svecs.productimage.model.ProductImage
import com.example.svecs.productimage.style.outOfStockColorFilter
import com.example.svecs.promotion.logic.fetchPromotion
import com.example.svecs.promotion.model.Promotion
import com.example.svecs.screen.common.EmptyListScreen
import com.example.svecs.shoppingcart.form.customer.CartQuantityForm
import com.example.svecs.shoppingcart.logic.fetchShoppingCart
import com.example.svecs.shoppingcart.model.ShoppingCart
import com.example.svecs.ui.theme.SingleVendorECommerceSystemTheme
import com.example.svecs.view.Base64ImageViewer
import com.example.svecs.view.ProductBriefDetailsView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun ProductScreen(
    navController: NavHostController,
    productId: Int,  // Always fetch from the database since we don't know when the product's details will be updated.
    customerId : Int,
    preview : Boolean = LocalInspectionMode.current
) {
    // Declares a network request
    val networkRequest = NetworkRequest.Builder()
        .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        .addTransportType(NetworkCapabilities.TRANSPORT_ETHERNET)
        .addTransportType(NetworkCapabilities.TRANSPORT_WIFI)
        .addTransportType(NetworkCapabilities.TRANSPORT_CELLULAR)
        .build()

    // Coroutine scope
    val scope = rememberCoroutineScope()

    // Gets the local context
    val context = LocalContext.current

    // For Supabase
    val supabaseUrl = stringResource(R.string.supabase_db_name)
    val supabaseKey = stringResource(R.string.supabase_db_key)

    // Sets a common Modifier
    val modifier = Modifier
        .fillMaxSize()
        .padding(16.dp)

    // Remembers the scrolling state
    val scrollState = rememberScrollState()

    // For the modal bottom sheet state
    var showBottomSheet by remember {mutableStateOf(false)}
    // For review popup & edit review dialog state
    var showDialog by remember { mutableStateOf(false) }
    var showEditDialog by remember { mutableStateOf(false) }
    var existingUserReview by remember { mutableStateOf<ProductReview?>(null) }
    // Declares and initialises necessary variables
    // Buying this product now?
    // Directly go the payment page
    var buy by remember {mutableStateOf(false)}

    // Declares and initialises necessary variables
    var isLoading by remember {mutableStateOf(false)}
    var connected = rememberSaveable {false}
    var product : Product? = remember {
        if(preview) ChiliSauceA.product else null
    }
    var category : Category? = remember {if(preview) ChiliSauceA.category.category else null}
    var promotion : Promotion? = remember {if(preview) ChiliSauceA.promotion else null}
    var productImage : ProductImage? = remember {if(preview) ChiliSauceA.productImage else null}
    var shoppingCart : ShoppingCart? = remember {null}

    // For errors
    var exception : Exception? = remember {null}
    var errorType : ErrorType? = remember {null}

    // Defines local functions
    suspend fun loadProduct() {
        if(connected) {
            isLoading = true
            try {
                withContext(Dispatchers.Main) {
                    product = fetchProduct(
                        supabaseUrl = supabaseUrl,
                        supabaseKey = supabaseKey,
                        productId = productId
                    )
                }
                // If the product is available
                product?.let {
                    withContext(Dispatchers.Main) {
                        category = fetchCategory(
                            supabaseUrl = supabaseUrl,
                            supabaseKey = supabaseKey,
                            categoryId = it.categoryId
                        )
                        promotion = fetchPromotion(
                            supabaseUrl = supabaseUrl,
                            supabaseKey = supabaseKey,
                            productId = productId
                        )
                        productImage = fetchProductImage(
                            supabaseUrl = supabaseUrl,
                            supabaseKey = supabaseKey,
                            productId = productId
                        )
                        shoppingCart = fetchShoppingCart(
                            supabaseUrl = supabaseUrl,
                            supabaseKey = supabaseKey,
                            productId = productId,
                            customerId = customerId
                        )
                        existingUserReview = getProductReviewByCustomerAndProduct(
                            supabaseUrl = supabaseUrl,
                            supabaseKey = supabaseKey,
                            customerId = customerId,
                            productId = productId
                        )
                    }
                }
                // Clears all the errors
                exception = null
                errorType = null
            } catch (e: DuplicateDataException) {
                // Keeps a record of the error
                exception = e
                errorType = ErrorType.DB_PRIMARY_KEY_NOT_UNIQUE
            } catch (e: Exception) {
                // Keeps a record of the error
                exception = e
                errorType = ErrorType.SUPABASE_ERROR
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

    fun onRetry() {
        scope.launch {
            loadProduct()
        }
    }

    val networkCallback = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) {
            // Network is available for use.
            connected = true
            // Add this 'if' statement to prevent the list from being fetched multiple times
            if(product == null) {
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
    // Graphical user interface (GUI)
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Text("Product")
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
        },
        bottomBar = {
            val userRole = LocalUserRole.current
            BottomAppBar(
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.End
                ) {
                    if (userRole == UserRole.ADMIN) {
                        Button(
                            onClick = {
                                navController.navigate("AdminAddEditProductScreen/$productId")
                            },
                            colors = ButtonDefaults.filledTonalButtonColors()
                        ) {
                            Text("Edit Product")
                        }
                    } else {
                        Button(
                            onClick = {
                                buy = true  // Indicate that the user buys the product directly
                                showBottomSheet = true
                            },
                            colors = ButtonDefaults.filledTonalButtonColors(),
                            enabled = !isLoading && product?.quantity != 0    // Disable the button when the product's details are being fetched.
                        ) {
                            Text("Buy now")
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Button(
                            onClick = {
                                buy = false
                                showBottomSheet = true
                            },
                            // Disables the button if the product is unavailable
                            enabled = !isLoading && product?.quantity != 0
                        ) {
                            Text(if(shoppingCart == null) "Add to cart" else "Change quantity")
                        }
                    }
                }
            }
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
                // Bypass the offline screen if the screen is being previewed on Android Studio
                !connected && !LocalInspectionMode.current ->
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
                product == null || category == null ->
                    // for debugging
                    //Text(productId.toString())
                    EmptyListScreen(
                        modifier = modifier
                            .verticalScroll(scrollState),
                        title = "Product unavailable.",
                        subtitle ="Do refresh to see if it is available now.",
                        onRefresh = {onRetry()}
                    )
                else ->
                    Column(
                        modifier = Modifier
                            .verticalScroll(scrollState)
                    ) {
                        Column(
                            modifier = modifier
                        ) {
                            Base64ImageViewer(
                                modifier = Modifier
                                    .clip(MaterialTheme.shapes.extraLarge),
                                imageBytes = productImage?.imageBytes,
                                colorFilter = if(isProductOutOfStock(product!!.quantity))
                                    outOfStockColorFilter() else
                                        null
                            )

                            Spacer(
                                modifier = Modifier
                                    .height(16.dp)
                                    .fillMaxWidth()
                            )

                            ProductBriefDetailsView(
                                productName = product!!.productName,
                                categoryName = category!!.categoryName,
                                quantity = product!!.quantity,
                                price = product!!.price,
                                promotion = promotion
                            )
                        }

                        Column(
                            modifier = modifier
                        ) {
                            Text(
                                text = "Description",
                                fontSize = MaterialTheme.typography.titleLarge.fontSize
                            )

                            Spacer(
                                modifier = Modifier
                                    .height(8.dp)
                                    .fillMaxWidth()
                            )

                            Text(
                                text = product?.productDescription ?: "No description available."
                            )
                        }

                        val userRole = LocalUserRole.current

                        if (userRole != UserRole.ADMIN) {
                            Text(
                                modifier = modifier,
                                text = "Decide smarter",
                                fontSize = MaterialTheme.typography.titleLarge.fontSize
                            )
                        }
                        ListItem(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(
                                    enabled = true,
                                    onClick = {
                                        navController.navigate("Reviews?productId=$productId")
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
                                        painter = painterResource(R.drawable.outline_reviews_24),
                                        contentDescription = "See the reviews",
                                        colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.onSecondaryContainer)
                                    )
                                }
                            },
                            content = {
                                Text(
                                    text = "See the reviews"
                                )
                            }
                        )

                        if (userRole != UserRole.ADMIN) {
                            Text(
                                modifier = modifier,
                                text = "Help others decide",
                                fontSize = MaterialTheme.typography.titleLarge.fontSize
                            )
                            ListItem(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable(
                                        enabled = true,
                                        onClick = {
                                            if (existingUserReview != null) {
                                                showEditDialog = true
                                            } else {
                                                showDialog = true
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
                                            painter = painterResource(R.drawable.ic_launcher_write_review_foreground),
                                            contentDescription = if (existingUserReview != null) "Edit your review" else "Leave a review",
                                            colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.onSecondaryContainer)
                                        )
                                    }
                                },
                                content = {
                                    Text(
                                        text = if (existingUserReview != null) "Edit your review" else "Leave a review"
                                    )
                                }
                            )
                        }
                        // The following bottom sheet will be displayed when the user is adding the product to the cart
                        // Put here to avoid other UI elements from recomposing
                        CartQuantityForm(
                            navController = navController,
                            productQuantity = product?.quantity ?: 0,   // Leave zero to avoid UI errors
                            cartQuantity = shoppingCart?.quantity,
                            buy = buy,
                            show = showBottomSheet,
                            productId = productId,
                            customerId = customerId,
                            onDismissSuccess = {
                                showBottomSheet = false
                                onRetry()
                            },
                            onDismissRequest = {
                                showBottomSheet = false
                            }
                        )
                        if (showDialog) {
                            ProductReviewPopup(
                                onDismissRequest = {
                                    showDialog = false
                                },
                                onSubmit = { rating, comment ->
                                    scope.launch {
                                        val currentDate = java.time.LocalDate.now().toString()
                                        val review = ProductReview(
                                            starRating = rating,
                                            reviewDate = currentDate,
                                            comment = comment,
                                            customerId = customerId,
                                            productId = productId
                                        )
                                        val success = submitProductReview(
                                            supabaseUrl = supabaseUrl,
                                            supabaseKey = supabaseKey,
                                            review = review
                                        )
                                        if (success) {
                                            Toast.makeText(context, "Review submitted successfully!", Toast.LENGTH_SHORT).show()
                                            loadProduct()
                                        } else {
                                            Toast.makeText(context, "You have already submitted a review for this product.", Toast.LENGTH_SHORT).show()
                                        }
                                        showDialog = false
                                    }
                                }
                            )
                        }
                        if (showEditDialog && existingUserReview != null) {
                            EditReviewDialog(
                                review = existingUserReview!!,
                                onDismissRequest = { showEditDialog = false },
                                onSave = { rating, comment ->
                                    showEditDialog = false
                                    scope.launch {
                                        val success = updateProductReview(
                                            supabaseUrl = supabaseUrl,
                                            supabaseKey = supabaseKey,
                                            customerId = customerId,
                                            productId = productId,
                                            starRating = rating,
                                            comment = comment
                                        )
                                        if (success) {
                                            Toast.makeText(context, "Review updated!", Toast.LENGTH_SHORT).show()
                                            loadProduct()
                                        } else {
                                            Toast.makeText(context, "Failed to update review.", Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                },
                                onDelete = {
                                    showEditDialog = false
                                    scope.launch {
                                        val success = deleteProductReview(
                                            supabaseUrl = supabaseUrl,
                                            supabaseKey = supabaseKey,
                                            customerId = customerId,
                                            productId = productId
                                        )
                                        if (success) {
                                            Toast.makeText(context, "Review deleted!", Toast.LENGTH_SHORT).show()
                                            loadProduct()
                                        } else {
                                            Toast.makeText(context, "Failed to delete review.", Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                }
                            )
                        }
                    }
            }
        }
    }
}

@Preview(showBackground = true, name = "Product screen - Light theme")
@Composable
fun Preview_ProductScreen_LightTheme() {
    SingleVendorECommerceSystemTheme {
        ProductScreen(
            navController = rememberNavController(),
            productId = 1,
            customerId = 1
        )
    }
}

@Preview(showBackground = true, name = "Product screen - Dark theme")
@Composable
fun Preview_ProductScreen_DarkTheme() {
    SingleVendorECommerceSystemTheme(darkTheme = true) {
        ProductScreen(
            navController = rememberNavController(),
            productId = 1,
            customerId = 1
        )
    }
}