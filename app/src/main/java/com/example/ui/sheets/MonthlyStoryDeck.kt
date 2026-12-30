package com.example.ui.sheets

import android.content.Intent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.CurrencyOption
import com.example.data.MoneyFormat
import com.example.ui.components.displayAmount
import com.example.ui.state.MonthlyStoryState
import com.example.ui.theme.InstrumentSerifFamily
import com.example.ui.theme.InterFamily
import com.example.ui.theme.LedgerTheme

@Composable
fun MonthlyStoryDeckDialog(
    story: MonthlyStoryState,
    currency: CurrencyOption,
    onDismiss: () -> Unit
) {
    val palette = LedgerTheme.palette
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    var chapter by remember { mutableIntStateOf(0) }
    val totalChapters = 5

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(Color(0xFF171512), Color(0xFF0C0B0A))))
                .drawBehind {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(palette.heroGold.copy(alpha = 0.22f), Color.Transparent),
                            center = Offset(size.width * 0.85f, size.height * 0.16f),
                            radius = size.maxDimension * 0.55f
                        ),
                        center = Offset(size.width * 0.85f, size.height * 0.16f),
                        radius = size.maxDimension * 0.55f
                    )
                }
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 22.dp, vertical = 16.dp)
                .testTag("monthly_story_deck")
        ) {
            Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
                // Top Progress Bars + Close
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        repeat(totalChapters) { idx ->
                            val frac by animateFloatAsState(
                                targetValue = when {
                                    idx <= chapter -> 1f
                                    else -> 0f
                                },
                                animationSpec = spring(),
                                label = "story_bar_$idx"
                            )
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(3.dp)
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(palette.heroLine)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(frac)
                                        .height(3.dp)
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(palette.heroGold)
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "COFFER LETTER · ${story.monthLabel.uppercase()}",
                            fontFamily = InterFamily,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 1.6.sp,
                            color = palette.heroGold
                        )
                        IconButton(onClick = onDismiss, modifier = Modifier.testTag("story_close_button")) {
                            Icon(Icons.Outlined.Close, contentDescription = "Close story", tint = palette.heroOnSurface)
                        }
                    }
                }

                // Chapter Content with Spring Slide
                AnimatedContent(
                    targetState = chapter,
                    transitionSpec = {
                        val dir = if (targetState > initialState) 1 else -1
                        (fadeIn() + slideInHorizontally { it * dir / 6 })
                            .togetherWith(fadeOut() + slideOutHorizontally { -it * dir / 6 })
                    },
                    label = "story_chapter",
                    modifier = Modifier.weight(1f).fillMaxWidth()
                ) { idx ->
                    Column(
                        modifier = Modifier.fillMaxSize().padding(vertical = 28.dp),
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "CHAPTER 0${idx + 1} / 0$totalChapters",
                            fontFamily = InterFamily,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 1.6.sp,
                            color = palette.heroMuted
                        )
                        Spacer(Modifier.height(14.dp))

                        when (idx) {
                            0 -> {
                                Text(
                                    text = "Net Cash Flow",
                                    fontFamily = InstrumentSerifFamily,
                                    fontSize = 26.sp,
                                    fontStyle = FontStyle.Italic,
                                    color = palette.heroGold
                                )
                                Text(
                                    text = displayAmount(story.netCents, currency, signed = true, includeDecimalsWhenWhole = false),
                                    fontFamily = InstrumentSerifFamily,
                                    fontSize = 54.sp,
                                    lineHeight = 56.sp,
                                    color = if (story.netCents >= 0L) Color(0xFF7EC9A2) else Color(0xFFE88675),
                                    style = MaterialTheme.typography.displayLarge.copy(fontFeatureSettings = "tnum")
                                )
                                Spacer(Modifier.height(22.dp))
                                StoryRow("Total Inflows", displayAmount(story.incomeCents, currency, includeDecimalsWhenWhole = false), Color(0xFF7EC9A2))
                                HorizontalDivider(thickness = 1.dp, color = palette.heroLine, modifier = Modifier.padding(vertical = 10.dp))
                                StoryRow("Total Outflows", displayAmount(story.expenseCents, currency, includeDecimalsWhenWhole = false), Color(0xFFE88675))
                                HorizontalDivider(thickness = 1.dp, color = palette.heroLine, modifier = Modifier.padding(vertical = 10.dp))
                                StoryRow("Savings Rate", "${story.savingsRatePercent}%", palette.heroGold)
                            }
                            1 -> {
                                Text(
                                    text = "Where it went most",
                                    fontFamily = InstrumentSerifFamily,
                                    fontSize = 26.sp,
                                    fontStyle = FontStyle.Italic,
                                    color = palette.heroGold
                                )
                                Text(
                                    text = story.topCategoryLabel ?: "No spend yet",
                                    fontFamily = InstrumentSerifFamily,
                                    fontSize = 48.sp,
                                    lineHeight = 50.sp,
                                    color = palette.heroOnSurface
                                )
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = if (story.topCategoryLabel != null) {
                                        "${displayAmount(story.topCategoryCents, currency, includeDecimalsWhenWhole = false)} · ${story.topCategorySharePercent}% of all outflows"
                                    } else "Record an expense to illuminate your spending mix.",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = palette.heroMuted
                                )
                                if (story.topMerchantName != null) {
                                    Spacer(Modifier.height(26.dp))
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = Color(0xFF1F1D19),
                                        border = BorderStroke(1.dp, palette.heroLine),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Text("TOP MERCHANT", fontFamily = InterFamily, fontSize = 9.5.sp, letterSpacing = 1.3.sp, color = palette.heroMuted)
                                            Text(story.topMerchantName, fontFamily = InstrumentSerifFamily, fontSize = 26.sp, color = palette.heroOnSurface)
                                            Text(displayAmount(story.topMerchantCents, currency, includeDecimalsWhenWhole = false), fontFamily = InterFamily, fontSize = 13.sp, color = palette.heroGold)
                                        }
                                    }
                                }
                            }
                            2 -> {
                                Text(
                                    text = "Your quietest rhythm",
                                    fontFamily = InstrumentSerifFamily,
                                    fontSize = 26.sp,
                                    fontStyle = FontStyle.Italic,
                                    color = palette.heroGold
                                )
                                Text(
                                    text = "${story.bestNoSpendStreak} days",
                                    fontFamily = InstrumentSerifFamily,
                                    fontSize = 54.sp,
                                    color = palette.heroOnSurface
                                )
                                Text(
                                    text = "Longest no-spend streak across ${story.noSpendDaysCount} quiet days this month.",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = palette.heroMuted
                                )
                                if (story.heaviestDayLabel != null) {
                                    Spacer(Modifier.height(24.dp))
                                    StoryRow(
                                        label = "Heaviest Day (${story.heaviestDayLabel})",
                                        value = displayAmount(story.heaviestDayCents, currency, includeDecimalsWhenWhole = false),
                                        valueColor = Color(0xFFE88675)
                                    )
                                }
                            }
                            3 -> {
                                Text(
                                    text = "Liquidity & Strength",
                                    fontFamily = InstrumentSerifFamily,
                                    fontSize = 26.sp,
                                    fontStyle = FontStyle.Italic,
                                    color = palette.heroGold
                                )
                                Text(
                                    text = displayAmount(story.netWorthCents, currency, includeDecimalsWhenWhole = false),
                                    fontFamily = InstrumentSerifFamily,
                                    fontSize = 50.sp,
                                    lineHeight = 52.sp,
                                    color = palette.heroOnSurface,
                                    style = MaterialTheme.typography.displayLarge.copy(fontFeatureSettings = "tnum")
                                )
                                Text(
                                    text = "Live net worth across wallets, assets & liabilities.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = palette.heroMuted
                                )
                                Spacer(Modifier.height(24.dp))
                                StoryRow(
                                    label = "Estimated Cash Runway",
                                    value = story.runwayDays?.let { "$it days" } ?: "—",
                                    valueColor = palette.heroGold
                                )
                                HorizontalDivider(thickness = 1.dp, color = palette.heroLine, modifier = Modifier.padding(vertical = 10.dp))
                                StoryRow("Logged Entries", "${story.txCount}", palette.heroOnSurface)
                            }
                            else -> {
                                Text(
                                    text = story.headlineVerdict,
                                    fontFamily = InstrumentSerifFamily,
                                    fontSize = 44.sp,
                                    lineHeight = 46.sp,
                                    color = palette.heroOnSurface
                                )
                                Spacer(Modifier.height(14.dp))
                                Text(
                                    text = story.takeawayLine,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = palette.heroMuted,
                                    lineHeight = 24.sp
                                )
                                Spacer(Modifier.height(28.dp))
                                Surface(
                                    onClick = {
                                        val shareText = buildString {
                                            appendLine("Coffer · ${story.monthLabel} Money Story")
                                            appendLine("Net Flow: ${MoneyFormat.formatSignedCents(story.netCents, currency)}")
                                            appendLine("Savings Rate: ${story.savingsRatePercent}%")
                                            story.topCategoryLabel?.let { appendLine("Top Category: $it (${story.topCategorySharePercent}%)") }
                                            appendLine("Best No-Spend Streak: ${story.bestNoSpendStreak} days")
                                            appendLine("Verdict: ${story.headlineVerdict}")
                                        }
                                        val send = Intent(Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(Intent.EXTRA_TEXT, shareText)
                                        }
                                        context.startActivity(Intent.createChooser(send, "Share Money Story"))
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    color = palette.heroGold,
                                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("story_share_button")
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center,
                                        modifier = Modifier.fillMaxSize()
                                    ) {
                                        Icon(Icons.Outlined.Share, contentDescription = null, tint = Color(0xFF141311), modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.size(8.dp))
                                        Text(
                                            text = "SHARE SUMMARY",
                                            fontFamily = InterFamily,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            letterSpacing = 1.4.sp,
                                            color = Color(0xFF141311)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Bottom Prev / Next Controls
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        onClick = {
                            if (chapter > 0) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                chapter -= 1
                            }
                        },
                        enabled = chapter > 0,
                        shape = CircleShape,
                        color = Color(0xFF1F1D19),
                        border = BorderStroke(1.dp, palette.heroLine),
                        modifier = Modifier.size(52.dp).testTag("story_prev_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.AutoMirrored.Outlined.KeyboardArrowLeft,
                                contentDescription = "Previous chapter",
                                tint = if (chapter > 0) palette.heroOnSurface else palette.heroMuted.copy(alpha = 0.4f)
                            )
                        }
                    }

                    Text(
                        text = if (chapter == totalChapters - 1) "Tap Done to return" else "Tap next chapter",
                        fontFamily = InterFamily,
                        fontSize = 11.5.sp,
                        color = palette.heroMuted
                    )

                    Surface(
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            if (chapter < totalChapters - 1) chapter += 1 else onDismiss()
                        },
                        shape = CircleShape,
                        color = palette.heroGold,
                        modifier = Modifier.size(52.dp).testTag("story_next_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (chapter < totalChapters - 1) Icons.AutoMirrored.Outlined.KeyboardArrowRight else Icons.Outlined.Close,
                                contentDescription = if (chapter < totalChapters - 1) "Next chapter" else "Done",
                                tint = Color(0xFF141311)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StoryRow(label: String, value: String, valueColor: Color) {
    val palette = LedgerTheme.palette
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, fontFamily = InterFamily, fontSize = 13.5.sp, color = palette.heroMuted)
        Text(
            text = value,
            fontFamily = InstrumentSerifFamily,
            fontSize = 24.sp,
            color = valueColor,
            style = MaterialTheme.typography.titleLarge.copy(fontFeatureSettings = "tnum")
        )
    }
}
