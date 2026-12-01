package com.example.singlevendore_commercesystem.util

import java.security.MessageDigest

/**
 * Password utility class corresponding to "Hash password" process box in the flowchart.
 */
object PasswordUtils {
    fun hashPassword(password: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val hashBytes = digest.digest(password.toByteArray(Charsets.UTF_8))
        return hashBytes.joinToString("") { "%02x".format(it) }
    }
}
