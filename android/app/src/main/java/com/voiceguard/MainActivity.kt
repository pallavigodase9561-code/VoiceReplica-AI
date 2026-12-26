package com.voiceguard

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.Build
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.voiceguard.ui.navigation.VoiceGuardNavHost
import com.voiceguard.ui.theme.CyberDarkBackground
import com.voiceguard.ui.theme.VoiceGuardTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON or
                WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
            )
        }

        // Request critical runtime permissions: Contacts, Mic, Phone State, Call Log, Notifications
        requestCriticalPermissions()

        val app = application as VoiceGuardApplication
        val repository = app.repository
        val prefs = app.preferencesManager
        val simulatorEngine = app.simulatorEngine
        val realCallManager = app.realCallManager

        handleCallIntent(intent, realCallManager)

        setContent {
            VoiceGuardTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = CyberDarkBackground
                ) {
                    VoiceGuardNavHost(
                        repository = repository,
                        prefs = prefs,
                        simulatorEngine = simulatorEngine,
                        realCallManager = realCallManager
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        val app = application as? VoiceGuardApplication
        app?.realCallManager?.let { handleCallIntent(intent, it) }
    }

    private fun handleCallIntent(intent: Intent?, realCallManager: com.voiceguard.telecom.RealCallManager) {
        if (intent == null) return
        val isRealCall = intent.getBooleanExtra("EXTRA_REAL_CALL_ACTIVE", false)
        val incomingNumber = intent.getStringExtra("EXTRA_INCOMING_NUMBER") ?: ""
        val callState = intent.getStringExtra("EXTRA_CALL_STATE") ?: "RINGING"
        if (isRealCall) {
            when (callState) {
                "OFFHOOK" -> realCallManager.onCallAnswered(incomingNumber)
                "IDLE" -> realCallManager.onCallEnded()
                else -> if (incomingNumber.isNotBlank()) realCallManager.onCallRinging(incomingNumber)
            }
        }
    }

    private fun requestCriticalPermissions() {
        val requiredPerms = mutableListOf(
            Manifest.permission.READ_CONTACTS,
            Manifest.permission.READ_PHONE_STATE,
            Manifest.permission.READ_CALL_LOG,
            Manifest.permission.RECORD_AUDIO
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            requiredPerms.add(Manifest.permission.POST_NOTIFICATIONS)
        }

        val missing = requiredPerms.filter {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }
        if (missing.isNotEmpty()) {
            ActivityCompat.requestPermissions(this, missing.toTypedArray(), 101)
        }
    }
}
