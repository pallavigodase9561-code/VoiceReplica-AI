package com.voiceguard.ui.screens.attacklab

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import com.voiceguard.domain.model.RiskTier
import com.voiceguard.domain.model.AttackScenario
import com.voiceguard.simulator.DemoAttackScenarios
import com.voiceguard.ui.theme.*

@Composable
fun AttackLabScreen(
    onSelectScenario: (AttackScenario) -> Unit,
    onBack: () -> Unit
) {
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
                    text = "SIH JUDGE BENCHMARK LAB",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = NeuralCyan,
                    letterSpacing = 1.sp
                )
                Text(
                    text = "VoiceGuard Attack Lab",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Select an adversarial scenario below to simulate an active impersonation attack and observe real-time AI forensic detection.",
            fontSize = 12.sp,
            color = TextSecondary,
            lineHeight = 16.sp
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Scenarios List
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(DemoAttackScenarios.scenarios) { scenario ->
                AttackScenarioCard(
                    scenario = scenario,
                    onLaunch = { onSelectScenario(scenario) }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
fun AttackScenarioCard(
    scenario: AttackScenario,
    onLaunch: () -> Unit
) {
    val tierColor = when (scenario.expectedThreatLevel) {
        RiskTier.CRITICAL_IMPERSONATION -> ThreatCrimson
        RiskTier.SUSPICIOUS -> Color(0xFFFF6D00)
        RiskTier.CAUTION -> CautionAmber
        RiskTier.SAFE -> SafeEmerald
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(CyberDarkSurface)
            .border(1.dp, CyberCardBorder, RoundedCornerShape(14.dp))
            .clickable(onClick = onLaunch)
            .padding(16.dp)
    ) {
        Column {
            // Top Row: Threat Tier Badge + Language Indicator
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(tierColor.copy(alpha = 0.15f))
                        .border(1.dp, tierColor.copy(alpha = 0.4f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = scenario.expectedThreatLevel.label,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = tierColor,
                        maxLines = 1
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(CyberDarkBackground)
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.Language, contentDescription = null, tint = NeuralCyan, modifier = Modifier.size(12.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = scenario.language.uppercase(),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = NeuralCyan
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = scenario.title,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = scenario.subtitle,
                fontSize = 11.sp,
                color = TextSecondary,
                lineHeight = 16.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Caller: ${scenario.incomingNumber}",
                    fontSize = 11.sp,
                    color = TextMuted
                )

                Button(
                    onClick = onLaunch,
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = tierColor)
                ) {
                    Text(
                        text = "START ATTACK",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (scenario.expectedThreatLevel == RiskTier.SAFE) CyberDarkBackground else Color.White
                    )
                }
            }
        }
    }
}
