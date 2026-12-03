package eu.kanade.tachiyomi.data.nemo

import android.content.Context
import androidx.core.app.NotificationCompat
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkerParameters
import eu.kanade.domain.nemo.AiredEpisode
import eu.kanade.domain.nemo.checkEpisodes
import eu.kanade.tachiyomi.R
import eu.kanade.tachiyomi.data.notification.NotificationReceiver
import eu.kanade.tachiyomi.data.notification.Notifications
import eu.kanade.tachiyomi.glance.KoiWidget
import eu.kanade.tachiyomi.util.system.notify
import eu.kanade.tachiyomi.util.system.workManager
import kotlinx.coroutines.CancellationException
import logcat.LogPriority
import mihon.app.di.appGraph
import tachiyomi.core.common.i18n.pluralStringResource
import tachiyomi.core.common.i18n.stringResource
import tachiyomi.core.common.util.system.koiLog
import tachiyomi.core.common.util.system.logcat
import tachiyomi.i18n.MR
import java.util.concurrent.TimeUnit
import kotlin.time.Clock

/** Once a day, tells the user about shows they are watching that aired an episode since the last check. */
class NewEpisodeWorker(private val context: Context, workerParams: WorkerParameters) :
    CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        val graph = context.appGraph
        val preferences = graph.nemoPreferences
        val anilist = graph.trackerManager.aniList
        if (!preferences.episodeAlerts.get() || !preferences.showAnime.get() || !anilist.isLoggedIn) {
            return Result.success()
        }

        return try {
            val anime = anilist.getAnimeList()
            KoiWidget.refreshAiring(context, anime)
            val check = checkEpisodes(preferences.episodeSnapshot.get(), anime, Clock.System.now())
            preferences.episodeSnapshot.set(check.snapshot)
            koiLog { "Episode alerts: ${check.aired.size} aired, ${check.snapshot.size} still to come" }
            if (check.aired.isNotEmpty()) {
                notifyAired(check.aired, hideContent = graph.securityPreferences.hideNotificationContent.get())
            }
            Result.success()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            logcat(LogPriority.ERROR, e) { "Could not check for new episodes" }
            if (runAttemptCount < MAX_ATTEMPTS) Result.retry() else Result.success()
        }
    }

    private fun notifyAired(aired: List<AiredEpisode>, hideContent: Boolean) {
        val title = if (aired.size == 1) {
            val episode = aired.single()
            context.stringResource(MR.strings.episode_alert_one, episode.title, episode.episode)
        } else {
            context.pluralStringResource(MR.plurals.episode_alert_many, aired.size, aired.size)
        }
        val names = aired.joinToString { "${it.title} (${it.episode})" }

        context.notify(Notifications.ID_NEW_EPISODES, Notifications.CHANNEL_NEW_EPISODES) {
            setContentTitle(title)
            if (!hideContent) {
                setContentText(names)
                setStyle(NotificationCompat.BigTextStyle().bigText(names))
            }
            setSmallIcon(R.drawable.ic_fish)
            setContentIntent(NotificationReceiver.openAnimePendingActivity(context))
            setAutoCancel(true)
        }
    }

    companion object {
        private const val TAG = "NewEpisodeAlerts"
        private const val MAX_ATTEMPTS = 3

        /** Schedules the daily check, or removes it when the alerts are turned off. */
        fun setupTask(context: Context, enabled: Boolean = context.appGraph.nemoPreferences.episodeAlerts.get()) {
            if (!enabled) {
                context.workManager.cancelUniqueWork(TAG)
                return
            }

            val request = PeriodicWorkRequestBuilder<NewEpisodeWorker>(1, TimeUnit.DAYS, 1, TimeUnit.HOURS)
                .setConstraints(Constraints(requiredNetworkType = NetworkType.CONNECTED))
                .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.MINUTES)
                .addTag(TAG)
                .build()

            context.workManager.enqueueUniquePeriodicWork(TAG, ExistingPeriodicWorkPolicy.UPDATE, request)
        }
    }
}
