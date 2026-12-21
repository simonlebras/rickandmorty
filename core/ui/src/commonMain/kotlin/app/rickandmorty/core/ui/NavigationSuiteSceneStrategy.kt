package app.rickandmorty.core.ui

import androidx.compose.animation.EnterExitState
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffoldDefaults
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteType
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.movableContentOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.get
import androidx.navigation3.scene.Scene
import androidx.navigation3.scene.SceneDecoratorStrategy
import androidx.navigation3.scene.SceneDecoratorStrategyScope
import androidx.navigation3.ui.LocalNavAnimatedContentScope

private typealias NavigationSuiteContent = @Composable (Modifier, NavigationSuiteType) -> Unit

private class NavigationSuiteSceneStrategy<T : Any>(
  navigationSuiteState: NavigationSuiteState,
  onTopLevelRouteClick: State<(NavKey) -> Unit>,
  private val defaultVisibility: NavigationSuiteVisibility,
  private val scrollBehavior: NavigationSuiteScrollBehavior?,
) : SceneDecoratorStrategy<T> {
  private val navigationSuite: NavigationSuiteContent = { modifier, navigationSuiteType ->
    navigationSuiteState.NavigationSuite(
      onItemClick = { onTopLevelRouteClick.value(it) },
      modifier = modifier,
      navigationSuiteType = navigationSuiteType,
    )
  }
  private val movableNavigationSuite = movableContentOf(navigationSuite)

  override fun SceneDecoratorStrategyScope<T>.decorateScene(scene: Scene<T>): Scene<T> {
    if (!shouldShowNavigationSuite(scene, defaultVisibility)) {
      return scene
    }

    val isScrollPinned =
      scene.entries.any { entry ->
        entry.metadata[NavigationSuiteScrollModeKey] == NavigationSuiteScrollMode.Pinned
      }
    return NavigationSuiteSceneDecorator(
      scene = scene,
      navigationSuite = navigationSuite,
      movableNavigationSuite = movableNavigationSuite,
      scrollBehavior = if (isScrollPinned) null else scrollBehavior,
    )
  }
}

private fun <T : Any> shouldShowNavigationSuite(
  scene: Scene<T>,
  defaultVisibility: NavigationSuiteVisibility,
): Boolean {
  var hasShow = false
  var hasHideWhenSinglePane = false
  for (entry in scene.entries) {
    when (entry.metadata[NavigationSuiteVisibilityKey]) {
      NavigationSuiteVisibility.Hide -> return false
      NavigationSuiteVisibility.Show -> hasShow = true
      NavigationSuiteVisibility.HideWhenSinglePane -> hasHideWhenSinglePane = true
      null -> Unit
    }
  }
  return when {
    hasShow -> true
    hasHideWhenSinglePane -> scene.entries.size > 1
    else -> defaultVisibility == NavigationSuiteVisibility.Show
  }
}

private data class NavigationSuiteSceneDecorator<T : Any>(
  private val scene: Scene<T>,
  private val navigationSuite: NavigationSuiteContent,
  private val movableNavigationSuite: NavigationSuiteContent,
  private val scrollBehavior: NavigationSuiteScrollBehavior?,
) : Scene<T> by scene {
  override val key: Any = scene::class to scene.key

  override val content: @Composable () -> Unit = {
    if (scrollBehavior != null) {
      SideEffect(scene.key) { scrollBehavior.state.heightOffset = 0f }
    }

    val navigationSuiteType =
      NavigationSuiteScaffoldDefaults.calculateFromAdaptiveInfo(currentWindowAdaptiveInfoV2())
    NestedNavigationSuiteScaffold(
      navigationSuite = {
        val transition = LocalNavAnimatedContentScope.current.transition
        val effectiveTargetState = transition.pendingTargetState ?: transition.targetState
        val canUseMoveableNavigationSuite = effectiveTargetState == EnterExitState.Visible
        if (canUseMoveableNavigationSuite) {
          movableNavigationSuite(Modifier, navigationSuiteType)
        } else {
          navigationSuite(Modifier, navigationSuiteType)
        }
      },
      navigationSuiteType = navigationSuiteType,
      containerColor = Color.Transparent,
      scrollBehavior = scrollBehavior,
    ) {
      scene.content()
    }
  }
}

@Composable
public fun <T : Any> rememberNavigationSuiteSceneStrategy(
  navigationSuiteState: NavigationSuiteState,
  onTopLevelRouteClick: (NavKey) -> Unit,
  defaultVisibility: NavigationSuiteVisibility = NavigationSuiteVisibility.Hide,
  scrollBehavior: NavigationSuiteScrollBehavior? = null,
): SceneDecoratorStrategy<T> {
  val currentOnTopLevelRouteClick = rememberUpdatedState(onTopLevelRouteClick)
  return remember(navigationSuiteState, defaultVisibility, scrollBehavior) {
    NavigationSuiteSceneStrategy(
      navigationSuiteState = navigationSuiteState,
      onTopLevelRouteClick = currentOnTopLevelRouteClick,
      defaultVisibility = defaultVisibility,
      scrollBehavior = scrollBehavior,
    )
  }
}
