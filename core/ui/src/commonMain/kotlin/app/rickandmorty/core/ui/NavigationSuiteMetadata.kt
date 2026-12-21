package app.rickandmorty.core.ui

import androidx.navigation3.runtime.MetadataScope
import androidx.navigation3.runtime.NavMetadataKey

public enum class NavigationSuiteVisibility {
  Show,
  HideWhenSinglePane,
  Hide,
}

public enum class NavigationSuiteScrollMode {
  Pinned,
  ExitAlways,
}

public data object NavigationSuiteVisibilityKey : NavMetadataKey<NavigationSuiteVisibility>

public data object NavigationSuiteScrollModeKey : NavMetadataKey<NavigationSuiteScrollMode>

public fun MetadataScope.navigationSuite(
  visibility: NavigationSuiteVisibility = NavigationSuiteVisibility.Show,
  scrollMode: NavigationSuiteScrollMode? = null,
) {
  put(NavigationSuiteVisibilityKey, visibility)
  if (scrollMode != null) {
    put(NavigationSuiteScrollModeKey, scrollMode)
  }
}
