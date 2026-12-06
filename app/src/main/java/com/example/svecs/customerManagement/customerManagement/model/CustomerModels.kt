package com.example.svecs.customerManagement.customerManagement.model

import com.example.svecs.UserRole
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

enum class OrderStatus(val displayName: String) {
    PENDING("Pending"),
    PREPARING("Preparing"),
    ON_THE_WAY("On the way"),
    COMPLETED("Completed"),
    CANCELLED("Cancelled")
}

@Serializable
sealed class User {
    abstract val username: String
    abstract val role: UserRole

    @Serializable
    data class Customer(
        @SerialName("customerId") val customerId: Int = 0,
        @SerialName("customerName") val customerName: String = "",
        @SerialName("customerAddress") val customerAddress: String = "",
        @SerialName("telephoneNumber") val telephoneNumber: String = "",
        @SerialName("emailAddress") val emailAddress: String = "",
        @SerialName("username") override val username: String = "",
        @SerialName("password") val password: String = "",
        @SerialName("role") override val role: UserRole = UserRole.CUSTOMER
    ) : User()

    @Serializable
    data class Administrator(
        @SerialName("administratorId") val administratorId: Int = 0,
        @SerialName("administratorName") val administratorName: String = "",
        @SerialName("username") override val username: String = "",
        @SerialName("password") val password: String = "",
        @SerialName("role") override val role: UserRole = UserRole.ADMIN
    ) : User()
}

data class Order(
    val orderID: String = "",
    val customerID: String = "",
    val status: OrderStatus = OrderStatus.PENDING,
    val totalAmount: Double = 0.0,
    val orderDate: Long = System.currentTimeMillis()
)
