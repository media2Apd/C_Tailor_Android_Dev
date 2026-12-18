package com.cuso.tailor.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.cuso.tailor.database.entities.PackedBarcodeEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PackedBarcodeDao {

    // Fixed primary key (id = 1) saves or replaces the packing barcode separately from worker barcode
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPackedBarcode(packedBarcode: PackedBarcodeEntity)

    @Query("SELECT * FROM packed_barcode WHERE id = 1 LIMIT 1")
    suspend fun getSavedPackedBarcode(): PackedBarcodeEntity?

    @Query("SELECT * FROM packed_barcode WHERE id = 1 LIMIT 1")
    fun observeSavedPackedBarcode(): Flow<PackedBarcodeEntity?>

    @Query("DELETE FROM packed_barcode")
    suspend fun clearPackedBarcode()
}