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
    val customerRemarks: String? = null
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
            val currentDate = java.time.LocalDate.now().toString()
            val receiptPayload = InsertReceiptPayload(
                orderId = newOrderId,
                subtotal = subtotal,
                salesServiceTax = sst,
                grandTotal = grandTotal,
                paymentDateTime = currentDate,
                paymentStatus = "Paid"
            )
            supabase.from("Receipt").insert(receiptPayload)

            // 4. Reduce product stock for each ordered item
            shoppingCarts.forEach { item ->
                try {
                    val fetchedProduct = com.example.svecs.product.logic.fetchProduct(
                        supabaseUrl = supabaseUrl,
                        supabaseKey = supabaseKey,
                        productId = item.productId
                    )
                    val currentStock = fetchedProduct?.quantity ?: item.product.quantity
                    val newStock = (currentStock - item.quantity).coerceAtLeast(0)

                    supabase.from("Product").update({
                        set("quantity", newStock)
                    }) {
                        filter {
                            eq("productId", item.productId)
                        }
                    }
                    Log.d("STOCK_UPDATE", "Product #${item.productId} stock updated: $currentStock -> $newStock")
                } catch (e: Exception) {
                    Log.e("STOCK_UPDATE_ERROR", "Failed to update product stock for productId #${item.productId}: ${e.message}", e)
                }
            }

            // 5. Delete items from customer's shopping cart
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
