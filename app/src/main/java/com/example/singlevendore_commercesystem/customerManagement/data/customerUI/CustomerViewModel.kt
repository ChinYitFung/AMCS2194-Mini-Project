package com.example.singlevendore_commercesystem.customerManagement.data.customerUI

import android.util.Patterns
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.singlevendore_commercesystem.customerManagement.data.model.Customer
import com.example.singlevendore_commercesystem.customerManagement.data.model.OrderStatus
import com.example.singlevendore_commercesystem.customerManagement.data.repository.CustomerRepository
import com.example.singlevendore_commercesystem.util.PasswordUtils

/**
 * ViewModel managing the Customer Module logic matching the Flowcharts and SignIn authentication.
 */
class CustomerViewModel(
    val repository: CustomerRepository = CustomerRepository()
) : ViewModel() {

    // Current logged in customer profile
    var currentCustomer by mutableStateOf<Customer?>(null)
        private set

    var isLoggedIn by mutableStateOf(false)
        private set

    // UI state messages directly matching flowchart decision outputs
    var errorMessage by mutableStateOf<String?>(null)
    var successMessage by mutableStateOf<String?>(null)

    // Delete confirmation dialog state
    var showDeleteConfirmationDialog by mutableStateOf(false)

    fun clearMessages() {
        errorMessage = null
        successMessage = null
    }

    /**
     * Sign In logic: Verifies email & hashed password
     */
    fun signIn(
        email: String,
        password: String,
        onSuccess: () -> Unit
    ) {
        clearMessages()

        if (email.isBlank() || password.isBlank()) {
            errorMessage = "Please enter email and password"
            return
        }

        // Fetch customer record by email
        val customer = repository.fetchCustomerByEmail(email)

        if (customer != null && PasswordUtils.hashPassword(password) == customer.passwordHash) {
            currentCustomer = customer
            isLoggedIn = true
            successMessage = "Signed in successfully"
            onSuccess()
        } else {
            errorMessage = "Invalid email or password"
        }
    }

    /**
     * Sign Out logic
     */
    fun signOut() {
        currentCustomer = null
        isLoggedIn = false
        clearMessages()
    }

    fun registerAccount(
        name: String,
        email: String,
        phoneNumber: String,
        address: String,
        password: String,
        onSuccess: () -> Unit
    ) {
        clearMessages()

        // Decision Box 1: Input valid and complete?
        if (name.isBlank() || email.isBlank() || phoneNumber.isBlank() || address.isBlank() || password.isBlank() ||
            !Patterns.EMAIL_ADDRESS.matcher(email).matches()
        ) {
            // Flowchart Output: Display ERROR message
            errorMessage = "Input invalid or incomplete"
            return
        }

        // Database Step: Fetch customer from Customer table where email = email
        val existingCustomer = repository.fetchCustomerByEmail(email)

        // Decision Box 2: email already exists?
        if (existingCustomer != null) {
            // Flowchart Output: Display "Email already registered" message
            errorMessage = "Email already registered"
            return
        }

        // Process Box: Hash password
        val hashedPassword = PasswordUtils.hashPassword(password)

        val newCustomer = Customer(
            customerID = "CUST_${System.currentTimeMillis()}",
            name = name,
            email = email,
            phoneNumber = phoneNumber,
            address = address,
            passwordHash = hashedPassword
        )

        // Database Step: Insert new customer record into Customer table
        val inserted = repository.insertCustomerRecord(newCustomer)
        if (inserted) {
            currentCustomer = newCustomer
            isLoggedIn = true
            // Flowchart Output: Display registration successful message
            successMessage = "Registration successful"
            onSuccess()
        } else {
            errorMessage = "Input invalid or incomplete"
        }
    }

    /**
     * Flowchart: View and Update Profile -> Update section
     */
    fun updateProfile(
        name: String,
        phoneNumber: String,
        address: String,
        newPassword: String?,
        onSuccess: () -> Unit
    ) {
        clearMessages()

        val customer = currentCustomer ?: run {
            errorMessage = "Customer profile not found"
            return
        }

        // Decision Box: Input valid and complete?
        if (name.isBlank() || phoneNumber.isBlank() || address.isBlank()) {
            // Flowchart Output: Display ERROR message
            errorMessage = "Input invalid or incomplete"
            return
        }

        // Process Box: Hash password (if password is changed)
        val updatedPasswordHash = if (!newPassword.isNullOrBlank()) {
            PasswordUtils.hashPassword(newPassword)
        } else {
            customer.passwordHash
        }

        val updatedCustomer = customer.copy(
            name = name,
            phoneNumber = phoneNumber,
            address = address,
            passwordHash = updatedPasswordHash
        )

        // Database Step: Update customer record in Customer table
        val updated = repository.updateCustomerRecord(updatedCustomer)
        if (updated) {
            currentCustomer = updatedCustomer
            // Flowchart Output: Display profile updated successful message
            successMessage = "Profile updated successful"
            onSuccess()
        } else {
            errorMessage = "Input invalid or incomplete"
        }
    }

    /**
     * Flowchart: Delete Account
     */
    fun requestDeleteAccount() {
        clearMessages()

        val customer = currentCustomer ?: return

        // Database Step: Fetch order from Order table where customerID = customerID
        // Decision Box: Any order with status Pending, Preparing or On the way?
        if (repository.hasActiveOrders(customer.customerID)) {
            // Flowchart Output: Display "Account cannot be deleted" message
            errorMessage = "Account cannot be deleted (active orders in Pending, Preparing, or On the way)"
            return
        }

        // Flowchart: Display delete confirmation
        showDeleteConfirmationDialog = true
    }

    /**
     * Flowchart: Customer confirms deletion? -> Yes -> Delete record
     */
    fun confirmDeleteAccount(onDeleted: () -> Unit) {
        showDeleteConfirmationDialog = false
        val customer = currentCustomer ?: return

        // Database Step: Delete customer record from Customer table
        val deleted = repository.deleteCustomerRecord(customer.customerID)
        if (deleted) {
            currentCustomer = null
            isLoggedIn = false
            // Flowchart Output: Display customer record deleted successful message
            successMessage = "Customer record deleted successful"
            onDeleted()
        } else {
            errorMessage = "Account cannot be deleted"
        }
    }

    fun dismissDeleteConfirmation() {
        showDeleteConfirmationDialog = false
    }

    // Helper functions to toggle active orders state for testing the flowchart logic on UI
    fun toggleMockActiveOrder(hasActive: Boolean) {
        val customer = currentCustomer ?: return
        if (hasActive) {
            repository.addSampleActiveOrder(customer.customerID, OrderStatus.PENDING)
        } else {
            repository.clearActiveOrders(customer.customerID)
        }
    }
}
