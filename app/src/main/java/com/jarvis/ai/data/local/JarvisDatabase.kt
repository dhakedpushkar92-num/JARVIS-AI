package com.jarvis.ai.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.jarvis.ai.data.local.dao.MessageDao
import com.jarvis.ai.data.local.entity.MessageEntity

@Database(
    entities = [MessageEntity::class],
    version = 1,
    exportSchema = false
)
abstract class JarvisDatabase : RoomDatabase() {
    abstract fun messageDao(): MessageDao
}
