package com.example.svecs.adminManagement.repository

import com.example.svecs.adminManagement.model.Administrator
import com.example.svecs.adminManagement.model.SummaryReport
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Repository performing operations for Admin Management and Dashboard Reports on Supabase.
 */
class AdminRepository {

    private val supabase = createSupabaseClient(
        supabaseUrl = "https://bcfuqqptgklyjbmsvuyj.supabase.co",
        supabaseKey = "sb_publishable_Rl-39VgpRvv8yCobcU-mcw_dMN-CkoH"
    ) {
        install(Postgrest)
    }

    private val reportList = mutableListOf<SummaryReport>()

    /**
     * Fetch all administrators from Admin table
     */
    suspend fun fetchAllAdmins(): List<Administrator> = withContext(Dispatchers.IO) {
        try {
            supabase.from("Admin").select().decodeList<Administrator>()
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    /**
     * Insert new administrator record into Admin table
     */
    suspend fun insertAdminRecord(admin: Administrator): Boolean = withContext(Dispatchers.IO) {
        try {
            supabase.from("Admin").insert(admin)
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    /**
     * Update administrator record in Admin table
     */
    suspend fun updateAdminRecord(updatedAdmin: Administrator): Boolean = withContext(Dispatchers.IO) {
        try {
            supabase.from("Admin").update(
                mapOf(
                    "adminName" to updatedAdmin.adminName,
                    "password" to updatedAdmin.password
                )
            ) {
                filter {
                    eq("adminId", updatedAdmin.adminId)
                }
            }
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    /**
     * Delete administrator profile (Enforces: Cannot delete own account)
     */
    suspend fun deleteAdminRecord(targetAdminId: Int, currentAdminId: Int): Boolean = withContext(Dispatchers.IO) {
        if (targetAdminId == currentAdminId) {
            return@withContext false
        }
        try {
            supabase.from("Admin").delete {
                filter {
                    eq("adminId", targetAdminId)
                }
            }
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    /**
     * Generate Summary Report
     */
    fun generateSummaryReport(): SummaryReport {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
        val newReport = SummaryReport(
            reportId = "REP_${System.currentTimeMillis()}",
            generatedDate = dateFormat.format(Date()),
            dateRange = "Last 30 Days",
            totalRevenue = 12850.00,
            totalOrders = 156,
            pendingOrders = 8,
            totalCustomers = 42
        )
        reportList.add(0, newReport)
        return newReport
    }

    fun getReportHistory(): List<SummaryReport> = reportList

    suspend fun updateAdminPasswordByEmail(email: String, newHashedPassword: String): Boolean = withContext(Dispatchers.IO) {
        try {
            supabase.from("Admin").update(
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
