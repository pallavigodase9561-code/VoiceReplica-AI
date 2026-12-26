package com.voiceguard.telecom

import android.app.NotificationManager
import android.app.PendingIntent
import android.app.role.RoleManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.telecom.Call
import android.telecom.CallScreeningService
import android.telephony.TelephonyManager
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.core.app.NotificationCompat
import com.voiceguard.MainActivity
import com.voiceguard.R
import com.voiceguard.VoiceGuardApplication
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@RequiresApi(Build.VERSION_CODES.Q)
class VoiceGuardCallScreeningService : CallScreeningService() {

    override fun onScreenCall(callDetails: Call.Details) {
        val handle: Uri? = callDetails.handle
        val incomingNumber = handle?.schemeSpecificPart ?: "UNKNOWN"
        Log.d("VoiceGuardScreening", "Screening incoming call: $incomingNumber")

        val app = application as? VoiceGuardApplication
        val repository = app?.repository

        // Notify RealCallManager immediately so caller lookup and HUD activate
        if (incomingNumber.isNotBlank() && incomingNumber != "UNKNOWN") {
            app?.realCallManager?.onCallRinging(incomingNumber)
        }

        val responseBuilder = CallResponse.Builder()

        CoroutineScope(Dispatchers.IO).launch {
            val caller = repository?.getCaller(incomingNumber)
            if (caller != null && caller.reputationScore >= 0.85f) {
                responseBuilder.setDisallowCall(false)
                responseBuilder.setSilenceCall(true)
                responseBuilder.setSkipCallLog(false)
                responseBuilder.setSkipNotification(false)
            } else {
                responseBuilder.setDisallowCall(false)
                responseBuilder.setSilenceCall(false)
            }

            respondToCall(callDetails, responseBuilder.build())
        }
    }
}

class TelecomRoleHelper(private val context: Context) {

    fun isCallScreeningRoleHeld(): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val roleManager = context.getSystemService(Context.ROLE_SERVICE) as? RoleManager
            return roleManager?.isRoleHeld(RoleManager.ROLE_CALL_SCREENING) == true
        }
        return false
    }

    fun createRequestRoleIntent(): Intent? {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val roleManager = context.getSystemService(Context.ROLE_SERVICE) as? RoleManager
            return roleManager?.createRequestRoleIntent(RoleManager.ROLE_CALL_SCREENING)
        }
        return null
    }
}

class CallStateReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context?, intent: Intent?) {
        if (context == null || intent == null) return

        if (intent.action == TelephonyManager.ACTION_PHONE_STATE_CHANGED) {
            val state = intent.getStringExtra(TelephonyManager.EXTRA_STATE) ?: return
            @Suppress("DEPRECATION")
            val incomingNumber = intent.getStringExtra(TelephonyManager.EXTRA_INCOMING_NUMBER) ?: "Active Caller"
            Log.d("VoiceGuardReceiver", "Real Telephony event: $state for $incomingNumber")

            val app = VoiceGuardApplication.instance

            when (state) {
                TelephonyManager.EXTRA_STATE_RINGING -> {
                    app?.realCallManager?.onCallRinging(incomingNumber)
                    postCallProtectionNotification(context, incomingNumber, state)

                    // Auto-launch VoiceGuard on Ringing
                    try {
                        val autoLaunchIntent = Intent(context, MainActivity::class.java).apply {
                            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
                            putExtra("EXTRA_REAL_CALL_ACTIVE", true)
                            putExtra("EXTRA_INCOMING_NUMBER", incomingNumber)
                        }
                        context.startActivity(autoLaunchIntent)
                    } catch (e: Exception) {
                        Log.e("VoiceGuardReceiver", "Could not auto-start activity on ringing: ${e.message}")
                    }
                }

                TelephonyManager.EXTRA_STATE_OFFHOOK -> {
                    // Call picked up by user!
                    app?.realCallManager?.onCallAnswered(incomingNumber)
                    postCallProtectionNotification(context, incomingNumber, state)

                    // Auto-launch VoiceGuard HUD over call
                    try {
                        val autoLaunchIntent = Intent(context, MainActivity::class.java).apply {
                            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
                            putExtra("EXTRA_REAL_CALL_ACTIVE", true)
                            putExtra("EXTRA_INCOMING_NUMBER", incomingNumber)
                        }
                        context.startActivity(autoLaunchIntent)
                    } catch (e: Exception) {
                        Log.e("VoiceGuardReceiver", "Could not auto-start activity: ${e.message}")
                    }
                }

                TelephonyManager.EXTRA_STATE_IDLE -> {
                    // Call ended / hung up
                    app?.realCallManager?.onCallEnded()
                    val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                    notificationManager?.cancel(2026)
                }
            }
        }
    }

    private fun postCallProtectionNotification(context: Context, number: String, state: String) {
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return

        val mainIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
            putExtra("EXTRA_REAL_CALL_ACTIVE", true)
            putExtra("EXTRA_INCOMING_NUMBER", number)
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            101,
            mainIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or (if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) PendingIntent.FLAG_IMMUTABLE else 0)
        )

        val app = VoiceGuardApplication.instance
        val resolvedName = app?.realCallManager?.resolveContactName(number) ?: "Unknown Caller"
        val isKnown = resolvedName != "Unknown Caller" && resolvedName.isNotBlank()
        val callerLabel = if (isKnown) "$resolvedName ($number)" else number

        val isOffHook = state == TelephonyManager.EXTRA_STATE_OFFHOOK
        val title = if (isOffHook) "🛡️ VoiceGuard: Call Screening Active" else "🛡️ VoiceGuard: Incoming Call"
        val message = if (isOffHook) {
            "Analyzing live speech from $callerLabel for AI voice clone artifacts..."
        } else {
            if (isKnown) "Incoming call from $resolvedName ($number). Shield active." else "Incoming call from $number. Screening caller reputation..."
        }

        val notification = NotificationCompat.Builder(context, VoiceGuardApplication.CHANNEL_ID_ALERTS)
            .setSmallIcon(R.drawable.ic_certin_logo)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_CALL)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .setFullScreenIntent(pendingIntent, true)
            .addAction(R.drawable.ic_certin_logo, "Open Live VoiceGuard HUD", pendingIntent)
            .build()

        notificationManager.notify(2026, notification)
    }
}
