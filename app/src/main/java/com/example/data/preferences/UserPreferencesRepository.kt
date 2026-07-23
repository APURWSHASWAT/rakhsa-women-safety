package com.example.data.preferences

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class UserPreferencesRepository(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("raksha_user_prefs", Context.MODE_PRIVATE)

    private val _disclaimerAgreed = MutableStateFlow(prefs.getBoolean(KEY_DISCLAIMER_AGREED, false))
    val disclaimerAgreed: StateFlow<Boolean> = _disclaimerAgreed.asStateFlow()

    private val _isLoggedIn = MutableStateFlow(prefs.getBoolean(KEY_IS_LOGGED_IN, false))
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()

    private val _userPhone = MutableStateFlow(prefs.getString(KEY_USER_PHONE, "") ?: "")
    val userPhone: StateFlow<String> = _userPhone.asStateFlow()

    private val _userName = MutableStateFlow(prefs.getString(KEY_USER_NAME, "User") ?: "User")
    val userName: StateFlow<String> = _userName.asStateFlow()

    private val _bloodGroup = MutableStateFlow(prefs.getString(KEY_BLOOD_GROUP, "O+") ?: "O+")
    val bloodGroup: StateFlow<String> = _bloodGroup.asStateFlow()

    private val _customSosMessage = MutableStateFlow(
        prefs.getString(
            KEY_CUSTOM_SOS_MSG,
            "HELP! I am in danger. Please help immediately."
        ) ?: "HELP! I am in danger. Please help immediately."
    )
    val customSosMessage: StateFlow<String> = _customSosMessage.asStateFlow()

    private val _themeMode = MutableStateFlow(prefs.getString(KEY_THEME_MODE, "DARK") ?: "DARK")
    val themeMode: StateFlow<String> = _themeMode.asStateFlow()

    private val _testSosMode = MutableStateFlow(prefs.getBoolean(KEY_TEST_SOS_MODE, false))
    val testSosMode: StateFlow<Boolean> = _testSosMode.asStateFlow()

    fun setDisclaimerAgreed(agreed: Boolean) {
        prefs.edit().putBoolean(KEY_DISCLAIMER_AGREED, agreed).apply()
        _disclaimerAgreed.value = agreed
    }

    fun setLoggedIn(loggedIn: Boolean, phone: String = "", name: String = "User") {
        prefs.edit().apply {
            putBoolean(KEY_IS_LOGGED_IN, loggedIn)
            if (phone.isNotEmpty()) putString(KEY_USER_PHONE, phone)
            if (name.isNotEmpty()) putString(KEY_USER_NAME, name)
        }.apply()
        _isLoggedIn.value = loggedIn
        if (phone.isNotEmpty()) _userPhone.value = phone
        if (name.isNotEmpty()) _userName.value = name
    }

    fun updateProfile(name: String, phone: String, bloodGroup: String) {
        prefs.edit().apply {
            putString(KEY_USER_NAME, name)
            putString(KEY_USER_PHONE, phone)
            putString(KEY_BLOOD_GROUP, bloodGroup)
        }.apply()
        _userName.value = name
        _userPhone.value = phone
        _bloodGroup.value = bloodGroup
    }

    fun setCustomSosMessage(msg: String) {
        prefs.edit().putString(KEY_CUSTOM_SOS_MSG, msg).apply()
        _customSosMessage.value = msg
    }

    fun setThemeMode(mode: String) { // "SYSTEM", "LIGHT", "DARK"
        prefs.edit().putString(KEY_THEME_MODE, mode).apply()
        _themeMode.value = mode
    }

    fun setTestSosMode(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_TEST_SOS_MODE, enabled).apply()
        _testSosMode.value = enabled
    }

    fun logout() {
        prefs.edit().putBoolean(KEY_IS_LOGGED_IN, false).apply()
        _isLoggedIn.value = false
    }

    fun resetApp() {
        prefs.edit().clear().apply()
        _disclaimerAgreed.value = false
        _isLoggedIn.value = false
        _userPhone.value = ""
        _userName.value = "User"
        _bloodGroup.value = "O+"
        _customSosMessage.value = "HELP! I am in danger. Please help immediately."
        _themeMode.value = "DARK"
        _testSosMode.value = false
    }

    companion object {
        private const val KEY_DISCLAIMER_AGREED = "disclaimer_agreed"
        private const val KEY_IS_LOGGED_IN = "is_logged_in"
        private const val KEY_USER_PHONE = "user_phone"
        private const val KEY_USER_NAME = "user_name"
        private const val KEY_BLOOD_GROUP = "blood_group"
        private const val KEY_CUSTOM_SOS_MSG = "custom_sos_msg"
        private const val KEY_THEME_MODE = "theme_mode"
        private const val KEY_TEST_SOS_MODE = "test_sos_mode"
    }
}
