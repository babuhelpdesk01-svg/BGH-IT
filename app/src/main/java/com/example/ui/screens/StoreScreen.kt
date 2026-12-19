package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Medication
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.LocalAppStrings
import com.example.data.PrivacyUtils
import com.example.data.StoreUpdate
import com.example.ui.components.CareDeskEmptyState
import com.example.ui.components.StatusPill
import com.example.ui.theme.LocalCareDeskExtras

@Composable
fun StoreScreen(
    storeUpdates: List<StoreUpdate>,
    isBusy: Boolean,
    onAddUpdate: (
        title: String,
        category: String,
        itemName: String,
        stockStatus: String,
        quantityLabel: String,
        unitPrice: String,
        note: String,
        onDone: () -> Unit
    ) -> Unit,
    onDeleteUpdate: (String) -> Unit
) {
    val strings = LocalAppStrings.current
    val extras = LocalCareDeskExtras.current
    var selectedCategory by remember { mutableStateOf("ALL") }
    var showAddSheet by remember { mutableStateOf(false) }

    val filtered = remember(storeUpdates, selectedCategory) {
        if (selectedCategory == "ALL") storeUpdates
        else storeUpdates.filter { it.category == selectedCategory }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(modifier = Modifier.fillMaxWidth().height(145.dp)) {
                    Image(
                        painter = painterResource(id = R.drawable.img_pharmacy_banner),
                        contentDescription = "Medical store pharmacy shelves",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(Color(0xDD064C52), Color(0x55064C52))
                                )
                            )
                    )
                    Row(
                        modifier = Modifier.fillMaxSize().padding(18.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = strings.storeUpdates,
                                style = MaterialTheme.typography.headlineSmall,
                                color = Color.White
                            )
                            Text(
                                text = "Medicines, surgical kits, blood bank & pharmacy notices",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.9f)
                            )
                        }
                        Button(
                            onClick = { showAddSheet = true },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.testTag("store_add_update_button")
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Text(strings.newStoreUpdate)
                        }
                    }
                }
            }
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val cats = listOf("ALL", "MEDICINE", "EQUIPMENT", "BLOOD_BANK", "SURGICAL", "NOTICE")
                items(cats) { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat.replace('_', ' ')) }
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                CareDeskEmptyState(
                    icon = Icons.Rounded.Medication,
                    title = strings.emptyStoreTitle,
                    body = strings.emptyStoreBody,
                    ctaLabel = strings.newStoreUpdate,
                    onCta = { showAddSheet = true }
                )
            }
        } else {
            items(filtered, key = { it.id }) { update ->
                val (bg, fg) = when (update.stockStatus) {
                    "IN_STOCK", "RESTOCKED" -> extras.successContainer to extras.onSuccessContainer
                    "LOW_STOCK" -> extras.warningContainer to extras.onWarningContainer
                    else -> extras.urgentContainer to extras.onUrgentContainer
                }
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
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                StatusPill(
                                    text = update.stockStatus.replace('_', ' '),
                                    containerColor = bg,
                                    contentColor = fg
                                )
                                Text(
                                    update.category.replace('_', ' '),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(onClick = { onDeleteUpdate(update.id) }) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Remove update")
                            }
                        }
                        Text(update.title, style = MaterialTheme.typography.titleMedium)
                        Text(
                            "${update.itemName} · ${update.quantityLabel}" +
                                if (update.unitPrice.isNotBlank()) " · ${update.unitPrice}" else "",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        if (update.note.isNotBlank()) {
                            Text(
                                update.note,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            "Updated by ${update.updatedBy} · ${PrivacyUtils.formatTimestamp(update.createdAt)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
        item { Spacer(Modifier.height(12.dp)) }
    }

    if (showAddSheet) {
        AddStoreUpdateSheet(
            isBusy = isBusy,
            onSubmit = { title, cat, item, status, qty, price, note ->
                onAddUpdate(title, cat, item, status, qty, price, note) {
                    showAddSheet = false
                }
            },
            onDismiss = { showAddSheet = false }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun AddStoreUpdateSheet(
    isBusy: Boolean,
    onSubmit: (String, String, String, String, String, String, String) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var title by remember { mutableStateOf("") }
    var itemName by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("MEDICINE") }
    var stockStatus by remember { mutableStateOf("RESTOCKED") }
    var quantityLabel by remember { mutableStateOf("") }
    var unitPrice by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Publish Medical Store Update", style = MaterialTheme.typography.headlineSmall)
                IconButton(onClick = onDismiss) { Icon(Icons.Rounded.Close, contentDescription = "Close") }
            }
            OutlinedTextField(
                value = title,
                onValueChange = { title = it; error = null },
                label = { Text("Update Headline") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().testTag("store_title_input")
            )
            OutlinedTextField(
                value = itemName,
                onValueChange = { itemName = it; error = null },
                label = { Text("Medicine / Supply Name") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().testTag("store_item_input")
            )
            Text("Category", style = MaterialTheme.typography.labelLarge)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("MEDICINE", "EQUIPMENT", "BLOOD_BANK", "SURGICAL", "NOTICE").forEach { c ->
                    FilterChip(selected = category == c, onClick = { category = c }, label = { Text(c.replace('_', ' ')) })
                }
            }
            Text("Stock Status", style = MaterialTheme.typography.labelLarge)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("IN_STOCK", "RESTOCKED", "LOW_STOCK", "OUT_OF_STOCK").forEach { s ->
                    FilterChip(selected = stockStatus == s, onClick = { stockStatus = s }, label = { Text(s.replace('_', ' ')) })
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = quantityLabel,
                    onValueChange = { quantityLabel = it },
                    label = { Text("Qty / Units") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = unitPrice,
                    onValueChange = { unitPrice = it },
                    label = { Text("Price (opt.)") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                )
            }
            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("Counter / Cold-chain Note") },
                minLines = 2,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
            if (!error.isNullOrBlank()) {
                Text(error ?: "", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
            Button(
                onClick = {
                    when {
                        title.trim().length < 2 -> error = "Enter a headline."
                        itemName.trim().length < 2 -> error = "Enter medicine or supply name."
                        else -> onSubmit(title, category, itemName, stockStatus, quantityLabel, unitPrice, note)
                    }
                },
                enabled = !isBusy,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().height(52.dp).testTag("store_publish_button")
            ) {
                Text(if (isBusy) "Publishing…" else "Publish Store Update")
            }
        }
    }
}
