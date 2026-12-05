package com.example.svecs.productReview

import android.util.Log
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

suspend fun submitProductReview(
    supabaseUrl: String,
    supabaseKey: String,
    review: ProductReview
): Boolean {
    val supabase = createSupabaseClient( supabaseUrl = supabaseUrl, supabaseKey = supabaseKey )
    { install(Postgrest) }

    return withContext(Dispatchers.IO) {
        try {
            supabase.from("ProductReview").insert(review)
            Log.d("SUPABASE_SUCCESS", "Review submitted successfully!")
            true
        } catch (e: Exception) {
            Log.e("SUPABASE_ERROR", "Failed to submit review: ${e.message}", e)
            false
        }
    }
}