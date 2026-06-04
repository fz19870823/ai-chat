package com.aichat.app.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.aichat.app.data.database.dao.ChatMessageDao
import com.aichat.app.data.database.dao.GeneratedImageDao
import com.aichat.app.data.database.entity.ChatMessage
import com.aichat.app.data.database.entity.GeneratedImage

@Database(
    entities = [ChatMessage::class, GeneratedImage::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun chatMessageDao(): ChatMessageDao
    abstract fun generatedImageDao(): GeneratedImageDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "ai_chat_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
