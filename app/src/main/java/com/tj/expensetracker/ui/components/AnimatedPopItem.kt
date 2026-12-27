package com.tj.expensetracker.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import kotlinx.coroutines.delay

@Composable
fun AnimatedPopItem(
    modifier: Modifier = Modifier,
    isVisibleInViewport: Boolean = true,
    delayMillis: Int = 0,
    content: @Composable () -> Unit
) {
    var isTriggered by remember { mutableStateOf(false) }

    val scale by animateFloatAsState(
        targetValue = if (isTriggered) 1f else 0.88f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "PopScale"
    )

    val alpha by animateFloatAsState(
        targetValue = if (isTriggered) 1f else 0f,
        animationSpec = tween(durationMillis = 280, easing = FastOutSlowInEasing),
        label = "PopAlpha"
    )

    val translationY by animateFloatAsState(
        targetValue = if (isTriggered) 0f else 40f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "PopTranslationY"
    )

    LaunchedEffect(isVisibleInViewport) {
        if (isVisibleInViewport && !isTriggered) {
            if (delayMillis > 0) {
                delay(delayMillis.toLong())
            }
            isTriggered = true
        }
    }

    Box(
        modifier = modifier.graphicsLayer {
            scaleX = scale
            scaleY = scale
            this.alpha = alpha
            this.translationY = translationY
        }
    ) {
        content()
    }
}
