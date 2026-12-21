package app.rickandmorty.core.ui

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.AnimationState
import androidx.compose.animation.core.DecayAnimationSpec
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDecay
import androidx.compose.animation.core.animateTo
import androidx.compose.animation.core.spring
import androidx.compose.animation.rememberSplineBasedDecay
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.unit.Velocity
import kotlin.math.abs

@Stable
public class NavigationSuiteScrollState(
  initialHeightOffsetLimit: Float,
  initialHeightOffset: Float,
  initialContentOffset: Float,
) {
  public var heightOffsetLimit: Float by mutableFloatStateOf(initialHeightOffsetLimit)

  public var heightOffset: Float
    get() = _heightOffset.floatValue
    set(newOffset) {
      _heightOffset.floatValue =
        newOffset.coerceIn(minimumValue = heightOffsetLimit, maximumValue = 0f)
    }

  public var contentOffset: Float by mutableFloatStateOf(initialContentOffset)

  public val collapsedFraction: Float
    get() =
      if (heightOffsetLimit != 0f) {
        heightOffset / heightOffsetLimit
      } else {
        0f
      }

  private val _heightOffset = mutableFloatStateOf(initialHeightOffset)

  companion {
    public val Saver: Saver<NavigationSuiteScrollState, *> =
      listSaver(
        save = { listOf(it.heightOffsetLimit, it.heightOffset, it.contentOffset) },
        restore = {
          NavigationSuiteScrollState(
            initialHeightOffsetLimit = it[0],
            initialHeightOffset = it[1],
            initialContentOffset = it[2],
          )
        },
      )
  }
}

@Composable
public fun rememberNavigationSuiteScrollState(
  initialHeightOffsetLimit: Float = -Float.MAX_VALUE,
  initialHeightOffset: Float = 0f,
  initialContentOffset: Float = 0f,
): NavigationSuiteScrollState =
  rememberSaveable(saver = NavigationSuiteScrollState.Saver) {
    NavigationSuiteScrollState(
      initialHeightOffsetLimit = initialHeightOffsetLimit,
      initialHeightOffset = initialHeightOffset,
      initialContentOffset = initialContentOffset,
    )
  }

@Stable
public interface NavigationSuiteScrollBehavior {
  public val state: NavigationSuiteScrollState
  public val isPinned: Boolean
  public val snapAnimationSpec: AnimationSpec<Float>?
  public val flingAnimationSpec: DecayAnimationSpec<Float>?
  public val nestedScrollConnection: NestedScrollConnection
}

@Composable
public fun rememberExitAlwaysNavigationSuiteScrollBehavior(
  state: NavigationSuiteScrollState = rememberNavigationSuiteScrollState(),
  snapAnimationSpec: AnimationSpec<Float>? = spring(stiffness = Spring.StiffnessMediumLow),
  flingAnimationSpec: DecayAnimationSpec<Float>? = rememberSplineBasedDecay(),
  canScroll: () -> Boolean = { true },
): NavigationSuiteScrollBehavior =
  remember(state, canScroll, snapAnimationSpec, flingAnimationSpec) {
    ExitAlwaysNavigationSuiteScrollBehavior(
      state = state,
      snapAnimationSpec = snapAnimationSpec,
      flingAnimationSpec = flingAnimationSpec,
      canScroll = canScroll,
    )
  }

private class ExitAlwaysNavigationSuiteScrollBehavior(
  override val state: NavigationSuiteScrollState,
  override val snapAnimationSpec: AnimationSpec<Float>?,
  override val flingAnimationSpec: DecayAnimationSpec<Float>?,
  val canScroll: () -> Boolean = { true },
) : NavigationSuiteScrollBehavior {
  override val isPinned: Boolean = false

  override val nestedScrollConnection: NestedScrollConnection =
    object : NestedScrollConnection {
      override fun onPostScroll(
        consumed: Offset,
        available: Offset,
        source: NestedScrollSource,
      ): Offset {
        if (!canScroll()) {
          return Offset.Zero
        }

        state.contentOffset += consumed.y
        if (state.heightOffset == 0f || state.heightOffset == state.heightOffsetLimit) {
          if (consumed.y == 0f && available.y > 0f) {
            state.contentOffset = 0f
          }
        }
        state.heightOffset += consumed.y
        return Offset.Zero
      }

      override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
        val superConsumed = super.onPostFling(consumed, available)
        return superConsumed +
          settleNavigationSuite(
            state = state,
            velocity = available.y,
            flingAnimationSpec = flingAnimationSpec,
            snapAnimationSpec = snapAnimationSpec,
          )
      }
    }
}

private suspend fun settleNavigationSuite(
  state: NavigationSuiteScrollState,
  velocity: Float,
  flingAnimationSpec: DecayAnimationSpec<Float>?,
  snapAnimationSpec: AnimationSpec<Float>?,
): Velocity {
  if (state.collapsedFraction < 0.01f || state.collapsedFraction == 1f) {
    return Velocity.Zero
  }
  var remainingVelocity = velocity
  if (flingAnimationSpec != null && abs(velocity) > 1f) {
    var lastValue = 0f
    AnimationState(initialValue = 0f, initialVelocity = velocity).animateDecay(flingAnimationSpec) {
      val delta = value - lastValue
      val initialHeightOffset = state.heightOffset
      state.heightOffset = initialHeightOffset + delta
      val consumed = abs(initialHeightOffset - state.heightOffset)
      lastValue = value
      remainingVelocity = this.velocity
      if (abs(delta - consumed) > 0.5f) {
        cancelAnimation()
      }
    }
  }
  if (snapAnimationSpec != null) {
    if (state.heightOffset < 0 && state.heightOffset > state.heightOffsetLimit) {
      AnimationState(initialValue = state.heightOffset).animateTo(
        targetValue = if (state.collapsedFraction < 0.5f) 0f else state.heightOffsetLimit,
        animationSpec = snapAnimationSpec,
      ) {
        state.heightOffset = value
      }
    }
  }
  return Velocity(0f, remainingVelocity)
}
