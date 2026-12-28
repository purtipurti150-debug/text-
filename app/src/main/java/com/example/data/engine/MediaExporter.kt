package com.example.data.engine

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

object MediaExporter {

    suspend fun saveCreationToPhotos(
        context: Context,
        localImagePath: String,
        drawableResName: String
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val bitmap: Bitmap? = when {
                localImagePath.isNotBlank() && File(localImagePath).exists() ->
                    BitmapFactory.decodeFile(localImagePath)
                drawableResName.isNotBlank() -> {
                    val resId = context.resources.getIdentifier(drawableResName, "drawable", context.packageName)
                    if (resId != 0) BitmapFactory.decodeResource(context.resources, resId) else null
                }
                else -> null
            }
            if (bitmap == null) return@withContext Result.failure(IllegalStateException("Image unavailable."))

            val fileName = "KalaStudio_${System.currentTimeMillis()}.png"
            val values = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
                put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/KalaStudio")
                    put(MediaStore.Images.Media.IS_PENDING, 1)
                }
            }
            val resolver = context.contentResolver
            val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                ?: return@withContext Result.failure(IllegalStateException("Could not create MediaStore entry."))

            resolver.openOutputStream(uri)?.use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 95, out)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                values.clear()
                values.put(MediaStore.Images.Media.IS_PENDING, 0)
                resolver.update(uri, values, null, null)
            }
            Result.success(fileName)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun shareCreation(
        context: Context,
        prompt: String,
        localImagePath: String,
        drawableResName: String
    ) = withContext(Dispatchers.IO) {
        val shareFile: File? = when {
            localImagePath.isNotBlank() && File(localImagePath).exists() -> File(localImagePath)
            drawableResName.isNotBlank() -> {
                val resId = context.resources.getIdentifier(drawableResName, "drawable", context.packageName)
                if (resId != 0) {
                    val bmp = BitmapFactory.decodeResource(context.resources, resId)
                    val dir = File(context.cacheDir, "shared").apply { mkdirs() }
                    File(dir, "$drawableResName.png").also { f ->
                        FileOutputStream(f).use { bmp.compress(Bitmap.CompressFormat.PNG, 92, it) }
                    }
                } else null
            }
            else -> null
        }

        val intent = Intent(Intent.ACTION_SEND).apply {
            if (shareFile != null) {
                val uri = FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    shareFile
                )
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            } else {
                type = "text/plain"
            }
            putExtra(Intent.EXTRA_TEXT, "$prompt\n— Made with Kala Studio")
        }
        val chooser = Intent.createChooser(intent, "Share creation").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        withContext(Dispatchers.Main) {
            context.startActivity(chooser)
        }
    }
}
