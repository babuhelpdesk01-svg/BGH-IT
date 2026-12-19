package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ExitToApp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Emergency
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.AdCampaign
import com.example.data.HospitalCatalog
import com.example.data.LocalAppStrings
import com.example.data.PrivacyLog
import com.example.data.PrivacyUtils
import com.example.data.SupportTicket
import com.example.data.SupportedLanguages
import com.example.data.UserPreferences
import com.example.ui.components.CareDeskEmptyState
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.dialPhone
import com.example.ui.components.emailAddress
import com.example.ui.theme.LocalCareDeskExtras

enum class HubSection { ADS, IT_DESK, HELPLINE, PRIVACY }

@Composable
fun HubScreen(
    activeSection: HubSection,
    onSelectSection: (HubSection) -> Unit,
    userDisplayName: String,
    userEmail: String,
    prefs: UserPreferences,
    campaigns: List<AdCampaign>,
    tickets: List<SupportTicket>,
    privacyLogs: List<PrivacyLog>,
    isBusy: Boolean,
    onToggleTheme: () -> Unit,
    onOpenLanguage: () -> Unit,
    onUpdatePrivacyFlag: (Boolean?, Boolean?, Boolean?, Boolean?, String) -> Unit,
    onEnablePin: (String) -> Unit,
    onDisablePin: () -> Unit,
    onLockNow: () -> Unit,
    onCreateCampaign: (String, String, String, String, Double, String, () -> Unit) -> Unit,
    onToggleCampaign: (AdCampaign) -> Unit,
    onEndCampaign: (AdCampaign) -> Unit,
    onOpenTicketSheet: (String, String, String, String) -> Unit,
    onUpdateTicketStatus: (String, String) -> Unit,
    onSignOut: () -> Unit
) {
    val strings = LocalAppStrings.current
    val currentLang = remember(prefs.languageCode) { SupportedLanguages.byCode(prefs.languageCode) }
    var showCreateAd by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Quick Settings Strip (Language + Dark/White Theme + Account)
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(userDisplayName.ifBlank { "CareDesk User" }, style = MaterialTheme.typography.titleMedium)
                            Text(userEmail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        TextButton(
                            onClick = onSignOut,
                            modifier = Modifier.testTag("hub_sign_out_button")
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.ExitToApp, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(strings.signOut)
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = onOpenLanguage,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f).testTag("hub_language_button")
                        ) {
                            Icon(Icons.Rounded.Language, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(currentLang.nativeName, maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = onToggleTheme,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f).testTag("hub_theme_button")
                        ) {
                            Icon(
                                if (prefs.darkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(if (prefs.darkTheme) strings.lightMode else strings.darkMode, maxLines = 1)
                        }
                    }
                }
            }
        }

        // Hub Section Tabs
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = activeSection == HubSection.ADS,
                        onClick = { onSelectSection(HubSection.ADS) },
                        leadingIcon = { Icon(Icons.Rounded.Campaign, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        label = { Text(strings.adsCampaigns) },
                        modifier = Modifier.testTag("hub_tab_ads")
                    )
                }
                item {
                    FilterChip(
                        selected = activeSection == HubSection.IT_DESK,
                        onClick = { onSelectSection(HubSection.IT_DESK) },
                        leadingIcon = { Icon(Icons.Rounded.SupportAgent, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        label = { Text(strings.itOfficer) },
                        modifier = Modifier.testTag("hub_tab_it")
                    )
                }
                item {
                    FilterChip(
                        selected = activeSection == HubSection.HELPLINE,
                        onClick = { onSelectSection(HubSection.HELPLINE) },
                        leadingIcon = { Icon(Icons.Rounded.Emergency, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        label = { Text(strings.helpline) },
                        modifier = Modifier.testTag("hub_tab_helpline")
                    )
                }
                item {
                    FilterChip(
                        selected = activeSection == HubSection.PRIVACY,
                        onClick = { onSelectSection(HubSection.PRIVACY) },
                        leadingIcon = { Icon(Icons.Rounded.Shield, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        label = { Text(strings.privacyShield) },
                        modifier = Modifier.testTag("hub_tab_privacy")
                    )
                }
            }
        }

        when (activeSection) {
            HubSection.ADS -> {
                item {
                    SectionHeader(
                        title = strings.adsCampaigns,
                        actionLabel = strings.newCampaign,
                        onAction = { showCreateAd = true }
                    )
                }
                if (campaigns.isEmpty()) {
                    item {
                        CareDeskEmptyState(
                            icon = Icons.Rounded.Campaign,
                            title = strings.emptyAdsTitle,
                            body = strings.emptyAdsBody,
                            ctaLabel = strings.newCampaign,
                            onCta = { showCreateAd = true }
                        )
                    }
                } else {
                    items(campaigns, key = { it.id }) { ad ->
                        AdCampaignCard(ad, onToggleCampaign, onEndCampaign)
                    }
                }
            }

            HubSection.IT_DESK -> {
                item {
                    SectionHeader(
                        title = "IT Officers & Problem Desk",
                        actionLabel = strings.submitTicket,
                        onAction = {
                            onOpenTicketSheet("IT_OFFICER", HospitalCatalog.itOfficers.first().name, "Serial System", "HIGH")
                        }
                    )
                }
                items(HospitalCatalog.itOfficers, key = { it.id }) { officer ->
                    ItOfficerCard(
                        name = officer.name,
                        roleTitle = officer.roleTitle,
                        shift = officer.shift,
                        ext = officer.extension,
                        specialty = officer.specialty,
                        phone = officer.phone,
                        email = officer.email,
                        onReport = { onOpenTicketSheet("IT_OFFICER", officer.name, "Serial System", "HIGH") }
                    )
                }
                item {
                    Spacer(Modifier.height(6.dp))
                    SectionHeader(title = "Submitted Tickets (${tickets.size})")
                }
                if (tickets.isEmpty()) {
                    item {
                        CareDeskEmptyState(
                            icon = Icons.Rounded.SupportAgent,
                            title = strings.emptyTicketsTitle,
                            body = strings.emptyTicketsBody,
                            ctaLabel = strings.submitTicket,
                            onCta = {
                                onOpenTicketSheet("IT_OFFICER", HospitalCatalog.itOfficers.first().name, "Serial System", "NORMAL")
                            }
                        )
                    }
                } else {
                    items(tickets, key = { it.id }) { ticket ->
                        SupportTicketCard(ticket, onUpdateTicketStatus)
                    }
                }
            }

            HubSection.HELPLINE -> {
                item {
                    SectionHeader(title = "24/7 Instant Helpline Lines")
                }
                items(HospitalCatalog.helplines, key = { it.id }) { line ->
                    HelplineLineCard(line.title, line.subtitle, line.phone, line.badge, line.urgent)
                }
                item {
                    Spacer(Modifier.height(6.dp))
                    SectionHeader(title = "Instant Problem Solutions")
                }
                items(HospitalCatalog.instantSolutions, key = { it.id }) { sol ->
                    InstantSolutionCard(
                        issueTitle = sol.issueTitle,
                        category = sol.category,
                        steps = sol.quickSteps,
                        onEscalate = {
                            onOpenTicketSheet(sol.targetType, sol.suggestedTarget, sol.category, "URGENT")
                        }
                    )
                }
            }

            HubSection.PRIVACY -> {
                item {
                    HardPrivacyPanel(
                        prefs = prefs,
                        privacyLogs = privacyLogs,
                        onUpdateFlag = onUpdatePrivacyFlag,
                        onEnablePin = onEnablePin,
                        onDisablePin = onDisablePin,
                        onLockNow = onLockNow
                    )
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }

    if (showCreateAd) {
        CreateCampaignSheet(
            isBusy = isBusy,
            onSubmit = { title, sub, placement, audience, budget, cta ->
                onCreateCampaign(title, sub, placement, audience, budget, cta) {
                    showCreateAd = false
                }
            },
            onDismiss = { showCreateAd = false }
        )
    }
}

@Composable
private fun AdCampaignCard(
    ad: AdCampaign,
    onToggle: (AdCampaign) -> Unit,
    onEnd: (AdCampaign) -> Unit
) {
    val extras = LocalCareDeskExtras.current
    val (bg, fg) = when (ad.status) {
        "ACTIVE" -> extras.successContainer to extras.onSuccessContainer
        "PAUSED" -> extras.warningContainer to extras.onWarningContainer
        else -> MaterialTheme.colorScheme.surfaceContainerHigh to MaterialTheme.colorScheme.onSurfaceVariant
    }
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatusPill(ad.status, bg, fg)
                Text(ad.placement.replace('_', ' '), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text(ad.title, style = MaterialTheme.typography.titleMedium)
            if (ad.subtitle.isNotBlank()) {
                Text(ad.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Budget: $${"%.0f".format(ad.budgetUsd)}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                Text("Views: ${ad.impressions}", style = MaterialTheme.typography.labelMedium)
                Text("Clicks: ${ad.clicks}", style = MaterialTheme.typography.labelMedium)
            }
            Text("Audience: ${ad.targetAudience} · CTA: ${ad.ctaLabel}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (ad.status != "ENDED") {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    Button(
                        onClick = { onToggle(ad) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(if (ad.status == "ACTIVE") Icons.Rounded.Pause else Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (ad.status == "ACTIVE") "Pause" else "Resume")
                    }
                    OutlinedButton(onClick = { onEnd(ad) }, shape = RoundedCornerShape(12.dp)) {
                        Text("End")
                    }
                }
            }
        }
    }
}

@Composable
private fun ItOfficerCard(
    name: String,
    roleTitle: String,
    shift: String,
    ext: String,
    specialty: String,
    phone: String,
    email: String,
    onReport: () -> Unit
) {
    val context = LocalContext.current
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.size(44.dp).background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.SupportAgent, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(name, style = MaterialTheme.typography.titleMedium)
                    Text(roleTitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("$shift · $ext", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                }
            }
            Text("Focus: $specialty", style = MaterialTheme.typography.bodySmall)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Button(onClick = onReport, shape = RoundedCornerShape(12.dp), modifier = Modifier.weight(1f)) {
                    Text("Send Problem")
                }
                IconButton(onClick = { dialPhone(context, phone) }) {
                    Icon(Icons.Rounded.Call, contentDescription = "Call $name")
                }
                IconButton(onClick = { emailAddress(context, email, "IT Support: $name") }) {
                    Icon(Icons.Rounded.Email, contentDescription = "Email $name")
                }
            }
        }
    }
}

@Composable
private fun SupportTicketCard(
    ticket: SupportTicket,
    onUpdateStatus: (String, String) -> Unit
) {
    val extras = LocalCareDeskExtras.current
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                StatusPill(
                    text = ticket.status,
                    containerColor = when (ticket.status) {
                        "RESOLVED" -> extras.successContainer
                        "IN_PROGRESS" -> extras.warningContainer
                        else -> extras.urgentContainer
                    },
                    contentColor = when (ticket.status) {
                        "RESOLVED" -> extras.onSuccessContainer
                        "IN_PROGRESS" -> extras.onWarningContainer
                        else -> extras.onUrgentContainer
                    }
                )
                Text("${ticket.targetType} · ${ticket.priority}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text(ticket.subject, style = MaterialTheme.typography.titleSmall)
            Text("To: ${ticket.targetName} · ${ticket.category}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
            Text(ticket.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (ticket.status != "RESOLVED") {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (ticket.status == "OPEN") {
                        OutlinedButton(onClick = { onUpdateStatus(ticket.id, "IN_PROGRESS") }, shape = RoundedCornerShape(10.dp)) {
                            Text("In Progress")
                        }
                    }
                    Button(onClick = { onUpdateStatus(ticket.id, "RESOLVED") }, shape = RoundedCornerShape(10.dp)) {
                        Text("Mark Resolved")
                    }
                }
            }
        }
    }
}

@Composable
private fun HelplineLineCard(
    title: String,
    subtitle: String,
    phone: String,
    badge: String,
    urgent: Boolean
) {
    val context = LocalContext.current
    val extras = LocalCareDeskExtras.current
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = if (urgent) extras.urgentContainer else MaterialTheme.colorScheme.surface
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier.size(44.dp).background(if (urgent) extras.urgent else MaterialTheme.colorScheme.primary, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Call, contentDescription = null, tint = Color.White)
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(title, style = MaterialTheme.typography.titleSmall, color = if (urgent) extras.onUrgentContainer else MaterialTheme.colorScheme.onSurface)
                    StatusPill(badge, if (urgent) extras.urgent else MaterialTheme.colorScheme.primaryContainer, if (urgent) Color.White else MaterialTheme.colorScheme.onPrimaryContainer)
                }
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = if (urgent) extras.onUrgentContainer.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurfaceVariant)
                Text(phone, style = MaterialTheme.typography.labelLarge, color = if (urgent) extras.urgent else MaterialTheme.colorScheme.primary)
            }
            FilledTonalButton(
                onClick = { dialPhone(context, phone) },
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = if (urgent) extras.urgent else MaterialTheme.colorScheme.primary,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Call")
            }
        }
    }
}

@Composable
private fun InstantSolutionCard(
    issueTitle: String,
    category: String,
    steps: List<String>,
    onEscalate: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).clickable { expanded = !expanded }
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(category, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    Text(issueTitle, style = MaterialTheme.typography.titleSmall)
                }
                Icon(if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore, contentDescription = "Toggle solution steps")
            }
            AnimatedVisibility(visible = expanded) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    steps.forEachIndexed { i, step ->
                        Text("${i + 1}. $step", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Spacer(Modifier.height(4.dp))
                    Button(onClick = onEscalate, shape = RoundedCornerShape(12.dp)) {
                        Text("Need Instant Escalation")
                    }
                }
            }
        }
    }
}

@Composable
private fun HardPrivacyPanel(
    prefs: UserPreferences,
    privacyLogs: List<PrivacyLog>,
    onUpdateFlag: (Boolean?, Boolean?, Boolean?, Boolean?, String) -> Unit,
    onEnablePin: (String) -> Unit,
    onDisablePin: () -> Unit,
    onLockNow: () -> Unit
) {
    val extras = LocalCareDeskExtras.current
    var newPin by remember { mutableStateOf("") }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = extras.successContainer),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier.size(48.dp).background(extras.success, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Shield, contentDescription = null, tint = Color.White)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (prefs.privacyModeEnabled) "Hard Privacy Shield ACTIVE" else "Hard Privacy Shield OFF",
                        style = MaterialTheme.typography.titleMedium,
                        color = extras.onSuccessContainer
                    )
                    Text(
                        text = "Isolated per-user encrypted cloud rules · Salted SHA-256 PIN · Real screen protection",
                        style = MaterialTheme.typography.bodySmall,
                        color = extras.onSuccessContainer.copy(alpha = 0.85f)
                    )
                }
            }
        }

        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                PrivacyToggleRow(
                    title = "Master Hard Privacy Mode",
                    subtitle = "Strict isolation & privacy indicator across CareDesk",
                    checked = prefs.privacyModeEnabled,
                    onCheckedChange = { onUpdateFlag(it, null, null, null, if (it) "Hard Privacy enabled" else "Hard Privacy paused") }
                )
                PrivacyToggleRow(
                    title = "Mask Patient Name & Phone",
                    subtitle = "Shows K**** A**** and 017***00 on serial cards & alerts",
                    checked = prefs.maskPatientData,
                    onCheckedChange = { onUpdateFlag(null, it, null, null, if (it) "Patient masking enabled" else "Patient masking disabled") }
                )
                PrivacyToggleRow(
                    title = "Block Screenshots (FLAG_SECURE)",
                    subtitle = "Prevents screenshots and screen recording of patient data",
                    checked = prefs.secureScreenEnabled,
                    onCheckedChange = { onUpdateFlag(null, null, it, null, if (it) "Screenshot blocking enabled" else "Screenshot blocking disabled") }
                )
                PrivacyToggleRow(
                    title = "Auto-Lock on Background",
                    subtitle = "Locks CareDesk automatically whenever minimized",
                    checked = prefs.autoLockEnabled,
                    onCheckedChange = { onUpdateFlag(null, null, null, it, if (it) "Auto-lock enabled" else "Auto-lock disabled") }
                )
            }
        }

        // 4-Digit Privacy PIN Lock Card
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("4-Digit Privacy PIN Lock", style = MaterialTheme.typography.titleMedium)
                    StatusPill(
                        text = if (prefs.pinEnabled) "PIN SET" else "NOT SET",
                        containerColor = if (prefs.pinEnabled) extras.successContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
                        contentColor = if (prefs.pinEnabled) extras.onSuccessContainer else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                OutlinedTextField(
                    value = newPin,
                    onValueChange = { if (it.length <= 4 && it.all(Char::isDigit)) newPin = it },
                    label = { Text(if (prefs.pinEnabled) "Enter new 4-digit PIN" else "Create 4-digit PIN") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().testTag("privacy_pin_input")
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    Button(
                        onClick = {
                            onEnablePin(newPin)
                            newPin = ""
                        },
                        enabled = newPin.length == 4,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).testTag("privacy_save_pin_button")
                    ) {
                        Text(if (prefs.pinEnabled) "Update PIN" else "Enable PIN")
                    }
                    if (prefs.pinEnabled) {
                        OutlinedButton(onClick = onLockNow, shape = RoundedCornerShape(12.dp)) {
                            Icon(Icons.Rounded.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Lock")
                        }
                        TextButton(onClick = onDisablePin) {
                            Text("Off")
                        }
                    }
                }
            }
        }

        // Security Audit Log
        SectionHeader(title = "Immutable Security Audit Log (${privacyLogs.size})")
        if (privacyLogs.isEmpty()) {
            Text(
                "Privacy changes, serial bookings, and doctor dispatches will appear here.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            privacyLogs.take(12).forEach { log ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(log.action.replace('_', ' '), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                            Text(log.detail, style = MaterialTheme.typography.bodySmall)
                        }
                        Text(
                            PrivacyUtils.formatTimestamp(log.createdAt),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PrivacyToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun CreateCampaignSheet(
    isBusy: Boolean,
    onSubmit: (String, String, String, String, Double, String) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var title by remember { mutableStateOf("") }
    var subtitle by remember { mutableStateOf("") }
    var placement by remember { mutableStateOf("HOME_BANNER") }
    var audience by remember { mutableStateOf("All Patients") }
    var budget by remember { mutableStateOf("200") }
    var ctaLabel by remember { mutableStateOf("Book Serial") }
    var error by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Launch Dashboard Ads Campaign", style = MaterialTheme.typography.headlineSmall)
                IconButton(onClick = onDismiss) { Icon(Icons.Rounded.Close, contentDescription = "Close") }
            }
            OutlinedTextField(
                value = title,
                onValueChange = { title = it; error = null },
                label = { Text("Campaign Title") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().testTag("ad_title_input")
            )
            OutlinedTextField(
                value = subtitle,
                onValueChange = { subtitle = it },
                label = { Text("Campaign Message / Offer") },
                minLines = 2,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Text("Placement", style = MaterialTheme.typography.labelLarge)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("HOME_BANNER", "SERIAL_SLIP", "DEPARTMENT_TOP", "STORE_FEED").forEach { p ->
                    FilterChip(selected = placement == p, onClick = { placement = p }, label = { Text(p.replace('_', ' ')) })
                }
            }
            Text("Target Audience", style = MaterialTheme.typography.labelLarge)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("All Patients", "Cardiology Visitors", "Pharmacy Customers", "Health Checkup").forEach { a ->
                    FilterChip(selected = audience == a, onClick = { audience = a }, label = { Text(a) })
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = budget,
                    onValueChange = { if (it.all { ch -> ch.isDigit() || ch == '.' }) budget = it },
                    label = { Text("Budget ($)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = ctaLabel,
                    onValueChange = { ctaLabel = it },
                    label = { Text("CTA Button") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                )
            }
            if (!error.isNullOrBlank()) {
                Text(error ?: "", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
            Button(
                onClick = {
                    if (title.trim().length < 2) error = "Enter a campaign title."
                    else onSubmit(title, subtitle, placement, audience, budget.toDoubleOrNull() ?: 0.0, ctaLabel)
                },
                enabled = !isBusy,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().height(52.dp).testTag("ad_launch_button")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(if (isBusy) "Launching…" else "Launch Campaign")
            }
        }
    }
}
