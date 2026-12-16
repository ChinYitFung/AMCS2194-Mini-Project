package com.example.svecs.customerManagement.repository

import com.example.svecs.adminManagement.model.Administrator
import com.example.svecs.customerManagement.model.Order
import com.example.svecs.customerManagement.model.OrderStatus
import com.example.svecs.customerManagement.model.User
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Repository performing database operations for Customer and Admin tables.
 */
class CustomerRepository {

    private val supabase = createSupabaseClient(
        supabaseUrl = "https://bcfuqqptgklyjbmsvuyj.supabase.co",
        supabaseKey = "sb_publishable_Rl-39VgpRvv8yCobcU-mcw_dMN-CkoH"
    ) {
        install(Postgrest)
    }

    private val localOrderTable = mutableListOf<Order>()

    init {
        localOrderTable.add(
            Order(
                orderID = "ORD_101",
                customerID = "1",
                status = OrderStatus.COMPLETED,
                totalAmount = 99.90
            )
        )
    }

    /**
     * Fetch customer record by email
     */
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

    /**
     * Fetch Administrator record by emailAddress or adminName
     */
    suspend fun fetchAdminByEmailOrName(input: String): Administrator? = withContext(Dispatchers.IO) {
        try {
            val trimmedInput = input.trim()
            val listByEmail = supabase.from("Admin").select {
                filter {
                    eq("emailAddress", trimmedInput)
                }
            }.decodeList<Administrator>()

            if (listByEmail.isNotEmpty()) return@withContext listByEmail.first()

            val listByName = supabase.from("Admin").select {
                filter {
                    eq("adminName", trimmedInput)
                }
            }.decodeList<Administrator>()

            listByName.firstOrNull()
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    /**
     * Unified user lookup: Tries searching Customer table first, then Admin table
     */
    suspend fun fetchUserByInput(input: String): User? = withContext(Dispatchers.IO) {
        val customer: User? = fetchCustomerByEmail(input)
        if (customer != null) return@withContext customer

        val admin: User? = fetchAdminByEmailOrName(input)
        if (admin != null) return@withContext admin

        null
    }

    /**
     * Fetch customer record by ID
     */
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

    /**
     * Insert new customer record
     */
    suspend fun insertCustomerRecord(customer: User.Customer): Boolean = withContext(Dispatchers.IO) {
        try {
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

    /**
     * Update customer record
     */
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

    /**
     * Fetch order from Order table where customerID matches
     */
    fun fetchOrdersByCustomerID(customerID: String): List<Order> {
        return localOrderTable.filter { it.customerID == customerID }
    }

    /**
     * Check if customer has active orders (Pending, Preparing, On the way)
     */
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

    /**
     * Delete customer record from Customer table
     */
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

    suspend fun updateCustomerPasswordByEmail(email: String, newHashedPassword: String): Boolean = withContext(Dispatchers.IO) {
        try {
            supabase.from("Customer").update(
                mapOf(
                    "password" to newHashedPassword
                )
            ) {
                filter {
                    eq("emailAddress", email.trim())
                }
            }
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
}
