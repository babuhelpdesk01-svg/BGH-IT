package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AdCampaign
import com.example.data.CareDeskRepository
import com.example.data.DoctorContact
import com.example.data.DoctorMessage
import com.example.data.PrivacyLog
import com.example.data.PrivacyUtils
import com.example.data.SerialBooking
import com.example.data.StoreUpdate
import com.example.data.SupportTicket
import com.example.data.UiState
import com.example.data.UserPreferences
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class CareDeskViewModel(
    private val repository: CareDeskRepository,
    val currentUserId: String,
    val userDisplayName: String,
    val userEmail: String
) : ViewModel() {

    private fun <T> Flow<T>.toUiStateFlow(label: String): StateFlow<UiState<T>> =
        this.map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val root = firestoreError ?: error
                Log.w(TAG, "Error observing $label", root)
                emit(UiState.Error(root.message ?: "Unable to sync $label"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = UiState.Loading
            )

    val preferencesState: StateFlow<UiState<UserPreferences>> =
        repository.observePreferences().toUiStateFlow("preferences")

    val bookingsState: StateFlow<UiState<List<SerialBooking>>> =
        repository.observeBookings().toUiStateFlow("serial bookings")

    val doctorMessagesState: StateFlow<UiState<List<DoctorMessage>>> =
        repository.observeDoctorMessages().toUiStateFlow("doctor messages")

    val supportTicketsState: StateFlow<UiState<List<SupportTicket>>> =
        repository.observeSupportTickets().toUiStateFlow("support tickets")

    val storeUpdatesState: StateFlow<UiState<List<StoreUpdate>>> =
        repository.observeStoreUpdates().toUiStateFlow("store updates")

    val adCampaignsState: StateFlow<UiState<List<AdCampaign>>> =
        repository.observeAdCampaigns().toUiStateFlow("ads campaigns")

    val privacyLogsState: StateFlow<UiState<List<PrivacyLog>>> =
        repository.observePrivacyLogs().toUiStateFlow("privacy logs")

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private val _isAppLocked = MutableStateFlow(false)
    val isAppLocked: StateFlow<Boolean> = _isAppLocked.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureUserProfileAndPreferences(userDisplayName, userEmail)
        }
    }

    private fun currentPrefs(): UserPreferences =
        (preferencesState.value as? UiState.Success)?.data ?: UserPreferences(userId = currentUserId)

    fun clearToast() {
        _toastMessage.value = null
    }

    fun showToast(message: String) {
        _toastMessage.value = message
    }

    fun lockIfPinEnabled() {
        val prefs = currentPrefs()
        if (prefs.pinEnabled && prefs.autoLockEnabled && prefs.pinHash.isNotBlank()) {
            _isAppLocked.value = true
        }
    }

    fun lockNow() {
        val prefs = currentPrefs()
        if (prefs.pinEnabled && prefs.pinHash.isNotBlank()) {
            _isAppLocked.value = true
        } else {
            _toastMessage.value = "Set a 4-digit PIN inside Hard Privacy first."
        }
    }

    fun attemptUnlock(pin: String): Boolean {
        val prefs = currentPrefs()
        val ok = PrivacyUtils.verifyPin(pin, prefs.pinSalt, prefs.pinHash)
        if (ok) {
            _isAppLocked.value = false
            viewModelScope.launch {
                repository.logPrivacyEvent("PIN_UNLOCKED", "Privacy Shield unlocked with verified PIN.")
            }
        }
        return ok
    }

    fun toggleDarkTheme() {
        val prefs = currentPrefs()
        val next = !prefs.darkTheme
        viewModelScope.launch {
            val result = repository.savePreferences(
                prefs.copy(darkTheme = next),
                logAction = "THEME_CHANGED",
                logDetail = if (next) "Switched to Dark Mode" else "Switched to White Mode"
            )
            result.onFailure { _toastMessage.value = it.localizedMessage ?: "Failed to update theme" }
        }
    }

    fun setLanguage(languageCode: String, languageLabel: String) {
        val prefs = currentPrefs()
        viewModelScope.launch {
            val result = repository.savePreferences(
                prefs.copy(languageCode = languageCode),
                logAction = "LANGUAGE_CHANGED",
                logDetail = "Language changed to $languageLabel ($languageCode)"
            )
            result.onSuccess {
                _toastMessage.value = "Language set to $languageLabel"
            }.onFailure {
                _toastMessage.value = it.localizedMessage ?: "Failed to update language"
            }
        }
    }

    fun updatePrivacyFlag(
        privacyModeEnabled: Boolean? = null,
        maskPatientData: Boolean? = null,
        secureScreenEnabled: Boolean? = null,
        autoLockEnabled: Boolean? = null,
        logDetail: String
    ) {
        val prefs = currentPrefs()
        val updated = prefs.copy(
            privacyModeEnabled = privacyModeEnabled ?: prefs.privacyModeEnabled,
            maskPatientData = maskPatientData ?: prefs.maskPatientData,
            secureScreenEnabled = secureScreenEnabled ?: prefs.secureScreenEnabled,
            autoLockEnabled = autoLockEnabled ?: prefs.autoLockEnabled
        )
        viewModelScope.launch {
            repository.savePreferences(updated, "PRIVACY_UPDATED", logDetail)
                .onSuccess { _toastMessage.value = logDetail }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Could not save privacy setting" }
        }
    }

    fun enablePinLock(pin: String) {
        if (pin.length != 4 || !pin.all { it.isDigit() }) {
            _toastMessage.value = "Enter a valid 4-digit numeric PIN."
            return
        }
        val prefs = currentPrefs()
        val salt = PrivacyUtils.generateSalt()
        val hash = PrivacyUtils.hashPin(pin, salt)
        viewModelScope.launch {
            repository.savePreferences(
                prefs.copy(pinEnabled = true, pinSalt = salt, pinHash = hash, privacyModeEnabled = true),
                logAction = "PIN_ENABLED",
                logDetail = "4-digit salted SHA-256 Privacy PIN enabled."
            ).onSuccess {
                _toastMessage.value = "Privacy PIN Lock enabled!"
            }.onFailure {
                _toastMessage.value = it.localizedMessage ?: "Failed to enable PIN"
            }
        }
    }

    fun disablePinLock() {
        val prefs = currentPrefs()
        viewModelScope.launch {
            repository.savePreferences(
                prefs.copy(pinEnabled = false, pinSalt = "", pinHash = ""),
                logAction = "PIN_DISABLED",
                logDetail = "Privacy PIN Lock disabled by owner."
            ).onSuccess {
                _isAppLocked.value = false
                _toastMessage.value = "Privacy PIN Lock removed."
            }.onFailure {
                _toastMessage.value = it.localizedMessage ?: "Failed to remove PIN"
            }
        }
    }

    fun bookSerial(
        doctor: DoctorContact,
        patientName: String,
        patientAge: Int,
        patientPhone: String,
        visitDate: String,
        timeSlot: String,
        reason: String,
        urgency: String,
        onComplete: () -> Unit = {}
    ) {
        val existingBookings = (bookingsState.value as? UiState.Success)?.data.orEmpty()
        val nextSeq = (existingBookings.maxOfOrNull { it.serialSequence } ?: 100L) + 1L
        val prefs = currentPrefs()
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.bookSerialWithDoctorMessage(
                doctor = doctor,
                patientName = patientName,
                patientAge = patientAge,
                patientPhone = patientPhone,
                visitDate = visitDate,
                timeSlot = timeSlot,
                reason = reason,
                urgency = urgency,
                nextSequence = nextSeq,
                maskInDoctorPreview = prefs.maskPatientData
            )
            _isBusy.value = false
            result.onSuccess { (serial, docName) ->
                _toastMessage.value = "Serial $serial booked · Direct alert sent to $docName!"
                onComplete()
            }.onFailure {
                _toastMessage.value = it.localizedMessage ?: "Could not book serial"
            }
        }
    }

    fun updateBookingStatus(booking: SerialBooking, newStatus: String, newMsgStatus: String) {
        viewModelScope.launch {
            repository.updateBookingStatus(booking.id, booking.doctorMessageId, newStatus, newMsgStatus)
                .onSuccess { _toastMessage.value = "Serial ${booking.serialNumber} marked $newStatus" }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Status update failed" }
        }
    }

    fun updateDoctorMessageStatus(message: DoctorMessage, status: String) {
        viewModelScope.launch {
            repository.updateDoctorMessageStatus(message.id, status)
                .onSuccess { _toastMessage.value = "Alert for ${message.serialNumber} marked $status" }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Update failed" }
        }
    }

    fun submitTicket(
        targetType: String,
        targetName: String,
        category: String,
        priority: String,
        subject: String,
        description: String,
        contactPhone: String,
        onComplete: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.submitSupportTicket(
                targetType, targetName, category, priority, subject, description, contactPhone
            )
            _isBusy.value = false
            result.onSuccess {
                _toastMessage.value = "Request sent to $targetName!"
                onComplete()
            }.onFailure {
                _toastMessage.value = it.localizedMessage ?: "Failed to submit ticket"
            }
        }
    }

    fun updateTicketStatus(ticketId: String, status: String) {
        viewModelScope.launch {
            repository.updateTicketStatus(ticketId, status)
                .onSuccess { _toastMessage.value = "Ticket marked $status" }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Update failed" }
        }
    }

    fun addStoreUpdate(
        title: String,
        category: String,
        itemName: String,
        stockStatus: String,
        quantityLabel: String,
        unitPrice: String,
        note: String,
        onComplete: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.addStoreUpdate(
                title, category, itemName, stockStatus, quantityLabel, unitPrice, note,
                updatedBy = userDisplayName.ifBlank { "Pharmacy Desk" }
            )
            _isBusy.value = false
            result.onSuccess {
                _toastMessage.value = "Medical store update published!"
                onComplete()
            }.onFailure {
                _toastMessage.value = it.localizedMessage ?: "Failed to publish update"
            }
        }
    }

    fun deleteStoreUpdate(updateId: String) {
        viewModelScope.launch {
            repository.deleteStoreUpdate(updateId)
                .onSuccess { _toastMessage.value = "Update removed." }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Delete failed" }
        }
    }

    fun createAdCampaign(
        title: String,
        subtitle: String,
        placement: String,
        targetAudience: String,
        budgetUsd: Double,
        ctaLabel: String,
        onComplete: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.createAdCampaign(
                title, subtitle, placement, targetAudience, budgetUsd, ctaLabel
            )
            _isBusy.value = false
            result.onSuccess {
                _toastMessage.value = "Ads campaign launched on dashboard!"
                onComplete()
            }.onFailure {
                _toastMessage.value = it.localizedMessage ?: "Failed to launch campaign"
            }
        }
    }

    fun toggleCampaign(campaign: AdCampaign) {
        viewModelScope.launch {
            repository.toggleCampaignStatus(campaign.id, campaign.status)
                .onSuccess {
                    val msg = if (campaign.status == "ACTIVE") "Campaign paused" else "Campaign resumed"
                    _toastMessage.value = msg
                }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Update failed" }
        }
    }

    fun recordCampaignClick(campaign: AdCampaign) {
        viewModelScope.launch {
            repository.recordCampaignClick(campaign.id)
        }
    }

    fun endCampaign(campaign: AdCampaign) {
        viewModelScope.launch {
            repository.endCampaign(campaign.id)
                .onSuccess { _toastMessage.value = "Campaign ended." }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Could not end campaign" }
        }
    }

    companion object {
        private const val TAG = "CareDeskVM"
        private const val STOP_TIMEOUT_MS = 5000L
    }
}
