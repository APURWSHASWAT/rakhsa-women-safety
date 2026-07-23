package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Contacts
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LocalPolice
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.PhoneCallback
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SignalCellular4Bar
import androidx.compose.material.icons.filled.SignalCellularOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.RakshaViewModel
import com.example.ui.theme.CrimsonDark
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.SafetyGold
import com.example.ui.theme.SafetyGreen
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class QuickActionItem(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val containerColor: Color,
    val testTag: String,
    val onClick: () -> Unit
)

@Composable
fun HomeScreen(
    viewModel: RakshaViewModel,
    onNavigateToLiveLocation: () -> Unit,
    onNavigateToVehicleJourney: () -> Unit,
    onNavigateToContacts: () -> Unit,
    onNavigateToPoliceStations: () -> Unit,
    onNavigateToFakeCall: () -> Unit,
    onNavigateToSiren: () -> Unit,
    onNavigateToHistory: () -> Unit,
    onNavigateToSettings: () -> Unit
) {
    val context = LocalContext.current
    val currentLocation by viewModel.currentLocation.collectAsState()
    val isOnline by viewModel.isOnline.collectAsState()
    val batteryLevel by viewModel.batteryLevel.collectAsState()
    val contactsCount by viewModel.contactsCount.collectAsState()
    val activeJourney by viewModel.activeJourney.collectAsState()
    val lastEmergencyLog by viewModel.lastEmergencyLog.collectAsState()
    val sosCountdown by viewModel.sosCountdown.collectAsState()
    val isLiveLocationSharing by viewModel.isLiveLocationSharing.collectAsState()
    val isSirenActive by viewModel.isSirenActive.collectAsState()
    val isTestSosMode by viewModel.isTestSosMode.collectAsState()

    val scrollState = rememberScrollState()

    // Pulse Animation for SOS Button
    val infiniteTransition = rememberInfiniteTransition(label = "PulseTransition")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "PulseScale"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Top Banner / Test Mode Alert
        if (isTestSosMode) {
            Surface(
                color = SafetyGold.copy(alpha = 0.2f),
                border = androidx.compose.foundation.BorderStroke(1.dp, SafetyGold),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = null,
                        tint = SafetyGold
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "TEST SOS MODE ACTIVE (Dry run mode without sending actual SMS)",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        // Offline Mode Banner
        if (!isOnline) {
            Surface(
                color = CrimsonPrimary.copy(alpha = 0.15f),
                border = androidx.compose.foundation.BorderStroke(1.dp, CrimsonPrimary),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.SignalCellularOff,
                        contentDescription = null,
                        tint = CrimsonPrimary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "OFFLINE MODE ACTIVE",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = CrimsonPrimary
                        )
                        Text(
                            text = "GPS & SMS features remain fully operational. Emergency data will auto-sync later.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Hero Banner Illustration Card
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_hero_safety_banner_1784820490523),
                    contentDescription = "Safety Banner",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    Color.Black.copy(alpha = 0.8f),
                                    Color.Transparent
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(16.dp)
                ) {
                    Text(
                        text = "RAKSHA SAFETY GUARD",
                        style = MaterialTheme.typography.labelSmall,
                        color = SafetyGold,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Instant 1-Tap SOS Dispatch",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Black,
                        color = Color.White
                    )
                }
            }
        }

        // Large Animated SOS Button Section
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                if (sosCountdown != null) {
                    // Countdown Active
                    Text(
                        text = "EMERGENCY ALERT DISPATCHING IN",
                        style = MaterialTheme.typography.labelMedium,
                        color = CrimsonPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "$sosCountdown",
                        style = MaterialTheme.typography.displayLarge,
                        fontWeight = FontWeight.Black,
                        color = CrimsonPrimary,
                        fontSize = 72.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = { viewModel.cancelSosCountdown() },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                        modifier = Modifier.testTag("cancel_sos_button")
                    ) {
                        Text("CANCEL SOS (FALSE ALARM)", color = MaterialTheme.colorScheme.onErrorContainer)
                    }
                } else {
                    // Normal SOS Button
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.padding(12.dp)
                    ) {
                        // Outer pulse ring
                        Box(
                            modifier = Modifier
                                .size(170.dp)
                                .scale(pulseScale)
                                .clip(CircleShape)
                                .background(CrimsonPrimary.copy(alpha = 0.2f))
                        )

                        // Main Red SOS Circle
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(140.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.radialGradient(
                                        colors = listOf(
                                            CrimsonPrimary,
                                            CrimsonDark
                                        )
                                    )
                                )
                                .clickable { viewModel.startSosCountdown() }
                                .testTag("sos_button")
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "SOS",
                                    style = MaterialTheme.typography.displayMedium,
                                    fontWeight = FontWeight.Black,
                                    color = Color.White,
                                    letterSpacing = 2.sp
                                )
                                Text(
                                    text = "PRESS FOR HELP",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.9f),
                                    fontSize = 10.sp
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { viewModel.triggerSosImmediately(isTest = false) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.testTag("instant_sos_button")
                        ) {
                            Text("Instant 1-Tap SOS", color = CrimsonPrimary, fontWeight = FontWeight.Bold)
                        }

                        OutlinedButton(
                            onClick = { viewModel.triggerSosImmediately(isTest = true) },
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Test Dry Run", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // 112 National Emergency Direct Call Card
        Card(
            onClick = {
                val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:112"))
                context.startActivity(intent)
            },
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = CrimsonPrimary),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("call_112_card")
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Call,
                            contentDescription = "Call 112",
                            tint = Color.White
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "NATIONAL EMERGENCY",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                        Text(
                            text = "CALL 112 IMMEDIATELY",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Black,
                            color = Color.White
                        )
                    }
                }
                Text(
                    text = "112",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Black,
                    color = Color.White
                )
            }
        }

        // Live Location & Status Info Card
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = "Location",
                            tint = CrimsonPrimary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Current GPS Location",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    IconButton(onClick = { viewModel.refreshStatus() }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh")
                    }
                }

                Text(
                    text = currentLocation?.address ?: "Locating coordinates...",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Lat: %.4f, Lng: %.4f".format(
                            currentLocation?.latitude ?: 0.0,
                            currentLocation?.longitude ?: 0.0
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    currentLocation?.mapsUrl?.let { url ->
                        Text(
                            text = "Open Maps ↗",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.clickable {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                                context.startActivity(intent)
                            }
                        )
                    }
                }

                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceAround,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Battery %
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.BatteryChargingFull,
                                contentDescription = null,
                                tint = SafetyGreen,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "$batteryLevel%",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(text = "Battery", style = MaterialTheme.typography.labelSmall)
                        }

                        // Network
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = if (isOnline) Icons.Default.SignalCellular4Bar else Icons.Default.SignalCellularOff,
                                contentDescription = null,
                                tint = if (isOnline) SafetyGreen else CrimsonPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = if (isOnline) "Online" else "Offline",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(text = "Internet", style = MaterialTheme.typography.labelSmall)
                        }

                        // Trusted Contacts Count
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.clickable { onNavigateToContacts() }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Contacts,
                                contentDescription = null,
                                tint = SafetyGold,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "$contactsCount / 10",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(text = "Contacts", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }

                // Active Journey Status Badge
                if (activeJourney != null) {
                    Surface(
                        color = SafetyGreen.copy(alpha = 0.15f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onNavigateToVehicleJourney() }
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.DirectionsCar,
                                contentDescription = null,
                                tint = SafetyGreen
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = "ACTIVE VEHICLE JOURNEY: ${activeJourney!!.vehicleNumber}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = SafetyGreen
                                )
                                Text(
                                    text = "Destination: ${activeJourney!!.destination} • Driver: ${activeJourney!!.driverName}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                // Last Emergency Time
                if (lastEmergencyLog != null) {
                    val timeStr = SimpleDateFormat("dd MMM hh:mm a", Locale.getDefault()).format(
                        Date(lastEmergencyLog!!.timestamp)
                    )
                    Text(
                        text = "Last Emergency Trigger: $timeStr (${lastEmergencyLog!!.status})",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.clickable { onNavigateToHistory() }
                    )
                }
            }
        }

        // Quick Access Actions Section Title
        Text(
            text = "QUICK SAFETY UTILITIES",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        val quickActions = listOf(
            QuickActionItem(
                title = if (isSirenActive) "Stop Loud Siren" else "Loud Alarm Siren",
                subtitle = "High Volume & Strobe",
                icon = Icons.Default.VolumeUp,
                containerColor = if (isSirenActive) CrimsonPrimary else MaterialTheme.colorScheme.surface,
                testTag = "siren_quick_action",
                onClick = { onNavigateToSiren() }
            ),
            QuickActionItem(
                title = if (isLiveLocationSharing) "Sharing Location" else "Live Location",
                subtitle = "Share Every 2 Mins",
                icon = Icons.Default.Share,
                containerColor = if (isLiveLocationSharing) SafetyGreen.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surface,
                testTag = "live_location_action",
                onClick = { onNavigateToLiveLocation() }
            ),
            QuickActionItem(
                title = "Vehicle Journey",
                subtitle = "Cab & Driver Guard",
                icon = Icons.Default.DirectionsCar,
                containerColor = MaterialTheme.colorScheme.surface,
                testTag = "journey_action",
                onClick = { onNavigateToVehicleJourney() }
            ),
            QuickActionItem(
                title = "Fake Call",
                subtitle = "Simulate Call",
                icon = Icons.Default.PhoneCallback,
                containerColor = MaterialTheme.colorScheme.surface,
                testTag = "fake_call_action",
                onClick = { onNavigateToFakeCall() }
            ),
            QuickActionItem(
                title = "Police Stations",
                subtitle = "Nearby & Helplines",
                icon = Icons.Default.LocalPolice,
                containerColor = MaterialTheme.colorScheme.surface,
                testTag = "police_stations_action",
                onClick = { onNavigateToPoliceStations() }
            ),
            QuickActionItem(
                title = "Emergency Contacts",
                subtitle = "Manage $contactsCount / 10",
                icon = Icons.Default.Contacts,
                containerColor = MaterialTheme.colorScheme.surface,
                testTag = "contacts_action",
                onClick = { onNavigateToContacts() }
            ),
            QuickActionItem(
                title = "Location History",
                subtitle = "Past Emergency Logs",
                icon = Icons.Default.History,
                containerColor = MaterialTheme.colorScheme.surface,
                testTag = "history_action",
                onClick = { onNavigateToHistory() }
            ),
            QuickActionItem(
                title = "Settings",
                subtitle = "Modes & SOS Msg",
                icon = Icons.Default.Settings,
                containerColor = MaterialTheme.colorScheme.surface,
                testTag = "settings_action",
                onClick = { onNavigateToSettings() }
            )
        )

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            quickActions.chunked(2).forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    rowItems.forEach { item ->
                        Card(
                            onClick = item.onClick,
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = item.containerColor),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(95.dp)
                                .testTag(item.testTag)
                        ) {
                            Column(
                                modifier = Modifier
                                    .padding(12.dp)
                                    .fillMaxSize(),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = item.icon,
                                        contentDescription = item.title,
                                        tint = CrimsonPrimary,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                                Column {
                                    Text(
                                        text = item.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = item.subtitle,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
