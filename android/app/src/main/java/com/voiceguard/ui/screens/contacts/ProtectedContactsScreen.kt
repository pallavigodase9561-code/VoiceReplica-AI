package com.voiceguard.ui.screens.contacts

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.voiceguard.data.local.entity.ProtectedContactEntity
import com.voiceguard.ui.theme.*

@Composable
fun ProtectedContactsScreen(
    contacts: List<ProtectedContactEntity>,
    onBack: () -> Unit
) {
    var showEnrollDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CyberDarkBackground)
            .padding(horizontal = 20.dp)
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
                    text = "SPEAKER CONSISTENCY SUBSYSTEM",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = NeuralCyan,
                    letterSpacing = 1.sp
                )
                Text(
                    text = "Protected Contacts",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Enroll voiceprints for trusted family members. VoiceGuard checks incoming calls against these embeddings to prevent voice clone impersonation.",
            fontSize = 12.sp,
            color = TextSecondary,
            lineHeight = 16.sp
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Contacts List
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(contacts) { contact ->
                ContactItemCard(contact = contact)
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Button(
            onClick = { showEnrollDialog = true },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = NeuralCyan)
        ) {
            Icon(imageVector = Icons.Default.Mic, contentDescription = null, tint = CyberDarkBackground, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = "Enroll New Family Voice Profile", color = CyberDarkBackground, fontWeight = FontWeight.Bold, fontSize = 13.sp)
        }

        Spacer(modifier = Modifier.height(24.dp))
    }

    if (showEnrollDialog) {
        VoiceEnrollmentDialog(onDismiss = { showEnrollDialog = false })
    }
}

@Composable
fun ContactItemCard(contact: ProtectedContactEntity) {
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
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(GlassAccent)
            ) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = null,
                    tint = NeuralCyan,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${contact.name} (${contact.relationship})",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Text(
                    text = contact.phoneNumber,
                    fontSize = 11.sp,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(SafeEmerald)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Enrolled (${contact.enrolledSamplesCount} audio samples) • Pitch: ${contact.baselinePitchHz} Hz",
                        fontSize = 10.sp,
                        color = SafeEmerald
                    )
                }
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(SafeEmerald.copy(alpha = 0.15f))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "PROTECTED",
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = SafeEmerald
                )
            }
        }
    }
}

@Composable
fun VoiceEnrollmentDialog(onDismiss: () -> Unit) {
    var sampleCount by remember { mutableStateOf(1) }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(
                onClick = {
                    if (sampleCount < 3) sampleCount++ else onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = NeuralCyan)
            ) {
                Text(
                    text = if (sampleCount < 3) "Record Sample $sampleCount/3" else "Complete Enrollment",
                    color = CyberDarkBackground,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = "Cancel", color = TextSecondary)
            }
        },
        title = { Text(text = "Voice Profile Enrollment", color = TextPrimary) },
        text = {
            Column {
                Text(
                    text = "Record 3 short audio samples (say: 'VoiceGuard protects my identity') to extract a 192-dimensional d-vector speaker embedding.",
                    fontSize = 12.sp,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(14.dp))
                LinearProgressIndicator(
                    progress = { sampleCount / 3f },
                    modifier = Modifier.fillMaxWidth().height(6.dp),
                    color = NeuralCyan,
                    trackColor = CyberDarkSurface
                )
            }
        },
        containerColor = CyberDarkSurface
    )
}
