import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally

object NavTransitions {

    private const val DEFAULT_DURATION_MS = 300

    fun slideInFromRight(duration: Int = DEFAULT_DURATION_MS): EnterTransition =
        slideInHorizontally(
            initialOffsetX = { it },
            animationSpec = tween(duration)
        )

    fun slideOutToLeft(duration: Int = DEFAULT_DURATION_MS): ExitTransition =
        slideOutHorizontally(
            targetOffsetX = { -it },
            animationSpec = tween(duration)
        )

    fun slideInFromLeft(duration: Int = DEFAULT_DURATION_MS): EnterTransition =
        slideInHorizontally(
            initialOffsetX = { -it },
            animationSpec = tween(duration)
        )

    fun slideOutToRight(duration: Int = DEFAULT_DURATION_MS): ExitTransition =
        slideOutHorizontally(
            targetOffsetX = { it },
            animationSpec = tween(duration)
        )

    fun slideInFromRightWithFade(duration: Int = DEFAULT_DURATION_MS): EnterTransition =
        slideInHorizontally(
            initialOffsetX = { it },
            animationSpec = tween(duration)
        ) + fadeIn(animationSpec = tween(duration))

    fun slideOutToLeftWithFade(duration: Int = DEFAULT_DURATION_MS): ExitTransition =
        slideOutHorizontally(
            targetOffsetX = { -it },
            animationSpec = tween(duration)
        ) + fadeOut(animationSpec = tween(duration))
}