package com.aichat.app.data.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.aichat.app.data.database.entity.GeneratedImage
import kotlinx.coroutines.flow.Flow

@Dao
interface GeneratedImageDao {
    @Query("SELECT * FROM images ORDER BY timestamp DESC")
    fun getAllImages(): Flow<List<GeneratedImage>>

    @Insert
    suspend fun insertImage(image: GeneratedImage)

    @Query("DELETE FROM images")
    suspend fun clearAllImages()
}
