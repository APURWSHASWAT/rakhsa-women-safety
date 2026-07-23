package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.EmergencyLog
import com.example.data.local.JourneyLog
import com.example.data.local.TrustedContact
import com.example.data.repository.RakshaRepository
import com.example.util.LocationData
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class FakeCallState(
    val callerName: String = "Mom",
    val callerNumber: String = "+1 (555) 019-2834",
    val delaySeconds: Int = 0,
    val isRinging: Boolean = false,
    val isConnected: Boolean = false,
    val callDurationSeconds: Int = 0
)

class RakshaViewModel(application: Application) : AndroidViewModel(application) {
    val repository = RakshaRepository(application)

    val isLoggedIn = repository.userPrefs.isLoggedIn
    val disclaimerAgreed = repository.userPrefs.disclaimerAgreed
    val userName = repository.userPrefs.userName
    val userPhone = repository.userPrefs.userPhone
    val bloodGroup = repository.userPrefs.bloodGroup
    val themeMode = repository.userPrefs.themeMode
    val customSosMessage = repository.userPrefs.customSosMessage
    val isTestSosMode = repository.userPrefs.testSosMode

    val isOnline = repository.networkHelper.isOnline
    val currentLocation = repository.currentLocation
    val isSirenActive = repository.sirenHelper.isSirenActive
    val isLiveLocationSharing = repository.isLiveLocationSharing

    val trustedContacts: StateFlow<List<TrustedContact>> = repository.allContacts.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val contactsCount: StateFlow<Int> = repository.contactsCount.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = 0
    )

    val emergencyLogs: StateFlow<List<EmergencyLog>> = repository.allEmergencyLogs.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val lastEmergencyLog: StateFlow<EmergencyLog?> = repository.lastEmergencyLog.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    val activeJourney: StateFlow<JourneyLog?> = repository.activeJourney.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    val allJourneys: StateFlow<List<JourneyLog>> = repository.allJourneys.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    private val _batteryLevel = MutableStateFlow(repository.batteryHelper.getBatteryPercentage())
    val batteryLevel: StateFlow<Int> = _batteryLevel.asStateFlow()

    private val _sosCountdown = MutableStateFlow<Int?>(null)
    val sosCountdown: StateFlow<Int?> = _sosCountdown.asStateFlow()

    private val _sosTriggeredSuccess = MutableStateFlow<Boolean?>(null)
    val sosTriggeredSuccess: StateFlow<Boolean?> = _sosTriggeredSuccess.asStateFlow()

    private val _fakeCallState = MutableStateFlow<FakeCallState?>(null)
    val fakeCallState: StateFlow<FakeCallState?> = _fakeCallState.asStateFlow()

    private var countdownJob: Job? = null
    private var fakeCallTimerJob: Job? = null
    private var callDurationJob: Job? = null

    init {
        // Initial setup
        refreshStatus()
    }

    fun refreshStatus() {
        _batteryLevel.value = repository.batteryHelper.getBatteryPercentage()
        repository.refreshLocation()
    }

    fun agreeToDisclaimer() {
        repository.userPrefs.setDisclaimerAgreed(true)
    }

    fun loginWithPhone(phone: String, name: String = "User") {
        repository.userPrefs.setLoggedIn(true, phone, name)
    }

    fun logout() {
        repository.userPrefs.logout()
    }

    fun startSosCountdown() {
        if (_sosCountdown.value != null) return
        _sosCountdown.value = 5
        countdownJob = viewModelScope.launch {
            for (i in 5 downTo 1) {
                _sosCountdown.value = i
                delay(1000)
            }
            _sosCountdown.value = null
            executeSosActivation()
        }
    }

    fun cancelSosCountdown() {
        countdownJob?.cancel()
        countdownJob = null
        _sosCountdown.value = null
    }

    fun triggerSosImmediately(isTest: Boolean = false) {
        cancelSosCountdown()
        viewModelScope.launch {
            executeSosActivation(isTest)
        }
    }

    private suspend fun executeSosActivation(isTest: Boolean = false) {
        val log = repository.triggerSosEmergency(isTest)
        _sosTriggeredSuccess.value = true
        delay(3000)
        _sosTriggeredSuccess.value = null
    }

    fun toggleSiren() {
        if (isSirenActive.value) {
            repository.sirenHelper.stopSiren()
        } else {
            repository.sirenHelper.startSiren()
        }
    }

    fun toggleLiveLocationSharing() {
        val newState = !isLiveLocationSharing.value
        repository.setLiveLocationSharing(newState)
    }

    fun addContact(name: String, phone: String, relationship: String, isPrimary: Boolean) {
        viewModelScope.launch {
            repository.addTrustedContact(name, phone, relationship, isPrimary)
        }
    }

    fun deleteContact(contact: TrustedContact) {
        viewModelScope.launch {
            repository.deleteTrustedContact(contact)
        }
    }

    fun startVehicleJourney(vehicleNo: String, driverName: String, destination: String, purpose: String) {
        viewModelScope.launch {
            repository.startJourney(vehicleNo, driverName, destination, purpose)
        }
    }

    fun stopVehicleJourney(journeyId: Long) {
        viewModelScope.launch {
            repository.stopJourney(journeyId)
        }
    }

    fun scheduleFakeCall(delaySeconds: Int, callerName: String = "Mom", callerNumber: String = "+1 (555) 019-2834") {
        fakeCallTimerJob?.cancel()
        _fakeCallState.value = FakeCallState(
            callerName = callerName,
            callerNumber = callerNumber,
            delaySeconds = delaySeconds,
            isRinging = false
        )

        fakeCallTimerJob = viewModelScope.launch {
            delay(delaySeconds * 1000L)
            _fakeCallState.value = _fakeCallState.value?.copy(isRinging = true)
        }
    }

    fun answerFakeCall() {
        fakeCallTimerJob?.cancel()
        _fakeCallState.value = _fakeCallState.value?.copy(
            isRinging = false,
            isConnected = true,
            callDurationSeconds = 0
        )
        startCallTimer()
    }

    private fun startCallTimer() {
        callDurationJob?.cancel()
        callDurationJob = viewModelScope.launch {
            var duration = 0
            while (_fakeCallState.value?.isConnected == true) {
                delay(1000)
                duration++
                _fakeCallState.value = _fakeCallState.value?.copy(callDurationSeconds = duration)
            }
        }
    }

    fun endFakeCall() {
        callDurationJob?.cancel()
        fakeCallTimerJob?.cancel()
        _fakeCallState.value = null
    }

    fun updateProfile(name: String, phone: String, bloodGroup: String) {
        repository.userPrefs.updateProfile(name, phone, bloodGroup)
    }

    fun setCustomSosMessage(msg: String) {
        repository.userPrefs.setCustomSosMessage(msg)
    }

    fun setThemeMode(mode: String) {
        repository.userPrefs.setThemeMode(mode)
    }

    fun setTestSosMode(enabled: Boolean) {
        repository.userPrefs.setTestSosMode(enabled)
    }

    fun resetApp() {
        repository.sirenHelper.stopSiren()
        endFakeCall()
        repository.userPrefs.resetApp()
        viewModelScope.launch {
            repository.emergencyLogDao.clearAllLogs()
        }
    }
}
