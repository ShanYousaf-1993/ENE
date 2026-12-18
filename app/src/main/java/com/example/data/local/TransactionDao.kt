package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionDao {

    @Query("SELECT * FROM transactions ORDER BY timestampMillis DESC")
    fun observeAll(): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transactions WHERE isSynced = 0 ORDER BY timestampMillis ASC")
    suspend fun getUnsynced(): List<TransactionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: TransactionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(entities: List<TransactionEntity>)

    @Query("UPDATE transactions SET isSynced = 1 WHERE id = :id")
    suspend fun markSynced(id: String)

    @Query("SELECT * FROM transactions ORDER BY timestampMillis DESC")
    suspend fun getAllOnce(): List<TransactionEntity>

    @Query("UPDATE transactions SET status = :status, isSynced = 1 WHERE id = :id")
    suspend fun updateStatus(id: String, status: String)

    @Query("DELETE FROM transactions WHERE isSynced = 1")
    suspend fun clearSyncedCache()

    @Transaction
    suspend fun replaceSyncedCache(remoteRecords: List<TransactionEntity>) {
        clearSyncedCache()
        upsertAll(remoteRecords)
    }
}
