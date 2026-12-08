package app.rickandmorty.data.character

import androidx.paging.PagingData
import androidx.paging.map
import app.rickandmorty.data.database.entity.CharacterEntity
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@ContributesBinding(AppScope::class)
internal class CharacterRepositoryImpl(private val pages: CharacterPageStore) :
  CharacterRepository {
  override fun getPagedCharacters(): Flow<PagingData<Character>> =
    pages.paged().map { pagingData -> pagingData.map { it.toCharacter() } }
}

private fun CharacterEntity.toCharacter(): Character =
  Character(
    id = id,
    name = name,
    status = Character.Status.from(status),
    species = Character.Species.from(species),
    type = type,
    gender = Character.Gender.from(gender),
    image = image,
  )
