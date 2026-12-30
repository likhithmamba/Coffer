package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LedgerTheme
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Full-bleed ambient fading gradient backdrop with gently drifting radial depth orbs.
 * Pure native Compose Canvas drawing — smooth 60fps across API 24–37 with zero blur deps.
 */
@Composable
fun AmbientGlassBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val palette = LedgerTheme.palette
    val infiniteTransition = rememberInfiniteTransition(label = "ambient_orbs")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 18_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orb_phase"
    )
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 10_000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "orb_pulse"
    )

    Box(modifier = modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Base fading vertical gradient
            drawRect(
                brush = Brush.verticalGradient(
                    0f to palette.paper,
                    0.52f to palette.paper,
                    1f to palette.paperBottom
                )
            )

            val maxDim = size.maxDimension
            // Orb 1: Brushed Champagne Gold (top-right)
            val goldCenter = Offset(
                x = size.width * (0.86f + 0.06f * sin(phase)),
                y = size.height * (0.14f + 0.04f * cos(phase))
            )
            val goldRadius = maxDim * 0.56f * pulse
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(palette.orbGold, Color.Transparent),
                    center = goldCenter,
                    radius = goldRadius
                ),
                center = goldCenter,
                radius = goldRadius
            )

            // Orb 2: Deep Swiss Emerald (bottom-left)
            val emeraldCenter = Offset(
                x = size.width * (0.14f + 0.05f * cos(phase)),
                y = size.height * (0.78f + 0.05f * sin(phase))
            )
            val emeraldRadius = maxDim * 0.54f * (2f - pulse)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(palette.orbEmerald, Color.Transparent),
                    center = emeraldCenter,
                    radius = emeraldRadius
                ),
                center = emeraldCenter,
                radius = emeraldRadius
            )

            // Orb 3: Warm Rose-Bronze / Ivory Glow (mid-left drifting softly)
            val warmCenter = Offset(
                x = size.width * (0.28f + 0.08f * sin(phase + 1.8f)),
                y = size.height * (0.40f + 0.05f * cos(phase + 1.2f))
            )
            val warmRadius = maxDim * 0.44f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(palette.orbWarm, Color.Transparent),
                    center = warmCenter,
                    radius = warmRadius
                ),
                center = warmCenter,
                radius = warmRadius
            )
        }
        content()
    }
}

/**
 * Applies translucent glass surface layering: tinted base fill, top frost vertical sheen,
 * and a diagonal hairline specular border catching light from top-left to champagne bottom-right.
 */
@Composable
fun Modifier.glassSurface(
    shape: Shape = RoundedCornerShape(14.dp),
    fillColor: Color = LedgerTheme.palette.glassFill,
    sheenTop: Color = LedgerTheme.palette.glassSheenTop,
    borderHighlight: Color = LedgerTheme.palette.glassBorderHighlight,
    borderEdge: Color = LedgerTheme.palette.glassBorderEdge,
    borderWidth: Dp = 1.dp,
    shadowElevation: Dp = 0.dp
): Modifier {
    val shadowModifier = if (shadowElevation > 0.dp) {
        this.shadow(
            elevation = shadowElevation,
            shape = shape,
            ambientColor = Color.Black.copy(alpha = if (LedgerTheme.palette.isDark) 0.45f else 0.14f),
            spotColor = Color.Black.copy(alpha = if (LedgerTheme.palette.isDark) 0.48f else 0.16f)
        )
    } else {
        this
    }
    return shadowModifier
        .clip(shape)
        .background(fillColor)
        .drawWithContent {
            // Subtle vertical frost sheen across the upper half
            drawRect(
                brush = Brush.verticalGradient(
                    0f to sheenTop,
                    0.46f to Color.Transparent,
                    1f to Color.Transparent
                )
            )
            drawContent()
        }
        .border(
            width = borderWidth,
            brush = Brush.linearGradient(
                colorStops = arrayOf(
                    0f to borderHighlight,
                    0.48f to borderHighlight.copy(alpha = borderHighlight.alpha * 0.25f),
                    1f to borderEdge
                )
            ),
            shape = shape
        )
}

/**
 * Soft multi-stop edge fading scrim placed under the top bar so scrolled content dissolves gently.
 */
@Composable
fun TopFadeScrim(
    modifier: Modifier = Modifier,
    height: Dp = 20.dp
) {
    val base = LedgerTheme.palette.scrimColor
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .background(
                Brush.verticalGradient(
                    0f to base.copy(alpha = 0.92f),
                    0.45f to base.copy(alpha = 0.48f),
                    1f to Color.Transparent
                )
            )
    )
}

/**
 * Soft multi-stop edge fading scrim behind the floating glass dock so scrolled rows melt beneath it.
 */
@Composable
fun BottomFadeScrim(
    modifier: Modifier = Modifier,
    height: Dp = 108.dp
) {
    val base = LedgerTheme.palette.paperBottom
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .background(
                Brush.verticalGradient(
                    0f to Color.Transparent,
                    0.38f to base.copy(alpha = 0.45f),
                    0.76f to base.copy(alpha = 0.86f),
                    1f to base.copy(alpha = 0.98f)
                )
            )
    )
}

/**
 * Subtle tactile spring scale detent when pressed.
 */
@Composable
fun Modifier.pressScale(
    interactionSource: MutableInteractionSource,
    targetScale: Float = 0.965f
): Modifier {
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) targetScale else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "press_scale"
    )
    return this.graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

/**
 * Silky staggered entrance glide + alpha fade for primary sections.
 */
@Composable
fun StaggeredFadeSlideIn(
    delayMillis: Int = 0,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    var visible by remember { mutableStateOf(delayMillis == 0) }
    LaunchedEffect(delayMillis) {
        if (delayMillis > 0) delay(delayMillis.toLong())
        visible = true
    }
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(
            animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing)
        ) + slideInVertically(
            initialOffsetY = { (it * 0.08f).toInt().coerceAtMost(36) },
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioLowBouncy,
                stiffness = Spring.StiffnessLow
            )
        ),
        modifier = modifier
    ) {
        content()
    }
}
