package com.cuso.tailor.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "packed_barcode")
data class PackedBarcodeEntity(
    @PrimaryKey
    val id: Int = 1,
    val packedBarcodeId: String = ""
)