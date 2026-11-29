package com.example.data

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.util.UUID
import kotlin.math.min

object ImageProcessor {
    private const val TARGET_SIZE_PX = 600
    private const val JPEG_QUALITY = 70
    private const val EXPENSES_DIR_NAME = "expenses"

    private fun getExpensesDir(context: Context): File {
        val dir = File(context.filesDir, EXPENSES_DIR_NAME)
        if (!dir.exists()) {
            dir.mkdirs()
        }
        return dir
    }

    fun createTempCaptureFile(context: Context): File {
        val tempDir = File(context.cacheDir, "camera_temp")
        if (!tempDir.exists()) {
            tempDir.mkdirs()
        }
        return File(tempDir, "raw_${UUID.randomUUID()}.jpg")
    }

    suspend fun compressUriToSquareJpeg(context: Context, uri: Uri): String? =
        withContext(Dispatchers.IO) {
            try {
                val rotationDegrees = context.contentResolver.openInputStream(uri)?.use { stream ->
                    readExifRotation(stream)
                } ?: 0f

                val boundsOptions = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    BitmapFactory.decodeStream(stream, null, boundsOptions)
                }

                val decodeOptions = BitmapFactory.Options().apply {
                    inSampleSize = calculateInSampleSize(
                        boundsOptions.outWidth,
                        boundsOptions.outHeight,
                        TARGET_SIZE_PX * 2
                    )
                }

                val decoded = context.contentResolver.openInputStream(uri)?.use { stream ->
                    BitmapFactory.decodeStream(stream, null, decodeOptions)
                } ?: return@withContext null

                saveCenterCroppedSquare(
                    context = context,
                    source = decoded,
                    rotationDegrees = rotationDegrees,
                    mirrorHorizontally = false,
                    fileName = "exp_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}.jpg"
                )
            } catch (_: Exception) {
                null
            }
        }

    suspend fun compressFileToSquareJpeg(
        context: Context,
        sourceFile: File,
        mirrorHorizontally: Boolean,
        cropZoomFactor: Float = 1f
    ): String? = withContext(Dispatchers.IO) {
        try {
            if (!sourceFile.exists()) return@withContext null
            val exif = ExifInterface(sourceFile.absolutePath)
            val rotationDegrees = exifOrientationToDegrees(
                exif.getAttributeInt(
                    ExifInterface.TAG_ORIENTATION,
                    ExifInterface.ORIENTATION_NORMAL
                )
            )

            val boundsOptions = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(sourceFile.absolutePath, boundsOptions)

            val decodeOptions = BitmapFactory.Options().apply {
                inSampleSize = calculateInSampleSize(
                    boundsOptions.outWidth,
                    boundsOptions.outHeight,
                    (TARGET_SIZE_PX * 2 * cropZoomFactor.coerceAtLeast(1f)).toInt()
                )
            }

            val decoded = BitmapFactory.decodeFile(sourceFile.absolutePath, decodeOptions)
                ?: return@withContext null

            val savedPath = saveCenterCroppedSquare(
                context = context,
                source = decoded,
                rotationDegrees = rotationDegrees,
                mirrorHorizontally = mirrorHorizontally,
                fileName = "exp_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}.jpg",
                cropZoomFactor = cropZoomFactor
            )
            sourceFile.delete()
            savedPath
        } catch (_: Exception) {
            sourceFile.delete()
            null
        }
    }

    fun deleteImageFile(path: String) {
        try {
            val file = File(path)
            if (file.exists()) {
                file.delete()
            }
        } catch (_: Exception) {
            // Ignore cleanup failure
        }
    }

    suspend fun deleteLegacySampleImages(context: Context) = withContext(Dispatchers.IO) {
        try {
            getExpensesDir(context).listFiles()?.forEach { file ->
                if (file.name.startsWith("sample_") && file.name.endsWith(".jpg")) {
                    file.delete()
                }
            }
        } catch (_: Exception) {
            // Ignore cleanup failure
        }
    }

    suspend fun clearAllExpenseImages(context: Context) = withContext(Dispatchers.IO) {
        try {
            getExpensesDir(context).listFiles()?.forEach { it.delete() }
        } catch (_: Exception) {
            // Ignore cleanup failure
        }
    }

    suspend fun saveExpensePhotoToGallery(
        context: Context,
        imagePath: String
    ): Boolean = withContext(Dispatchers.IO) {
        val sourceFile = File(imagePath)
        if (!sourceFile.exists() || !sourceFile.canRead()) return@withContext false

        val resolver = context.contentResolver
        val fileName = "SnapSpend_${System.currentTimeMillis()}.jpg"
        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
            put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                put(
                    MediaStore.Images.Media.RELATIVE_PATH,
                    "${Environment.DIRECTORY_PICTURES}/SnapSpend"
                )
                put(MediaStore.Images.Media.IS_PENDING, 1)
            }
        }

        var insertedUri: Uri? = null
        try {
            insertedUri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                ?: return@withContext false

            val copied = resolver.openOutputStream(insertedUri)?.use { output ->
                FileInputStream(sourceFile).use { input ->
                    input.copyTo(output)
                }
                true
            } ?: false

            if (!copied) {
                resolver.delete(insertedUri, null, null)
                return@withContext false
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val publishValues = ContentValues().apply {
                    put(MediaStore.Images.Media.IS_PENDING, 0)
                }
                resolver.update(insertedUri, publishValues, null, null)
            }
            true
        } catch (_: Exception) {
            insertedUri?.let { uri ->
                try {
                    resolver.delete(uri, null, null)
                } catch (_: Exception) {
                    // Ignore rollback cleanup failure
                }
            }
            false
        }
    }

    private fun saveCenterCroppedSquare(
        context: Context,
        source: Bitmap,
        rotationDegrees: Float,
        mirrorHorizontally: Boolean,
        fileName: String,
        cropZoomFactor: Float = 1f
    ): String {
        val oriented = if (rotationDegrees != 0f || mirrorHorizontally) {
            val matrix = Matrix().apply {
                if (rotationDegrees != 0f) postRotate(rotationDegrees)
                if (mirrorHorizontally) postScale(-1f, 1f)
            }
            val transformed = Bitmap.createBitmap(
                source, 0, 0, source.width, source.height, matrix, true
            )
            if (transformed !== source) source.recycle()
            transformed
        } else {
            source
        }

        val baseSide = min(oriented.width, oriented.height)
        val effectiveZoom = cropZoomFactor.coerceAtLeast(1f)
        val zoomedSide = (baseSide / effectiveZoom).toInt().coerceAtLeast(1)
        val xOffset = ((oriented.width - zoomedSide) / 2).coerceAtLeast(0)
        val yOffset = ((oriented.height - zoomedSide) / 2).coerceAtLeast(0)
        val square = Bitmap.createBitmap(oriented, xOffset, yOffset, zoomedSide, zoomedSide)
        if (square !== oriented) oriented.recycle()

        val scaled = if (zoomedSide != TARGET_SIZE_PX) {
            val resized = Bitmap.createScaledBitmap(square, TARGET_SIZE_PX, TARGET_SIZE_PX, true)
            if (resized !== square) square.recycle()
            resized
        } else {
            square
        }

        val outputFile = File(getExpensesDir(context), fileName)
        FileOutputStream(outputFile).use { out ->
            scaled.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, out)
        }
        scaled.recycle()
        return outputFile.absolutePath
    }

    private fun readExifRotation(stream: java.io.InputStream): Float {
        return try {
            val exif = ExifInterface(stream)
            exifOrientationToDegrees(
                exif.getAttributeInt(
                    ExifInterface.TAG_ORIENTATION,
                    ExifInterface.ORIENTATION_NORMAL
                )
            )
        } catch (_: Exception) {
            0f
        }
    }

    private fun exifOrientationToDegrees(orientation: Int): Float = when (orientation) {
        ExifInterface.ORIENTATION_ROTATE_90 -> 90f
        ExifInterface.ORIENTATION_ROTATE_180 -> 180f
        ExifInterface.ORIENTATION_ROTATE_270 -> 270f
        else -> 0f
    }

    private fun calculateInSampleSize(width: Int, height: Int, reqSize: Int): Int {
        var inSampleSize = 1
        if (width > reqSize || height > reqSize) {
            val halfWidth = width / 2
            val halfHeight = height / 2
            while ((halfWidth / inSampleSize) >= reqSize && (halfHeight / inSampleSize) >= reqSize) {
                inSampleSize *= 2
            }
        }
        return inSampleSize.coerceAtLeast(1)
    }
}
