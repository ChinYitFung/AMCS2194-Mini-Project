package com.example.svecs.payment

import android.util.Log
import com.example.svecs.payment.model.Receipt
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Columns
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

suspend fun getReceipts(
    supabaseUrl: String,
    supabaseKey: String,
//    receiptId: Int
) : List<Receipt> {
    val supabase = createSupabaseClient(
        supabaseUrl = supabaseUrl,
        supabaseKey = supabaseKey
    ) {
        install(Postgrest)
    }

    return withContext(Dispatchers.IO) {
        try {
            supabase.from("Receipt")
                .select(columns = Columns.ALL) {
                    order(column = "receiptId", order = io.github.jan.supabase.postgrest.query.Order.DESCENDING)
                }
                .decodeList<Receipt>()
        } catch (e: Exception) {
            Log.e("SUPABASE_ERROR", "Failed to fetch receipts: ${e.message}", e)
            emptyList()
        }
    }
}
