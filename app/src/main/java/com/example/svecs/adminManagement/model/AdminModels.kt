package com.example.svecs.adminManagement.model

import com.example.svecs.UserRole
import com.example.svecs.customerManagement.customerManagement.model.User
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient

@Serializable
data class Administrator(
    @SerialName("adminId") val adminId: Int = 0,
    @SerialName("created_at") val createdAt: String? = null,
    @SerialName("adminName") val adminName: String = "",
    @SerialName("emailAddress") val emailAddress: String = "",
    @SerialName("telephoneNumber") val telephoneNumber: String = "",
    @SerialName("password") val password: String = "",
    @Transient override val role: UserRole = UserRole.ADMIN
) : User() {
    override val username: String
        get() = emailAddress.substringBefore("@")
}

@Serializable
data class SummaryReport(
    @SerialName("reportId") val reportId: String = "",
    @SerialName("generatedDate") val generatedDate: String = "",
    @SerialName("dateRange") val dateRange: String = "",
    @SerialName("totalRevenue") val totalRevenue: Double = 0.0,
    @SerialName("totalOrders") val totalOrders: Int = 0,
    @SerialName("pendingOrders") val pendingOrders: Int = 0,
    @SerialName("totalCustomers") val totalCustomers: Int = 0
)
