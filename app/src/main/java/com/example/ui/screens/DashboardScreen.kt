package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.ElectricMeter
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.SolarPower
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.EnergyCanvasChart
import com.example.ui.components.MetricCard
import com.example.ui.components.StatusBadge
import com.example.ui.theme.EnergyCyan
import com.example.ui.theme.EnergyTeal
import com.example.ui.theme.SolarAmber
import com.example.viewmodel.EnergyViewModel

@Composable
fun DashboardScreen(
    viewModel: EnergyViewModel,
    modifier: Modifier = Modifier
) {
    val latestReading by viewModel.latestReading.collectAsState()
    val isSimulatorRunning by viewModel.isSimulatorRunning.collectAsState()
    val forecasts by viewModel.hourlyForecasts.collectAsState()

    var showManualDialog by remember { mutableStateOf(false) }

    val activePower = latestReading?.activePowerKw ?: 3.8
    val voltage = latestReading?.voltage ?: 230.4
    val solarPv = latestReading?.solarPvPowerKw ?: 2.4
    val rateUsd = latestReading?.currentRateUsd ?: 0.28
    val netDemand = latestReading?.netDemandKw ?: (activePower - solarPv)

    val rateStatus = when {
        rateUsd >= 0.35 -> "PEAK"
        solarPv > activePower -> "SURPLUS"
        else -> "SUCCESS"
    }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item { Spacer(modifier = Modifier.height(8.dp)) }

            // Top Header & Simulator Toggle
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
                    )
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .clip(CircleShape)
                                            .background(if (isSimulatorRunning) EnergyTeal else Color.Gray)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (isSimulatorRunning) "ESP32 SMART METER LIVE" else "METER STREAM PAUSED",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSimulatorRunning) EnergyTeal else Color.Gray,
                                        letterSpacing = 1.sp
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Smart Grid Hub",
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }

                            IconButton(
                                onClick = { viewModel.toggleSimulator() },
                                modifier = Modifier
                                    .testTag("toggle_simulator_button")
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.surface)
                            ) {
                                Icon(
                                    imageVector = if (isSimulatorRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
                                    contentDescription = "Toggle Stream",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            StatusBadge(text = "Frequency: 60.0 Hz", statusType = "SUCCESS")
                            StatusBadge(text = "Grid Status: Stable", statusType = "SUCCESS")
                            StatusBadge(
                                text = if (rateUsd >= 0.35) "Peak Rate" else "Standard Tariff",
                                statusType = rateStatus
                            )
                        }
                    }
                }
            }

            // 2x2 Metric Grid
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    MetricCard(
                        title = "Active Load",
                        value = String.format("%.2f", activePower),
                        unit = "kW",
                        subtitle = "Net Demand: ${String.format("%.2f", netDemand)} kW",
                        icon = Icons.Default.Bolt,
                        accentColor = EnergyTeal,
                        modifier = Modifier.weight(1f),
                        testTag = "metric_active_load"
                    )
                    MetricCard(
                        title = "Solar PV",
                        value = String.format("%.2f", solarPv),
                        unit = "kW",
                        subtitle = if (solarPv > activePower) "Surplus Exporting!" else "Supplementing Load",
                        icon = Icons.Default.SolarPower,
                        accentColor = SolarAmber,
                        modifier = Modifier.weight(1f),
                        testTag = "metric_solar_pv"
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    MetricCard(
                        title = "Current Rate",
                        value = "$${String.format("%.3f", rateUsd)}",
                        unit = "/kWh",
                        subtitle = if (rateUsd >= 0.35) "Peak Tariff Alert" else "Off-Peak Favorable",
                        icon = Icons.Default.Savings,
                        accentColor = if (rateUsd >= 0.35) SolarAmber else EnergyCyan,
                        modifier = Modifier.weight(1f),
                        testTag = "metric_current_rate"
                    )
                    MetricCard(
                        title = "Grid Voltage",
                        value = String.format("%.1f", voltage),
                        unit = "V",
                        subtitle = "Power Factor: ${latestReading?.powerFactor ?: 0.98}",
                        icon = Icons.Default.ElectricMeter,
                        accentColor = EnergyTeal,
                        modifier = Modifier.weight(1f),
                        testTag = "metric_voltage"
                    )
                }
            }

            // Interactive Chart Canvas
            item {
                EnergyCanvasChart(
                    forecasts = forecasts,
                    title = "Live & 24H Load / PV Solar Curve"
                )
            }

            // Carbon Savings & Battery Storage Summary Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(SolarAmber.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.BatteryChargingFull,
                                    contentDescription = "Battery",
                                    tint = SolarAmber
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "Home Battery Storage",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "84% Charged (11.2 kWh) • Discharging at 5 PM",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(80.dp)) }
        }

        // Floating Action Button to manually inject telemetry reading
        FloatingActionButton(
            onClick = { showManualDialog = true },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp)
                .testTag("add_telemetry_fab"),
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
        ) {
            Icon(imageVector = Icons.Default.Add, contentDescription = "Manual Telemetry")
        }

        if (showManualDialog) {
            ManualTelemetryDialog(
                onDismiss = { showManualDialog = false },
                onSubmit = { power, v, solar ->
                    viewModel.addManualReading(power, v, solar)
                    showManualDialog = false
                }
            )
        }
    }
}

@Composable
private fun ManualTelemetryDialog(
    onDismiss: () -> Unit,
    onSubmit: (Double, Double, Double) -> Unit
) {
    var powerInput by remember { mutableStateOf("4.2") }
    var voltageInput by remember { mutableStateOf("232.0") }
    var solarInput by remember { mutableStateOf("3.1") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Inject Smart Meter Telemetry", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = powerInput,
                    onValueChange = { powerInput = it },
                    label = { Text("Active Power (kW)") },
                    modifier = Modifier.fillMaxWidth().testTag("power_input")
                )
                OutlinedTextField(
                    value = voltageInput,
                    onValueChange = { voltageInput = it },
                    label = { Text("Grid Voltage (V)") },
                    modifier = Modifier.fillMaxWidth().testTag("voltage_input")
                )
                OutlinedTextField(
                    value = solarInput,
                    onValueChange = { solarInput = it },
                    label = { Text("Solar PV Generation (kW)") },
                    modifier = Modifier.fillMaxWidth().testTag("solar_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val p = powerInput.toDoubleOrNull() ?: 3.5
                    val v = voltageInput.toDoubleOrNull() ?: 230.0
                    val s = solarInput.toDoubleOrNull() ?: 0.0
                    onSubmit(p, v, s)
                },
                modifier = Modifier.testTag("submit_telemetry_button")
            ) {
                Text("Submit")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
