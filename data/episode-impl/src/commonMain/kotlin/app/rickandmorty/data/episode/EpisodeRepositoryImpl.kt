package app.rickandmorty.data.episode

import androidx.paging.PagingData
import app.rickandmorty.data.episode.graphql.GetEpisodesQuery
import app.rickandmorty.data.episode.graphql.fragment.EpisodeSummary
import app.rickandmorty.data.graphql.ApolloPage
import app.rickandmorty.data.graphql.ApolloPager
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import kotlinx.coroutines.flow.Flow

@ContributesBinding(AppScope::class)
internal class EpisodeRepositoryImpl(
  private val pager: ApolloPager,
) : EpisodeRepository {
  override fun getPagedEpisodes(): Flow<PagingData<Episode>> =
    pager.pagedFlow(queryFactory = ::GetEpisodesQuery) { data ->
      ApolloPage(
        items = data.episodes.results.map { it.episodeSummary.toEpisode() },
        nextPage = data.episodes.info.paginationInfo.next,
      )
    }
}

private fun EpisodeSummary.toEpisode(): Episode =
  Episode(id = id, name = name, airDate = airDate, episode = episode)
