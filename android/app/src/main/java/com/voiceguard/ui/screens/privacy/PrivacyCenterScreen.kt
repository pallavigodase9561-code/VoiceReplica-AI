package com.voiceguard.ui.screens.privacy

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.voiceguard.data.local.PreferencesManager
import com.voiceguard.ui.theme.*

@Composable
fun PrivacyCenterScreen(
    prefs: PreferencesManager,
    onWipeAllData: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    var retainAudio by remember { mutableStateOf(prefs.retainRawAudio) }
    var onDeviceOnly by remember { mutableStateOf(prefs.onDeviceOnlyInference) }
    var retentionPeriod by remember { mutableStateOf(prefs.retentionPeriod) }
    var showConfirmWipeDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CyberDarkBackground)
            .padding(horizontal = 20.dp)
            .verticalScroll(scrollState)
    ) {
        Spacer(modifier = Modifier.height(24.dp))

        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = TextPrimary)
            }
            Spacer(modifier = Modifier.width(6.dp))
            Column {
                Text(
                    text = "DATA SOVEREIGNTY",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = SafeEmerald,
                    letterSpacing = 1.sp
                )
                Text(
                    text = "Privacy & Consent Center",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Privacy Guarantee Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(CyberDarkSurface)
                .border(1.dp, SafeEmerald.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                .padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.Top) {
                Icon(
                    imageVector = Icons.Default.VerifiedUser,
                    contentDescription = null,
                    tint = SafeEmerald,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "Zero Raw Audio Retention Guarantee",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = SafeEmerald
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "VoiceGuard computes spectral & vocoder feature vectors in ephemeral memory (RAM) and discards them immediately after inference. Raw voice waveforms are NEVER stored on disk or transferred to external servers.",
                        fontSize = 11.sp,
                        color = TextSecondary,
                        lineHeight = 16.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "PRIVACY PREFERENCES",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = TextSecondary,
            letterSpacing = 1.sp
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Toggle 1: Raw Audio Retention
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(CyberDarkSurface)
                .border(1.dp, CyberCardBorder, RoundedCornerShape(14.dp))
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = "Retain Raw Audio Waveforms", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                    Text(text = "Keep temporary audio files for user playback. Strongly recommended OFF.", fontSize = 10.sp, color = TextSecondary)
                }
                Switch(
                    checked = retainAudio,
                    onCheckedChange = {
                        retainAudio = it
                        prefs.retainRawAudio = it
                    },
                    colors = SwitchDefaults.colors(checkedThumbColor = SafeEmerald)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Toggle 2: Strict On-Device Inference
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(CyberDarkSurface)
                .border(1.dp, CyberCardBorder, RoundedCornerShape(14.dp))
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = "Strict On-Device Processing", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                    Text(text = "Perform ML inference strictly on mobile edge CPU/NNAPI without internet access.", fontSize = 10.sp, color = TextSecondary)
                }
                Switch(
                    checked = onDeviceOnly,
                    onCheckedChange = {
                        onDeviceOnly = it
                        prefs.onDeviceOnlyInference = it
                    },
                    colors = SwitchDefaults.colors(checkedThumbColor = SafeEmerald)
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "TRANSPARENCY AUDIT",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = TextSecondary,
            letterSpacing = 1.sp
        )

        Spacer(modifier = Modifier.height(10.dp))

        TransparencyItem(title = "What We Collect", detail = "Incoming caller phone numbers, acoustic feature summaries (e.g. F0 std, Mel variance), and security timestamps.")
        Spacer(modifier = Modifier.height(6.dp))
        TransparencyItem(title = "Why We Collect It", detail = "To compute multi-factor impersonation risk and protect citizens against financial extortion.")
        Spacer(modifier = Modifier.height(6.dp))
        TransparencyItem(title = "Where Processing Happens", detail = "100% On-Device mobile hardware (TFLite / ONNX Runtime Mobile edge model).")
        Spacer(modifier = Modifier.height(6.dp))
        TransparencyItem(title = "How Long It Is Retained", detail = "Ephemeral RAM buffers are destroyed immediately upon window completion.")

        Spacer(modifier = Modifier.height(24.dp))

        // ONE-TAP DATA PURGE BUTTON
        Button(
            onClick = { showConfirmWipeDialog = true },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = ThreatCrimson)
        ) {
            Icon(imageVector = Icons.Default.DeleteForever, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = "Delete All My Data (One-Tap Wipe)", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
        }

        Spacer(modifier = Modifier.height(30.dp))
    }

    if (showConfirmWipeDialog) {
        AlertDialog(
            onDismissRequest = { showConfirmWipeDialog = false },
            title = { Text("Delete All Stored Data?", color = TextPrimary) },
            text = {
                Text(
                    text = "This will permanently purge all call session logs, incident records, enrolled voice embeddings, and local settings from this device.",
                    color = TextSecondary,
                    fontSize = 12.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onWipeAllData()
                        prefs.clearAllUserData()
                        showConfirmWipeDialog = false
                        Toast.makeText(context, "All user data purged successfully.", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ThreatCrimson)
                ) {
                    Text("Permanently Wipe", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmWipeDialog = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            },
            containerColor = CyberDarkSurface
        )
    }
}

@Composable
fun TransparencyItem(title: String, detail: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(CyberDarkSurface)
            .border(1.dp, CyberCardBorder, RoundedCornerShape(10.dp))
            .padding(12.dp)
    ) {
        Column {
            Text(text = title, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = NeuralCyan)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = detail, fontSize = 10.sp, color = TextSecondary, lineHeight = 14.sp)
        }
    }
}
