package com.scanpro.app.data
import android.content.Context
import androidx.room.*
@Database(entities=[ScanEntity::class],version=1,exportSchema=false)
abstract class ScanDatabase:RoomDatabase(){abstract fun scanDao():ScanDao; companion object{@Volatile private var instance:ScanDatabase?=null;fun get(c:Context):ScanDatabase=instance?: synchronized(this){instance?:Room.databaseBuilder(c.applicationContext,ScanDatabase::class.java,"scanpro.db").build().also{instance=it}}}}