package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.db.AlertEntity
import com.example.data.db.EnergyReadingEntity
import com.example.data.db.TransactionEntity
import com.example.data.model.ApplianceSchedule
import com.example.data.model.ClusterResult
import com.example.data.model.HourlyForecast
import com.example.data.model.SystemHealth
import com.example.data.model.UserProfile
import com.example.data.model.UserRole
import com.example.data.repository.EnergyRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class EnergyViewModel(
    private val repository: EnergyRepository
) : ViewModel() {

    val latestReading: StateFlow<EnergyReadingEntity?> = repository.latestReading
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val recentReadings: StateFlow<List<EnergyReadingEntity>> = repository.recentReadings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val alerts: StateFlow<List<AlertEntity>> = repository.allAlerts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val transactions: StateFlow<List<TransactionEntity>> = repository.allTransactions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _hourlyForecasts = MutableStateFlow<List<HourlyForecast>>(emptyList())
    val hourlyForecasts: StateFlow<List<HourlyForecast>> = _hourlyForecasts.asStateFlow()

    private val _applianceSchedules = MutableStateFlow<List<ApplianceSchedule>>(emptyList())
    val applianceSchedules: StateFlow<List<ApplianceSchedule>> = _applianceSchedules.asStateFlow()

    private val _clusters = MutableStateFlow<List<ClusterResult>>(emptyList())
    val clusters: StateFlow<List<ClusterResult>> = _clusters.asStateFlow()

    private val _systemHealth = MutableStateFlow(SystemHealth())
    val systemHealth: StateFlow<SystemHealth> = _systemHealth.asStateFlow()

    private val _userProfile = MutableStateFlow(UserProfile())
    val userProfile: StateFlow<UserProfile> = _userProfile.asStateFlow()

    private val _isSimulatorRunning = MutableStateFlow(true)
    val isSimulatorRunning: StateFlow<Boolean> = _isSimulatorRunning.asStateFlow()

    private var telemetryJob: Job? = null

    init {
        loadStaticData()
        startTelemetryLoop()
    }

    private fun loadStaticData() {
        viewModelScope.launch {
            _hourlyForecasts.value = repository.getHourly24Forecasts()
            _applianceSchedules.value = repository.getApplianceSchedules()
            _clusters.value = repository.getKMeansClusters()
            _systemHealth.value = repository.getSystemHealth()
        }
    }

    fun startTelemetryLoop() {
        telemetryJob?.cancel()
        telemetryJob = viewModelScope.launch {
            while (true) {
                if (_isSimulatorRunning.value) {
                    repository.generateNewTelemetryPoint()
                }
                delay(3000) // update every 3s for live responsive smart meter feeling
            }
        }
    }

    fun toggleSimulator() {
        _isSimulatorRunning.value = !_isSimulatorRunning.value
    }

    fun addManualReading(powerKw: Double, voltage: Double, solarKw: Double) {
        viewModelScope.launch {
            val reading = EnergyReadingEntity(
                activePowerKw = powerKw,
                voltage = voltage,
                powerFactor = 0.98,
                solarPvPowerKw = solarKw,
                netDemandKw = powerKw - solarKw,
                currentRateUsd = 0.28,
                gridFrequencyHz = 60.0
            )
            repository.insertReading(reading)
        }
    }

    fun createP2PTrade(receiver: String, energyKwh: Double, pricePerKwh: Double) {
        viewModelScope.launch {
            val sender = _userProfile.value.userName
            val lastTx = transactions.value.firstOrNull()
            val prevHash = lastTx?.txHash ?: "00000000000000000000000000000000"
            repository.createBlockchainTrade(sender, receiver, energyKwh, pricePerKwh, prevHash)
        }
    }

    fun acknowledgeAlert(id: Long) {
        viewModelScope.launch {
            repository.acknowledgeAlert(id)
        }
    }

    fun updateUserRole(role: UserRole) {
        _userProfile.value = _userProfile.value.copy(role = role)
    }

    fun updateProfile(userName: String, backendUrl: String, maxPrice: Double) {
        _userProfile.value = _userProfile.value.copy(
            userName = userName,
            backendUrl = backendUrl,
            maxPriceThresholdUsd = maxPrice
        )
    }

    fun refreshDiagnostics() {
        viewModelScope.launch {
            val start = System.currentTimeMillis()
            delay(50) // simulate ping
            val latency = System.currentTimeMillis() - start
            _systemHealth.value = _systemHealth.value.copy(apiLatencyMs = latency)
        }
    }
}

class EnergyViewModelFactory(
    private val repository: EnergyRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(EnergyViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return EnergyViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
