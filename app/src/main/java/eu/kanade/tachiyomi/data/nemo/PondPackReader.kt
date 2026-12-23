package eu.kanade.tachiyomi.data.nemo

import android.content.Context
import android.net.Uri
import eu.kanade.domain.nemo.BadPackException
import eu.kanade.domain.nemo.PondPack
import eu.kanade.domain.nemo.parsePondPack
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import logcat.LogPriority
import okio.buffer
import okio.source
import tachiyomi.core.common.util.system.logcat
import java.io.IOException

/** Reads the nod pack in the file at [uri], or throws a [BadPackException] when it can't be used. */
suspend fun Context.readPondPack(uri: Uri): PondPack = withContext(Dispatchers.IO) {
    val text = try {
        val stream = contentResolver.openInputStream(uri) ?: throw BadPackException(UNREADABLE)
        stream.source().buffer().use { file ->
            if (file.request(MAX_PACK_BYTES + 1)) throw BadPackException("The file is too big to be a nod pack")
            file.readUtf8()
        }
    } catch (e: IOException) {
        logcat(LogPriority.WARN, e)
        throw BadPackException(UNREADABLE)
    } catch (e: SecurityException) {
        logcat(LogPriority.WARN, e)
        throw BadPackException(UNREADABLE)
    }
    parsePondPack(text)
}

private const val UNREADABLE = "The file could not be opened"
private const val MAX_PACK_BYTES = 512L * 1024
