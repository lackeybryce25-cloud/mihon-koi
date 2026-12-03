package tachiyomi.core.common.util.system

import logcat.LogPriority
import logcat.logcat

/** The tag the log dump always includes, whatever the verbose logging setting is. */
const val KOI_LOG_TAG = "KoiLog"

/** Notes what a fork feature did, so a log dump after a test run shows whether it worked. */
inline fun koiLog(message: () -> String) {
    logcat(tag = KOI_LOG_TAG, priority = LogPriority.INFO, message = message)
}
