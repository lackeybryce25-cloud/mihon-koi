package eu.kanade.tachiyomi.data.backup.models

import kotlinx.serialization.Serializable
import kotlinx.serialization.protobuf.ProtoNumber
import tachiyomi.domain.manga.model.FallbackSource

@Serializable
data class BackupFallbackSource(
    @ProtoNumber(1) val sourceId: Long,
    @ProtoNumber(2) val url: String,
    @ProtoNumber(3) val title: String = "",
) {
    fun toFallbackSource() = FallbackSource(sourceId, url, title)
}

fun FallbackSource.toBackupFallbackSource() = BackupFallbackSource(sourceId, url, title)
