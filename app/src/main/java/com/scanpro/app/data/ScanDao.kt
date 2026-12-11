package com.scanpro.app.data
import androidx.room.*
import kotlinx.coroutines.flow.Flow
@Dao interface ScanDao { @Query("SELECT * FROM scans ORDER BY createdAt DESC") fun observeAll():Flow<List<ScanEntity>>; @Insert suspend fun insert(item:ScanEntity):Long; @Query("DELETE FROM scans WHERE id=:id") suspend fun delete(id:Long); @Query("UPDATE scans SET title=:name WHERE id=:id") suspend fun rename(id:Long,name:String) }