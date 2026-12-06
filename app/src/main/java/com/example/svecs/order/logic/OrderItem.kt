package com.example.svecs.order.logic

import com.example.svecs.orderdetail.logic.OrderDetailItem
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class OrderItem(
    // For 'Order' class
    val orderId: Int,
    // For customer
    val customerId : Int,
    val customerName : String,
    val customerAddress : String,
    val telephoneNum : String,
    val emailAddress : String,
    val orderStatus : String,
    @SerialName("OrderDetail")
    val orderDetail: OrderDetailItem
) {

}
