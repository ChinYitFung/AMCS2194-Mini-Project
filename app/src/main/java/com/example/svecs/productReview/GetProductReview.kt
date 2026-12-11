package com.example.svecs.productReview

import android.util.Log
import com.example.svecs.payment.model.Receipt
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
                .select(columns = Columns.raw(""", Customer(), Product(*)"""))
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
                .select(columns = Columns.raw(""", Customer(), Product(*)""")) {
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
