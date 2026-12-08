package app.rickandmorty.data.episode

import androidx.paging.PagingData
import kotlinx.coroutines.flow.Flow

public interface EpisodeRepository {
  public fun getPagedEpisodes(): Flow<PagingData<Episode>>
}
