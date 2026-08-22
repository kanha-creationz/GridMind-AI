package com.example.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface EnergyDao {
    @Query("SELECT * FROM energy_readings ORDER BY timestamp DESC LIMIT 100")
    fun getRecentReadings(): Flow<List<EnergyReadingEntity>>

    @Query("SELECT * FROM energy_readings ORDER BY timestamp DESC LIMIT 1")
    fun getLatestReading(): Flow<EnergyReadingEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReading(reading: EnergyReadingEntity)

    @Query("DELETE FROM energy_readings")
    suspend fun clearReadings()
}

@Dao
interface AlertDao {
    @Query("SELECT * FROM alerts ORDER BY timestamp DESC")
    fun getAllAlerts(): Flow<List<AlertEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAlert(alert: AlertEntity)

    @Query("UPDATE alerts SET isAcknowledged = 1 WHERE id = :alertId")
    suspend fun acknowledgeAlert(alertId: Long)

    @Query("DELETE FROM alerts")
    suspend fun clearAlerts()
}

@Dao
interface TransactionDao {
    @Query("SELECT * FROM transactions ORDER BY timestamp DESC")
    fun getAllTransactions(): Flow<List<TransactionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: TransactionEntity)

    @Query("SELECT * FROM transactions WHERE txHash = :hash LIMIT 1")
    suspend fun getTransactionByHash(hash: String): TransactionEntity?
}

@Dao
interface AiChatDao {
    @Query("SELECT * FROM ai_chat ORDER BY timestamp ASC")
    fun getAllChatHistory(): Flow<List<AiChatEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: AiChatEntity)

    @Query("DELETE FROM ai_chat")
    suspend fun clearHistory()
}
