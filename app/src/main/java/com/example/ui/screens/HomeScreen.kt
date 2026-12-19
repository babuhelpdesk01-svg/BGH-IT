package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material.icons.rounded.Emergency
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.Medication
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PhoneInTalk
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AdCampaign
import com.example.data.DoctorMessage
import com.example.data.HospitalCatalog
import com.example.data.LocalAppStrings
import com.example.data.PrivacyUtils
import com.example.data.SerialBooking
import com.example.data.StoreUpdate
import com.example.data.SupportTicket
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.dialPhone
import com.example.ui.theme.LocalCareDeskExtras

@Composable
fun HomeScreen(
    userDisplayName: String,
    bookings: List<SerialBooking>,
    doctorMessages: List<DoctorMessage>,
    tickets: List<SupportTicket>,
    storeUpdates: List<StoreUpdate>,
    campaigns: List<AdCampaign>,
    privacyModeEnabled: Boolean,
    maskPatientData: Boolean,
    onBookSerial: () -> Unit,
    onOpenDoctors: () -> Unit,
    onOpenSerials: () -> Unit,
    onOpenStore: () -> Unit,
    onOpenItDesk: () -> Unit,
    onOpenHelpline: () -> Unit,
    onOpenPrivacy: () -> Unit,
    onOpenAds: () -> Unit,
    onCampaignClick: (AdCampaign) -> Unit
) {
    val strings = LocalAppStrings.current
    val extras = LocalCareDeskExtras.current
    val context = LocalContext.current
    val activeSerials = bookings.count { it.status == "CONFIRMED" || it.status == "CHECKED_IN" }
    val openTickets = tickets.count { it.status != "RESOLVED" }
    val activeCampaigns = campaigns.filter { it.status == "ACTIVE" }
    val featuredBanner = activeCampaigns.firstOrNull { it.placement == "HOME_BANNER" } ?: activeCampaigns.firstOrNull()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Banner
        item {
            Card(
                shape = RoundedCornerShape(26.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(210.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_hospital_hero),
                        contentDescription = "Hospital reception hero",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(
                                        Color(0xE6053A40),
                                        Color(0xB80A6C74),
                                        Color(0x550A6C74)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(50.dp),
                                color = Color.White.copy(alpha = 0.2f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Shield,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = if (privacyModeEnabled) "${strings.privacyActive} · ${if (maskPatientData) "Masked" else "Open"}" else "Standard",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White
                                    )
                                }
                            }
                            Text(
                                text = "${HospitalCatalog.departments.size} Depts",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White.copy(alpha = 0.9f)
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "Welcome, ${userDisplayName.substringBefore(" ").ifBlank { "Guest" }}",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                            Text(
                                text = strings.heroTitle,
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = strings.heroSubtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.9f),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = onBookSerial,
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color.White,
                                    contentColor = Color(0xFF064C52)
                                ),
                                modifier = Modifier.testTag("home_book_serial_cta")
                            ) {
                                Icon(Icons.Rounded.ConfirmationNumber, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(strings.bookSerial, style = MaterialTheme.typography.labelLarge)
                            }
                            FilledTonalButton(
                                onClick = onOpenHelpline,
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.filledTonalButtonColors(
                                    containerColor = Color(0xFFC62828),
                                    contentColor = Color.White
                                ),
                                modifier = Modifier.testTag("home_helpline_cta")
                            ) {
                                Icon(Icons.Rounded.PhoneInTalk, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("SOS")
                            }
                        }
                    }
                }
            }
        }

        // Emergency 24/7 Instant Helpline Strip
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .clickable(onClick = onOpenHelpline)
                    .testTag("home_emergency_banner"),
                color = extras.urgentContainer
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(extras.urgent, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Emergency,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Column {
                            Text(
                                text = strings.emergencyBanner,
                                style = MaterialTheme.typography.titleSmall,
                                color = extras.onUrgentContainer
                            )
                            Text(
                                text = "Tap for instant solutions, triage & IT officer call",
                                style = MaterialTheme.typography.bodySmall,
                                color = extras.onUrgentContainer.copy(alpha = 0.85f)
                            )
                        }
                    }
                    FilledTonalButton(
                        onClick = { dialPhone(context, "999") },
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = extras.urgent,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(strings.callNow)
                    }
                }
            }
        }

        // Live Dashboard Ads Campaign Banner (when active) OR Quick Launch card
        item {
            if (featuredBanner != null) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .clickable {
                            onCampaignClick(featuredBanner)
                            onBookSerial()
                        }
                        .testTag("home_active_ad_card"),
                    colors = CardDefaults.cardColors(containerColor = extras.warningContainer),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            StatusPill(
                                text = "SPONSORED · ${featuredBanner.placement.replace('_', ' ')}",
                                containerColor = extras.warning,
                                contentColor = Color.White
                            )
                            Text(
                                text = "${featuredBanner.impressions} views · ${featuredBanner.clicks} clicks",
                                style = MaterialTheme.typography.labelSmall,
                                color = extras.onWarningContainer
                            )
                        }
                        Text(
                            text = featuredBanner.title,
                            style = MaterialTheme.typography.titleLarge,
                            color = extras.onWarningContainer
                        )
                        if (featuredBanner.subtitle.isNotBlank()) {
                            Text(
                                text = featuredBanner.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = extras.onWarningContainer.copy(alpha = 0.9f)
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Audience: ${featuredBanner.targetAudience}",
                                style = MaterialTheme.typography.labelSmall,
                                color = extras.onWarningContainer.copy(alpha = 0.8f)
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable(onClick = onOpenAds)
                                    .padding(horizontal = 8.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = "Manage Ads",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = extras.onWarningContainer
                                )
                                Icon(
                                    Icons.AutoMirrored.Rounded.ArrowForward,
                                    contentDescription = null,
                                    tint = extras.onWarningContainer,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            } else {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .clickable(onClick = onOpenAds)
                        .testTag("home_launch_ad_card"),
                    color = MaterialTheme.colorScheme.surfaceContainerLow
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .background(extras.warningContainer, RoundedCornerShape(14.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Rounded.Campaign,
                                    contentDescription = null,
                                    tint = extras.warning
                                )
                            }
                            Column {
                                Text(strings.adsCampaigns, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "Promote health camps & hospital notices right here",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null)
                    }
                }
            }
        }

        // 2x2 Live Dashboard KPIs
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    DashboardMetricCard(
                        title = strings.kpiSerials,
                        value = activeSerials.toString(),
                        subtitle = "${bookings.size} total",
                        icon = Icons.Rounded.ConfirmationNumber,
                        accent = MaterialTheme.colorScheme.primary,
                        container = MaterialTheme.colorScheme.primaryContainer,
                        onClick = onOpenSerials,
                        modifier = Modifier.weight(1f)
                    )
                    DashboardMetricCard(
                        title = strings.kpiDocAlerts,
                        value = doctorMessages.size.toString(),
                        subtitle = "Direct sent",
                        icon = Icons.Rounded.NotificationsActive,
                        accent = extras.success,
                        container = extras.successContainer,
                        onClick = onOpenDoctors,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    DashboardMetricCard(
                        title = strings.kpiItTickets,
                        value = openTickets.toString(),
                        subtitle = "IT & Doctor",
                        icon = Icons.Rounded.SupportAgent,
                        accent = extras.urgent,
                        container = extras.urgentContainer,
                        onClick = onOpenItDesk,
                        modifier = Modifier.weight(1f)
                    )
                    DashboardMetricCard(
                        title = strings.kpiCampaigns,
                        value = activeCampaigns.size.toString(),
                        subtitle = "${storeUpdates.size} store logs",
                        icon = Icons.Rounded.Campaign,
                        accent = extras.warning,
                        container = extras.warningContainer,
                        onClick = onOpenAds,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Quick Access Hub
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(title = strings.quickActions)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickTile(Icons.Rounded.ConfirmationNumber, strings.bookSerial, onBookSerial, Modifier.weight(1f))
                    QuickTile(Icons.Rounded.SupportAgent, strings.itOfficer, onOpenItDesk, Modifier.weight(1f))
                    QuickTile(Icons.Rounded.LocalHospital, strings.departments, onOpenDoctors, Modifier.weight(1f))
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickTile(Icons.Rounded.Medication, strings.navStore, onOpenStore, Modifier.weight(1f))
                    QuickTile(Icons.Rounded.Campaign, strings.adsCampaigns, onOpenAds, Modifier.weight(1f))
                    QuickTile(Icons.Rounded.Shield, strings.privacyShield, onOpenPrivacy, Modifier.weight(1f))
                }
            }
        }

        // Recent Doctor Alerts Dispatched
        if (doctorMessages.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(
                        title = strings.doctorInbox,
                        actionLabel = "View all",
                        onAction = onOpenDoctors
                    )
                    doctorMessages.take(2).forEach { msg ->
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .background(extras.successContainer, RoundedCornerShape(14.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = msg.serialNumber.take(5),
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                        color = extras.onSuccessContainer
                                    )
                                }
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = "Sent to ${msg.doctorName}",
                                        style = MaterialTheme.typography.titleSmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${msg.departmentName} · ${msg.patientDisplay}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = PrivacyUtils.formatTimestamp(msg.createdAt),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                StatusPill(
                                    text = msg.deliveryStatus,
                                    containerColor = extras.successContainer,
                                    contentColor = extras.onSuccessContainer
                                )
                            }
                        }
                    }
                }
            }
        }

        // Latest Store Update Preview
        if (storeUpdates.isNotEmpty()) {
            item {
                val latest = storeUpdates.first()
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(
                        title = strings.storeUpdates,
                        actionLabel = "All updates",
                        onAction = onOpenStore
                    )
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth().clickable(onClick = onOpenStore)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(latest.title, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    "${latest.itemName} · ${latest.quantityLabel}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            StatusPill(
                                text = latest.stockStatus.replace('_', ' '),
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }
}

@Composable
private fun DashboardMetricCard(
    title: String,
    value: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    container: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .background(container, RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
                }
                Text(
                    text = value,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Column {
                Text(title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun QuickTile(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(20.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
