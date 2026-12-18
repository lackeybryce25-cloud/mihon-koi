package eu.kanade.domain.manga.interactor

import dev.zacsweers.metro.Inject
import tachiyomi.domain.manga.model.FallbackSource
import tachiyomi.domain.manga.repository.MangaRepository

@Inject
class SetFallbackSource(
    private val mangaRepository: MangaRepository,
) {

    suspend fun await(mangaId: Long, fallbackSource: FallbackSource?) {
        mangaRepository.setFallbackSource(mangaId, fallbackSource)
    }
}
