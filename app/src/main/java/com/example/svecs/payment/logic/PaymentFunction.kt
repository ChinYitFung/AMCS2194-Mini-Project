package com.example.svecs.payment.logic

import android.util.Log
import com.example.svecs.order.model.Order
import com.example.svecs.shoppingcart.logic.DeliveryDetail
import com.example.svecs.shoppingcart.logic.ShoppingCartItem
import com.example.svecs.shoppingcart.logic.deleteShoppingCart
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import java.time.LocalDateTime

@Serializable
private data class InsertOrderPayload(
    val customerId: Int,
    val customerName: String,
    val customerAddress: String,
    val telephoneNum: String,
    val emailAddress: String,
    val orderStatus: String
)

@Serializable
private data class InsertOrderDetailPayload(
    val orderId: Int,
    val productId: Int,
    val quantity: Int,
    val price: Double,
    val discountPercentage: Double? = null
)

@Serializable
private data class InsertReceiptPayload(
    val orderId: Int? = null,
    val subtotal: Double,
    val salesServiceTax: Double,
    val grandTotal: Double,
    val paymentDateTime: String,
    val paymentStatus: String,
    val administratorRemarks: String? = null
)

suspend fun processPaymentAndCreateOrder(
    supabaseUrl: String,
    supabaseKey: String,
    customerId: Int,
    deliveryDetail: DeliveryDetail,
    shoppingCarts: List<ShoppingCartItem>,
    subtotal: Double,
    sst: Double,
    grandTotal: Double
): Boolean {
    val supabase = createSupabaseClient(
        supabaseUrl = supabaseUrl,
        supabaseKey = supabaseKey
    ) {
        install(Postgrest)
    }

    return withContext(Dispatchers.IO) {
        try {
            // 1. Insert Order record into Supabase
            val orderPayload = InsertOrderPayload(
                customerId = customerId,
                customerName = deliveryDetail.customerName,
                customerAddress = deliveryDetail.customerAddress,
                telephoneNum = deliveryDetail.telephoneNumber,
                emailAddress = deliveryDetail.emailAddress,
                orderStatus = "Processing"
            )

            val insertedOrder = supabase.from("Order")
                .insert(orderPayload) {
                    select()
                }
                .decodeSingle<Order>()

            val newOrderId = insertedOrder.orderId

            // 2. Insert OrderDetail items for each product in cart
            shoppingCarts.forEach { item ->
                val detailPayload = InsertOrderDetailPayload(
                    orderId = newOrderId,
                    productId = item.productId,
                    quantity = item.quantity,
                    price = item.product.price,
                    discountPercentage = item.product.promotion?.discountPercentage
                )
                supabase.from("OrderDetail").insert(detailPayload)
            }

            // 3. Insert Receipt record into Supabase
            val currentDateTime = LocalDateTime.now().toString()
            val receiptPayload = InsertReceiptPayload(
                orderId = newOrderId,
                subtotal = subtotal,
                salesServiceTax = sst,
                grandTotal = grandTotal,
                paymentDateTime = currentDateTime,
                paymentStatus = "Paid"
            )
            supabase.from("Receipt").insert(receiptPayload)

            // 4. Delete items from customer's shopping cart
            shoppingCarts.forEach { item ->
                deleteShoppingCart(
                    supabaseUrl = supabaseUrl,
                    supabaseKey = supabaseKey,
                    productId = item.productId,
                    customerId = customerId
                )
            }

            Log.d("PAYMENT_SUCCESS", "Order #$newOrderId and Receipt created successfully!")
            true
        } catch (e: Exception) {
            Log.e("PAYMENT_ERROR", "Failed to process payment: ${e.message}", e)
            false
        }
    }
}
