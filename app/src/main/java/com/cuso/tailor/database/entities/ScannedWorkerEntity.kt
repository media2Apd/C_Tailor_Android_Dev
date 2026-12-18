package com.cuso.tailor.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "scanned_worker")
data class ScannedWorkerEntity(
    @PrimaryKey
    val id: Int = 1,
    val workerId: String = "",
    val fullName: String = "",
    val role: String = "",
    val mobileNumber: String = "",
    val memberId: String = "",
    val employeeCode: String = "",
    val department: String = "",
    val workerQrToken: String = ""
)