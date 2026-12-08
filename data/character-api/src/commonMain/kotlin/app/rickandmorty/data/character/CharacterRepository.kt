package app.rickandmorty.data.character

import androidx.paging.PagingData
import kotlinx.coroutines.flow.Flow

public interface CharacterRepository {
  public fun getPagedCharacters(): Flow<PagingData<Character>>
}
