package com.example.svecs.orderdetail.logic

import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Columns
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

suspend fun fetchOrderDetailsByOrderId(
    supabaseUrl : String,
    supabaseKey : String,
    orderId: Int,
) : List<OrderDetailItem>? {
    // Initialises the 'Supabase' client with the 'supabaseUrl' and 'supabaseKey' from 'tokens.xml'
    val supabase = createSupabaseClient(
        supabaseUrl = supabaseUrl,
        supabaseKey = supabaseKey
    ) {
        install(Postgrest)
    }

    // Declares and initialises variable(s)
    var orderDetails : List<OrderDetailItem>? = null

    // Retrieves a list of orders from the cloud database as a background thread
    withContext(Dispatchers.IO) {
        // Add try...catch block to avoid crashes
        try {
            orderDetails = supabase.from("OrderDetail")
                .select(columns = Columns.raw(
                    """
                        orderId,
                        productId,
                        quantity,
                        price,
                        discountPercentage,
                        Product(
                            productName,
                            ProductImage(
                                productId,
                                imageBytes
                            )
                        )
                    """.trimIndent()
                )) {
                    filter {
                        eq("orderId", orderId)
                    }
                }
                .decodeList<OrderDetailItem>()
        } catch (e: Exception) {
            throw e
        }
    }

    // Returns the list of orders to the calling function
    return orderDetails
}