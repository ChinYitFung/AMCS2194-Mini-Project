package com.example.singlevendore_commercesystem.customerManagement.data.model

/**
 * Order status representing the lifecycle of a customer's order.
 * Flowchart Rule: Delete account is NOT allowed if customer has orders in PENDING, PREPARING, or ON_THE_WAY.
 */
enum class OrderStatus(val displayName: String) {
    PENDING("Pending"),
    PREPARING("Preparing"),
    ON_THE_WAY("On the way"),
    COMPLETED("Completed"),
    CANCELLED("Cancelled")
}

/**
 * Customer model corresponding to Customer table in the flowchart.
 */
data class Customer(
    val customerID: String = "",
    val name: String = "",
    val email: String = "",
    val phoneNumber: String = "",
    val address: String = "",
    val passwordHash: String = ""
)

/**
 * Order model corresponding to Order table in the flowchart.
 */
data class Order(
    val orderID: String = "",
    val customerID: String = "",
    val status: OrderStatus = OrderStatus.PENDING,
    val totalAmount: Double = 0.0,
    val orderDate: Long = System.currentTimeMillis()
)
