package com.example.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "creations")
data class CreationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val prompt: String,
    val negativePrompt: String = "",
    val modelId: String,
    val modelName: String,
    val company: String,
    val mode: String, // "PHOTO" or "VIDEO"
    val aspectLabel: String,
    val styleId: String,
    val cameraMotionId: String = "zoom_in",
    val durationSec: Int = 5,
    val isOfflineRender: Boolean = false,
    val isFavorite: Boolean = false,
    val isSample: Boolean = false,
    val localImagePath: String = "",
    val remoteVideoUrl: String = "",
    val drawableResName: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
