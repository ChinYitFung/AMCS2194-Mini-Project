package com.example.svecs.customerManagement.model

import com.example.svecs.UserRole
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient

enum class OrderStatus(val displayName: String) {
    PENDING("Pending"),
    PREPARING("Preparing"),
    ON_THE_WAY("On the way"),
    COMPLETED("Completed"),
    CANCELLED("Cancelled")
}

@Serializable
abstract class User {
    abstract val username: String
    abstract val role: UserRole

    @Serializable
    data class Customer(
        @SerialName("customerId") val customerId: Int = 0,
        @SerialName("created_at") val createdAt: String? = null,
        @SerialName("customerName") val customerName: String = "",
        @SerialName("customerAddress") val customerAddress: String = "",
        @SerialName("telephoneNumber") val telephoneNumber: String = "",
        @SerialName("emailAddress") val emailAddress: String = "",
        @SerialName("password") val password: String = "",
        @Transient override val role: UserRole = UserRole.CUSTOMER
    ) : User() {
        override val username: String
            get() = emailAddress.substringBefore("@")
    }
}

data class Order(
    val orderID: String = "",
    val customerID: String = "",
    val status: OrderStatus = OrderStatus.PENDING,
    val totalAmount: Double = 0.0,
    val orderDate: Long = System.currentTimeMillis()
)
