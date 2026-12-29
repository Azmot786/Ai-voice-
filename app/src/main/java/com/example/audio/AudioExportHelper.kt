package com.example.audio

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import com.example.R
import com.example.data.VoiceClip
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

object AudioExportHelper {

    fun shareClip(context: Context, clip: VoiceClip): Boolean {
        val file = File(clip.filePath)
        if (!file.exists()) return false

        val uri = runCatching {
            FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file,
            )
        }.getOrNull() ?: return false

        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "audio/wav"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, clip.title)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(
            shareIntent,
            context.getString(R.string.share_audio_title),
        )
        return runCatching {
            context.startActivity(chooser)
            true
        }.getOrDefault(false)
    }

    suspend fun saveToDeviceMusic(context: Context, clip: VoiceClip): Result<String> =
        withContext(Dispatchers.IO) {
            runCatching {
                val sourceFile = File(clip.filePath)
                require(sourceFile.exists()) { "Audio file missing." }

                val displayName = sourceFile.name
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    val values = ContentValues().apply {
                        put(MediaStore.Audio.Media.DISPLAY_NAME, displayName)
                        put(MediaStore.Audio.Media.MIME_TYPE, "audio/wav")
                        put(
                            MediaStore.Audio.Media.RELATIVE_PATH,
                            "${Environment.DIRECTORY_MUSIC}/AI Voice",
                        )
                        put(MediaStore.Audio.Media.IS_PENDING, 1)
                    }
                    val resolver = context.contentResolver
                    val uri = resolver.insert(
                        MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                        values,
                    ) ?: error("Unable to create media entry.")

                    try {
                        resolver.openOutputStream(uri)?.use { out ->
                            sourceFile.inputStream().use { input -> input.copyTo(out) }
                        } ?: error("Unable to open output stream.")

                        values.clear()
                        values.put(MediaStore.Audio.Media.IS_PENDING, 0)
                        resolver.update(uri, values, null, null)
                    } catch (e: Exception) {
                        resolver.delete(uri, null, null)
                        throw e
                    }
                    "Music/AI Voice/$displayName"
                } else {
                    val exportDir = File(context.getExternalFilesDir(Environment.DIRECTORY_MUSIC), "AI Voice")
                    exportDir.mkdirs()
                    val dest = File(exportDir, displayName)
                    sourceFile.copyTo(dest, overwrite = true)
                    dest.absolutePath
                }
            }
        }
}
