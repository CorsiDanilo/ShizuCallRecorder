package com.kitsumed.shizucallrecorder.workers

import android.content.Context
import androidx.documentfile.provider.DocumentFile
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.kitsumed.shizucallrecorder.data.AppPreferences
import com.kitsumed.shizucallrecorder.utils.AppLogger
import java.util.concurrent.TimeUnit

class DailyCleanupWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    companion object {
        const val WORK_NAME = "DailyCleanupWorker"
        private const val TAG = "SCR:DailyCleanupWorker"
    }

    override suspend fun doWork(): Result {
        val prefs = AppPreferences(applicationContext)
        val days = prefs.getAutoDeleteDays()

        if (days <= 0) {
            AppLogger.d(TAG, "Auto-delete is disabled (days=$days). Skipping cleanup.")
            return Result.success()
        }

        val folderUri = prefs.getRecordingFolderUri()
        if (folderUri == null) {
            AppLogger.d(TAG, "Recording folder is not set. Skipping cleanup.")
            return Result.success()
        }

        val folderDoc = DocumentFile.fromTreeUri(applicationContext, folderUri)
        if (folderDoc == null || !folderDoc.canRead()) {
            AppLogger.w(TAG, "Cannot read recording folder. Skipping cleanup.")
            return Result.success()
        }

        val cutoffTime = System.currentTimeMillis() - TimeUnit.DAYS.toMillis(days.toLong())
        var deletedCount = 0
        var failedCount = 0

        for (file in listAudioFiles(folderDoc)) {
            val lastModified = file.lastModified()
            if (lastModified <= 0L || lastModified >= cutoffTime) continue

            try {
                if (file.delete()) {
                    deletedCount++
                    AppLogger.d(TAG, "Deleted old recording: ${file.name}")
                } else {
                    failedCount++
                    AppLogger.w(TAG, "Failed to delete old recording: ${file.name}")
                }
            } catch (e: Exception) {
                failedCount++
                AppLogger.e(TAG, "Exception while deleting recording: ${file.name}", e)
            }
        }

        AppLogger.i(TAG, "Cleanup finished. Deleted: $deletedCount, Failed: $failedCount")
        return Result.success()
    }

    private fun listAudioFiles(folder: DocumentFile): List<DocumentFile> {
        return folder.listFiles().flatMap { file ->
            when {
                file.isDirectory -> listAudioFiles(file)
                file.isFile && isAudioFile(file) -> listOf(file)
                else -> emptyList()
            }
        }
    }

    private fun isAudioFile(file: DocumentFile): Boolean {
        if (file.type?.startsWith("audio/") == true) return true
        val extension = file.name?.substringAfterLast('.', "")?.lowercase() ?: return false
        return extension in setOf("aac", "flac", "m4a", "mp3", "ogg", "opus", "wav", "webm")
    }
}
