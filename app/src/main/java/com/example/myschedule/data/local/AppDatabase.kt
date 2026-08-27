package com.example.myschedule.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.myschedule.data.local.dao.EventDao
import com.example.myschedule.data.local.dao.TemplateDao
import com.example.myschedule.data.local.entity.EventEntity
import com.example.myschedule.data.local.entity.TemplateEntity

@Database(
    entities = [EventEntity::class, TemplateEntity::class],
    version = 4,
    exportSchema = false
)
@TypeConverters(RoomConverters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun eventDao(): EventDao
    abstract fun templateDao(): TemplateDao
}