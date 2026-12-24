package app.rickandmorty.core.ui

import androidx.compose.ui.graphics.Color
import app.rickandmorty.core.l10n.resources.Res as L10nRes
import app.rickandmorty.core.l10n.resources.character_status_alive
import app.rickandmorty.core.l10n.resources.character_status_dead
import app.rickandmorty.core.l10n.resources.character_status_unknown
import app.rickandmorty.data.character.Character.Status
import org.jetbrains.compose.resources.StringResource

public val Status.label: StringResource
  get() =
    when (this) {
      Alive -> L10nRes.string.character_status_alive
      Dead -> L10nRes.string.character_status_dead
      Unknown -> L10nRes.string.character_status_unknown
    }

public val Status.color: Color
  get() =
    when (this) {
      Alive -> Color(0xFF5CE632)
      Dead -> Color(0xFFFF5252)
      Unknown -> Color(0xFF8C9BA5)
    }
