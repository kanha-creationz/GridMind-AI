package com.example.data.model

enum class UserRole(val displayName: String) {
    CONSUMER("Consumer / Residential"),
    PROSUMER("Prosumer (Solar + Storage)"),
    PROVIDER_OPERATOR("Grid Operator / Utility"),
    ADMIN("System Admin")
}

data class HourlyForecast(
    val hourOfDay: Int,
    val predictedDemandKw: Double,
    val predictedRateUsd: Double,
    val solarPvKw: Double,
    val clusterTag: String // "PEAK", "OFF_PEAK", "SURPLUS", "HIGH_DEMAND"
)

data class ApplianceSchedule(
    val id: String,
    val applianceName: String,
    val powerKw: Double,
    val recommendedHour: Int,
    val estimatedSavingsUsd: Double,
    val isAutoScheduled: Boolean = false
)

data class ClusterResult(
    val clusterId: Int,
    val clusterName: String, // e.g. "Cluster 1: High Evening Demand"
    val demandCategory: String, // "PEAK", "NORMAL", "SURPLUS"
    val avgLoadKw: Double,
    val recommendation: String
)

data class SystemHealth(
    val apiOnline: Boolean = true,
    val apiLatencyMs: Long = 42,
    val databaseStatus: String = "HEALTHY (Room DB)",
    val mlServiceStatus: String = "OPERATIONAL (FastAPI ML)",
    val aiServiceStatus: String = "ACTIVE (Gemini 3.5 Flash)",
    val blockchainStatus: String = "SYNCED (SHA-256 Ledger)",
    val mqttStatus: String = "CONNECTED (ESP32 Smart Meter)"
)

data class UserProfile(
    val userName: String = "souradeepmohapatra@gmail.com",
    val role: UserRole = UserRole.PROSUMER,
    val backendUrl: String = "https://api.gridmind.example.com",
    val isMqttEnabled: Boolean = true,
    val autoTradeEnabled: Boolean = true,
    val maxPriceThresholdUsd: Double = 0.35,
    val maxLoadThresholdKw: Double = 8.5
)
