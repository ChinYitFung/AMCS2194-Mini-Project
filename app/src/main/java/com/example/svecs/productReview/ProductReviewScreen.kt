package com.example.svecs.productReview

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.svecs.R
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductReviewScreen(
    navController: NavHostController,
    productId: Int = 0,
    customerId: Int = 0
) {
    val supabaseUrl = stringResource(R.string.supabase_db_name)
    val supabaseKey = stringResource(R.string.supabase_db_key)

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var productReviews by remember { mutableStateOf<List<ProductReview>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var editingReview by remember { mutableStateOf<ProductReview?>(null) }

    fun reloadReviews() {
        scope.launch {
            isLoading = true
            productReviews = when {
                productId > 0 -> getProductReviewsByProductId(supabaseUrl, supabaseKey, productId)
                customerId > 0 -> getProductReviewsByCustomerId(supabaseUrl, supabaseKey, customerId)
                else -> getProductReviews(supabaseUrl, supabaseKey)
            }
            isLoading = false
        }
    }

    LaunchedEffect(productId, customerId) {
        reloadReviews()
    }

    if (isLoading) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
    } else {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = when {
                                customerId > 0 -> "My Review History"
                                productId > 0 -> "Product Reviews"
                                else -> "Product Reviews"
                            },
                            fontWeight = FontWeight.Bold
                        )
                    },
                    navigationIcon = {
                        IconButton(
                            onClick = { navController.popBackStack() }
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back"
                            )
                        }
                    }
                )
            },
        ) { innerPadding ->
            ProductReviewList(
                reviews = productReviews,
                modifier = Modifier.padding(innerPadding),
                onItemClick = if (customerId > 0) { review ->
                    editingReview = review
                } else null
            )
        }
    }

    editingReview?.let { review ->
        EditReviewDialog(
            review = review,
            onDismissRequest = { editingReview = null },
            onSave = { rating, comment ->
                editingReview = null
                val cId = review.customerId ?: customerId
                val pId = review.productId ?: review.product?.productId ?: 0
                if (cId > 0 && pId > 0) {
                    scope.launch {
                        val success = updateProductReview(
                            supabaseUrl = supabaseUrl,
                            supabaseKey = supabaseKey,
                            customerId = cId,
                            productId = pId,
                            starRating = rating,
                            comment = comment
                        )
                        if (success) {
                            Toast.makeText(context, "Review updated!", Toast.LENGTH_SHORT).show()
                            reloadReviews()
                        } else {
                            Toast.makeText(context, "Failed to update review.", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            },
            onDelete = {
                editingReview = null
                val cId = review.customerId ?: customerId
                val pId = review.productId ?: review.product?.productId ?: 0
                if (cId > 0 && pId > 0) {
                    scope.launch {
                        val success = deleteProductReview(
                            supabaseUrl = supabaseUrl,
                            supabaseKey = supabaseKey,
                            customerId = cId,
                            productId = pId
                        )
                        if (success) {
                            Toast.makeText(context, "Review deleted!", Toast.LENGTH_SHORT).show()
                            reloadReviews()
                        } else {
                            Toast.makeText(context, "Failed to delete review.", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            }
        )
    }
}

@Composable
fun ProductReviewList(
    reviews: List<ProductReview>,
    modifier: Modifier = Modifier,
    onItemClick: ((ProductReview) -> Unit)? = null
) {
    if (reviews.isEmpty()) {
        Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "No reviews found.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    } else {
        LazyColumn(
            modifier = modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(reviews) { review ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(enabled = onItemClick != null) {
                            onItemClick?.invoke(review)
                        },
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        review.product?.productName?.let { pName ->
                            Text(
                                text = "Product: $pName",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = review.customer?.customerName ?: "Anonymous Customer",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = review.reviewDate.take(10),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = "★".repeat(review.starRating.coerceIn(0, 5)) + "☆".repeat(5 - review.starRating.coerceIn(0, 5)),
                            color = Color(0xFFFFC107),
                            fontSize = 16.sp
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = review.comment,
                            style = MaterialTheme.typography.bodyMedium
                        )

                        if (onItemClick != null) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Tap to edit or delete",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.outline
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EditReviewDialog(
    review: ProductReview,
    onDismissRequest: () -> Unit,
    onSave: (rating: Int, comment: String) -> Unit,
    onDelete: () -> Unit
) {
    var rating by remember { mutableIntStateOf(review.starRating) }
    var comment by remember { mutableStateOf(review.comment) }

    AlertDialog(
        onDismissRequest = onDismissRequest,
        title = {
            Text(
                text = "Edit Review",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                review.product?.productName?.let { pName ->
                    Text(
                        text = "Product: $pName",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }

                Text(
                    text = "Rating",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    for (i in 1..5) {
                        val isSelected = i <= rating
                        Text(
                            text = if (isSelected) "★" else "☆",
                            fontSize = 28.sp,
                            color = if (isSelected) Color(0xFFFFC107) else MaterialTheme.colorScheme.outline,
                            modifier = Modifier.clickable { rating = i }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = comment,
                    onValueChange = { comment = it },
                    label = { Text("Comment") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3,
                    maxLines = 5
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(rating, comment) }
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(
                    onClick = onDelete,
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Delete")
                }
                TextButton(onClick = onDismissRequest) {
                    Text("Cancel")
                }
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview(showBackground = true)
@Composable fun PRS_Preview() {
    val sampleReviews = listOf(
        ProductReview(starRating = 5, reviewDate = "2026-03-31", comment = "Spicy and delicious!"),
        ProductReview(starRating = 4, reviewDate = "2026-03-30", comment = "Good quality sauce.")
    )
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Product Reviews", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = {}) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        ProductReviewList(sampleReviews, Modifier.padding(innerPadding))
    }
}
