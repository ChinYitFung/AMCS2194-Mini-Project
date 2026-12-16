package com.example.svecs.customerManagement.customerUI

import android.content.Context
import android.util.Patterns
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.svecs.UserRole
import com.example.svecs.adminManagement.model.Administrator
import com.example.svecs.customerManagement.model.OrderStatus
import com.example.svecs.customerManagement.model.User
import com.example.svecs.customerManagement.repository.CustomerRepository
import com.example.svecs.order.logic.fetchOrdersByCustomerId
import com.example.svecs.util.PasswordUtils
import kotlinx.coroutines.launch

/**
 * ViewModel managing Customer and Administrator account authentication, profile management, and account deletion.
 */
class CustomerViewModel(
    val repository: CustomerRepository = CustomerRepository()
) : ViewModel() {

    // Current logged in user (Customer or Administrator)
    var currentUser by mutableStateOf<User?>(null)
        private set

    var currentCustomer by mutableStateOf<User.Customer?>(null)
        private set

    var currentAdmin by mutableStateOf<Administrator?>(null)
        private set

    var isLoggedIn by mutableStateOf(false)
        private set

    // Global UI state messages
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
     * Sign In logic: Verifies email/username & password for both Customer and Admin accounts
     */
    fun signIn(
        email: String,
        password: String,
        keepMeSignedIn: Boolean,
        context: Context,
        onSuccess: () -> Unit
    ) {
        clearMessages()

        if (email.isBlank() || password.isBlank()) {
            errorMessage = "Please enter email/username and password"
            return
        }

        viewModelScope.launch {
            val user = repository.fetchUserByInput(email)

            if (user != null) {
                val hashedInputPassword = PasswordUtils.hashPassword(password)
                val storedPassword = when (user) {
                    is User.Customer -> user.password
                    is Administrator -> user.password ?: ""
                    else -> ""
                }

                if (storedPassword == hashedInputPassword || storedPassword == password) {
                    currentUser = user
                    when (user) {
                        is User.Customer -> currentCustomer = user
                        is Administrator -> currentAdmin = user
                    }
                    isLoggedIn = true
                    successMessage = "Signed in successfully"

                    val prefs = context.getSharedPreferences("svecs_auth", Context.MODE_PRIVATE)
                    if (keepMeSignedIn) {
                        prefs.edit().putString("logged_in_email", email).apply()
                    } else {
                        prefs.edit().remove("logged_in_email").apply()
                    }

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
     * Sign Out logic
     */
    fun signOut(context: Context) {
        currentUser = null
        currentCustomer = null
        currentAdmin = null
        isLoggedIn = false
        val prefs = context.getSharedPreferences("svecs_auth", Context.MODE_PRIVATE)
        prefs.edit().remove("logged_in_email").apply()
        clearMessages()
    }

    fun checkPersistentLogin(context: Context) {
        val prefs = context.getSharedPreferences("svecs_auth", Context.MODE_PRIVATE)
        val savedEmail = prefs.getString("logged_in_email", null)
        if (!savedEmail.isNullOrBlank() && !isLoggedIn) {
            viewModelScope.launch {
                val user = repository.fetchUserByInput(savedEmail)
                if (user != null) {
                    currentUser = user
                    when (user) {
                        is User.Customer -> currentCustomer = user
                        is Administrator -> currentAdmin = user
                    }
                    isLoggedIn = true
                }
            }
        }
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
            emailError = "Invalid email format (e.g., name@gmail.com)"
            hasError = true
        }

        if (phoneNumber.isBlank()) {
            phoneError = "Phone number is required"
            hasError = true
        } else if (phoneNumber.contains(".")) {
            phoneError = "Phone number invalid format"
            hasError = true
        } else if (phoneNumber.length < 10 || phoneNumber.length > 12) {
            phoneError = "Phone number must be between 10 and 12 digits"
            hasError = true
        }

        if (address.isBlank()) {
            addressError = "Address is required"
            hasError = true
        }

        if (password.isBlank()) {
            passwordError = "Password is required"
            hasError = true
        } else if (password.length < 6) {
            passwordError = "Password must be at least 6 characters"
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
                password = hashedPassword,
                role = UserRole.CUSTOMER
            )

            val inserted = repository.insertCustomerRecord(newCustomer)
            if (inserted) {
                currentCustomer = newCustomer
                currentUser = newCustomer
                isLoggedIn = true
                successMessage = "Registration successful"
                onSuccess()
            } else {
                errorMessage = "Failed to create account"
            }
        }
    }

    /**
     * View and Update Customer Profile
     */
    fun updateProfile(
        name: String,
        phoneNumber: String,
        address: String,
        newPassword: String?,
        onSuccess: () -> Unit
    ) {
        clearMessages()

        val user = currentUser ?: run {
            errorMessage = "User profile not found"
            return
        }

        if (name.isBlank() || phoneNumber.isBlank() || (user is User.Customer && address.isBlank())) {
            errorMessage = "Input invalid or incomplete"
            return
        }

        val updatedPassword = if (!newPassword.isNullOrBlank()) {
            PasswordUtils.hashPassword(newPassword)
        } else {
            when (user) {
                is User.Customer -> user.password
                is Administrator -> user.password ?: ""
                else -> ""
            }
        }

        viewModelScope.launch {
            when (user) {
                is User.Customer -> {
                    val updatedCustomer = user.copy(
                        customerName = name,
                        telephoneNumber = phoneNumber,
                        customerAddress = address,
                        password = updatedPassword
                    )
                    val updated = repository.updateCustomerRecord(updatedCustomer)
                    if (updated) {
                        currentCustomer = updatedCustomer
                        currentUser = updatedCustomer
                        successMessage = "Profile updated successful"
                        onSuccess()
                    } else {
                        errorMessage = "Failed to update profile"
                    }
                }
                is Administrator -> {
                    val updatedAdmin = user.copy(
                        adminName = name,
                        telephoneNumber = phoneNumber,
                        password = updatedPassword
                    )
                    val updated = com.example.svecs.adminManagement.repository.AdminRepository().updateAdminRecord(updatedAdmin)
                    if (updated) {
                        currentAdmin = updatedAdmin
                        currentUser = updatedAdmin
                        successMessage = "Administrator profile updated successfully"
                        onSuccess()
                    } else {
                        errorMessage = "Failed to update administrator profile"
                    }
                }
            }
        }
    }

    /**
     * Request Delete Account (Enforces: Cannot delete if customer has active orders)
     */
    fun requestDeleteAccount(supabaseUrl: String, supabaseKey: String) {
        clearMessages()

        val customer = currentCustomer ?: return

        viewModelScope.launch {
            val orders = fetchOrdersByCustomerId(supabaseUrl, supabaseKey, customer.customerId)
            val activeStatuses = listOf("Processing", "Pending", "Preparing", "On the way")
            
            val hasRealActive = orders?.any { activeStatuses.contains(it.orderStatus) } == true
            if (!hasRealActive) {
                repository.clearActiveOrders(customer.customerId.toString())
            }

            val hasActive = hasRealActive || repository.hasActiveOrders(customer.customerId.toString())

            if (hasActive) {
                errorMessage = "Account cannot be deleted (active orders in Processing, Pending, Preparing, or On the way)"
                return@launch
            }

            showDeleteConfirmationDialog = true
        }
    }

    /**
     * Confirm Account Deletion
     */
    fun confirmDeleteAccount(onDeleted: () -> Unit) {
        showDeleteConfirmationDialog = false
        val customer = currentCustomer ?: return

        viewModelScope.launch {
            val deleted = repository.deleteCustomerRecord(customer.customerId)
            if (deleted) {
                currentCustomer = null
                currentUser = null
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

    fun resetPassword(
        email: String,
        phone: String,
        newPassword: String,
        onResult: (Boolean, String) -> Unit
    ) {
        clearMessages()
        if (email.isBlank() || phone.isBlank() || newPassword.isBlank()) {
            onResult(false, "Please fill in all fields")
            return
        }
        if (newPassword.length < 6) {
            onResult(false, "Password must be at least 6 characters")
            return
        }

        viewModelScope.launch {
            try {
                val customer = repository.fetchCustomerByEmail(email.trim())
                if (customer != null) {
                    if (customer.telephoneNumber.trim() != phone.trim()) {
                        onResult(false, "Email and phone number do not match")
                        return@launch
                    }
                    val hashedPassword = PasswordUtils.hashPassword(newPassword)
                    val updated = repository.updateCustomerPasswordByEmail(email.trim(), hashedPassword)
                    if (updated) {
                        onResult(true, "Password reset successfully")
                    } else {
                        onResult(false, "Failed to update password")
                    }
                    return@launch
                }

                val admin = repository.fetchAdminByEmailOrName(email.trim())
                if (admin != null) {
                    if ((admin.telephoneNumber ?: "").trim() != phone.trim()) {
                        onResult(false, "Email and phone number do not match")
                        return@launch
                    }
                    val hashedPassword = PasswordUtils.hashPassword(newPassword)
                    val updated = com.example.svecs.adminManagement.repository.AdminRepository().updateAdminPasswordByEmail(email.trim(), hashedPassword)
                    if (updated) {
                        onResult(true, "Password reset successfully")
                    } else {
                        onResult(false, "Failed to update password")
                    }
                    return@launch
                }

                onResult(false, "Account not found with this email")
            } catch (e: Exception) {
                e.printStackTrace()
                onResult(false, "Error: ${e.message}")
            }
        }
    }
}
