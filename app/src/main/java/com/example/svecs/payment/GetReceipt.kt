package com.example.svecs.payment

import android.util.Log
import com.example.svecs.order.logic.fetchOrdersByCustomerId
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

suspend fun getReceiptsByCustomerId(
    supabaseUrl: String,
    supabaseKey: String,
    customerId: Int
) : List<Receipt> {
    if (customerId <= 0) return emptyList()

    return withContext(Dispatchers.IO) {
        try {
            val orders = fetchOrdersByCustomerId(supabaseUrl, supabaseKey, customerId)
            val orderIds = orders?.map { it.orderId } ?: emptyList()
            if (orderIds.isEmpty()) return@withContext emptyList()

            val supabase = createSupabaseClient(
                supabaseUrl = supabaseUrl,
                supabaseKey = supabaseKey
            ) {
                install(Postgrest)
            }

            supabase.from("Receipt")
                .select(columns = Columns.ALL) {
                    filter {
                        isIn("orderId", orderIds)
                    }
                    order(column = "receiptId", order = io.github.jan.supabase.postgrest.query.Order.DESCENDING)
                }
                .decodeList<Receipt>()
        } catch (e: Exception) {
            Log.e("SUPABASE_ERROR", "Failed to fetch receipts for customer $customerId: ${e.message}", e)
            emptyList()
        }
    }
}

suspend fun getReceiptByReceiptId(
    supabaseUrl: String,
    supabaseKey: String,
    receiptId: Int
) : Receipt? {
    if (receiptId <= 0) return null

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
                    filter {
                        eq("receiptId", receiptId)
                    }
                }
                .decodeSingleOrNull<Receipt>()
        } catch (e: Exception) {
            Log.e("SUPABASE_ERROR", "Failed to fetch receipt $receiptId: ${e.message}", e)
            null
        }
    }
}

suspend fun getReceiptByOrderId(
    supabaseUrl: String,
    supabaseKey: String,
    orderId: Int
) : Receipt? {
    if (orderId <= 0) return null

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
                    filter {
                        eq("orderId", orderId)
                    }
                }
                .decodeSingleOrNull<Receipt>()
        } catch (e: Exception) {
            Log.e("SUPABASE_ERROR", "Failed to fetch receipt for order $orderId: ${e.message}", e)
            null
        }
    }
}

suspend fun updateReceiptCustomerRemark(
    supabaseUrl: String,
    supabaseKey: String,
    receiptId: Int,
    remark: String
): Boolean {
    if (receiptId <= 0) return false

    val supabase = createSupabaseClient(
        supabaseUrl = supabaseUrl,
        supabaseKey = supabaseKey
    ) {
        install(Postgrest)
    }

    return withContext(Dispatchers.IO) {
        try {
            supabase.from("Receipt")
                .update({
                    set("customerRemarks", remark)
                }) {
                    filter {
                        eq("receiptId", receiptId)
                    }
                }
            true
        } catch (e: Exception) {
            Log.e("SUPABASE_ERROR", "Failed to update remark for receipt $receiptId: ${e.message}", e)
            false
        }
    }
}
