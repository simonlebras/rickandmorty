package app.rickandmorty.data.location

import androidx.paging.PagingData
import app.rickandmorty.data.graphql.ApolloPage
import app.rickandmorty.data.graphql.ApolloPager
import app.rickandmorty.data.location.graphql.GetLocationsQuery
import app.rickandmorty.data.location.graphql.fragment.LocationSummary
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import kotlinx.coroutines.flow.Flow

@ContributesBinding(AppScope::class)
internal class LocationRepositoryImpl(
  private val pager: ApolloPager,
) : LocationRepository {
  override fun getPagedLocations(): Flow<PagingData<Location>> =
    pager.pagedFlow(queryFactory = ::GetLocationsQuery) { data ->
      ApolloPage(
        items = data.locations.results.map { it.locationSummary.toLocation() },
        nextPage = data.locations.info.paginationInfo.next,
      )
    }
}

private fun LocationSummary.toLocation(): Location =
  Location(id = id, name = name, type = type, dimension = dimension)
