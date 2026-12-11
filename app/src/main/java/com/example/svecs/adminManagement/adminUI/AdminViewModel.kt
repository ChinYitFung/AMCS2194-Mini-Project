package com.example.svecs.adminManagement.adminUI

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.svecs.UserRole
import com.example.svecs.adminManagement.model.Administrator
import com.example.svecs.adminManagement.model.SummaryReport
import com.example.svecs.adminManagement.repository.AdminRepository
import com.example.svecs.util.PasswordUtils
import kotlinx.coroutines.launch

/**
 * ViewModel for Administrator Management and Dashboard.
 */
class AdminViewModel(
    val repository: AdminRepository = AdminRepository()
) : ViewModel() {

    // Current logged in administrator profile
    var currentAdmin by mutableStateOf<Administrator?>(null)
        private set

    var adminList by mutableStateOf<List<Administrator>>(emptyList())
        private set

    var latestReport by mutableStateOf<SummaryReport?>(null)
        private set

    var errorMessage by mutableStateOf<String?>(null)
    var successMessage by mutableStateOf<String?>(null)

    init {
        loadAdminList()
    }

    fun setLoggedInAdmin(admin: Administrator) {
        currentAdmin = admin
    }

    fun clearMessages() {
        errorMessage = null
        successMessage = null
    }

    fun loadAdminList() {
        viewModelScope.launch {
            adminList = repository.fetchAllAdmins()
        }
    }

    /**
     * Create Administrator Account
     */
    fun createAdminAccount(
        name: String,
        username: String,
        password: String,
        onSuccess: () -> Unit
    ) {
        clearMessages()

        if (name.isBlank() || username.isBlank() || password.isBlank()) {
            errorMessage = "Please fill in all required fields"
            return
        }

        viewModelScope.launch {
            val hashedPassword = PasswordUtils.hashPassword(password)
            val newAdmin = Administrator(
                adminId = (System.currentTimeMillis() % 100000).toInt(),
                adminName = name,
                emailAddress = if (username.contains("@")) username.trim() else "${username.trim()}@svecs.com",
                password = hashedPassword,
                role = UserRole.ADMIN
            )

            val inserted = repository.insertAdminRecord(newAdmin)
            if (inserted) {
                successMessage = "Administrator account created successfully"
                loadAdminList()
                onSuccess()
            } else {
                errorMessage = "Failed to create administrator account"
            }
        }
    }

    /**
     * View and Update Administrator Profile
     */
    fun updateAdminProfile(
        name: String,
        newPassword: String?,
        onSuccess: () -> Unit
    ) {
        clearMessages()

        val admin = currentAdmin ?: return

        if (name.isBlank()) {
            errorMessage = "Administrator name cannot be empty"
            return
        }

        val updatedPassword = if (!newPassword.isNullOrBlank()) {
            PasswordUtils.hashPassword(newPassword)
        } else {
            admin.password ?: ""
        }

        val updatedAdmin = admin.copy(
            adminName = name,
            password = updatedPassword
        )

        viewModelScope.launch {
            val updated = repository.updateAdminRecord(updatedAdmin)
            if (updated) {
                currentAdmin = updatedAdmin
                successMessage = "Administrator profile updated successfully"
                onSuccess()
            } else {
                errorMessage = "Failed to update administrator profile"
            }
        }
    }

    /**
     * Delete Administrator Profile (Enforces: Cannot delete own account)
     */
    fun deleteAdminProfile(targetAdminId: Int) {
        clearMessages()

        val currentAdminId = currentAdmin?.adminId ?: 0

        if (targetAdminId == currentAdminId && currentAdminId != 0) {
            errorMessage = "Cannot delete own account"
            return
        }

        viewModelScope.launch {
            val deleted = repository.deleteAdminRecord(targetAdminId, currentAdminId)
            if (deleted) {
                successMessage = "Administrator profile deleted successfully"
                loadAdminList()
            } else {
                errorMessage = "Cannot delete own account or delete failed"
            }
        }
    }

    /**
     * Generate Summary Report
     */
    fun generateReport() {
        clearMessages()
        val report = repository.generateSummaryReport()
        latestReport = report
        successMessage = "New summary report generated successfully"
    }
}
