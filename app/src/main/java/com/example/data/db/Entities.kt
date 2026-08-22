package com.example.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "energy_readings")
data class EnergyReadingEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val activePowerKw: Double,
    val voltage: Double,
    val powerFactor: Double,
    val solarPvPowerKw: Double,
    val netDemandKw: Double,
    val currentRateUsd: Double,
    val gridFrequencyHz: Double = 60.0
)

@Entity(tableName = "alerts")
data class AlertEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val title: String,
    val message: String,
    val severity: String, // "INFO", "WARNING", "CRITICAL"
    val isAcknowledged: Boolean = false
)

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val txHash: String,
    val previousHash: String,
    val timestamp: Long = System.currentTimeMillis(),
    val sender: String,
    val receiver: String,
    val energyKwh: Double,
    val amountUsd: Double,
    val blockNumber: Long,
    val status: String = "VERIFIED"
)

@Entity(tableName = "ai_chat")
data class AiChatEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val prompt: String,
    val response: String,
    val isUser: Boolean,
    val source: String = "GEMINI_3.5_FLASH" // "GEMINI_3.5_FLASH" or "OFFLINE_RULE_ENGINE"
)
