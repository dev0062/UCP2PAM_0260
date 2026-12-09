package com.example.myapplication.utils

import android.content.Context
import android.util.Patterns
import java.text.NumberFormat
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

class SessionManager(context: Context) {
    private val prefs = context.getSharedPreferences("ternakku_prefs", Context.MODE_PRIVATE)

    fun saveToken(token: String) {
        prefs.edit().putString("jwt_token", token).apply()
    }

    fun getToken(): String? = prefs.getString("jwt_token", null)

    fun clearSession() {
        prefs.edit().clear().apply()
    }
}

data class PasswordValidationResult(
    val hasMinLength: Boolean,
    val hasUppercase: Boolean,
    val hasLowercase: Boolean,
    val hasDigit: Boolean
) {
    val isValid: Boolean
        get() = hasMinLength && hasUppercase && hasLowercase && hasDigit
}

object ValidationUtils {
    fun isValidEmail(email: String): Boolean =
        email.isNotBlank() && Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()

    fun validatePassword(password: String): PasswordValidationResult {
        return PasswordValidationResult(
            hasMinLength = password.length >= 8,
            hasUppercase = password.any { it.isUpperCase() },
            hasLowercase = password.any { it.isLowerCase() },
            hasDigit = password.any { it.isDigit() }
        )
    }

    fun formatRupiah(nominal: Long): String {
        val formatter = NumberFormat.getInstance(Locale("id", "ID"))
        return "Rp ${formatter.format(nominal)}"
    }

    fun formatTanggalDisplay(rawDate: String?): String {
        if (rawDate.isNullOrBlank() || rawDate == "null") return "Belum diisi"
        return try {
            val cleanIso = rawDate.trim().take(10)
            val date = LocalDate.parse(cleanIso)
            val formatter = DateTimeFormatter.ofPattern("dd MMMM yyyy", Locale("id", "ID"))
            date.format(formatter)
        } catch (e: Exception) {
            rawDate
        }
    }

    fun millisToIsoDate(millis: Long): String {
        return Instant.ofEpochMilli(millis)
            .atZone(ZoneId.of("UTC"))
            .toLocalDate()
            .toString()
    }

    fun isoDateToMillis(isoDate: String?): Long? {
        if (isoDate.isNullOrBlank()) return null
        return try {
            LocalDate.parse(isoDate.take(10))
                .atStartOfDay(ZoneId.of("UTC"))
                .toInstant()
                .toEpochMilli()
        } catch (e: Exception) {
            null
        }
    }
}