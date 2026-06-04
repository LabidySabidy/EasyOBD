package com.easyobd.feature.garage

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.easyobd.core.database.entity.VehicleEntity
import com.easyobd.core.designsystem.component.*
import com.easyobd.core.designsystem.theme.*

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun GarageScreen(
    viewModel: GarageViewModel = hiltViewModel(),
    onVehicleSelected: (Long) -> Unit = {},
    onConnectAndRecord: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    if (uiState.vehicles.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "No vehicles",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Text2
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Add your first vehicle to get started",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Text3
                )
                Spacer(Modifier.height(24.dp))
                PrimaryButton(
                    text = "+ Add Vehicle",
                    onClick = { viewModel.showAddDialog() }
                )
            }
        }
    } else {
        val activeVehicle = uiState.vehicles.firstOrNull { it.id == uiState.selectedVehicleId }
            ?: uiState.vehicles.first()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 8.dp)
        ) {
            // App bar: EasyOBD eyebrow + GARAGE title + "+" icon
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 22.dp, end = 22.dp, top = 20.dp, bottom = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column {
                    Text(
                        text = "EasyOBD".uppercase(),
                        fontFamily = DataFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.sp,
                        letterSpacing = 2.42.sp,
                        color = Text3
                    )
                    Text(
                        "Garage",
                        fontFamily = DisplayFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 40.sp,
                        lineHeight = 40.sp,
                        color = Text1
                    )
                }
                IconButton(
                    onClick = { viewModel.showAddDialog() },
                    modifier = Modifier
                        .size(38.dp)
                        .background(Surface2, RoundedCornerShape(9.dp))
                        .border(1.dp, LineColor, RoundedCornerShape(9.dp))
                ) {
                    Text("+", color = Text1, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                }
            }

            SectionLabel("Active vehicle")

            // Hero card
            NotchedPanelLarge(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp)
            ) {
                Column {
                    // Image placeholder + telltale
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(138.dp)
                            .background(Surface0)
                            .border(1.dp, LineColor),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "E46 · PROFILE SHOT",
                            fontFamily = DataFontFamily,
                            fontSize = 10.sp,
                            letterSpacing = 1.6.sp,
                            color = Text3
                        )
                        TelltaleLabel(
                            text = "ADAPTER · OFFLINE",
                            status = DotStatus.OFF,
                            color = Text2,
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(14.dp, 12.dp)
                        )
                        StatusPill(
                            text = "M54B30 · I6",
                            status = DotStatus.OFF,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(14.dp, 12.dp)
                        )
                    }

                    // Vehicle info + health
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = activeVehicle.name.uppercase(),
                                    fontFamily = DisplayFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 26.sp,
                                    letterSpacing = (-0.52).sp,
                                    lineHeight = 26.sp,
                                    color = Text1
                                )
                                Text(
                                    text = "${activeVehicle.year} ${activeVehicle.make} · ${activeVehicle.model}",
                                    fontFamily = DataFontFamily,
                                    fontSize = 13.sp,
                                    color = Text2,
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                            }
                            StatusPill(status = DotStatus.WARN, text = "1 Attention")
                        }

                        // Health snapshot (3 cols)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 18.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            MetricReadout(label = "Last log", value = "2", unit = "d ago", valueSize = 21)
                            MetricReadout(label = "Sessions", value = "14", valueSize = 21)
                            MetricReadout(
                                label = "Open DTC",
                                value = "02",
                                valueSize = 21,
                                valueColor = StatusAlarm
                            )
                        }

                        // Action buttons (spec: Connect & Record primary + chevron)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 18.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            PrimaryButton(
                                text = "Connect & Record",
                                onClick = { onConnectAndRecord() },
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = { onVehicleSelected(activeVehicle.id) },
                                modifier = Modifier
                                    .size(48.dp)
                                    .background(Surface4, RoundedCornerShape(12.dp))
                            ) {
                                Text("→", color = Text1, fontSize = 20.sp)
                            }
                        }
                    }
                }
            }

            // Section: Other vehicles
            if (uiState.vehicles.size > 1) {
                Spacer(Modifier.height(18.dp))
                SectionLabel("Garage · ${uiState.vehicles.size - 1} more")

                uiState.vehicles
                    .filter { it.id != activeVehicle.id }
                    .forEach { vehicle ->
                        var showDeleteConfirm by remember { mutableStateOf(false) }

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 4.dp)
                                .combinedClickable(
                                    onClick = { viewModel.selectVehicle(vehicle.id) },
                                    onLongClick = { showDeleteConfirm = true }
                                ),
                            colors = CardDefaults.cardColors(containerColor = Surface2)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(13.dp, 14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Mini thumbnail
                                Box(
                                    modifier = Modifier
                                        .size(54.dp)
                                        .background(Surface4, RoundedCornerShape(10.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("🏎", fontSize = 26.sp)
                                }

                                Spacer(Modifier.width(13.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = vehicle.name,
                                            fontFamily = DisplayFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 16.sp,
                                            color = Text1
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        StatusPill(
                                            status = DotStatus.OFF,
                                            text = "${vehicle.engineCode}",
                                        )
                                    }
                                    Text(
                                        text = "${vehicle.year} ${vehicle.make} · CAN · N sessions",
                                        fontFamily = DataFontFamily,
                                        fontSize = 11.5.sp,
                                        color = Text3,
                                        modifier = Modifier.padding(top = 3.dp)
                                    )
                                }

                                StatusDot(status = DotStatus.OK)
                            }
                        }

                        if (showDeleteConfirm) {
                            AlertDialog(
                                onDismissRequest = { showDeleteConfirm = false },
                                title = { Text("Delete ${vehicle.name}?") },
                                text = { Text("This removes all sessions for this vehicle.") },
                                confirmButton = {
                                    TextButton(onClick = {
                                        viewModel.deleteVehicle(vehicle.id)
                                        showDeleteConfirm = false
                                    }) { Text("Delete", color = StatusAlarm) }
                                },
                                dismissButton = {
                                    TextButton(onClick = { showDeleteConfirm = false }) {
                                        Text("Cancel")
                                    }
                                }
                            )
                        }
                    }
            }

            // Add Vehicle button (spec: ghost btn with notch)
            GhostButton(
                text = "Add Vehicle",
                onClick = { viewModel.showAddDialog() },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 8.dp)
            )
        }
    }

    // Add Vehicle dialog
    if (uiState.showAddDialog) {
        AddVehicleDialog(
            onDismiss = { viewModel.hideAddDialog() },
            onAdd = { name, make, model, year, engine, profile ->
                viewModel.addVehicle(name, make, model, year, engine, profile)
            }
        )
    }
}

@Composable
private fun AddVehicleDialog(
    onDismiss: () -> Unit,
    onAdd: (name: String, make: String, model: String, year: Int, engine: String, profile: String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var make by remember { mutableStateOf("") }
    var model by remember { mutableStateOf("") }
    var year by remember { mutableStateOf("") }
    var engine by remember { mutableStateOf("") }
    var profile by remember { mutableStateOf("bmw_e46_m54b30") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Vehicle") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Name") })
                OutlinedTextField(value = make, onValueChange = { make = it }, label = { Text("Make") })
                OutlinedTextField(value = model, onValueChange = { model = it }, label = { Text("Model") })
                OutlinedTextField(value = year, onValueChange = { year = it }, label = { Text("Year") })
                OutlinedTextField(value = engine, onValueChange = { engine = it }, label = { Text("Engine Code") })
                OutlinedTextField(value = profile, onValueChange = { profile = it }, label = { Text("Profile ID") })
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val y = year.toIntOrNull() ?: 0
                    if (name.isNotBlank() && make.isNotBlank() && y > 0) {
                        onAdd(name, make, model, y, engine, profile)
                    }
                }
            ) {
                Text("Add")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
