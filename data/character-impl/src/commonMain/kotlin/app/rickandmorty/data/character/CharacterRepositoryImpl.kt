package app.rickandmorty.data.character

import androidx.paging.PagingData
import app.rickandmorty.data.character.graphql.GetCharactersQuery
import app.rickandmorty.data.character.graphql.fragment.CharacterSummary
import app.rickandmorty.data.graphql.ApolloPage
import app.rickandmorty.data.graphql.ApolloPager
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import kotlinx.coroutines.flow.Flow

@ContributesBinding(AppScope::class)
internal class CharacterRepositoryImpl(
  private val pager: ApolloPager,
) : CharacterRepository {
  override fun getPagedCharacters(): Flow<PagingData<Character>> =
    pager.pagedFlow(queryFactory = ::GetCharactersQuery) { data ->
      ApolloPage(
        items = data.characters.results.map { it.characterSummary.toCharacter() },
        nextPage = data.characters.info.paginationInfo.next,
      )
    }
}

private fun CharacterSummary.toCharacter(): Character =
  Character(
    id = id,
    name = name,
    status = Character.Status.from(status),
    species = Character.Species.from(species),
    type = type,
    gender = Character.Gender.from(gender),
    image = image,
  )
