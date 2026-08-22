package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.HourlyForecast
import com.example.ui.theme.EnergyCyan
import com.example.ui.theme.EnergyTeal
import com.example.ui.theme.SolarAmber

@Composable
fun EnergyCanvasChart(
    forecasts: List<HourlyForecast>,
    title: String = "24-Hour Load & Solar Forecast",
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ChartLegendItem(label = "Demand (kW)", color = EnergyTeal)
                    Spacer(modifier = Modifier.width(12.dp))
                    ChartLegendItem(label = "Solar PV (kW)", color = SolarAmber)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
            ) {
                if (forecasts.isNotEmpty()) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                    ) {
                        val width = size.width
                        val height = size.height
                        val padding = 20f

                        val maxDemand = (forecasts.maxOfOrNull { it.predictedDemandKw } ?: 8.0)
                            .coerceAtLeast(8.0)

                        // Draw background grid lines
                        val steps = 4
                        for (i in 0..steps) {
                            val y = height - padding - (i.toFloat() / steps) * (height - 2 * padding)
                            drawLine(
                                color = Color.Gray.copy(alpha = 0.2f),
                                start = Offset(0f, y),
                                end = Offset(width, y),
                                strokeWidth = 1f
                            )
                        }

                        val stepX = (width - 2 * padding) / (forecasts.size - 1).coerceAtLeast(1)

                        // 1. Solar PV Curve (Amber)
                        val solarPath = Path()
                        val solarFillPath = Path()

                        forecasts.forEachIndexed { index, forecast ->
                            val x = padding + index * stepX
                            val normalizedY = (forecast.solarPvKw / maxDemand).toFloat().coerceIn(0f, 1f)
                            val y = height - padding - normalizedY * (height - 2 * padding)

                            if (index == 0) {
                                solarPath.moveTo(x, y)
                                solarFillPath.moveTo(x, height - padding)
                                solarFillPath.lineTo(x, y)
                            } else {
                                solarPath.lineTo(x, y)
                                solarFillPath.lineTo(x, y)
                            }
                        }
                        solarFillPath.lineTo(padding + (forecasts.size - 1) * stepX, height - padding)
                        solarFillPath.close()

                        drawPath(
                            path = solarFillPath,
                            brush = Brush.verticalGradient(
                                colors = listOf(SolarAmber.copy(alpha = 0.35f), Color.Transparent)
                            )
                        )
                        drawPath(
                            path = solarPath,
                            color = SolarAmber,
                            style = Stroke(width = 4f, cap = StrokeCap.Round)
                        )

                        // 2. Power Demand Curve (Teal)
                        val demandPath = Path()
                        val demandFillPath = Path()

                        forecasts.forEachIndexed { index, forecast ->
                            val x = padding + index * stepX
                            val normalizedY = (forecast.predictedDemandKw / maxDemand).toFloat().coerceIn(0f, 1f)
                            val y = height - padding - normalizedY * (height - 2 * padding)

                            if (index == 0) {
                                demandPath.moveTo(x, y)
                                demandFillPath.moveTo(x, height - padding)
                                demandFillPath.lineTo(x, y)
                            } else {
                                demandPath.lineTo(x, y)
                                demandFillPath.lineTo(x, y)
                            }
                        }
                        demandFillPath.lineTo(padding + (forecasts.size - 1) * stepX, height - padding)
                        demandFillPath.close()

                        drawPath(
                            path = demandFillPath,
                            brush = Brush.verticalGradient(
                                colors = listOf(EnergyTeal.copy(alpha = 0.3f), Color.Transparent)
                            )
                        )
                        drawPath(
                            path = demandPath,
                            color = EnergyTeal,
                            style = Stroke(width = 5f, cap = StrokeCap.Round)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("00:00", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                Text("06:00", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                Text("12:00 (Midday)", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                Text("18:00 (Peak)", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                Text("23:00", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
            }
        }
    }
}

@Composable
private fun ChartLegendItem(label: String, color: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
