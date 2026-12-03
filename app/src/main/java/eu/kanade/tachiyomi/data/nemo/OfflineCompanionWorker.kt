package eu.kanade.tachiyomi.data.nemo

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkerParameters
import eu.kanade.domain.nemo.offlineCandidates
import eu.kanade.tachiyomi.util.system.workManager
import kotlinx.coroutines.CancellationException
import logcat.LogPriority
import mihon.app.di.appGraph
import tachiyomi.core.common.util.system.koiLog
import tachiyomi.core.common.util.system.logcat
import java.util.concurrent.TimeUnit

/** Downloads the next unread chapters of what the user is reading, while on an unmetered network. */
class OfflineCompanionWorker(context: Context, workerParams: WorkerParameters) :
    CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        val graph = applicationContext.appGraph
        val preferences = graph.nemoPreferences
        if (!preferences.offlineCompanion.get()) return Result.success()

        return try {
            val perTitle = preferences.offlineChapterCount.get()
            val titles = graph.getLibraryManga.await().offlineCandidates()
            titles.forEach { libraryManga ->
                val next = graph.getNextChapters.await(libraryManga.id).take(perTitle)
                graph.downloadManager.downloadChapters(libraryManga.manga, next)
            }
            koiLog { "Offline companion: looked after ${titles.size} titles" }
            Result.success()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            logcat(LogPriority.ERROR, e) { "Could not queue chapters for offline" }
            if (runAttemptCount < MAX_ATTEMPTS) Result.retry() else Result.success()
        }
    }

    companion object {
        private const val TAG = "OfflineCompanion"
        private const val MAX_ATTEMPTS = 3

        /** Schedules the daily run, or removes it when the companion is turned off. */
        fun setupTask(
            context: Context,
            enabled: Boolean = context.appGraph.nemoPreferences.offlineCompanion.get(),
        ) {
            if (!enabled) {
                context.workManager.cancelUniqueWork(TAG)
                return
            }

            val request = PeriodicWorkRequestBuilder<OfflineCompanionWorker>(1, TimeUnit.DAYS, 1, TimeUnit.HOURS)
                .setConstraints(Constraints(requiredNetworkType = NetworkType.UNMETERED))
                .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.MINUTES)
                .addTag(TAG)
                .build()

            context.workManager.enqueueUniquePeriodicWork(TAG, ExistingPeriodicWorkPolicy.UPDATE, request)
        }
    }
}
