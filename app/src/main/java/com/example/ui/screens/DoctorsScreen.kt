package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.DoctorContact
import com.example.data.DoctorMessage
import com.example.data.HospitalCatalog
import com.example.data.LocalAppStrings
import com.example.data.PrivacyUtils
import com.example.ui.components.CareDeskEmptyState
import com.example.ui.components.StatusPill
import com.example.ui.components.dialPhone
import com.example.ui.components.emailAddress
import com.example.ui.theme.LocalCareDeskExtras

@Composable
fun DoctorsScreen(
    doctorMessages: List<DoctorMessage>,
    onBookWithDoctor: (DoctorContact) -> Unit,
    onContactDoctorIssue: (DoctorContact) -> Unit,
    onMarkMessageStatus: (DoctorMessage, String) -> Unit
) {
    val strings = LocalAppStrings.current
    val extras = LocalCareDeskExtras.current
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Directory, 1 = Message Inbox
    var searchQuery by remember { mutableStateOf("") }
    var selectedDeptId by remember { mutableStateOf("ALL") }

    val filteredDoctors = remember(searchQuery, selectedDeptId) {
        HospitalCatalog.doctors.filter { doc ->
            val matchesDept = selectedDeptId == "ALL" || doc.departmentId == selectedDeptId
            val matchesQuery = searchQuery.isBlank() ||
                doc.name.contains(searchQuery, ignoreCase = true) ||
                doc.departmentName.contains(searchQuery, ignoreCase = true) ||
                doc.credentials.contains(searchQuery, ignoreCase = true)
            matchesDept && matchesQuery
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    shape = SegmentedButtonDefaults.itemShape(0, 2),
                    modifier = Modifier.testTag("doctors_tab_directory")
                ) {
                    Text("${strings.departments} (${HospitalCatalog.doctors.size})")
                }
                SegmentedButton(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    shape = SegmentedButtonDefaults.itemShape(1, 2),
                    modifier = Modifier.testTag("doctors_tab_messages")
                ) {
                    Text("${strings.doctorInbox} (${doctorMessages.size})")
                }
            }
        }

        if (selectedTab == 0) {
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    placeholder = { Text("Search doctors or departments…") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().testTag("doctors_search_input")
                )
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = selectedDeptId == "ALL",
                            onClick = { selectedDeptId = "ALL" },
                            label = { Text("All (${HospitalCatalog.departments.size})") }
                        )
                    }
                    items(HospitalCatalog.departments, key = { it.id }) { dept ->
                        FilterChip(
                            selected = selectedDeptId == dept.id,
                            onClick = { selectedDeptId = dept.id },
                            label = { Text(dept.name) }
                        )
                    }
                }
            }

            if (selectedDeptId != "ALL") {
                val dept = HospitalCatalog.departments.firstOrNull { it.id == selectedDeptId }
                if (dept != null) {
                    item {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(dept.name, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
                                    Text("${dept.wing} · Avg wait ${dept.waitMinutes} min", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onPrimaryContainer)
                                }
                                StatusPill(
                                    text = "Live #S-${dept.currentSerial}",
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary
                                )
                            }
                        }
                    }
                }
            }

            items(filteredDoctors, key = { it.id }) { doctor ->
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.MedicalServices,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(doctor.name, style = MaterialTheme.typography.titleMedium)
                                Text(doctor.credentials, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(
                                    "${doctor.departmentName} · ${doctor.room} · ${doctor.feeLabel}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            StatusPill(
                                text = if (doctor.availableToday) "ON DUTY" else "OFF",
                                containerColor = if (doctor.availableToday) extras.successContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
                                contentColor = if (doctor.availableToday) extras.onSuccessContainer else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Text(
                            text = "Schedule: ${doctor.schedule}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Button(
                                onClick = { onBookWithDoctor(doctor) },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f).testTag("book_doc_${doctor.id}")
                            ) {
                                Icon(Icons.Rounded.ConfirmationNumber, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(strings.bookSerial)
                            }
                            IconButton(
                                onClick = { onContactDoctorIssue(doctor) },
                                modifier = Modifier.testTag("ticket_doc_${doctor.id}")
                            ) {
                                Icon(Icons.Rounded.SupportAgent, contentDescription = "Report issue to doctor")
                            }
                            IconButton(
                                onClick = { dialPhone(context, doctor.phone) },
                                modifier = Modifier.testTag("call_doc_${doctor.id}")
                            ) {
                                Icon(Icons.Rounded.Call, contentDescription = "Call ${doctor.name}")
                            }
                            IconButton(
                                onClick = { emailAddress(context, doctor.email, "Inquiry for ${doctor.name}") },
                                modifier = Modifier.testTag("email_doc_${doctor.id}")
                            ) {
                                Icon(Icons.Rounded.Email, contentDescription = "Email ${doctor.name}")
                            }
                        }
                    }
                }
            }
        } else {
            if (doctorMessages.isEmpty()) {
                item {
                    CareDeskEmptyState(
                        icon = Icons.Rounded.NotificationsActive,
                        title = strings.emptyMessagesTitle,
                        body = strings.emptyMessagesBody,
                        ctaLabel = strings.bookSerial,
                        onCta = { onBookWithDoctor(HospitalCatalog.doctors.first()) }
                    )
                }
            } else {
                items(doctorMessages, key = { it.id }) { msg ->
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                        modifier = Modifier.fillMaxWidth()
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
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    StatusPill(
                                        text = msg.serialNumber,
                                        containerColor = MaterialTheme.colorScheme.primary,
                                        contentColor = MaterialTheme.colorScheme.onPrimary
                                    )
                                    Text(msg.doctorName, style = MaterialTheme.typography.titleSmall)
                                }
                                StatusPill(
                                    text = msg.deliveryStatus,
                                    containerColor = when (msg.deliveryStatus) {
                                        "ACKNOWLEDGED" -> extras.successContainer
                                        "READ" -> MaterialTheme.colorScheme.primaryContainer
                                        else -> extras.warningContainer
                                    },
                                    contentColor = when (msg.deliveryStatus) {
                                        "ACKNOWLEDGED" -> extras.onSuccessContainer
                                        "READ" -> MaterialTheme.colorScheme.onPrimaryContainer
                                        else -> extras.onWarningContainer
                                    }
                                )
                            }
                            Text(
                                text = "${msg.departmentName} · Patient: ${msg.patientDisplay} · ${msg.urgency}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = msg.messageBody,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = PrivacyUtils.formatTimestamp(msg.createdAt),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    if (msg.deliveryStatus == "DELIVERED") {
                                        OutlinedButton(
                                            onClick = { onMarkMessageStatus(msg, "READ") },
                                            shape = RoundedCornerShape(10.dp)
                                        ) {
                                            Text("Mark Read")
                                        }
                                    }
                                    if (msg.deliveryStatus != "ACKNOWLEDGED") {
                                        Button(
                                            onClick = { onMarkMessageStatus(msg, "ACKNOWLEDGED") },
                                            shape = RoundedCornerShape(10.dp)
                                        ) {
                                            Text("Acknowledge")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(12.dp)) }
    }
}
