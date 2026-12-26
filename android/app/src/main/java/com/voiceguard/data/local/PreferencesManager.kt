package com.voiceguard.data.local

import android.content.Context
import android.content.SharedPreferences

class PreferencesManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("voiceguard_prefs", Context.MODE_PRIVATE)

    var isDemoAccount: Boolean
        get() = prefs.getBoolean("is_demo_account", true)
        set(value) = prefs.edit().putBoolean("is_demo_account", value).apply()

    var userName: String
        get() = prefs.getString("user_name", "Dhanashri Pawar") ?: "Dhanashri Pawar"
        set(value) = prefs.edit().putString("user_name", value).apply()

    var userEmail: String
        get() = prefs.getString("user_email", "dhanashri.pawar@demo.voiceguard.ai") ?: "dhanashri.pawar@demo.voiceguard.ai"
        set(value) = prefs.edit().putString("user_email", value).apply()

    var retainRawAudio: Boolean
        get() = prefs.getBoolean("retain_raw_audio", false) // Default strictly FALSE (Privacy First)
        set(value) = prefs.edit().putBoolean("retain_raw_audio", value).apply()

    var retentionPeriod: String
        get() = prefs.getString("retention_period", "NEVER") ?: "NEVER"
        set(value) = prefs.edit().putString("retention_period", value).apply()

    var onDeviceOnlyInference: Boolean
        get() = prefs.getBoolean("on_device_only", true)
        set(value) = prefs.edit().putBoolean("on_device_only", value).apply()

    var callScreeningRoleGranted: Boolean
        get() = prefs.getBoolean("call_screening_granted", false)
        set(value) = prefs.edit().putBoolean("call_screening_granted", value).apply()

    var detectionSensitivity: String
        get() = prefs.getString("detection_sensitivity", "HIGH") ?: "HIGH"
        set(value) = prefs.edit().putString("detection_sensitivity", value).apply()

    fun calculateSecurityScore(protectedContactsCount: Int, callScreeningActive: Boolean): Int {
        var score = 50
        if (protectedContactsCount > 0) score += 20
        if (callScreeningActive) score += 15
        if (!retainRawAudio) score += 10
        if (onDeviceOnlyInference) score += 5
        return minOf(100, score)
    }

    fun clearAllUserData() {
        prefs.edit().clear().apply()
    }
}
