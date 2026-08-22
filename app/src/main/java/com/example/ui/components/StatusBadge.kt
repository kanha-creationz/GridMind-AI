package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AlertRed
import com.example.ui.theme.EnergyCyan
import com.example.ui.theme.EnergyTeal
import com.example.ui.theme.SolarAmber

@Composable
fun StatusBadge(
    text: String,
    statusType: String = "SUCCESS", // "SUCCESS", "WARNING", "CRITICAL", "INFO"
    modifier: Modifier = Modifier
) {
    val (bgColor, textColor, dotColor) = when (statusType.uppercase()) {
        "CRITICAL" -> Triple(AlertRed.copy(alpha = 0.2f), AlertRed, AlertRed)
        "WARNING", "PEAK" -> Triple(SolarAmber.copy(alpha = 0.2f), SolarAmber, SolarAmber)
        "INFO", "SURPLUS" -> Triple(EnergyCyan.copy(alpha = 0.2f), EnergyCyan, EnergyCyan)
        else -> Triple(EnergyTeal.copy(alpha = 0.2f), EnergyTeal, EnergyTeal)
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(bgColor)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = text.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = textColor,
                fontSize = 11.sp
            )
        }
    }
}
