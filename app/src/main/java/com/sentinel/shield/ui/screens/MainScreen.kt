package com.sentinel.shield.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.*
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sentinel.shield.data.model.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    state: ShieldState,
    threats: List<ScannedApp>,
    stats: ShieldStats,
    onStartScan: () -> Unit,
    onToggleProtection: () -> Unit,
    onOpenThreat: (ScannedApp) -> Unit,
    onRequestPermissions: () -> Unit,
    hasConsent: Boolean
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text("SentinelShield", fontWeight = FontWeight.Bold)
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.3f),
                    titleContentColor = MaterialTheme.colorScheme.primary
                ),
                actions = {
                    if (!hasConsent) {
                        IconButton(onClick = onRequestPermissions) {
                            Icon(Icons.Default.Lock, "تفعيل",
                                tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            // Status Card
            item {
                StatusCard(
                    state = state,
                    stats = stats,
                    onStartScan = onStartScan,
                    onToggleProtection = onToggleProtection,
                    hasConsent = hasConsent
                )
            }

            // Quick Stats
            item {
                StatsRow(stats = stats)
            }

            // Threats List Header
            if (threats.isNotEmpty()) {
                item {
                    Text(
                        text = "🚨 التهديدات المكتشفة (${threats.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }

                items(threats) { threat ->
                    ThreatCard(threat = threat, onClick = { onOpenThreat(threat) })
                }
            }

            // Footer
            item {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "© 2026 eiad451 — جميع الحقوق محفوظة",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f),
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "SentinelShield v${ShieldStats().version}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f),
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun StatusCard(
    state: ShieldState,
    stats: ShieldStats,
    onStartScan: () -> Unit,
    onToggleProtection: () -> Unit,
    hasConsent: Boolean
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Shield Icon
            val shieldEmoji = if (hasConsent && state.isActive) "🛡️" else "🔒"
            val statusText = when {
                state.isScanning -> "🔍 جاري الفحص..."
                state.isActive && hasConsent -> "✅ الجهاز محمي — الدرع نشط"
                hasConsent -> "⚠️ الدرع غير نشط"
                else -> "🔒 الحماية غير مفعلة"
            }

            Text(text = shieldEmoji, fontSize = 64.sp)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = statusText,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = when {
                    state.isScanning -> MaterialTheme.colorScheme.tertiary
                    state.isActive && hasConsent -> MaterialTheme.colorScheme.primary
                    else -> MaterialTheme.colorScheme.error
                }
            )

            if (state.isScanning) {
                Spacer(modifier = Modifier.height(12.dp))
                LinearProgressIndicator(
                    progress = { state.scanProgress / 100f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.outline
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "${state.scannedApps} / ${state.totalApps} — ${state.currentApp}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = onStartScan,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    enabled = !state.isScanning && hasConsent,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Icon(Icons.Default.Search, "فحص")
                    Spacer(Modifier.width(6.dp))
                    Text(if (state.isScanning) "جاري..." else "🔍 فحص الآن",
                        fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = onToggleProtection,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = if (state.isActive)
                            MaterialTheme.colorScheme.error
                        else MaterialTheme.colorScheme.primary
                    )
                ) {
                    Icon(
                        if (state.isActive) Icons.Default.PowerSettingsNew else Icons.Default.Lock,
                        "تشغيل/إيقاف"
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(if (state.isActive) "إيقاف" else "تشغيل",
                        fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun StatsRow(stats: ShieldStats) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        StatItem(
            modifier = Modifier.weight(1f),
            value = "${stats.totalScans}",
            label = "فحوصات",
            color = MaterialTheme.colorScheme.primary,
            icon = "📊"
        )
        StatItem(
            modifier = Modifier.weight(1f),
            value = "${stats.threatsFound}",
            label = "تهديدات",
            color = if (stats.threatsFound > 0) MaterialTheme.colorScheme.error
            else MaterialTheme.colorScheme.primary,
            icon = "🚨"
        )
        StatItem(
            modifier = Modifier.weight(1f),
            value = "${stats.threatsBlocked}",
            label = "محظورة",
            color = if (stats.threatsBlocked > 0) MaterialTheme.colorScheme.error
            else MaterialTheme.colorScheme.primary,
            icon = "🔒"
        )
        StatItem(
            modifier = Modifier.weight(1f),
            value = "${stats.cleanApps}",
            label = "آمنة",
            color = MaterialTheme.colorScheme.primary,
            icon = "✅"
        )
    }
}

@Composable
private fun StatItem(
    modifier: Modifier = Modifier,
    value: String,
    label: String,
    color: Color,
    icon: String
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = icon, fontSize = 18.sp)
            Spacer(Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = color
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
            )
        }
    }
}

@Composable
private fun ThreatCard(threat: ScannedApp, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(
                alpha = if (threat.threatLevel == ThreatLevel.CRITICAL) 0.9f else 0.7f
            )
        ),
        border = if (threat.threatLevel == ThreatLevel.CRITICAL)
            BorderStroke(1.dp, MaterialTheme.colorScheme.error)
        else null
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Level indicator
            val levelColor = when (threat.threatLevel) {
                ThreatLevel.CRITICAL -> MaterialTheme.colorScheme.error
                ThreatLevel.HIGH -> Color(0xFFFF9800)
                ThreatLevel.MEDIUM -> Color(0xFFFFEB3B)
                else -> MaterialTheme.colorScheme.primary
            }

            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(levelColor.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = when (threat.threatLevel) {
                        ThreatLevel.CRITICAL -> "🔴"
                        ThreatLevel.HIGH -> "🟠"
                        ThreatLevel.MEDIUM -> "🟡"
                        else -> "🟢"
                    },
                    fontSize = 20.sp
                )
            }

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = threat.appName,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = threat.threatType.ifEmpty { "غير معروف" },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "${threat.score}%",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = levelColor
                )
                Text(
                    text = threat.threatLevel.label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                )
            }
        }
    }
}
