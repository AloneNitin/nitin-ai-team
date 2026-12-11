package com.scanpro.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "scans")
data class ScanEntity(
 @PrimaryKey(autoGenerate = true) val id: Long = 0,
 val title: String,
 val filePath: String,
 val pageCount: Int = 1,
 val sizeBytes: Long = 0,
 val createdAt: Long = System.currentTimeMillis()
)
