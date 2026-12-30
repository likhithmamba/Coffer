package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.security.SecurityCheckAction
import com.example.security.SecurityHealthReport
import com.example.ui.components.EditorialTag
import com.example.ui.components.glassSurface
import com.example.ui.theme.InstrumentSerifFamily
import com.example.ui.theme.InterFamily
import com.example.ui.theme.LedgerTheme

@Composable
internal fun SettingsSectionGroup(
    title: String,
    trailingBadge: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val palette = LedgerTheme.palette
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title.uppercase(),
                fontFamily = InterFamily,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.4.sp,
                color = palette.ink3
            )
            trailingBadge?.invoke()
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .glassSurface(
                    shape = RoundedCornerShape(18.dp),
                    fillColor = palette.glassFill,
                    borderWidth = 1.dp,
                    shadowElevation = if (palette.isDark) 6.dp else 2.dp
                )
        ) {
            Column(content = content)
        }
    }
}

@Composable
internal fun SettingsActionRow(
    icon: ImageVector,
    iconTint: Color,
    iconBg: Color,
    title: String,
    subtitle: String,
    badgeText: String? = null,
    badgeContainer: Color = LedgerTheme.palette.paper3,
    badgeContent: Color = LedgerTheme.palette.ink2,
    onClick: () -> Unit,
    testTag: String? = null
) {
    val palette = LedgerTheme.palette
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(iconBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(19.dp))
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Text(
                    text = title,
                    fontFamily = InterFamily,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = palette.ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (badgeText != null) {
                    EditorialTag(badgeText, badgeContainer, badgeContent)
                }
            }
            Text(
                text = subtitle,
                fontFamily = InterFamily,
                fontSize = 12.sp,
                fontWeight = FontWeight.Normal,
                lineHeight = 16.sp,
                color = palette.ink3
            )
        }
        Icon(
            Icons.AutoMirrored.Outlined.KeyboardArrowRight,
            contentDescription = null,
            tint = palette.ink4,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
internal fun SettingsSwitchRow(
    icon: ImageVector,
    iconTint: Color,
    iconBg: Color,
    title: String,
    subtitle: String,
    checked: Boolean,
    enabled: Boolean = true,
    checkedTrackColor: Color = LedgerTheme.palette.sage,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String? = null
) {
    val palette = LedgerTheme.palette
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(iconBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = if (enabled) iconTint else palette.ink4,
                modifier = Modifier.size(19.dp)
            )
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = title,
                fontFamily = InterFamily,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (enabled) palette.ink else palette.ink3
            )
            Text(
                text = subtitle,
                fontFamily = InterFamily,
                fontSize = 12.sp,
                lineHeight = 16.sp,
                color = palette.ink3
            )
        }
        Switch(
            checked = checked,
            enabled = enabled,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = palette.paper2,
                checkedTrackColor = checkedTrackColor
            ),
            modifier = if (testTag != null) Modifier.testTag(testTag) else Modifier
        )
    }
}

@Composable
internal fun SettingsRowDivider() {
    HorizontalDivider(
        thickness = 1.dp,
        color = LedgerTheme.palette.line,
        modifier = Modifier.padding(start = 64.dp, end = 16.dp)
    )
}

@Composable
internal fun SecurityHealthHeroCard(
    report: SecurityHealthReport,
    onRunAction: (SecurityCheckAction) -> Unit
) {
    val palette = LedgerTheme.palette
    val animatedProgress by animateFloatAsState(
        targetValue = report.scoreFraction,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "security_health_bar"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .glassSurface(
                shape = RoundedCornerShape(20.dp),
                fillColor = palette.heroSurface.copy(alpha = 0.90f),
                sheenTop = Color(0x28F6F2E9),
                borderHighlight = palette.heroGold.copy(alpha = 0.56f),
                borderEdge = Color(0x24F6F2E9),
                borderWidth = 1.1.dp,
                shadowElevation = 10.dp
            )
            .testTag("settings_security_health_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .drawBehind {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(palette.heroGold.copy(alpha = 0.2f), Color.Transparent),
                            center = Offset(size.width * 0.9f, size.height * 0.12f),
                            radius = size.maxDimension * 0.6f
                        ),
                        center = Offset(size.width * 0.9f, size.height * 0.12f),
                        radius = size.maxDimension * 0.6f
                    )
                }
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            Icons.Outlined.Shield,
                            contentDescription = null,
                            tint = palette.heroGold,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "SECURITY HEALTH",
                            fontFamily = InterFamily,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 1.6.sp,
                            color = palette.heroGold
                        )
                    }
                    Text(
                        text = report.gradeLabel,
                        fontFamily = InstrumentSerifFamily,
                        fontSize = 28.sp,
                        lineHeight = 30.sp,
                        color = palette.heroOnSurface
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "${report.passedCount} / ${report.totalCount}",
                        fontFamily = InstrumentSerifFamily,
                        fontSize = 32.sp,
                        color = if (report.passedCount == report.totalCount) Color(0xFF7EC9A2) else palette.heroGold,
                        style = MaterialTheme.typography.headlineLarge.copy(fontFeatureSettings = "tnum")
                    )
                    Text(
                        text = "checks passed",
                        fontFamily = InterFamily,
                        fontSize = 10.5.sp,
                        color = palette.heroMuted
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(palette.heroLine)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animatedProgress.coerceIn(0.05f, 1f))
                        .height(6.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(
                            if (report.passedCount == report.totalCount) {
                                Color(0xFF7EC9A2)
                            } else {
                                palette.heroGold
                            }
                        )
                )
            }

            HorizontalDivider(thickness = 1.dp, color = palette.heroLine)

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                report.checks.forEach { check ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = if (check.passed) Icons.Outlined.CheckCircle else Icons.Outlined.ErrorOutline,
                            contentDescription = if (check.passed) "Passed" else "Action needed",
                            tint = if (check.passed) Color(0xFF7EC9A2) else palette.heroGold,
                            modifier = Modifier.size(18.dp)
                        )
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                            Text(
                                text = check.title,
                                fontFamily = InterFamily,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = palette.heroOnSurface
                            )
                            Text(
                                text = check.detail,
                                fontFamily = InterFamily,
                                fontSize = 11.5.sp,
                                lineHeight = 15.sp,
                                color = palette.heroMuted
                            )
                        }
                        if (!check.passed && check.actionLabel != null && check.action != SecurityCheckAction.NONE) {
                            Surface(
                                onClick = { onRunAction(check.action) },
                                shape = RoundedCornerShape(999.dp),
                                color = palette.heroGold.copy(alpha = 0.18f),
                                border = BorderStroke(1.dp, palette.heroGold.copy(alpha = 0.45f)),
                                modifier = Modifier.testTag("security_fix_${check.id}")
                            ) {
                                Text(
                                    text = check.actionLabel,
                                    fontFamily = InterFamily,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.heroGold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun TypographyPreviewCard() {
    val palette = LedgerTheme.palette
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .glassSurface(
                shape = RoundedCornerShape(12.dp),
                fillColor = palette.paper3.copy(alpha = if (palette.isDark) 0.55f else 0.72f),
                borderWidth = 1.dp
            )
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "TYPOGRAPHY PREVIEW",
                fontFamily = InterFamily,
                fontSize = 9.5.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.4.sp,
                color = palette.ink3
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Text(
                    text = "₹1,24,580.00",
                    fontFamily = InstrumentSerifFamily,
                    fontSize = 26.sp,
                    color = palette.ink,
                    style = MaterialTheme.typography.headlineMedium.copy(fontFeatureSettings = "tnum")
                )
                Text(
                    text = "Instrument Serif",
                    fontFamily = InterFamily,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = palette.amber
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Regular 400", fontFamily = InterFamily, fontWeight = FontWeight.Normal, fontSize = 11.5.sp, color = palette.ink3)
                Text("Medium 500", fontFamily = InterFamily, fontWeight = FontWeight.Medium, fontSize = 11.5.sp, color = palette.ink2)
                Text("Semi 600", fontFamily = InterFamily, fontWeight = FontWeight.SemiBold, fontSize = 11.5.sp, color = palette.ink)
                Text("Bold 700", fontFamily = InterFamily, fontWeight = FontWeight.Bold, fontSize = 11.5.sp, color = palette.ink)
            }
        }
    }
}

@Composable
internal fun SelfTestResultCard(
    visible: Boolean,
    passed: Boolean,
    summaryLine: String,
    detailsLine: String
) {
    val palette = LedgerTheme.palette
    AnimatedVisibility(visible = visible) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = if (passed) palette.sageSoft else palette.accentSoft,
            border = BorderStroke(
                1.dp,
                if (passed) palette.sage.copy(alpha = 0.35f) else palette.accent.copy(alpha = 0.35f)
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("settings_selftest_result")
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Top
            ) {
                Icon(
                    imageVector = if (passed) Icons.Outlined.CheckCircle else Icons.Outlined.ErrorOutline,
                    contentDescription = null,
                    tint = if (passed) palette.sage else palette.accent,
                    modifier = Modifier.size(18.dp).padding(top = 1.dp)
                )
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = summaryLine,
                        fontFamily = InterFamily,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (passed) palette.sage else palette.accent
                    )
                    Text(
                        text = detailsLine,
                        fontFamily = InterFamily,
                        fontSize = 11.5.sp,
                        lineHeight = 16.sp,
                        color = palette.ink2
                    )
                }
            }
        }
    }
}

@Composable
internal fun LiveStatusDot(active: Boolean, color: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(if (active) color else LedgerTheme.palette.ink4)
        )
        Text(
            text = if (active) "Active" else "Off",
            fontFamily = InterFamily,
            fontSize = 10.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (active) color else LedgerTheme.palette.ink3
        )
    }
}
