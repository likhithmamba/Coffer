package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.LedgerDate
import com.example.ui.theme.InstrumentSerifFamily
import com.example.ui.theme.InterFamily
import com.example.ui.theme.LedgerTheme

@Composable
fun LedgerPanel(
    modifier: Modifier = Modifier,
    backgroundColor: Color = LedgerTheme.palette.glassFill,
    headerTitle: String? = null,
    headerIndex: String? = null,
    headerTrailing: (@Composable () -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(18.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val palette = LedgerTheme.palette
    val resolvedFill = when (backgroundColor) {
        palette.paper, palette.paper2 -> palette.glassFill
        else -> backgroundColor.copy(alpha = backgroundColor.alpha.coerceAtMost(0.84f))
    }
    Box(
        modifier = modifier.glassSurface(
            shape = RoundedCornerShape(16.dp),
            fillColor = resolvedFill,
            sheenTop = palette.glassSheenTop,
            borderHighlight = palette.glassBorderHighlight,
            borderEdge = palette.glassBorderEdge,
            borderWidth = 1.dp,
            shadowElevation = if (palette.isDark) 6.dp else 3.dp
        )
    ) {
        Column {
            if (headerTitle != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = headerTitle,
                            fontFamily = InstrumentSerifFamily,
                            fontSize = 21.sp,
                            lineHeight = 24.sp,
                            color = palette.ink,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (headerIndex != null) {
                            Text(
                                text = headerIndex,
                                fontFamily = InterFamily,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Medium,
                                letterSpacing = 1.2.sp,
                                color = palette.ink4,
                                modifier = Modifier.padding(bottom = 2.dp)
                            )
                        }
                    }
                    if (headerTrailing != null) {
                        headerTrailing()
                    }
                }
                HorizontalDivider(thickness = 1.dp, color = palette.line)
            }
            Column(modifier = Modifier.padding(contentPadding), content = content)
        }
    }
}

@Composable
fun EditorialEyebrow(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = LedgerTheme.palette.ink3
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .width(18.dp)
                .height(1.dp)
                .background(color)
        )
        Text(
            text = text.uppercase(),
            fontFamily = InterFamily,
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium,
            letterSpacing = 1.5.sp,
            color = color,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun EditorialTag(
    text: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(4.dp))
            .background(containerColor)
            .padding(horizontal = 7.dp, vertical = 3.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text.uppercase(),
            fontFamily = InterFamily,
            fontSize = 9.5.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.7.sp,
            color = contentColor,
            maxLines = 1
        )
    }
}

@Composable
fun MonthSwitcher(
    monthKey: String,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LedgerTheme.palette
    Row(
        modifier = modifier.glassSurface(
            shape = RoundedCornerShape(999.dp),
            fillColor = palette.glassFill,
            sheenTop = palette.glassSheenTop,
            borderHighlight = palette.glassBorderHighlight,
            borderEdge = palette.glassBorderEdge,
            borderWidth = 1.dp
        ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = onPrevious,
            modifier = Modifier.testTag("month_prev_button")
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowLeft,
                contentDescription = stringResource(R.string.cd_prev_month),
                tint = palette.ink2,
                modifier = Modifier.size(20.dp)
            )
        }
        Text(
            text = LedgerDate.formatMonthHeader(monthKey),
            fontFamily = InstrumentSerifFamily,
            fontSize = 18.sp,
            color = palette.ink,
            modifier = Modifier.padding(horizontal = 4.dp),
            maxLines = 1
        )
        IconButton(
            onClick = onNext,
            modifier = Modifier.testTag("month_next_button")
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                contentDescription = stringResource(R.string.cd_next_month),
                tint = palette.ink2,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
fun LedgerPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true
) {
    val palette = LedgerTheme.palette
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier,
        shape = RoundedCornerShape(6.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = palette.ink,
            contentColor = palette.paper,
            disabledContainerColor = palette.paper3,
            disabledContentColor = palette.ink4
        ),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(7.dp))
        }
        Text(
            text = text,
            fontFamily = InterFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 13.sp,
            maxLines = 1
        )
    }
}

@Composable
fun LedgerSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null
) {
    val palette = LedgerTheme.palette
    OutlinedButton(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(6.dp),
        border = BorderStroke(1.dp, palette.line2),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = palette.glassFill,
            contentColor = palette.ink2
        ),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(7.dp))
        }
        Text(
            text = text,
            fontFamily = InterFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 13.sp,
            maxLines = 1
        )
    }
}

@Composable
fun EmptyLedgerIllustration(modifier: Modifier = Modifier) {
    val palette = LedgerTheme.palette
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_empty_ledger_1798651677862)
    } else {
        null
    }
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFFF5F0E6))
            .border(1.dp, palette.line, RoundedCornerShape(10.dp))
    ) {
        AsyncImage(
            model = R.drawable.img_empty_ledger_1798651677862,
            contentDescription = stringResource(R.string.cd_empty_ledger_illustration),
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(4f / 3f)
        )
    }
}

@Composable
fun EditorialEmptyState(
    icon: ImageVector,
    title: String,
    body: String,
    actionLabel: String,
    onAction: () -> Unit,
    modifier: Modifier = Modifier,
    showIllustration: Boolean = false,
    actionTestTag: String = "empty_state_action"
) {
    val palette = LedgerTheme.palette
    LedgerPanel(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 28.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (showIllustration) {
                EmptyLedgerIllustration(
                    modifier = Modifier
                        .widthIn(max = 220.dp)
                        .padding(bottom = 18.dp)
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(palette.paper2)
                        .border(1.dp, palette.line, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = palette.accent,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(Modifier.height(16.dp))
            }
            Text(
                text = title,
                fontFamily = InstrumentSerifFamily,
                fontSize = 25.sp,
                lineHeight = 29.sp,
                fontStyle = FontStyle.Italic,
                color = palette.ink,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = palette.ink3,
                textAlign = TextAlign.Center,
                modifier = Modifier.widthIn(max = 320.dp)
            )
            Spacer(Modifier.height(20.dp))
            LedgerPrimaryButton(
                text = actionLabel,
                onClick = onAction,
                modifier = Modifier.testTag(actionTestTag)
            )
        }
    }
}

@Composable
fun CategoryGlyphCircle(
    icon: ImageVector,
    containerColor: Color,
    iconTint: Color,
    modifier: Modifier = Modifier,
    sizeDp: Int = 40
) {
    Box(
        modifier = modifier
            .size(sizeDp.dp)
            .clip(CircleShape)
            .background(containerColor),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size((sizeDp * 0.46f).dp)
        )
    }
}
