package com.example.svecs.customerManagement.customerManagement.repository

import com.example.svecs.UserRole
import com.example.svecs.customerManagement.customerManagement.model.Order
import com.example.svecs.customerManagement.customerManagement.model.OrderStatus
import com.example.svecs.customerManagement.customerManagement.model.User
import com.example.svecs.util.PasswordUtils
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class CustomerRepository {

    // Supabase Client initialized with tokens from tokens.xml
    private val supabase = createSupabaseClient(
        supabaseUrl = "https://bcfuqqptgklyjbmsvuyj.supabase.co",
        supabaseKey = "sb_publishable_Rl-39VgpRvv8yCobcU-mcw_dMN-CkoH"
    ) {
        install(Postgrest)
    }

    // Local fallback/cache table for orders
    private val localOrderTable = mutableListOf<Order>()

    init {
        // Mock sample completed order for initial test
        localOrderTable.add(
            Order(
                orderID = "ORD_101",
                customerID = "1",
                status = OrderStatus.COMPLETED,
                totalAmount = 99.90
            )
        )
    }

    suspend fun fetchCustomerByEmail(email: String): User.Customer? = withContext(Dispatchers.IO) {
        try {
            val list = supabase.from("Customer").select {
                filter {
                    eq("emailAddress", email.trim())
                }
            }.decodeList<User.Customer>()
            list.firstOrNull()
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    suspend fun fetchCustomerByID(id: Int): User.Customer? = withContext(Dispatchers.IO) {
        try {
            val list = supabase.from("Customer").select {
                filter {
                    eq("customerId", id)
                }
            }.decodeList<User.Customer>()
            list.firstOrNull()
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    suspend fun insertCustomerRecord(customer: User.Customer): Boolean = withContext(Dispatchers.IO) {
        try {
            // Check if email already exists in Supabase
            if (fetchCustomerByEmail(customer.emailAddress) != null) {
                return@withContext false
            }
            supabase.from("Customer").insert(customer)
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    suspend fun updateCustomerRecord(updatedCustomer: User.Customer): Boolean = withContext(Dispatchers.IO) {
        try {
            supabase.from("Customer").update(
                mapOf(
                    "customerName" to updatedCustomer.customerName,
                    "telephoneNumber" to updatedCustomer.telephoneNumber,
                    "customerAddress" to updatedCustomer.customerAddress,
                    "password" to updatedCustomer.password
                )
            ) {
                filter {
                    eq("customerId", updatedCustomer.customerId)
                }
            }
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    fun fetchOrdersByCustomerID(customerID: String): List<Order> {
        return localOrderTable.filter { it.customerID == customerID }
    }

    fun hasActiveOrders(customerID: String): Boolean {
        val activeStatuses = setOf(
            OrderStatus.PENDING,
            OrderStatus.PREPARING,
            OrderStatus.ON_THE_WAY
        )
        val customerOrders = fetchOrdersByCustomerID(customerID)
        return customerOrders.any { it.status in activeStatuses }
    }

    /**
     * Helper function to add a sample active order for testing delete restriction
     */
    fun addSampleActiveOrder(customerID: String, status: OrderStatus = OrderStatus.PENDING) {
        localOrderTable.add(
            Order(
                orderID = "ORD_${System.currentTimeMillis()}",
                customerID = customerID,
                status = status,
                totalAmount = 150.00
            )
        )
    }

    /**
     * Helper function to clear active orders for testing allowed deletion
     */
    fun clearActiveOrders(customerID: String) {
        localOrderTable.removeIf { 
            it.customerID == customerID && it.status in setOf(OrderStatus.PENDING, OrderStatus.PREPARING, OrderStatus.ON_THE_WAY)
        }
    }

    suspend fun deleteCustomerRecord(customerID: Int): Boolean = withContext(Dispatchers.IO) {
        try {
            if (hasActiveOrders(customerID.toString())) {
                return@withContext false
            }
            supabase.from("Customer").delete {
                filter {
                    eq("customerId", customerID)
                }
            }
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
}
