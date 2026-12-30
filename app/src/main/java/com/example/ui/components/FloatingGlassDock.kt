package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.state.LedgerDestination
import com.example.ui.theme.InterFamily
import com.example.ui.theme.LedgerTheme

data class GlassDockItem(
    val destination: LedgerDestination,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val badgeCount: Int = 0
)

/**
 * Detached floating frosted glass navigation dock respecting system navigation bar safe areas.
 */
@Composable
fun FloatingGlassDock(
    items: List<GlassDockItem>,
    selectedDestination: LedgerDestination,
    onSelect: (LedgerDestination) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LedgerTheme.palette
    val haptics = LocalHapticFeedback.current

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 520.dp)
                .glassSurface(
                    shape = RoundedCornerShape(28.dp),
                    fillColor = palette.dockSurface,
                    sheenTop = if (palette.isDark) Color(0x22F6F2E9) else Color(0x88FFFFFF),
                    borderHighlight = palette.glassBorderHighlight,
                    borderEdge = palette.glassBorderEdge,
                    borderWidth = 1.dp,
                    shadowElevation = if (palette.isDark) 18.dp else 12.dp
                )
                .padding(horizontal = 6.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            items.forEach { item ->
                val selected = item.destination == selectedDestination
                val interactionSource = remember { MutableInteractionSource() }
                val pillColor by animateColorAsState(
                    targetValue = if (selected) palette.dockActivePill else Color.Transparent,
                    animationSpec = spring(stiffness = Spring.StiffnessMedium),
                    label = "dock_pill_color"
                )
                val iconTint by animateColorAsState(
                    targetValue = if (selected) {
                        if (palette.isDark) palette.heroGold else palette.ink
                    } else {
                        palette.ink3
                    },
                    animationSpec = tween(180),
                    label = "dock_icon_tint"
                )
                val iconScale by animateFloatAsState(
                    targetValue = if (selected) 1.08f else 1f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMedium
                    ),
                    label = "dock_icon_scale"
                )

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 52.dp)
                        .pressScale(interactionSource, targetScale = 0.93f)
                        .clip(RoundedCornerShape(22.dp))
                        .background(pillColor)
                        .clickable(
                            interactionSource = interactionSource,
                            indication = ripple(
                                bounded = true,
                                color = if (palette.isDark) palette.heroGold else palette.amber
                            )
                        ) {
                            if (!selected) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                            onSelect(item.destination)
                        }
                        .padding(vertical = 6.dp, horizontal = 2.dp)
                        .testTag("nav_${item.destination.name.lowercase()}"),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        BadgedBox(
                            badge = {
                                if (item.badgeCount > 0) {
                                    Badge(
                                        containerColor = palette.accent,
                                        contentColor = Color.White
                                    ) {
                                        Text(
                                            text = item.badgeCount.coerceAtMost(99).toString(),
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        ) {
                            AnimatedContent(
                                targetState = selected,
                                transitionSpec = {
                                    (fadeIn(tween(150)) + scaleIn(initialScale = 0.85f))
                                        .togetherWith(fadeOut(tween(100)))
                                },
                                label = "dock_icon_crossfade"
                            ) { isSelected ->
                                Icon(
                                    imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                                    contentDescription = item.destination.label,
                                    tint = iconTint,
                                    modifier = Modifier
                                        .size(21.dp)
                                        .graphicsLayer {
                                            scaleX = iconScale
                                            scaleY = iconScale
                                        }
                                )
                            }
                        }
                        Text(
                            text = item.destination.label,
                            fontFamily = InterFamily,
                            fontSize = 10.sp,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                            color = iconTint,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

/**
 * Sculpted Obsidian & Champagne glass primary floating action button.
 */
@Composable
fun FloatingGlassFab(
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LedgerTheme.palette
    val interactionSource = remember { MutableInteractionSource() }
    val haptics = LocalHapticFeedback.current

    Box(
        modifier = modifier
            .size(56.dp)
            .pressScale(interactionSource, targetScale = 0.91f)
            .glassSurface(
                shape = RoundedCornerShape(18.dp),
                fillColor = palette.heroSurface.copy(alpha = 0.94f),
                sheenTop = Color(0x33F6F2E9),
                borderHighlight = palette.heroGold.copy(alpha = 0.68f),
                borderEdge = Color(0x2EF6F2E9),
                borderWidth = 1.1.dp,
                shadowElevation = 12.dp
            )
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = palette.heroGold)
            ) {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            }
            .testTag("primary_fab"),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Outlined.Add,
            contentDescription = contentDescription,
            tint = palette.heroGold,
            modifier = Modifier.size(24.dp)
        )
    }
}
