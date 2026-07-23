package com.example.data.repository

import android.content.Context
import com.example.data.local.EmergencyLog
import com.example.data.local.JourneyLog
import com.example.data.local.RakshaDatabase
import com.example.data.local.TrustedContact
import com.example.data.preferences.UserPreferencesRepository
import com.example.util.BatteryHelper
import com.example.util.LocationData
import com.example.util.LocationHelper
import com.example.util.NetworkHelper
import com.example.util.SirenHelper
import com.example.util.SmsHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class RakshaRepository(private val context: Context) {
    private val db = RakshaDatabase.getDatabase(context)
    val contactDao = db.trustedContactDao()
    val emergencyLogDao = db.emergencyLogDao()
    val journeyLogDao = db.journeyLogDao()

    val userPrefs = UserPreferencesRepository(context)
    val locationHelper = LocationHelper(context)
    val smsHelper = SmsHelper(context)
    val batteryHelper = BatteryHelper(context)
    val networkHelper = NetworkHelper(context)
    val sirenHelper = SirenHelper(context)

    val allContacts: Flow<List<TrustedContact>> = contactDao.getAllContacts()
    val contactsCount: Flow<Int> = contactDao.getContactsCount()
    val allEmergencyLogs: Flow<List<EmergencyLog>> = emergencyLogDao.getAllLogs()
    val lastEmergencyLog: Flow<EmergencyLog?> = emergencyLogDao.getLastEmergencyLog()
    val activeJourney: Flow<JourneyLog?> = journeyLogDao.getActiveJourney()
    val allJourneys: Flow<List<JourneyLog>> = journeyLogDao.getAllJourneys()

    private val _isLiveLocationSharing = MutableStateFlow(false)
    val isLiveLocationSharing: StateFlow<Boolean> = _isLiveLocationSharing.asStateFlow()

    private val _currentLocation = MutableStateFlow<LocationData?>(null)
    val currentLocation: StateFlow<LocationData?> = _currentLocation.asStateFlow()

    private val scope = CoroutineScope(Dispatchers.IO)

    init {
        // Refresh location initially
        refreshLocation()
    }

    fun refreshLocation() {
        scope.launch {
            val loc = locationHelper.getCurrentLocation()
            _currentLocation.value = loc
        }
    }

    suspend fun triggerSosEmergency(isTestRun: Boolean = false): EmergencyLog {
        val locationData = locationHelper.getCurrentLocation()
        _currentLocation.value = locationData
        val batteryLevel = batteryHelper.getBatteryPercentage()
        val contacts = contactDao.getContactsListSync()
        val phoneNumbers = contacts.map { it.phoneNumber }

        val timeFormatter = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
        val timestampStr = timeFormatter.format(Date())

        val isTestMode = isTestRun || userPrefs.testSosMode.value

        val messageSentHeader = if (isTestMode) {
            "[TEST SOS RUN] " + userPrefs.customSosMessage.value
        } else {
            userPrefs.customSosMessage.value
        }

        var smsSent = false
        if (!isTestMode && phoneNumbers.isNotEmpty()) {
            smsSent = smsHelper.sendSosSms(
                recipients = phoneNumbers,
                customMessageHeader = messageSentHeader,
                mapsUrl = locationData.mapsUrl,
                batteryPercent = batteryLevel,
                timestampStr = timestampStr
            )
        }

        val log = EmergencyLog(
            latitude = locationData.latitude,
            longitude = locationData.longitude,
            address = locationData.address,
            batteryLevel = batteryLevel,
            status = if (isTestMode) "TEST_RUN" else "ACTIVE_ALERT",
            googleMapsUrl = locationData.mapsUrl,
            messageSent = messageSentHeader,
            recipientsCount = phoneNumbers.size,
            isSynced = networkHelper.isOnline.value
        )

        val logId = emergencyLogDao.insertLog(log)
        return log.copy(id = logId)
    }

    suspend fun addTrustedContact(name: String, phone: String, relationship: String, isPrimary: Boolean): Long {
        val contact = TrustedContact(
            name = name,
            phoneNumber = phone,
            relationship = relationship,
            isPrimary = isPrimary
        )
        return contactDao.insertContact(contact)
    }

    suspend fun deleteTrustedContact(contact: TrustedContact) {
        contactDao.deleteContact(contact)
    }

    suspend fun startJourney(vehicleNumber: String, driverName: String, destination: String, purpose: String): Long {
        val locationData = locationHelper.getCurrentLocation()
        val contacts = contactDao.getContactsListSync()
        val phoneNumbers = contacts.map { it.phoneNumber }

        val journey = JourneyLog(
            vehicleNumber = vehicleNumber,
            driverName = driverName,
            destination = destination,
            purpose = purpose,
            isActive = true,
            lastLatitude = locationData.latitude,
            lastLongitude = locationData.longitude,
            lastAddress = locationData.address
        )
        val journeyId = journeyLogDao.insertJourney(journey)

        if (!userPrefs.testSosMode.value && phoneNumbers.isNotEmpty()) {
            smsHelper.sendJourneySms(
                recipients = phoneNumbers,
                vehicleNo = vehicleNumber,
                driverName = driverName,
                destination = destination,
                mapsUrl = locationData.mapsUrl
            )
        }

        return journeyId
    }

    suspend fun stopJourney(journeyId: Long) {
        journeyLogDao.stopJourney(journeyId)
    }

    fun setLiveLocationSharing(active: Boolean) {
        _isLiveLocationSharing.value = active
    }
}
