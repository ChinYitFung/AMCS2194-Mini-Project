package com.example.svecs.customerManagement.customerManagement.customerUI

import android.util.Patterns
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.svecs.UserRole
import com.example.svecs.customerManagement.customerManagement.model.OrderStatus
import com.example.svecs.customerManagement.customerManagement.model.User
import com.example.svecs.customerManagement.customerManagement.repository.CustomerRepository
import com.example.svecs.util.PasswordUtils
import kotlinx.coroutines.launch

class CustomerViewModel(
    val repository: CustomerRepository = CustomerRepository()
) : ViewModel() {

    // Current logged in customer profile
    var currentCustomer by mutableStateOf<User.Customer?>(null)
        private set

    var isLoggedIn by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
    var successMessage by mutableStateOf<String?>(null)

    // Per-field granular error messages for Registration Form
    var nameError by mutableStateOf<String?>(null)
    var emailError by mutableStateOf<String?>(null)
    var phoneError by mutableStateOf<String?>(null)
    var addressError by mutableStateOf<String?>(null)
    var passwordError by mutableStateOf<String?>(null)
    var confirmPasswordError by mutableStateOf<String?>(null)

    // Delete confirmation dialog state
    var showDeleteConfirmationDialog by mutableStateOf(false)

    fun clearMessages() {
        errorMessage = null
        successMessage = null
        nameError = null
        emailError = null
        phoneError = null
        addressError = null
        passwordError = null
        confirmPasswordError = null
    }

    /**
     * Sign In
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

        viewModelScope.launch {
            val customer = repository.fetchCustomerByEmail(email)

            if (customer != null) {
                val hashedInputPassword = PasswordUtils.hashPassword(password)
                // Match hashed or plain password for Supabase existing test accounts
                if (customer.password == hashedInputPassword || customer.password == password) {
                    currentCustomer = customer
                    isLoggedIn = true
                    successMessage = "Signed in successfully"
                    onSuccess()
                } else {
                    errorMessage = "Invalid email or password"
                }
            } else {
                errorMessage = "Invalid email or password"
            }
        }
    }

    /**
     * Sign Out
     */
    fun signOut() {
        currentCustomer = null
        isLoggedIn = false
        clearMessages()
    }

    /**
     * Register Account
     */
    fun registerAccount(
        name: String,
        email: String,
        phoneNumber: String,
        address: String,
        password: String,
        confirmPassword: String,
        onSuccess: () -> Unit
    ) {
        clearMessages()

        var hasError = false

        if (name.isBlank()) {
            nameError = "Name is required"
            hasError = true
        }

        if (email.isBlank()) {
            emailError = "Email is required"
            hasError = true
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailError = "Invalid email format"
            hasError = true
        }

        if (phoneNumber.isBlank()) {
            phoneError = "Phone number is required"
            hasError = true
        }

        if (address.isBlank()) {
            addressError = "Address is required"
            hasError = true
        }

        if (password.isBlank()) {
            passwordError = "Password is required"
            hasError = true
        }

        if (confirmPassword.isBlank()) {
            confirmPasswordError = "Confirm password is required"
            hasError = true
        } else if (password != confirmPassword) {
            confirmPasswordError = "Passwords do not match"
            hasError = true
        }

        if (hasError) {
            errorMessage = "Input invalid or incomplete"
            return
        }

        viewModelScope.launch {
            val existing = repository.fetchCustomerByEmail(email)
            if (existing != null) {
                emailError = "Email already registered"
                errorMessage = "Email already registered"
                return@launch
            }

            val hashedPassword = PasswordUtils.hashPassword(password)

            val newCustomer = User.Customer(
                customerId = (System.currentTimeMillis() % 1000000).toInt(),
                customerName = name,
                emailAddress = email,
                telephoneNumber = phoneNumber,
                customerAddress = address,
                username = email.substringBefore("@"),
                password = hashedPassword,
                role = UserRole.CUSTOMER
            )

            val inserted = repository.insertCustomerRecord(newCustomer)
            if (inserted) {
                currentCustomer = newCustomer
                isLoggedIn = true
                successMessage = "Registration successful"
                onSuccess()
            } else {
                errorMessage = "Failed to create account on Supabase"
            }
        }
    }

    /**
     * View and Update Profile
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

        if (name.isBlank() || phoneNumber.isBlank() || address.isBlank()) {
            errorMessage = "Input invalid or incomplete"
            return
        }

        val updatedPassword = if (!newPassword.isNullOrBlank()) {
            PasswordUtils.hashPassword(newPassword)
        } else {
            customer.password
        }

        val updatedCustomer = customer.copy(
            customerName = name,
            telephoneNumber = phoneNumber,
            customerAddress = address,
            password = updatedPassword
        )

        viewModelScope.launch {
            val updated = repository.updateCustomerRecord(updatedCustomer)
            if (updated) {
                currentCustomer = updatedCustomer
                successMessage = "Profile updated successful"
                onSuccess()
            } else {
                errorMessage = "Failed to update profile on Supabase"
            }
        }
    }

    /**
     * Delete Account
     */
    fun requestDeleteAccount() {
        clearMessages()

        val customer = currentCustomer ?: return

        if (repository.hasActiveOrders(customer.customerId.toString())) {
            errorMessage = "Account cannot be deleted (active orders in Pending, Preparing, or On the way)"
            return
        }

        showDeleteConfirmationDialog = true
    }

    /**
     * Customer confirms deletion
     */
    fun confirmDeleteAccount(onDeleted: () -> Unit) {
        showDeleteConfirmationDialog = false
        val customer = currentCustomer ?: return

        viewModelScope.launch {
            val deleted = repository.deleteCustomerRecord(customer.customerId)
            if (deleted) {
                currentCustomer = null
                isLoggedIn = false
                successMessage = "Customer record deleted successful"
                onDeleted()
            } else {
                errorMessage = "Account cannot be deleted"
            }
        }
    }

    fun dismissDeleteConfirmation() {
        showDeleteConfirmationDialog = false
    }

    fun toggleMockActiveOrder(hasActive: Boolean) {
        val customer = currentCustomer ?: return
        if (hasActive) {
            repository.addSampleActiveOrder(customer.customerId.toString(), OrderStatus.PENDING)
        } else {
            repository.clearActiveOrders(customer.customerId.toString())
        }
    }
}
