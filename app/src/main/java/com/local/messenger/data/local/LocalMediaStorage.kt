package com.local.messenger.data.local

import android.content.ActivityNotFoundException
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.provider.OpenableColumns
import androidx.core.content.FileProvider
import com.local.messenger.domain.model.Attachment
import com.local.messenger.domain.model.AttachmentType
import com.local.messenger.domain.model.TransferStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

/**
 * Безопасное локальное хранилище фото, видео и документов приложения LOCAL.
 * Все операции ввода-вывода выполняются на Dispatchers.IO с обработкой ошибок.
 */
data class StorageUsage(
    val mediaBytes: Long = 0L,
    val cacheBytes: Long = 0L,
    val filesCount: Int = 0,
)

class LocalMediaStorage(private val context: Context) {

    private val mediaDir: File
        get() = File(context.filesDir, "local_media").apply { mkdirs() }

    private val thumbsDir: File
        get() = File(context.cacheDir, "thumbs").apply { mkdirs() }

    private val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())

    suspend fun importUri(
        uri: Uri,
        forcedType: AttachmentType? = null,
        chatId: String = "",
        senderId: String = "me",
        senderName: String = "Вы",
        compressPhotos: Boolean = true,
    ): Attachment? = withContext(Dispatchers.IO) {
        runCatching {
            val resolver = context.contentResolver
            val queriedMeta = queryMetadata(uri)
            val mimeType = resolver.getType(uri) ?: guessMimeType(queriedMeta.first, forcedType)
            val type = forcedType ?: detectType(mimeType, queriedMeta.first)
            val rawName = queriedMeta.first.ifBlank { defaultFileName(type) }
            val safeName = sanitizeFileName(rawName)
            val uniqueFile = File(mediaDir, "${UUID.randomUUID()}_$safeName")

            resolver.openInputStream(uri)?.use { input ->
                FileOutputStream(uniqueFile).use { output ->
                    input.copyTo(output, bufferSize = 16 * 1024)
                }
            } ?: return@withContext null

            val fileSize = uniqueFile.length().takeIf { it > 0L } ?: queriedMeta.second
            var width: Int? = null
            var height: Int? = null
            var durationMs: Long? = null
            var thumbUri: String? = null

            when (type) {
                AttachmentType.IMAGE -> {
                    if (compressPhotos) {
                        runCatching {
                            val resized = decodeSampledBitmapFromFile(uniqueFile, maxDimensionPx = 1600)
                            if (resized != null) {
                                FileOutputStream(uniqueFile).use { out ->
                                    resized.compress(Bitmap.CompressFormat.JPEG, 82, out)
                                }
                                resized.recycle()
                            }
                        }
                    }
                    val bounds = readImageBounds(uniqueFile)
                    width = bounds?.first
                    height = bounds?.second
                    val thumbFile = createImageThumbnail(uniqueFile)
                    thumbUri = thumbFile?.let { Uri.fromFile(it).toString() }
                }

                AttachmentType.VIDEO -> {
                    val videoMeta = extractVideoMetaAndThumb(uniqueFile)
                    durationMs = videoMeta.durationMs
                    width = videoMeta.width
                    height = videoMeta.height
                    thumbUri = videoMeta.thumbFile?.let { Uri.fromFile(it).toString() }
                }

                AttachmentType.DOCUMENT -> Unit
            }

            Attachment(
                id = "att_${UUID.randomUUID()}",
                type = type,
                name = rawName,
                uriString = Uri.fromFile(uniqueFile).toString(),
                mimeType = mimeType,
                sizeBytes = fileSize,
                width = width,
                height = height,
                durationMs = durationMs,
                thumbnailUri = thumbUri,
                transferStatus = TransferStatus.QUEUED,
                progressPercent = 0,
                isIncoming = false,
                senderId = senderId,
                senderName = senderName,
                chatId = chatId,
                createdAtLabel = timeFormat.format(Date()),
                isDemo = false,
            )
        }.getOrNull()
    }

    fun createIncomingTempFile(originalName: String): File {
        val safeName = sanitizeFileName(originalName)
        return File(mediaDir, "${UUID.randomUUID()}_$safeName")
    }

    fun resolveLocalFileByUri(uriString: String?): File? {
        if (uriString.isNullOrBlank()) return null
        return runCatching { resolveLocalFile(Uri.parse(uriString)) }.getOrNull()
    }

    suspend fun finalizeIncomingFile(
        file: File,
        attachmentId: String,
        type: AttachmentType,
        originalName: String,
        mimeType: String,
        width: Int? = null,
        height: Int? = null,
        durationMs: Long? = null,
        senderId: String,
        senderName: String,
        chatId: String,
    ): Attachment = withContext(Dispatchers.IO) {
        var resolvedWidth = width
        var resolvedHeight = height
        var resolvedDuration = durationMs
        var thumbUri: String? = null

        runCatching {
            when (type) {
                AttachmentType.IMAGE -> {
                    if (resolvedWidth == null || resolvedHeight == null) {
                        val bounds = readImageBounds(file)
                        resolvedWidth = bounds?.first
                        resolvedHeight = bounds?.second
                    }
                    thumbUri = createImageThumbnail(file)?.let { Uri.fromFile(it).toString() }
                }

                AttachmentType.VIDEO -> {
                    val videoMeta = extractVideoMetaAndThumb(file)
                    if (resolvedDuration == null) resolvedDuration = videoMeta.durationMs
                    if (resolvedWidth == null) resolvedWidth = videoMeta.width
                    if (resolvedHeight == null) resolvedHeight = videoMeta.height
                    thumbUri = videoMeta.thumbFile?.let { Uri.fromFile(it).toString() }
                }

                AttachmentType.DOCUMENT -> Unit
            }
        }

        Attachment(
            id = attachmentId,
            type = type,
            name = originalName,
            uriString = Uri.fromFile(file).toString(),
            mimeType = mimeType.ifBlank { guessMimeType(originalName, type) },
            sizeBytes = file.length(),
            width = resolvedWidth,
            height = resolvedHeight,
            durationMs = resolvedDuration,
            thumbnailUri = thumbUri,
            transferStatus = TransferStatus.COMPLETED,
            progressPercent = 100,
            isIncoming = true,
            senderId = senderId,
            senderName = senderName,
            chatId = chatId,
            createdAtLabel = timeFormat.format(Date()),
            isDemo = false,
        )
    }

    suspend fun loadBitmap(uriString: String?, maxDimensionPx: Int = 720): Bitmap? =
        withContext(Dispatchers.IO) {
            if (uriString.isNullOrBlank()) return@withContext null
            runCatching {
                val uri = Uri.parse(uriString)
                val file = resolveLocalFile(uri)
                if (file != null && file.exists()) {
                    decodeSampledBitmapFromFile(file, maxDimensionPx)
                } else {
                    context.contentResolver.openInputStream(uri)?.use { stream ->
                        BitmapFactory.decodeStream(stream)
                    }
                }
            }.getOrNull()
        }

    fun openAttachmentExternally(attachment: Attachment): Result<Unit> {
        if (attachment.isDemo || attachment.uriString.isBlank()) {
            return Result.failure(IllegalStateException("demo_no_file"))
        }
        return runCatching {
            val file = resolveLocalFile(Uri.parse(attachment.uriString))
                ?: throw IllegalStateException("missing_file")
            if (!file.exists()) throw IllegalStateException("missing_file")

            val contentUri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file,
            )
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(contentUri, attachment.mimeType.ifBlank { "*/*" })
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }.recoverCatching { err ->
            if (err is ActivityNotFoundException) throw err
            throw err
        }
    }

    suspend fun exportToUri(attachment: Attachment, destination: Uri): Result<Unit> =
        withContext(Dispatchers.IO) {
            if (attachment.isDemo || attachment.uriString.isBlank()) {
                return@withContext Result.failure(IllegalStateException("demo_no_file"))
            }
            runCatching {
                val sourceFile = resolveLocalFile(Uri.parse(attachment.uriString))
                    ?: throw IllegalStateException("missing_file")
                context.contentResolver.openOutputStream(destination)?.use { output ->
                    sourceFile.inputStream().use { input ->
                        input.copyTo(output, bufferSize = 16 * 1024)
                    }
                } ?: throw IllegalStateException("cannot_open_dest")
                Unit
            }
        }

    suspend fun exportMediaToGallery(attachment: Attachment): Result<Unit> =
        withContext(Dispatchers.IO) {
            if (attachment.isDemo || attachment.uriString.isBlank()) {
                return@withContext Result.failure(IllegalStateException("demo_no_file"))
            }
            runCatching {
                val sourceFile = resolveLocalFile(Uri.parse(attachment.uriString))
                    ?: throw IllegalStateException("missing_file")
                val collection = if (attachment.type == AttachmentType.VIDEO) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        MediaStore.Video.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
                    } else {
                        MediaStore.Video.Media.EXTERNAL_CONTENT_URI
                    }
                } else {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
                    } else {
                        MediaStore.Images.Media.EXTERNAL_CONTENT_URI
                    }
                }
                val relativePath = if (attachment.type == AttachmentType.VIDEO) {
                    Environment.DIRECTORY_MOVIES + "/NearLink"
                } else {
                    Environment.DIRECTORY_PICTURES + "/NearLink"
                }
                val values = ContentValues().apply {
                    put(MediaStore.MediaColumns.DISPLAY_NAME, attachment.name)
                    put(MediaStore.MediaColumns.MIME_TYPE, attachment.mimeType)
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        put(MediaStore.MediaColumns.RELATIVE_PATH, relativePath)
                    }
                }
                val inserted = context.contentResolver.insert(collection, values)
                    ?: throw IllegalStateException("mediastore_insert_failed")
                context.contentResolver.openOutputStream(inserted)?.use { out ->
                    sourceFile.inputStream().use { input ->
                        input.copyTo(out, bufferSize = 16 * 1024)
                    }
                } ?: throw IllegalStateException("mediastore_stream_failed")
                Unit
            }
        }

    private fun resolveLocalFile(uri: Uri): File? {
        return when (uri.scheme) {
            "file" -> uri.path?.let { File(it) }
            null -> File(uri.toString())
            else -> null
        }
    }

    private fun queryMetadata(uri: Uri): Pair<String, Long> {
        var name = ""
        var size = 0L
        runCatching {
            context.contentResolver.query(
                uri,
                arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE),
                null,
                null,
                null,
            )?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
                    if (nameIdx >= 0) name = cursor.getString(nameIdx).orEmpty()
                    if (sizeIdx >= 0 && !cursor.isNull(sizeIdx)) size = cursor.getLong(sizeIdx)
                }
            }
        }
        return name to size
    }

    private fun readImageBounds(file: File): Pair<Int, Int>? {
        return runCatching {
            val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(file.absolutePath, opts)
            if (opts.outWidth > 0 && opts.outHeight > 0) opts.outWidth to opts.outHeight else null
        }.getOrNull()
    }

    private fun createImageThumbnail(file: File): File? {
        return runCatching {
            val bmp = decodeSampledBitmapFromFile(file, maxDimensionPx = 480) ?: return null
            val outFile = File(thumbsDir, "thumb_${file.nameWithoutExtension}.jpg")
            FileOutputStream(outFile).use { stream ->
                bmp.compress(Bitmap.CompressFormat.JPEG, 82, stream)
            }
            bmp.recycle()
            outFile
        }.getOrNull()
    }

    private data class VideoMetaResult(
        val durationMs: Long?,
        val width: Int?,
        val height: Int?,
        val thumbFile: File?,
    )

    private fun extractVideoMetaAndThumb(file: File): VideoMetaResult {
        val retriever = MediaMetadataRetriever()
        return try {
            retriever.setDataSource(file.absolutePath)
            val dur = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull()
            val w = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH)?.toIntOrNull()
            val h = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT)?.toIntOrNull()
            val frame = retriever.getFrameAtTime(0L, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
            val thumbFile = frame?.let { bmp ->
                runCatching {
                    val out = File(thumbsDir, "vthumb_${file.nameWithoutExtension}.jpg")
                    FileOutputStream(out).use { stream ->
                        bmp.compress(Bitmap.CompressFormat.JPEG, 80, stream)
                    }
                    bmp.recycle()
                    out
                }.getOrNull()
            }
            VideoMetaResult(dur, w, h, thumbFile)
        } catch (_: Throwable) {
            VideoMetaResult(null, null, null, null)
        } finally {
            runCatching { retriever.release() }
        }
    }

    private fun decodeSampledBitmapFromFile(file: File, maxDimensionPx: Int): Bitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(file.absolutePath, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

        var inSampleSize = 1
        while (bounds.outWidth / inSampleSize > maxDimensionPx ||
            bounds.outHeight / inSampleSize > maxDimensionPx
        ) {
            inSampleSize *= 2
        }

        val decodeOpts = BitmapFactory.Options().apply {
            this.inSampleSize = inSampleSize
        }
        return BitmapFactory.decodeFile(file.absolutePath, decodeOpts)
    }

    private fun detectType(mimeType: String, fileName: String): AttachmentType {
        return when {
            mimeType.startsWith("image/") -> AttachmentType.IMAGE
            mimeType.startsWith("video/") -> AttachmentType.VIDEO
            fileName.lowercase().endsWith(".jpg") || fileName.lowercase().endsWith(".png") ||
                fileName.lowercase().endsWith(".webp") -> AttachmentType.IMAGE
            fileName.lowercase().endsWith(".mp4") || fileName.lowercase().endsWith(".mkv") ||
                fileName.lowercase().endsWith(".mov") -> AttachmentType.VIDEO
            else -> AttachmentType.DOCUMENT
        }
    }

    private fun guessMimeType(name: String, forcedType: AttachmentType?): String {
        val ext = name.substringAfterLast('.', "").lowercase()
        return when (ext) {
            "jpg", "jpeg" -> "image/jpeg"
            "png" -> "image/png"
            "webp" -> "image/webp"
            "mp4" -> "video/mp4"
            "mkv" -> "video/x-matroska"
            "pdf" -> "application/pdf"
            "txt" -> "text/plain"
            "zip" -> "application/zip"
            "docx" -> "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
            "xlsx" -> "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
            "apk" -> "application/vnd.android.package-archive"
            else -> when (forcedType) {
                AttachmentType.IMAGE -> "image/*"
                AttachmentType.VIDEO -> "video/*"
                else -> "application/octet-stream"
            }
        }
    }

    private fun defaultFileName(type: AttachmentType): String {
        val stamp = System.currentTimeMillis()
        return when (type) {
            AttachmentType.IMAGE -> "photo_$stamp.jpg"
            AttachmentType.VIDEO -> "video_$stamp.mp4"
            AttachmentType.DOCUMENT -> "document_$stamp"
        }
    }

    private fun sanitizeFileName(raw: String): String {
        return raw.replace(Regex("[^a-zA-Z0-9а-яА-ЯёЁ._-]"), "_").take(80)
    }

    suspend fun getStorageUsage(): StorageUsage = withContext(Dispatchers.IO) {
        runCatching {
            val mediaFiles = mediaDir.listFiles().orEmpty().filter { it.isFile }
            val thumbFiles = thumbsDir.listFiles().orEmpty().filter { it.isFile }
            StorageUsage(
                mediaBytes = mediaFiles.sumOf { it.length() },
                cacheBytes = thumbFiles.sumOf { it.length() },
                filesCount = mediaFiles.size,
            )
        }.getOrDefault(StorageUsage())
    }

    suspend fun clearThumbCache(): Long = withContext(Dispatchers.IO) {
        runCatching {
            val files = thumbsDir.listFiles().orEmpty()
            var freed = 0L
            files.forEach { file ->
                if (file.isFile) {
                    val len = file.length()
                    if (file.delete()) freed += len
                }
            }
            freed
        }.getOrDefault(0L)
    }

    companion object {
        fun formatSize(sizeBytes: Long): String {
            if (sizeBytes < 1024L) return "$sizeBytes Б"
            val kb = sizeBytes / 1024.0
            if (kb < 1024.0) return String.format(Locale.getDefault(), "%.1f КБ", kb)
            val mb = kb / 1024.0
            if (mb < 1024.0) return String.format(Locale.getDefault(), "%.1f МБ", mb)
            val gb = mb / 1024.0
            return String.format(Locale.getDefault(), "%.2f ГБ", gb)
        }

        fun formatDuration(durationMs: Long?): String {
            if (durationMs == null || durationMs <= 0L) return "0:00"
            val totalSec = durationMs / 1000L
            val min = totalSec / 60L
            val sec = totalSec % 60L
            return String.format(Locale.getDefault(), "%d:%02d", min, sec)
        }

        fun shortPreviewLabel(attachment: Attachment): String {
            return when (attachment.type) {
                AttachmentType.IMAGE -> "Фото"
                AttachmentType.VIDEO -> "Видео"
                AttachmentType.DOCUMENT -> attachment.name.ifBlank { "Документ" }
            }
        }
    }
}
