package app.rickandmorty.core.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.MutableWindowInsets
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.add
import androidx.compose.material3.Surface
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffoldDefaults
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteType
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.layoutId
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.util.fastFirst
import androidx.compose.ui.util.fastFirstOrNull
import kotlin.math.roundToInt

@Composable
public fun NestedNavigationSuiteScaffold(
  navigationSuite: @Composable () -> Unit,
  modifier: Modifier = Modifier,
  navigationSuiteType: NavigationSuiteType =
    NavigationSuiteScaffoldDefaults.calculateFromAdaptiveInfo(currentWindowAdaptiveInfoV2()),
  containerColor: Color = NavigationSuiteScaffoldDefaults.containerColor,
  contentColor: Color = NavigationSuiteScaffoldDefaults.contentColor,
  scrollBehavior: NavigationSuiteScrollBehavior? = null,
  content: @Composable () -> Unit,
) {
  Surface(modifier = modifier, color = containerColor, contentColor = contentColor) {
    NestedNavigationSuiteScaffoldLayout(
      navigationSuite = navigationSuite,
      navigationSuiteType = navigationSuiteType,
      scrollBehavior = scrollBehavior,
      content = content,
    )
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun NestedNavigationSuiteScaffoldLayout(
  navigationSuite: @Composable () -> Unit,
  navigationSuiteType: NavigationSuiteType,
  scrollBehavior: NavigationSuiteScrollBehavior?,
  content: @Composable () -> Unit,
) {
  val upstreamInsets = LocalScaffoldInsets.current
  val contentInsets = remember { MutableWindowInsets() }
  val isNavigationBar = navigationSuiteType.isNavigationBar
  val contentScrollModifier =
    if (isNavigationBar && scrollBehavior != null) {
      Modifier.nestedScroll(scrollBehavior.nestedScrollConnection)
    } else {
      Modifier
    }

  Layout(
    content = {
      Box(Modifier.layoutId(NavigationSuiteLayoutIdTag)) { navigationSuite() }
      CompositionLocalProvider(LocalScaffoldInsets provides contentInsets) {
        Box(Modifier.layoutId(ContentLayoutIdTag).then(contentScrollModifier)) { content() }
      }
    },
  ) { measurables, constraints ->
    val layoutWidth = constraints.maxWidth
    val layoutHeight = constraints.maxHeight
    val looseConstraints = constraints.copy(minWidth = 0, minHeight = 0)

    val navigationPlaceable =
      measurables
        .fastFirstOrNull { it.layoutId == NavigationSuiteLayoutIdTag }
        ?.measure(looseConstraints)

    val navigationWidth = navigationPlaceable?.width ?: 0
    val navigationHeight = navigationPlaceable?.height ?: 0

    if (scrollBehavior != null) {
      val newLimit =
        if (isNavigationBar && navigationPlaceable != null) {
          -navigationHeight.toFloat()
        } else {
          0f
        }
      if (scrollBehavior.state.heightOffsetLimit != newLimit) {
        scrollBehavior.state.heightOffsetLimit = newLimit
      }
    }

    val navigationSuiteInsets =
      if (isNavigationBar) {
        WindowInsets(bottom = navigationHeight)
      } else {
        if (layoutDirection == LayoutDirection.Ltr) {
          WindowInsets(left = navigationWidth)
        } else {
          WindowInsets(right = navigationWidth)
        }
      }
    contentInsets.insets = upstreamInsets.add(navigationSuiteInsets)

    val contentPlaceable =
      measurables.fastFirst { it.layoutId == ContentLayoutIdTag }.measure(looseConstraints)

    layout(layoutWidth, layoutHeight) {
      contentPlaceable.place(0, 0, zIndex = ContentZIndex)

      if (navigationPlaceable != null) {
        if (isNavigationBar) {
          val scrollOffsetPx = scrollBehavior?.state?.heightOffset ?: 0f
          val placedNavHeight =
            (navigationHeight + scrollOffsetPx).roundToInt().coerceIn(0, navigationHeight)
          navigationPlaceable.place(
            x = 0,
            y = layoutHeight - placedNavHeight,
            zIndex = NavigationSuiteZIndex,
          )
        } else {
          navigationPlaceable.placeRelative(0, 0, zIndex = NavigationSuiteZIndex)
        }
      }
    }
  }
}

private const val ContentZIndex = 0f
private const val NavigationSuiteZIndex = 1f
private const val NavigationSuiteLayoutIdTag = "navigationSuite"
private const val ContentLayoutIdTag = "content"
