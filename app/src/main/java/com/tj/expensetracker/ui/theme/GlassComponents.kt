package com.tj.expensetracker.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.haze
import dev.chrisbanes.haze.hazeChild

val LocalGlassHazeState = staticCompositionLocalOf<HazeState?> { null }

private data class Blob(
    val x: Float,       // 0..1 of width
    val y: Float,       // 0..1 of height
    val radius: Float,  // fraction of width
    val color: Color
)

@Composable
fun GlassBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val darkTheme = LocalIsDarkTheme.current ?: isSystemInDarkTheme()
    val hazeState = androidx.compose.runtime.remember { HazeState() }

    val baseColors = if (darkTheme) {
        listOf(Color(0xFF0F172A), Color(0xFF1E1B4B), Color(0xFF0284C7).copy(alpha = 0.2f))
    } else {
        listOf(Color(0xFFF8FAFC), Color(0xFFF1F5F9), Color(0xFFE0F2FE))
    }

    val blobs = if (darkTheme) {
        listOf(
            Blob(0.15f, 0.10f, 0.70f, Color(0xFF0284C7).copy(alpha = 0.35f)),
            Blob(0.85f, 0.35f, 0.60f, Color(0xFF6366F1).copy(alpha = 0.30f)),
            Blob(0.20f, 0.75f, 0.70f, Color(0xFF16A34A).copy(alpha = 0.25f)),
            Blob(0.90f, 0.95f, 0.60f, Color(0xFF0284C7).copy(alpha = 0.25f))
        )
    } else {
        listOf(
            Blob(0.15f, 0.10f, 0.70f, Color(0xFF38BDF8).copy(alpha = 0.25f)),
            Blob(0.85f, 0.30f, 0.60f, Color(0xFFA5B4FC).copy(alpha = 0.25f)),
            Blob(0.20f, 0.75f, 0.70f, Color(0xFF86EFAC).copy(alpha = 0.25f)),
            Blob(0.90f, 0.95f, 0.60f, Color(0xFFBAE6FD).copy(alpha = 0.30f))
        )
    }

    Box(modifier = modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .haze(state = hazeState)
                .background(Brush.verticalGradient(colors = baseColors))
                .drawWithCache {
                    val cachedBlobs = blobs.map { blob ->
                        val center = Offset(size.width * blob.x, size.height * blob.y)
                        val r = size.width * blob.radius
                        val brush = Brush.radialGradient(
                            colors = listOf(blob.color, Color.Transparent),
                            center = center,
                            radius = r
                        )
                        Triple(brush, r, center)
                    }

                    onDrawBehind {
                        cachedBlobs.forEach { (brush, r, center) ->
                            drawCircle(brush = brush, radius = r, center = center)
                        }
                    }
                }
        )

        CompositionLocalProvider(LocalGlassHazeState provides hazeState) {
            this@Box.content()
        }
    }
}

@Composable
fun GlassSurface(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(20.dp),
    content: @Composable BoxScope.() -> Unit
) {
    val darkTheme = LocalIsDarkTheme.current ?: isSystemInDarkTheme()
    val hazeState = LocalGlassHazeState.current

    val fillBrush = androidx.compose.runtime.remember(darkTheme) {
        if (darkTheme) {
            Brush.linearGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.12f),
                    Color.White.copy(alpha = 0.04f)
                )
            )
        } else {
            Brush.linearGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.85f),
                    Color.White.copy(alpha = 0.65f)
                )
            )
        }
    }

    val borderBrush = androidx.compose.runtime.remember(darkTheme) {
        Brush.linearGradient(
            0.0f to Color.White.copy(alpha = if (darkTheme) 0.35f else 0.80f),
            0.5f to Color.White.copy(alpha = if (darkTheme) 0.10f else 0.40f),
            1.0f to Color.White.copy(alpha = if (darkTheme) 0.18f else 0.50f)
        )
    }

    Box(
        modifier = modifier
            .shadow(
                elevation = if (darkTheme) 12.dp else 6.dp,
                shape = shape,
                ambientColor = Color.Black.copy(alpha = if (darkTheme) 0.20f else 0.05f),
                spotColor = Color.Black.copy(alpha = if (darkTheme) 0.30f else 0.08f)
            )
            .clip(shape)
            .then(
                if (hazeState != null) {
                    Modifier.hazeChild(
                        state = hazeState,
                        style = HazeStyle(
                            blurRadius = 20.dp,
                            noiseFactor = 0.02f,
                            backgroundColor = Color.Transparent,
                            tint = HazeTint(Color.Transparent)
                        )
                    )
                } else Modifier
            )
            .background(fillBrush)
            .border(width = 1.dp, brush = borderBrush, shape = shape),
        content = content
    )
}
