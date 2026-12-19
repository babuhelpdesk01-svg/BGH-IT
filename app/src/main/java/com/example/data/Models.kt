package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import java.security.MessageDigest
import java.security.SecureRandom
import java.text.SimpleDateFormat
import java.util.Locale

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String = "",
    val role: String = "PATIENT_STAFF",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class UserPreferences(
    @DocumentId val id: String = "",
    val userId: String = "",
    val darkTheme: Boolean = false,
    val languageCode: String = "en",
    val privacyModeEnabled: Boolean = true,
    val maskPatientData: Boolean = true,
    val secureScreenEnabled: Boolean = false,
    val autoLockEnabled: Boolean = true,
    val pinEnabled: Boolean = false,
    val pinSalt: String = "",
    val pinHash: String = "",
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SerialBooking(
    @DocumentId val id: String = "",
    val userId: String = "",
    val serialNumber: String = "",
    val serialSequence: Long = 100L,
    val departmentId: String = "",
    val departmentName: String = "",
    val doctorId: String = "",
    val doctorName: String = "",
    val doctorRoom: String = "",
    val patientName: String = "",
    val patientAge: Long = 0L,
    val patientPhone: String = "",
    val visitDate: String = "",
    val timeSlot: String = "",
    val reason: String = "",
    val urgency: String = "ROUTINE",
    val status: String = "CONFIRMED",
    val doctorMessageId: String = "",
    val doctorMessageStatus: String = "DELIVERED",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class DoctorMessage(
    @DocumentId val id: String = "",
    val userId: String = "",
    val bookingId: String = "",
    val serialNumber: String = "",
    val doctorId: String = "",
    val doctorName: String = "",
    val departmentName: String = "",
    val patientDisplay: String = "",
    val reason: String = "",
    val urgency: String = "ROUTINE",
    val messageBody: String = "",
    val deliveryStatus: String = "DELIVERED",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SupportTicket(
    @DocumentId val id: String = "",
    val userId: String = "",
    val targetType: String = "IT_OFFICER",
    val targetName: String = "",
    val category: String = "",
    val priority: String = "NORMAL",
    val subject: String = "",
    val description: String = "",
    val contactPhone: String = "",
    val status: String = "OPEN",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class StoreUpdate(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val category: String = "MEDICINE",
    val itemName: String = "",
    val stockStatus: String = "IN_STOCK",
    val quantityLabel: String = "",
    val unitPrice: String = "",
    val note: String = "",
    val updatedBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AdCampaign(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val subtitle: String = "",
    val placement: String = "HOME_BANNER",
    val targetAudience: String = "All Patients",
    val status: String = "ACTIVE",
    val budgetUsd: Double = 0.0,
    val impressions: Long = 0L,
    val clicks: Long = 0L,
    val ctaLabel: String = "Book Serial",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PrivacyLog(
    @DocumentId val id: String = "",
    val userId: String = "",
    val action: String = "",
    val detail: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

// Bundled hospital reference directory models
data class HospitalDepartment(
    val id: String,
    val name: String,
    val wing: String,
    val currentSerial: Int,
    val waitMinutes: Int,
    val emergencyAvailable: Boolean
)

data class DoctorContact(
    val id: String,
    val name: String,
    val credentials: String,
    val departmentId: String,
    val departmentName: String,
    val room: String,
    val schedule: String,
    val phone: String,
    val email: String,
    val feeLabel: String,
    val availableToday: Boolean
)

data class ItOfficerContact(
    val id: String,
    val name: String,
    val roleTitle: String,
    val shift: String,
    val extension: String,
    val phone: String,
    val email: String,
    val specialty: String
)

data class HelplineLine(
    val id: String,
    val title: String,
    val subtitle: String,
    val phone: String,
    val badge: String,
    val urgent: Boolean
)

data class InstantSolutionItem(
    val id: String,
    val issueTitle: String,
    val category: String,
    val quickSteps: List<String>,
    val targetType: String,
    val suggestedTarget: String
)

object PrivacyUtils {
    fun maskName(name: String, enabled: Boolean): String {
        if (!enabled) return name
        val parts = name.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
        if (parts.isEmpty()) return "***"
        return parts.joinToString(" ") { part ->
            if (part.length <= 1) "*" else part.first() + "*".repeat((part.length - 1).coerceAtMost(4))
        }
    }

    fun maskPhone(phone: String, enabled: Boolean): String {
        if (!enabled) return phone
        val clean = phone.trim()
        if (clean.length <= 4) return "****"
        val prefix = clean.take(3)
        val suffix = clean.takeLast(2)
        return "$prefix${"*".repeat((clean.length - 5).coerceIn(3, 6))}$suffix"
    }

    fun generateSalt(): String {
        val bytes = ByteArray(16)
        SecureRandom().nextBytes(bytes)
        return bytes.joinToString("") { "%02x".format(it) }
    }

    fun hashPin(pin: String, salt: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val input = "$salt:$pin".toByteArray(Charsets.UTF_8)
        return digest.digest(input).joinToString("") { "%02x".format(it) }
    }

    fun verifyPin(pin: String, salt: String, expectedHash: String): Boolean {
        if (salt.isBlank() || expectedHash.isBlank()) return false
        val computed = hashPin(pin, salt)
        return MessageDigest.isEqual(
            computed.toByteArray(Charsets.UTF_8),
            expectedHash.toByteArray(Charsets.UTF_8)
        )
    }

    fun formatTimestamp(ts: Timestamp?): String {
        val date = (ts ?: return "Just now").toDate()
        return SimpleDateFormat("MMM d, h:mm a", Locale.getDefault()).format(date)
    }
}
