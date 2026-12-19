package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class CareDeskRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("Please sign in with Google before continuing.")

    private fun userDoc(uid: String) = db.collection("users").document(uid)

    private fun <T> safeSnapshotsFlow(
        uid: String,
        path: String,
        source: Flow<T>
    ): Flow<T> = source.catch { error ->
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val ex = firestoreError ?: (error as? Exception)
        if (ex != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(ex, OperationType.LIST, path)
        }
        throw error
    }

    suspend fun ensureUserProfileAndPreferences(
        displayName: String,
        email: String
    ): Result<Unit> {
        var docPath = "users"
        return try {
            val uid = requireUserId()
            val profileRef = userDoc(uid)
            docPath = profileRef.path
            val existingProfile = profileRef.get().await()
            if (!existingProfile.exists()) {
                val safeName = displayName.trim().ifBlank { "CareDesk Member" }.take(100)
                val safeEmail = email.trim().ifBlank { "member@caredesk.hospital" }.take(200)
                profileRef.set(
                    mapOf(
                        "userId" to uid,
                        "displayName" to safeName,
                        "email" to safeEmail,
                        "role" to "PATIENT_STAFF",
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            val prefRef = profileRef.collection("preferences").document("settings")
            docPath = prefRef.path
            if (!prefRef.get().await().exists()) {
                prefRef.set(
                    mapOf(
                        "userId" to uid,
                        "darkTheme" to false,
                        "languageCode" to "en",
                        "privacyModeEnabled" to true,
                        "maskPatientData" to true,
                        "secureScreenEnabled" to false,
                        "autoLockEnabled" to true,
                        "pinEnabled" to false,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    fun observePreferences(): Flow<UserPreferences> = flow {
        val uid = requireUserId()
        val path = "users/$uid/preferences/settings"
        emitAll(
            safeSnapshotsFlow(
                uid = uid,
                path = path,
                source = userDoc(uid).collection("preferences").document("settings")
                    .snapshots()
                    .map { snapshot ->
                        snapshot.toObject(
                            UserPreferences::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        ) ?: UserPreferences(userId = uid)
                    }
            )
        )
    }

    fun observeBookings(): Flow<List<SerialBooking>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/serial_bookings"
        emitAll(
            safeSnapshotsFlow(
                uid = uid,
                path = path,
                source = userDoc(uid).collection("serial_bookings")
                    .snapshots()
                    .map { snapshot ->
                        snapshot.toObjects(
                            SerialBooking::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        ).sortedByDescending { it.createdAt?.seconds ?: 0L }
                    }
            )
        )
    }

    fun observeDoctorMessages(): Flow<List<DoctorMessage>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/doctor_messages"
        emitAll(
            safeSnapshotsFlow(
                uid = uid,
                path = path,
                source = userDoc(uid).collection("doctor_messages")
                    .snapshots()
                    .map { snapshot ->
                        snapshot.toObjects(
                            DoctorMessage::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        ).sortedByDescending { it.createdAt?.seconds ?: 0L }
                    }
            )
        )
    }

    fun observeSupportTickets(): Flow<List<SupportTicket>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/support_tickets"
        emitAll(
            safeSnapshotsFlow(
                uid = uid,
                path = path,
                source = userDoc(uid).collection("support_tickets")
                    .snapshots()
                    .map { snapshot ->
                        snapshot.toObjects(
                            SupportTicket::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        ).sortedByDescending { it.createdAt?.seconds ?: 0L }
                    }
            )
        )
    }

    fun observeStoreUpdates(): Flow<List<StoreUpdate>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/store_updates"
        emitAll(
            safeSnapshotsFlow(
                uid = uid,
                path = path,
                source = userDoc(uid).collection("store_updates")
                    .snapshots()
                    .map { snapshot ->
                        snapshot.toObjects(
                            StoreUpdate::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        ).sortedByDescending { it.createdAt?.seconds ?: 0L }
                    }
            )
        )
    }

    fun observeAdCampaigns(): Flow<List<AdCampaign>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/ads_campaigns"
        emitAll(
            safeSnapshotsFlow(
                uid = uid,
                path = path,
                source = userDoc(uid).collection("ads_campaigns")
                    .snapshots()
                    .map { snapshot ->
                        snapshot.toObjects(
                            AdCampaign::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        ).sortedByDescending { it.createdAt?.seconds ?: 0L }
                    }
            )
        )
    }

    fun observePrivacyLogs(): Flow<List<PrivacyLog>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/privacy_logs"
        emitAll(
            safeSnapshotsFlow(
                uid = uid,
                path = path,
                source = userDoc(uid).collection("privacy_logs")
                    .snapshots()
                    .map { snapshot ->
                        snapshot.toObjects(
                            PrivacyLog::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        ).sortedByDescending { it.createdAt?.seconds ?: 0L }
                    }
            )
        )
    }

    suspend fun savePreferences(prefs: UserPreferences, logAction: String? = null, logDetail: String? = null): Result<Unit> {
        var docPath = "users/preferences/settings"
        return try {
            val uid = requireUserId()
            val prefRef = userDoc(uid).collection("preferences").document("settings")
            docPath = prefRef.path
            val payload = mutableMapOf<String, Any>(
                "userId" to uid,
                "darkTheme" to prefs.darkTheme,
                "languageCode" to prefs.languageCode.take(16).ifBlank { "en" },
                "privacyModeEnabled" to prefs.privacyModeEnabled,
                "maskPatientData" to prefs.maskPatientData,
                "secureScreenEnabled" to prefs.secureScreenEnabled,
                "autoLockEnabled" to prefs.autoLockEnabled,
                "pinEnabled" to prefs.pinEnabled,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (prefs.pinSalt.isNotBlank()) payload["pinSalt"] = prefs.pinSalt.take(128)
            if (prefs.pinHash.isNotBlank()) payload["pinHash"] = prefs.pinHash.take(128)

            val batch = db.batch()
            batch.set(prefRef, payload)
            if (!logAction.isNullOrBlank()) {
                val logRef = userDoc(uid).collection("privacy_logs").document()
                batch.set(
                    logRef,
                    mapOf(
                        "userId" to uid,
                        "action" to logAction.take(80),
                        "detail" to (logDetail ?: "").take(400),
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    /**
     * Atomically creates BOTH the patient SerialBooking AND the direct DoctorMessage
     * addressed to the exact booked doctor (enforced server-side via existsAfter in firestore.rules).
     */
    suspend fun bookSerialWithDoctorMessage(
        doctor: DoctorContact,
        patientName: String,
        patientAge: Int,
        patientPhone: String,
        visitDate: String,
        timeSlot: String,
        reason: String,
        urgency: String,
        nextSequence: Long,
        maskInDoctorPreview: Boolean
    ): Result<Pair<String, String>> {
        var docPath = "users/serial_bookings"
        return try {
            val uid = requireUserId()
            val cleanName = patientName.trim().take(100)
            val cleanPhone = patientPhone.trim().take(32)
            val cleanReason = reason.trim().take(400)
            require(cleanName.length >= 2) { "Enter patient full name (min 2 characters)." }
            require(cleanPhone.length >= 4) { "Enter a valid phone number." }
            require(cleanReason.length >= 2) { "Enter visit reason or symptoms." }
            val safeAge = patientAge.coerceIn(0, 130).toLong()
            val safeUrgency = if (urgency in listOf("ROUTINE", "PRIORITY", "URGENT")) urgency else "ROUTINE"
            val serialNumber = "S-$nextSequence"

            val bookingRef = userDoc(uid).collection("serial_bookings").document()
            val msgRef = userDoc(uid).collection("doctor_messages").document()
            val logRef = userDoc(uid).collection("privacy_logs").document()
            docPath = bookingRef.path

            val patientDisplay = PrivacyUtils.maskName(cleanName, maskInDoctorPreview).take(100)
            val messageBody = "New serial $serialNumber booked for ${doctor.name} (${doctor.departmentName}, ${doctor.room}) · Slot: $timeSlot · Urgency: $safeUrgency · Reason: $cleanReason".take(800)

            val batch = db.batch()
            batch.set(
                msgRef,
                mapOf(
                    "userId" to uid,
                    "bookingId" to bookingRef.id,
                    "serialNumber" to serialNumber,
                    "doctorId" to doctor.id,
                    "doctorName" to doctor.name,
                    "departmentName" to doctor.departmentName,
                    "patientDisplay" to patientDisplay,
                    "reason" to cleanReason,
                    "urgency" to safeUrgency,
                    "messageBody" to messageBody,
                    "deliveryStatus" to "DELIVERED",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                bookingRef,
                mapOf(
                    "userId" to uid,
                    "serialNumber" to serialNumber,
                    "serialSequence" to nextSequence.coerceIn(1L, 999999L),
                    "departmentId" to doctor.departmentId,
                    "departmentName" to doctor.departmentName,
                    "doctorId" to doctor.id,
                    "doctorName" to doctor.name,
                    "doctorRoom" to doctor.room,
                    "patientName" to cleanName,
                    "patientAge" to safeAge,
                    "patientPhone" to cleanPhone,
                    "visitDate" to visitDate.trim().take(32).ifBlank { "Today" },
                    "timeSlot" to timeSlot.trim().take(64).ifBlank { HospitalCatalog.timeSlots.first() },
                    "reason" to cleanReason,
                    "urgency" to safeUrgency,
                    "status" to "CONFIRMED",
                    "doctorMessageId" to msgRef.id,
                    "doctorMessageStatus" to "DELIVERED",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                logRef,
                mapOf(
                    "userId" to uid,
                    "action" to "SERIAL_DISPATCHED",
                    "detail" to "Serial $serialNumber booked & alert sent to ${doctor.name}",
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(serialNumber to doctor.name)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateBookingStatus(
        bookingId: String,
        doctorMessageId: String,
        newStatus: String,
        newMessageStatus: String = "ACKNOWLEDGED"
    ): Result<Unit> {
        var docPath = "users/serial_bookings/$bookingId"
        return try {
            val uid = requireUserId()
            require(bookingId.isNotBlank()) { "Booking ID required" }
            val safeStatus = if (newStatus in listOf("CONFIRMED", "CHECKED_IN", "COMPLETED", "CANCELLED")) newStatus else "CONFIRMED"
            val safeMsgStatus = if (newMessageStatus in listOf("DELIVERED", "READ", "ACKNOWLEDGED")) newMessageStatus else "READ"
            val bookingRef = userDoc(uid).collection("serial_bookings").document(bookingId)
            docPath = bookingRef.path
            val batch = db.batch()
            batch.update(
                bookingRef,
                mapOf(
                    "status" to safeStatus,
                    "doctorMessageStatus" to safeMsgStatus,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            if (doctorMessageId.isNotBlank()) {
                val msgRef = userDoc(uid).collection("doctor_messages").document(doctorMessageId)
                batch.update(
                    msgRef,
                    mapOf(
                        "deliveryStatus" to safeMsgStatus,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateDoctorMessageStatus(messageId: String, newStatus: String): Result<Unit> {
        var docPath = "users/doctor_messages/$messageId"
        return try {
            val uid = requireUserId()
            val safeStatus = if (newStatus in listOf("DELIVERED", "READ", "ACKNOWLEDGED")) newStatus else "READ"
            val ref = userDoc(uid).collection("doctor_messages").document(messageId)
            docPath = ref.path
            ref.update(
                mapOf(
                    "deliveryStatus" to safeStatus,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun submitSupportTicket(
        targetType: String,
        targetName: String,
        category: String,
        priority: String,
        subject: String,
        description: String,
        contactPhone: String
    ): Result<Unit> {
        var docPath = "users/support_tickets"
        return try {
            val uid = requireUserId()
            val cleanSubject = subject.trim().take(140)
            val cleanDesc = description.trim().take(1000)
            require(cleanSubject.length >= 2) { "Enter a short subject (min 2 characters)." }
            require(cleanDesc.length >= 4) { "Describe the problem (min 4 characters)." }
            val safeType = if (targetType in listOf("IT_OFFICER", "DOCTOR", "HELPLINE")) targetType else "IT_OFFICER"
            val safePriority = if (priority in listOf("NORMAL", "HIGH", "URGENT")) priority else "NORMAL"
            val ref = userDoc(uid).collection("support_tickets").document()
            docPath = ref.path
            ref.set(
                mapOf(
                    "userId" to uid,
                    "targetType" to safeType,
                    "targetName" to targetName.trim().take(100).ifBlank { "IT Desk" },
                    "category" to category.trim().take(80).ifBlank { "General" },
                    "priority" to safePriority,
                    "subject" to cleanSubject,
                    "description" to cleanDesc,
                    "contactPhone" to contactPhone.trim().take(32),
                    "status" to "OPEN",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateTicketStatus(ticketId: String, newStatus: String): Result<Unit> {
        var docPath = "users/support_tickets/$ticketId"
        return try {
            val uid = requireUserId()
            val safeStatus = if (newStatus in listOf("OPEN", "IN_PROGRESS", "RESOLVED")) newStatus else "IN_PROGRESS"
            val ref = userDoc(uid).collection("support_tickets").document(ticketId)
            docPath = ref.path
            ref.update(
                mapOf(
                    "status" to safeStatus,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun addStoreUpdate(
        title: String,
        category: String,
        itemName: String,
        stockStatus: String,
        quantityLabel: String,
        unitPrice: String,
        note: String,
        updatedBy: String
    ): Result<Unit> {
        var docPath = "users/store_updates"
        return try {
            val uid = requireUserId()
            val cleanTitle = title.trim().take(140)
            val cleanItem = itemName.trim().take(120)
            require(cleanTitle.length >= 2) { "Enter update title." }
            require(cleanItem.length >= 2) { "Enter medicine or supply name." }
            val safeCat = if (category in listOf("MEDICINE", "EQUIPMENT", "BLOOD_BANK", "SURGICAL", "NOTICE")) category else "MEDICINE"
            val safeStock = if (stockStatus in listOf("IN_STOCK", "RESTOCKED", "LOW_STOCK", "OUT_OF_STOCK")) stockStatus else "IN_STOCK"
            val ref = userDoc(uid).collection("store_updates").document()
            docPath = ref.path
            ref.set(
                mapOf(
                    "userId" to uid,
                    "title" to cleanTitle,
                    "category" to safeCat,
                    "itemName" to cleanItem,
                    "stockStatus" to safeStock,
                    "quantityLabel" to quantityLabel.trim().take(64).ifBlank { "Updated" },
                    "unitPrice" to unitPrice.trim().take(48),
                    "note" to note.trim().take(500),
                    "updatedBy" to updatedBy.trim().take(100).ifBlank { "Pharmacy Desk" },
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteStoreUpdate(updateId: String): Result<Unit> {
        var docPath = "users/store_updates/$updateId"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid).collection("store_updates").document(updateId)
            docPath = ref.path
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun createAdCampaign(
        title: String,
        subtitle: String,
        placement: String,
        targetAudience: String,
        budgetUsd: Double,
        ctaLabel: String
    ): Result<Unit> {
        var docPath = "users/ads_campaigns"
        return try {
            val uid = requireUserId()
            val cleanTitle = title.trim().take(120)
            require(cleanTitle.length >= 2) { "Enter campaign title." }
            val safePlacement = if (placement in listOf("HOME_BANNER", "SERIAL_SLIP", "DEPARTMENT_TOP", "STORE_FEED")) placement else "HOME_BANNER"
            val ref = userDoc(uid).collection("ads_campaigns").document()
            docPath = ref.path
            ref.set(
                mapOf(
                    "userId" to uid,
                    "title" to cleanTitle,
                    "subtitle" to subtitle.trim().take(260),
                    "placement" to safePlacement,
                    "targetAudience" to targetAudience.trim().take(80).ifBlank { "All Patients" },
                    "status" to "ACTIVE",
                    "budgetUsd" to budgetUsd.coerceIn(0.0, 1000000.0),
                    "impressions" to 0L,
                    "clicks" to 0L,
                    "ctaLabel" to ctaLabel.trim().take(48).ifBlank { "Book Serial" },
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun toggleCampaignStatus(campaignId: String, currentStatus: String): Result<Unit> {
        var docPath = "users/ads_campaigns/$campaignId"
        return try {
            val uid = requireUserId()
            val next = when (currentStatus) {
                "ACTIVE" -> "PAUSED"
                "PAUSED" -> "ACTIVE"
                else -> "ENDED"
            }
            val ref = userDoc(uid).collection("ads_campaigns").document(campaignId)
            docPath = ref.path
            ref.update(
                mapOf(
                    "status" to next,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun recordCampaignClick(campaignId: String): Result<Unit> {
        var docPath = "users/ads_campaigns/$campaignId"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid).collection("ads_campaigns").document(campaignId)
            docPath = ref.path
            ref.update(
                mapOf(
                    "impressions" to FieldValue.increment(1L),
                    "clicks" to FieldValue.increment(1L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun endCampaign(campaignId: String): Result<Unit> {
        var docPath = "users/ads_campaigns/$campaignId"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid).collection("ads_campaigns").document(campaignId)
            docPath = ref.path
            ref.update(
                mapOf(
                    "status" to "ENDED",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun logPrivacyEvent(action: String, detail: String): Result<Unit> {
        var docPath = "users/privacy_logs"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid).collection("privacy_logs").document()
            docPath = ref.path
            ref.set(
                mapOf(
                    "userId" to uid,
                    "action" to action.trim().take(80).ifBlank { "SECURITY_EVENT" },
                    "detail" to detail.trim().take(400),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }
}
