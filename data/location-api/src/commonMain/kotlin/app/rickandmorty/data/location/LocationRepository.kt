package app.rickandmorty.data.location

import androidx.paging.PagingData
import kotlinx.coroutines.flow.Flow

public interface LocationRepository {
  public fun getPagedLocations(): Flow<PagingData<Location>>
}
