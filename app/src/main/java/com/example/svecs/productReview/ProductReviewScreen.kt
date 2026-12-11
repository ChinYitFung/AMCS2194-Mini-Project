package com.example.svecs.productReview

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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.svecs.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductReviewScreen(
    navController: NavHostController,
    customerId: Int = 0
) {
    val supabaseUrl = stringResource(R.string.supabase_db_name)
    val supabaseKey = stringResource(R.string.supabase_db_key)

    var productReviews by remember { mutableStateOf<List<ProductReview>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(customerId) {
        productReviews = if (customerId > 0) {
            getProductReviewsByCustomerId(supabaseUrl, supabaseKey, customerId)
        } else {
            getProductReviews(supabaseUrl, supabaseKey)
        }
        isLoading = false
    }

    if (isLoading) {
        Box(modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
    } else {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(if (customerId > 0) "My Review History" else "Product Reviews", fontWeight = FontWeight.Bold) },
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
            ProductReviewList(productReviews, Modifier.padding(innerPadding))
        }
    }
}

@Composable
fun ProductReviewList(reviews: List<ProductReview>, modifier: Modifier = Modifier) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(reviews) { review ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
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
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview(showBackground = true)
@Composable fun PRS_Preview() {
    val sampleReviews = listOf(
        ProductReview(starRating = 5, reviewDate = "2026-03-31", comment = "Spicy and delicious!"),
        ProductReview(starRating = 4, reviewDate = "2026-03-30",
            comment = "Good quality sauce. Not only was it delicious, the texture and viscosity were impressive. The moment that first drop hits your tongue, everything else in the room fades into the background. It isn’t just a condiment; it is liquid velvet, striking the exact, elusive balance between rich umami depth, bright acidity, and a slow, creeping warmth that lingers right at the back of your throat. It clings to every bite like a custom-tailored coat, turning a simple Tuesday night meal into something you’d happily drive across town for. Honestly, whatever you put it on becomes merely a vehicle for getting more of this sauce into your mouth—and you won't even feel guilty about dragging a piece of bread across the plate to wipe up the very last streak."
        ),
        ProductReview(starRating = 5, reviewDate = "2026-03-31", comment = "Spicy and delicious!"),
        ProductReview(starRating = 5, reviewDate = "2026-03-31", comment = "Spicy and delicious!"),
        ProductReview(starRating = 5, reviewDate = "2026-03-31", comment = "Spicy and delicious!"),
        ProductReview(starRating = 5, reviewDate = "2026-03-31", comment = "Spicy and delicious!"),
        ProductReview(starRating = 5, reviewDate = "2026-03-31", comment = "Spicy and delicious!"),
        ProductReview(starRating = 5, reviewDate = "2026-03-31", comment = "Spicy and delicious!"),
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

