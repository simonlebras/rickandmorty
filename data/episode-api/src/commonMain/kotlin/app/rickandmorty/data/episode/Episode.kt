package app.rickandmorty.data.episode

import androidx.compose.runtime.Immutable

@Immutable
public data class Episode(
  val id: String,
  val name: String,
  val airDate: String,
  val episode: String,
) {
  public val seasonCode: String?
  public val episodeCode: String

  init {
    val eIndex = episode.indexOf('E', ignoreCase = true)
    if (eIndex > 0) {
      seasonCode = episode.substring(0, eIndex)
      episodeCode = episode.substring(eIndex)
    } else {
      seasonCode = null
      episodeCode = episode
    }
  }
}
