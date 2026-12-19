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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.LocalAppStrings
import com.example.data.PrivacyUtils
import com.example.data.SerialBooking
import com.example.ui.components.CareDeskEmptyState
import com.example.ui.components.StatusPill
import com.example.ui.theme.LocalCareDeskExtras

@Composable
fun SerialsScreen(
    bookings: List<SerialBooking>,
    maskPatientData: Boolean,
    onBookNew: () -> Unit,
    onUpdateStatus: (SerialBooking, String, String) -> Unit
) {
    val strings = LocalAppStrings.current
    val extras = LocalCareDeskExtras.current
    var filter by remember { mutableStateOf("ACTIVE") }

    val visible = remember(bookings, filter) {
        when (filter) {
            "ACTIVE" -> bookings.filter { it.status == "CONFIRMED" || it.status == "CHECKED_IN" }
            "DONE" -> bookings.filter { it.status == "COMPLETED" || it.status == "CANCELLED" }
            else -> bookings
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Patient Serial Booking",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = "Every serial instantly dispatches a message to the booked doctor's desk.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Button(
                        onClick = onBookNew,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.testTag("serials_book_new_button")
                    ) {
                        Icon(Icons.Rounded.ConfirmationNumber, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(strings.bookSerial)
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilterChip(selected = filter == "ACTIVE", onClick = { filter = "ACTIVE" }, label = { Text("Active") })
                FilterChip(selected = filter == "DONE", onClick = { filter = "DONE" }, label = { Text("Completed") })
                FilterChip(selected = filter == "ALL", onClick = { filter = "ALL" }, label = { Text("All (${bookings.size})") })
                Spacer(Modifier.weight(1f))
                if (maskPatientData) {
                    Surface(
                        shape = RoundedCornerShape(50.dp),
                        color = extras.successContainer
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Rounded.Shield, contentDescription = null, tint = extras.onSuccessContainer, modifier = Modifier.size(12.dp))
                            Text("Masked", style = MaterialTheme.typography.labelSmall, color = extras.onSuccessContainer)
                        }
                    }
                }
            }
        }

        if (visible.isEmpty()) {
            item {
                CareDeskEmptyState(
                    icon = Icons.Rounded.ConfirmationNumber,
                    title = strings.emptySerialsTitle,
                    body = strings.emptySerialsBody,
                    ctaLabel = strings.bookSerial,
                    onCta = onBookNew
                )
            }
        } else {
            items(visible, key = { it.id }) { booking ->
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(14.dp))
                                        .padding(horizontal = 12.dp, vertical = 8.dp)
                                ) {
                                    Text(
                                        text = booking.serialNumber,
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onPrimary
                                    )
                                }
                                Column {
                                    Text(booking.doctorName, style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        "${booking.departmentName} · ${booking.doctorRoom}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            StatusPill(
                                text = booking.status,
                                containerColor = when (booking.status) {
                                    "COMPLETED" -> extras.successContainer
                                    "CANCELLED" -> extras.urgentContainer
                                    "CHECKED_IN" -> extras.warningContainer
                                    else -> MaterialTheme.colorScheme.primaryContainer
                                },
                                contentColor = when (booking.status) {
                                    "COMPLETED" -> extras.onSuccessContainer
                                    "CANCELLED" -> extras.onUrgentContainer
                                    "CHECKED_IN" -> extras.onWarningContainer
                                    else -> MaterialTheme.colorScheme.onPrimaryContainer
                                }
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                val shownName = PrivacyUtils.maskName(booking.patientName, maskPatientData)
                                val shownPhone = PrivacyUtils.maskPhone(booking.patientPhone, maskPatientData)
                                Text(
                                    text = "Patient: $shownName (${booking.patientAge}y) · $shownPhone",
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Text(
                                    text = "${booking.visitDate} · ${booking.timeSlot} · ${booking.urgency}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "Reason: ${booking.reason}",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }

                        // Doctor Notification Delivery Badge
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = extras.successContainer
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        Icons.Rounded.NotificationsActive,
                                        contentDescription = null,
                                        tint = extras.onSuccessContainer,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "Doctor message: ${booking.doctorMessageStatus}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = extras.onSuccessContainer
                                    )
                                }
                                Text(
                                    text = PrivacyUtils.formatTimestamp(booking.createdAt),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = extras.onSuccessContainer.copy(alpha = 0.85f)
                                )
                            }
                        }

                        if (booking.status == "CONFIRMED" || booking.status == "CHECKED_IN") {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (booking.status == "CONFIRMED") {
                                    OutlinedButton(
                                        onClick = { onUpdateStatus(booking, "CHECKED_IN", "READ") },
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("Check In")
                                    }
                                }
                                Button(
                                    onClick = { onUpdateStatus(booking, "COMPLETED", "ACKNOWLEDGED") },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Complete")
                                }
                                OutlinedButton(
                                    onClick = { onUpdateStatus(booking, "CANCELLED", "ACKNOWLEDGED") },
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text("Cancel")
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
