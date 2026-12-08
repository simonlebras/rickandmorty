package app.rickandmorty.data.location

import androidx.paging.PagingData
import androidx.paging.map
import app.rickandmorty.data.database.entity.LocationEntity
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@ContributesBinding(AppScope::class)
internal class LocationRepositoryImpl(private val pages: LocationPageStore) : LocationRepository {
  override fun getPagedLocations(): Flow<PagingData<Location>> =
    pages.paged().map { pagingData -> pagingData.map { it.toLocation() } }
}

private fun LocationEntity.toLocation(): Location =
  Location(id = id, name = name, type = type, dimension = dimension)
