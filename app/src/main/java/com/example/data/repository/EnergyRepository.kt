package com.example.data.repository

import com.example.data.db.AlertDao
import com.example.data.db.AlertEntity
import com.example.data.db.EnergyDao
import com.example.data.db.EnergyReadingEntity
import com.example.data.db.TransactionDao
import com.example.data.db.TransactionEntity
import com.example.data.model.ApplianceSchedule
import com.example.data.model.ClusterResult
import com.example.data.model.HourlyForecast
import com.example.data.model.SystemHealth
import kotlinx.coroutines.flow.Flow
import java.security.MessageDigest
import java.util.Calendar
import kotlin.random.Random

class EnergyRepository(
    private val energyDao: EnergyDao,
    private val alertDao: AlertDao,
    private val transactionDao: TransactionDao
) {
    val recentReadings: Flow<List<EnergyReadingEntity>> = energyDao.getRecentReadings()
    val latestReading: Flow<EnergyReadingEntity?> = energyDao.getLatestReading()
    val allAlerts: Flow<List<AlertEntity>> = alertDao.getAllAlerts()
    val allTransactions: Flow<List<TransactionEntity>> = transactionDao.getAllTransactions()

    suspend fun insertReading(reading: EnergyReadingEntity) {
        energyDao.insertReading(reading)
        checkAlertThresholds(reading)
    }

    suspend fun generateNewTelemetryPoint(): EnergyReadingEntity {
        val calendar = Calendar.getInstance()
        val hour = calendar.get(Calendar.HOUR_OF_DAY)

        // Dynamic rate curve: Peak hours (16-21) cost higher
        val baseRate = when (hour) {
            in 16..20 -> 0.38 + Random.nextDouble(-0.02, 0.05)
            in 7..15 -> 0.22 + Random.nextDouble(-0.02, 0.03)
            in 21..23 -> 0.18 + Random.nextDouble(-0.02, 0.02)
            else -> 0.11 + Random.nextDouble(-0.01, 0.02) // Off-peak night rate
        }

        // Solar curve peaks during midday (10:00 - 16:00)
        val solarKw = if (hour in 6..18) {
            val peakFactor = 1.0 - Math.abs(12 - hour) / 6.0
            (peakFactor * (4.5 + Random.nextDouble(-0.5, 0.8))).coerceAtLeast(0.0)
        } else 0.0

        val powerKw = (2.2 + Random.nextDouble(0.5, 4.2))
        val voltage = 230.0 + Random.nextDouble(-3.5, 3.5)
        val powerFactor = 0.95 + Random.nextDouble(-0.04, 0.03)
        val netDemandKw = (powerKw - solarKw).coerceAtLeast(-2.0) // negative means exporting to grid!

        val reading = EnergyReadingEntity(
            timestamp = System.currentTimeMillis(),
            activePowerKw = Math.round(powerKw * 100) / 100.0,
            voltage = Math.round(voltage * 10) / 10.0,
            powerFactor = Math.round(powerFactor * 100) / 100.0,
            solarPvPowerKw = Math.round(solarKw * 100) / 100.0,
            netDemandKw = Math.round(netDemandKw * 100) / 100.0,
            currentRateUsd = Math.round(baseRate * 1000) / 1000.0,
            gridFrequencyHz = 60.0 + Random.nextDouble(-0.08, 0.08)
        )

        insertReading(reading)
        return reading
    }

    private suspend fun checkAlertThresholds(reading: EnergyReadingEntity) {
        if (reading.currentRateUsd >= 0.35) {
            alertDao.insertAlert(
                AlertEntity(
                    title = "High Tariff Surge Alert",
                    message = "Current electricity rate is $${String.format("%.3f", reading.currentRateUsd)}/kWh. Pause heavy loads.",
                    severity = "WARNING"
                )
            )
        }
        if (reading.activePowerKw >= 7.5) {
            alertDao.insertAlert(
                AlertEntity(
                    title = "Heavy Load Limit Warning",
                    message = "Active consumption reached ${reading.activePowerKw} kW. Near breaker threshold.",
                    severity = "CRITICAL"
                )
            )
        }
        if (reading.solarPvPowerKw > reading.activePowerKw && reading.solarPvPowerKw > 2.0) {
            alertDao.insertAlert(
                AlertEntity(
                    title = "Solar Grid Surplus",
                    message = "Generating ${reading.solarPvPowerKw} kW PV solar. Net export to grid enabled ($${String.format("%.3f", reading.currentRateUsd)}/kWh credit).",
                    severity = "INFO"
                )
            )
        }
    }

    suspend fun createBlockchainTrade(
        sender: String,
        receiver: String,
        energyKwh: Double,
        pricePerKwh: Double,
        previousHash: String = "000000000000000000000"
    ): TransactionEntity {
        val totalUsd = Math.round(energyKwh * pricePerKwh * 100) / 100.0
        val blockNum = System.currentTimeMillis() / 10000
        val timestamp = System.currentTimeMillis()

        val rawData = "$sender->$receiver:$energyKwh kWh@$$totalUsd|$timestamp|$previousHash"
        val txHash = computeSha256(rawData)

        val tx = TransactionEntity(
            txHash = txHash,
            previousHash = previousHash,
            timestamp = timestamp,
            sender = sender,
            receiver = receiver,
            energyKwh = energyKwh,
            amountUsd = totalUsd,
            blockNumber = blockNum,
            status = "VERIFIED"
        )
        transactionDao.insertTransaction(tx)
        return tx
    }

    suspend fun acknowledgeAlert(alertId: Long) {
        alertDao.acknowledgeAlert(alertId)
    }

    fun getHourly24Forecasts(): List<HourlyForecast> {
        val list = mutableListOf<HourlyForecast>()
        for (h in 0 until 24) {
            val demand = when (h) {
                in 17..21 -> 6.8 + Math.sin(h.toDouble()) * 0.8
                in 7..10 -> 4.5 + Math.cos(h.toDouble()) * 0.5
                in 11..16 -> 3.2
                else -> 1.8 + Random.nextDouble(0.2, 0.5)
            }
            val rate = when (h) {
                in 16..20 -> 0.38
                in 7..15 -> 0.22
                else -> 0.12
            }
            val solar = if (h in 6..18) {
                val peak = 1.0 - Math.abs(12 - h) / 6.0
                (peak * 5.0).coerceAtLeast(0.0)
            } else 0.0

            val tag = when {
                h in 17..20 -> "PEAK"
                solar > demand -> "SURPLUS"
                h in 0..6 -> "OFF_PEAK"
                else -> "NORMAL"
            }

            list.add(
                HourlyForecast(
                    hourOfDay = h,
                    predictedDemandKw = Math.round(demand * 10) / 10.0,
                    predictedRateUsd = rate,
                    solarPvKw = Math.round(solar * 10) / 10.0,
                    clusterTag = tag
                )
            )
        }
        return list
    }

    fun getApplianceSchedules(): List<ApplianceSchedule> {
        return listOf(
            ApplianceSchedule("1", "Tesla / EV Charger", 7.2, 2, 4.85, true),
            ApplianceSchedule("2", "Heat Pump HVAC", 3.5, 14, 2.10, true),
            ApplianceSchedule("3", "Smart Dishwasher", 1.8, 1, 0.95, false),
            ApplianceSchedule("4", "Home Battery Discharge", -3.0, 18, 3.40, true)
        )
    }

    fun getKMeansClusters(): List<ClusterResult> {
        return listOf(
            ClusterResult(1, "Cluster Alpha: Evening Peak", "PEAK", 7.2, "Discharge battery or pause heavy EV charging."),
            ClusterResult(2, "Cluster Beta: Solar PV Surge", "SURPLUS", 1.8, "Run heat pump & charge storage battery."),
            ClusterResult(3, "Cluster Gamma: Night Base Load", "OFF_PEAK", 1.2, "Ideal window for high-power appliances.")
        )
    }

    fun getSystemHealth(): SystemHealth {
        return SystemHealth()
    }

    private fun computeSha256(input: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val hashBytes = digest.digest(input.toByteArray(Charsets.UTF_8))
        return hashBytes.joinToString("") { "%02x".format(it) }
    }
}
