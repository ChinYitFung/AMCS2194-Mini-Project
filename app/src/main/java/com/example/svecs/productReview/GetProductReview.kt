package com.example.svecs.productReview

import android.util.Log
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Columns
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

suspend fun getProductReviews(
    supabaseUrl: String,
    supabaseKey: String,
) : List<ProductReview> {
    val supabase = createSupabaseClient(
        supabaseUrl = supabaseUrl,
        supabaseKey = supabaseKey
    ) {
        install(Postgrest)
    }

    return withContext(Dispatchers.IO) {
        try {
            supabase.from("ProductReview")
                .select(columns = Columns.raw("*, Customer(*), Product(*)"))
                .decodeList<ProductReview>()
        } catch (e: Exception) {
            Log.e("SUPABASE_ERROR", "Failed to fetch reviews: ${e.message}", e)
            emptyList()
        }
    }
}

suspend fun getProductReviewsByCustomerId(
    supabaseUrl: String,
    supabaseKey: String,
    customerId: Int
) : List<ProductReview> {
    if (customerId <= 0) return emptyList()

    val supabase = createSupabaseClient(
        supabaseUrl = supabaseUrl,
        supabaseKey = supabaseKey
    ) {
        install(Postgrest)
    }

    return withContext(Dispatchers.IO) {
        try {
            supabase.from("ProductReview")
                .select(columns = Columns.raw("*, Customer(*), Product(*)")) {
                    filter {
                        eq("customerId", customerId)
                    }
                }
                .decodeList<ProductReview>()
        } catch (e: Exception) {
            Log.e("SUPABASE_ERROR", "Failed to fetch reviews for customer $customerId: ${e.message}", e)
            emptyList()
        }
    }
}

suspend fun getProductReviewsByProductId(
    supabaseUrl: String,
    supabaseKey: String,
    productId: Int
) : List<ProductReview> {
    if (productId <= 0) return emptyList()

    val supabase = createSupabaseClient(
        supabaseUrl = supabaseUrl,
        supabaseKey = supabaseKey
    ) {
        install(Postgrest)
    }

    return withContext(Dispatchers.IO) {
        try {
            supabase.from("ProductReview")
                .select(columns = Columns.raw("*, Customer(*), Product(*)")) {
                    filter {
                        eq("productId", productId)
                    }
                }
                .decodeList<ProductReview>()
        } catch (e: Exception) {
            Log.e("SUPABASE_ERROR", "Failed to fetch reviews for product $productId: ${e.message}", e)
            emptyList()
        }
    }
}

suspend fun getProductReviewByCustomerAndProduct(
    supabaseUrl: String,
    supabaseKey: String,
    customerId: Int,
    productId: Int
) : ProductReview? {
    if (customerId <= 0 || productId <= 0) return null

    val supabase = createSupabaseClient(
        supabaseUrl = supabaseUrl,
        supabaseKey = supabaseKey
    ) {
        install(Postgrest)
    }

    return withContext(Dispatchers.IO) {
        try {
            val list = supabase.from("ProductReview")
                .select(columns = Columns.raw("*, Customer(*), Product(*)")) {
                    filter {
                        eq("customerId", customerId)
                        eq("productId", productId)
                    }
                }
                .decodeList<ProductReview>()
            list.firstOrNull()
        } catch (e: Exception) {
            Log.e("SUPABASE_ERROR", "Failed to fetch review for customer $customerId and product $productId: ${e.message}", e)
            null
        }
    }
}

suspend fun updateProductReview(
    supabaseUrl: String,
    supabaseKey: String,
    customerId: Int,
    productId: Int,
    starRating: Int,
    comment: String
): Boolean {
    val supabase = createSupabaseClient(
        supabaseUrl = supabaseUrl,
        supabaseKey = supabaseKey
    ) {
        install(Postgrest)
    }

    return withContext(Dispatchers.IO) {
        try {
            val currentDate = java.time.LocalDate.now().toString()
            supabase.from("ProductReview").update({
                set("starRating", starRating)
                set("comment", comment)
                set("reviewDate", currentDate)
            }) {
                filter {
                    eq("customerId", customerId)
                    eq("productId", productId)
                }
            }
            Log.d("SUPABASE_SUCCESS", "Review updated successfully!")
            true
        } catch (e: Exception) {
            Log.e("SUPABASE_ERROR", "Failed to update review: ${e.message}", e)
            false
        }
    }
}

suspend fun deleteProductReview(
    supabaseUrl: String,
    supabaseKey: String,
    customerId: Int,
    productId: Int
): Boolean {
    val supabase = createSupabaseClient(
        supabaseUrl = supabaseUrl,
        supabaseKey = supabaseKey
    ) {
        install(Postgrest)
    }

    return withContext(Dispatchers.IO) {
        try {
            supabase.from("ProductReview").delete {
                filter {
                    eq("customerId", customerId)
                    eq("productId", productId)
                }
            }
            Log.d("SUPABASE_SUCCESS", "Review deleted successfully!")
            true
        } catch (e: Exception) {
            Log.e("SUPABASE_ERROR", "Failed to delete review: ${e.message}", e)
            false
        }
    }
}
