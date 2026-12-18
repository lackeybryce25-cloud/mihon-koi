package eu.kanade.domain.manga.interactor

import dev.zacsweers.metro.Inject
import kotlinx.coroutines.flow.Flow
import tachiyomi.domain.manga.model.FallbackSource
import tachiyomi.domain.manga.repository.MangaRepository

@Inject
class GetFallbackSource(
    private val mangaRepository: MangaRepository,
) {

    suspend fun await(mangaId: Long): FallbackSource? {
        return mangaRepository.getFallbackSource(mangaId)
    }

    fun subscribe(mangaId: Long): Flow<FallbackSource?> {
        return mangaRepository.getFallbackSourceAsFlow(mangaId)
    }
}
