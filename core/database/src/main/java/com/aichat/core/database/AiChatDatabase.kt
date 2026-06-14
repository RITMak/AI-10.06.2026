package com.aichat.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.aichat.core.database.dao.ChatDao
import com.aichat.core.database.dao.MessageDao
import com.aichat.core.database.dao.ModelDao
import com.aichat.core.database.entity.ChatEntity
import com.aichat.core.database.entity.MessageEntity
import com.aichat.core.database.entity.ModelEntity

@Database(
    entities = [
        ChatEntity::class,
        MessageEntity::class,
        ModelEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AiChatDatabase : RoomDatabase() {
    abstract fun chatDao(): ChatDao
    abstract fun messageDao(): MessageDao
    abstract fun modelDao(): ModelDao
}