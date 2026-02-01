package com.infix.relearnservice

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.core.net.toUri
import androidx.work.workDataOf
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File

class CompressPhotoWorker(
    private val context: Context,
    private val params: WorkerParameters
) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        return withContext(Dispatchers.IO) {
            val uriSrc =
                params.inputData.getString(URI_SOURCE_IMAGE) ?: return@withContext Result.failure()
            val outputByteArray =
                context.contentResolver.openInputStream(uriSrc.toUri())?.use { //use and close
                    it.readBytes()
                } ?: return@withContext Result.retry()

            val bitmap = BitmapFactory.decodeByteArray(outputByteArray, 0, outputByteArray.size)
            //compress
            val sizeThreshold = params.inputData.getLong(SIZE_COMPRESS_THRESHOLD, 1024 * 20)
            var byteArrayCompressed: ByteArray
            var quality = 100
            do {
                val outputStreamByteArray = ByteArrayOutputStream()
                outputStreamByteArray.use { os ->
                    bitmap.compress(Bitmap.CompressFormat.JPEG, quality, os)
                    byteArrayCompressed = os.toByteArray()
                    Log.d("SVU", "compress with quality: ${quality}")
                    quality -= 10
                }
            } while (quality > 10 && byteArrayCompressed.size > sizeThreshold)

            //cache bytes compress into cache dir of app
            val file = File(context.cacheDir, "compressed_${params.id}.jpg")
            file.writeBytes(byteArrayCompressed)

            bitmap.recycle()
            return@withContext Result.success(
                workDataOf(
                    PATH_DEST_IMAGE_COMPRESSED to file.absolutePath
                )
            )
        }
    }

    companion object {
        const val URI_SOURCE_IMAGE = "URI_SOURCE_IMAGE"
        const val SIZE_COMPRESS_THRESHOLD = "SIZE_COMPRESS_THRESHOLD"
        const val PATH_DEST_IMAGE_COMPRESSED = "PATH_DEST_IMAGE_COMPRESSED"
    }
}