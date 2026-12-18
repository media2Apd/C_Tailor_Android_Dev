package com.cuso.tailor.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.cuso.tailor.database.entities.ScannedWorkerEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ScannedWorkerDao {

    // Fixed primary key (id = 1) ensures scanning a new barcode replaces the previous worker QR token
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWorker(worker: ScannedWorkerEntity)

    @Query("SELECT * FROM scanned_worker WHERE id = 1 LIMIT 1")
    suspend fun getSavedWorker(): ScannedWorkerEntity?

    @Query("SELECT * FROM scanned_worker WHERE id = 1 LIMIT 1")
    fun observeSavedWorker(): Flow<ScannedWorkerEntity?>

    @Query("DELETE FROM scanned_worker")
    suspend fun clearSavedWorker()
}