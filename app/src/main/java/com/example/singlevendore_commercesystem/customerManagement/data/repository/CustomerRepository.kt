package com.example.singlevendore_commercesystem.customerManagement.data.repository

import com.example.singlevendore_commercesystem.customerManagement.data.model.Customer
import com.example.singlevendore_commercesystem.customerManagement.data.model.Order
import com.example.singlevendore_commercesystem.customerManagement.data.model.OrderStatus
import com.example.singlevendore_commercesystem.util.PasswordUtils

/**
 * Repository performing database statements on Customer table and Order table
 * as specified in the Flowchart.
 */
class CustomerRepository {

    // Simulated Customer Table
    private val customerTable = mutableListOf<Customer>()

    // Simulated Order Table
    private val orderTable = mutableListOf<Order>()

    init {
        // Mock data for initial testing
        val mockCustomer = Customer(
            customerID = "CUST_001",
            name = "John Doe",
            email = "john@example.com",
            phoneNumber = "012-3456789",
            address = "123 Main Street, Kuala Lumpur",
            passwordHash = PasswordUtils.hashPassword("password123")
        )
        customerTable.add(mockCustomer)

        // Mock orders for test
        orderTable.add(
            Order(
                orderID = "ORD_101",
                customerID = "CUST_001",
                status = OrderStatus.COMPLETED,
                totalAmount = 99.90
            )
        )
    }

    /**
     * Flowchart: Fetch customer from Customer table where email = email
     */
    fun fetchCustomerByEmail(email: String): Customer? {
        return customerTable.find { it.email.equals(email, ignoreCase = true) }
    }

    /**
     * Flowchart: Fetch customer from Customer table where customerID = customerID
     */
    fun fetchCustomerByID(customerID: String): Customer? {
        return customerTable.find { it.customerID == customerID }
    }

    /**
     * Flowchart: Insert new customer record into Customer table
     */
    fun insertCustomerRecord(customer: Customer): Boolean {
        if (fetchCustomerByEmail(customer.email) != null) {
            return false // Email already exists
        }
        return customerTable.add(customer)
    }

    /**
     * Flowchart: Update customer record in Customer table
     */
    fun updateCustomerRecord(updatedCustomer: Customer): Boolean {
        val index = customerTable.indexOfFirst { it.customerID == updatedCustomer.customerID }
        if (index != -1) {
            customerTable[index] = updatedCustomer
            return true
        }
        return false
    }

    /**
     * Flowchart: Fetch order from Order table where customerID = customerID
     */
    fun fetchOrdersByCustomerID(customerID: String): List<Order> {
        return orderTable.filter { it.customerID == customerID }
    }

    /**
     * Flowchart: Any order with status Pending, Preparing or On the way?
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
        orderTable.add(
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
        orderTable.removeIf { 
            it.customerID == customerID && it.status in setOf(OrderStatus.PENDING, OrderStatus.PREPARING, OrderStatus.ON_THE_WAY) 
        }
    }

    /**
     * Flowchart: Delete customer record from Customer table
     */
    fun deleteCustomerRecord(customerID: String): Boolean {
        // Enforce business constraint from flowchart
        if (hasActiveOrders(customerID)) {
            return false
        }
        return customerTable.removeIf { it.customerID == customerID }
    }
}
