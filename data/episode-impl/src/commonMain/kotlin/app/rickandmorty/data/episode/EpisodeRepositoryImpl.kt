package app.rickandmorty.data.episode

import androidx.paging.PagingData
import androidx.paging.map
import app.rickandmorty.data.database.entity.EpisodeEntity
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@ContributesBinding(AppScope::class)
internal class EpisodeRepositoryImpl(private val pages: EpisodePageStore) : EpisodeRepository {
  override fun getPagedEpisodes(): Flow<PagingData<Episode>> =
    pages.paged().map { pagingData -> pagingData.map { it.toEpisode() } }
}

private fun EpisodeEntity.toEpisode(): Episode =
  Episode(id = id, name = name, airDate = airDate, episode = episode)
