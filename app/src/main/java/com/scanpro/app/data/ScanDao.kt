package com.scanpro.app.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ScanDao {
 @Query("SELECT * FROM scans ORDER BY createdAt DESC") fun observeAll(): Flow<List<ScanEntity>>
 @Insert suspend fun insert(item: ScanEntity): Long
 @Query("DELETE FROM scans WHERE id = :id") suspend fun delete(id: Long)
 @Query("DELETE FROM scans WHERE id IN (:ids)") suspend fun deleteMany(ids: List<Long>)
 @Query("UPDATE scans SET title = :title, filePath = :filePath, sizeBytes = :sizeBytes WHERE id = :id") suspend fun renameAndMove(id: Long, title: String, filePath: String, sizeBytes: Long)
}
