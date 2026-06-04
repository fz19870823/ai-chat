package com.aichat.app.data.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "images")
data class GeneratedImage(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val prompt: String,
    val imageUri: String,
    val timestamp: Long = System.currentTimeMillis()
)
