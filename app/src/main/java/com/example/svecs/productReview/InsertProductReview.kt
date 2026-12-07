package com.example.svecs.productReview

import android.util.Log
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable

@Serializable
private data class ProductReviewInsertPayload(
    val starRating: Int,
    val reviewDate: String,
    val comment: String,
    val customerId: Int?,
    val productId: Int?,
)

suspend fun submitProductReview(
    supabaseUrl: String,
    supabaseKey: String,
    review: ProductReview,
): Boolean {
    val supabase = createSupabaseClient(
        supabaseUrl = supabaseUrl,
        supabaseKey = supabaseKey
    ) {
        install(Postgrest)
    }

    return withContext(Dispatchers.IO) {
        try {
            val payload = ProductReviewInsertPayload(
                starRating = review.starRating,
                reviewDate = review.reviewDate,
                comment = review.comment,
                customerId = review.customerId,
                productId = review.productId,
            )
            supabase.from("ProductReview").insert(payload)
            Log.d("SUPABASE_SUCCESS", "Review submitted successfully!")
            true
        } catch (e: Exception) {
            Log.e("SUPABASE_ERROR", "Failed to submit review: ${e.message}", e)
            false
        }
    }
}