package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.AppLanguage
import com.example.data.AppStrings
import com.example.data.ExpenseEntity
import com.example.data.ExpenseRating
import com.example.data.Localization
import com.example.data.WeeklySummary
import com.example.ui.theme.LocalSnapColors
import com.example.ui.theme.PhotoBadgeBorder
import com.example.ui.theme.PhotoBadgeScrim
import kotlinx.coroutines.launch
import java.io.File
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
fun WeeklyScreen(
    userName: String,
    summary: WeeklySummary,
    language: AppLanguage,
    strings: AppStrings,
    onRateExpense: (Long, ExpenseRating) -> Unit,
    onToggleRating: (ExpenseEntity) -> Unit,
    onReEvaluateAll: () -> Unit
) {
    val colors = LocalSnapColors.current
    val weekRange = Localization.formatWeekRange(
        summary.weekStartMillis,
        summary.weekEndMillis,
        language
    )
    val totalFormatted = Localization.formatAmount(summary.totalVnd, language)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Personalized header + large weekly total
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 420.dp)
                .padding(top = 12.dp, bottom = 20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = strings.weeklyTitle(userName),
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.textSecondary
                )
                if (weekRange.isNotEmpty()) {
                    Text(
                        text = weekRange,
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.textSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = totalFormatted,
                style = MaterialTheme.typography.displayLarge,
                color = colors.textPrimary,
                modifier = Modifier.testTag("weekly_total_amount")
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = strings.itemsCount(summary.weekExpenses.size),
                style = MaterialTheme.typography.labelMedium,
                color = colors.textSecondary
            )
        }

        if (summary.weekExpenses.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 420.dp)
                    .clip(RoundedCornerShape(32.dp))
                    .background(colors.card)
                    .border(1.dp, colors.border, RoundedCornerShape(32.dp))
                    .padding(vertical = 48.dp, horizontal = 24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = strings.weeklyEmpty,
                    style = MaterialTheme.typography.bodyLarge,
                    color = colors.textSecondary,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            // Smooth morph between active review deck and completion banner
            AnimatedContent(
                targetState = summary.unratedExpenses.isNotEmpty(),
                transitionSpec = {
                    (fadeIn(tween(240, easing = FastOutSlowInEasing)) +
                        scaleIn(
                            initialScale = 0.96f,
                            animationSpec = tween(240, easing = FastOutSlowInEasing)
                        )) togetherWith
                        (fadeOut(tween(180, easing = FastOutSlowInEasing)) +
                            scaleOut(
                                targetScale = 0.96f,
                                animationSpec = tween(180, easing = FastOutSlowInEasing)
                            ))
                },
                label = "weekly_deck_state",
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 420.dp)
            ) { hasUnrated ->
                if (hasUnrated && summary.unratedExpenses.isNotEmpty()) {
                    val topExpense = summary.unratedExpenses.first()
                    val nextExpense = summary.unratedExpenses.getOrNull(1)

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = strings.unratedRemaining(summary.unratedExpenses.size),
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.textSecondary,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 12.dp)
                        )

                        key(topExpense.id) {
                            SwipeableReviewDeck(
                                topExpense = topExpense,
                                nextExpense = nextExpense,
                                language = language,
                                strings = strings,
                                onCommitRating = { rating -> onRateExpense(topExpense.id, rating) }
                            )
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(24.dp))
                            .background(colors.card)
                            .border(1.dp, colors.border, RoundedCornerShape(24.dp))
                            .padding(horizontal = 20.dp, vertical = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = strings.reviewDone,
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.textSecondary,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(colors.cardElevated)
                                .border(1.dp, colors.border, RoundedCornerShape(20.dp))
                                .clickable(onClick = onReEvaluateAll)
                                .padding(horizontal = 16.dp, vertical = 10.dp)
                                .testTag("reevaluate_all_button")
                        ) {
                            Text(
                                text = strings.reEvaluateAll,
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.accent
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Section B: Weekly Summary Card
            WeeklySummaryCard(
                summary = summary,
                language = language,
                strings = strings,
                onReEvaluateAll = onReEvaluateAll
            )

            // Section C: Individual quick re-evaluation list
            if (summary.ratedExpenses.isNotEmpty()) {
                Spacer(modifier = Modifier.height(16.dp))
                RatedItemsReEvaluateSection(
                    ratedExpenses = summary.ratedExpenses,
                    language = language,
                    strings = strings,
                    onToggleRating = onToggleRating
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun SwipeableReviewDeck(
    topExpense: ExpenseEntity,
    nextExpense: ExpenseEntity?,
    language: AppLanguage,
    strings: AppStrings,
    onCommitRating: (ExpenseRating) -> Unit
) {
    val colors = LocalSnapColors.current
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val thresholdPx = with(density) { 105.dp.toPx() }
    val flyOutPx = with(density) { 520.dp.toPx() }
    val offsetX = remember { Animatable(0f) }
    val entranceScale = remember { Animatable(0.94f) }

    LaunchedEffect(topExpense.id) {
        entranceScale.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioLowBouncy,
                stiffness = Spring.StiffnessMediumLow
            )
        )
    }

    val progress = (offsetX.value / thresholdPx).coerceIn(-1f, 1f)
    val swipeBorderColor = when {
        progress > 0.08f -> colors.worthIt.copy(alpha = (0.35f + 0.65f * progress).coerceIn(0f, 1f))
        progress < -0.08f -> colors.regret.copy(alpha = (0.35f + 0.65f * abs(progress)).coerceIn(0f, 1f))
        else -> colors.border
    }

    fun animateAndCommit(rating: ExpenseRating) {
        scope.launch {
            val targetX = if (rating == ExpenseRating.WORTH_IT) flyOutPx else -flyOutPx
            offsetX.animateTo(
                targetValue = targetX,
                animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing)
            )
            onCommitRating(rating)
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 336.dp)
                .aspectRatio(1f),
            contentAlignment = Alignment.Center
        ) {
            // Subtle preview of next card rising dynamically as top card drags
            if (nextExpense != null) {
                val dragLift = abs(progress).coerceIn(0f, 1f)
                val backScale = 0.94f + (0.06f * dragLift)
                val backAlpha = 0.52f + (0.48f * dragLift)
                val backOffsetY = (10f * (1f - dragLift)).dp

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .offset(y = backOffsetY)
                        .scale(backScale)
                        .alpha(backAlpha)
                        .clip(RoundedCornerShape(32.dp))
                        .background(colors.card)
                        .border(1.dp, colors.border, RoundedCornerShape(32.dp))
                ) {
                    AsyncImage(
                        model = File(nextExpense.imagePath),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            // Active draggable top review card
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .scale(entranceScale.value)
                    .offset { IntOffset(offsetX.value.roundToInt(), 0) }
                    .graphicsLayer {
                        rotationZ = (offsetX.value / 26f).coerceIn(-12f, 12f)
                    }
                    .clip(RoundedCornerShape(32.dp))
                    .background(colors.card)
                    .border(
                        width = if (abs(progress) > 0.08f) 2.5.dp else 1.dp,
                        color = swipeBorderColor,
                        shape = RoundedCornerShape(32.dp)
                    )
                    .pointerInput(topExpense.id) {
                        detectHorizontalDragGestures(
                            onDragEnd = {
                                scope.launch {
                                    when {
                                        offsetX.value >= thresholdPx -> animateAndCommit(ExpenseRating.WORTH_IT)
                                        offsetX.value <= -thresholdPx -> animateAndCommit(ExpenseRating.REGRET)
                                        else -> offsetX.animateTo(
                                            targetValue = 0f,
                                            animationSpec = spring(
                                                dampingRatio = Spring.DampingRatioLowBouncy,
                                                stiffness = Spring.StiffnessMedium
                                            )
                                        )
                                    }
                                }
                            },
                            onDragCancel = {
                                scope.launch {
                                    offsetX.animateTo(0f, spring())
                                }
                            },
                            onHorizontalDrag = { change, dragAmount ->
                                change.consume()
                                scope.launch {
                                    offsetX.snapTo(offsetX.value + dragAmount)
                                }
                            }
                        )
                    }
                    .testTag("weekly_review_card")
            ) {
                AsyncImage(
                    model = File(topExpense.imagePath),
                    contentDescription = stringResource(R.string.cd_expense_photo),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                // Bottom gradient scrim for price & timestamp
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(110.dp)
                        .align(Alignment.BottomCenter)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.8f))
                            )
                        )
                )

                // Swipe directional pure-text stamp
                if (abs(progress) > 0.14f) {
                    val isWorth = progress > 0f
                    val stampColor = if (isWorth) colors.worthIt else colors.regret
                    val stampLabel = if (isWorth) strings.worthIt else strings.regret
                    Box(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .alpha(abs(progress).coerceIn(0f, 1f))
                            .clip(RoundedCornerShape(22.dp))
                            .background(PhotoBadgeScrim)
                            .border(2.dp, stampColor, RoundedCornerShape(22.dp))
                            .padding(horizontal = 24.dp, vertical = 12.dp)
                    ) {
                        Text(
                            text = stampLabel,
                            style = MaterialTheme.typography.headlineMedium,
                            color = stampColor
                        )
                    }
                }

                // Price + time overlay
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(18.dp))
                            .background(PhotoBadgeScrim)
                            .border(1.dp, PhotoBadgeBorder, RoundedCornerShape(18.dp))
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = Localization.formatAmount(topExpense.amountVnd, language),
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White
                        )
                    }

                    Text(
                        text = Localization.formatTimestamp(topExpense.createdAtMillis, language),
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Two pure-text action buttons with spring press feedback (zero emoji, zero icons)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 336.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            EvaluationActionPill(
                label = strings.regret,
                tint = colors.regret,
                onClick = { animateAndCommit(ExpenseRating.REGRET) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("rate_regret_button")
            )
            EvaluationActionPill(
                label = strings.worthIt,
                tint = colors.worthIt,
                onClick = { animateAndCommit(ExpenseRating.WORTH_IT) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("rate_worth_it_button")
            )
        }
    }
}

@Composable
private fun EvaluationActionPill(
    label: String,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.94f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "eval_pill_scale"
    )

    Box(
        modifier = modifier
            .height(54.dp)
            .scale(scale)
            .clip(RoundedCornerShape(27.dp))
            .background(tint.copy(alpha = if (isPressed) 0.24f else 0.14f))
            .border(1.5.dp, tint.copy(alpha = 0.75f), RoundedCornerShape(27.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium,
            color = tint
        )
    }
}

@Composable
private fun WeeklySummaryCard(
    summary: WeeklySummary,
    language: AppLanguage,
    strings: AppStrings,
    onReEvaluateAll: () -> Unit
) {
    val colors = LocalSnapColors.current
    val hasRatings = summary.ratedExpenses.isNotEmpty()
    val worthFraction by animateFloatAsState(
        targetValue = if (hasRatings) summary.worthItPercent / 100f else 0f,
        animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing),
        label = "worth_fraction"
    )
    val regretFraction by animateFloatAsState(
        targetValue = if (hasRatings) summary.regretPercent / 100f else 0f,
        animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing),
        label = "regret_fraction"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 420.dp)
            .clip(RoundedCornerShape(28.dp))
            .background(colors.card)
            .border(1.dp, colors.border, RoundedCornerShape(28.dp))
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = strings.summaryTitle,
                style = MaterialTheme.typography.titleLarge,
                color = colors.textPrimary
            )
            if (hasRatings && summary.unratedExpenses.isNotEmpty()) {
                Text(
                    text = strings.reEvaluateAll,
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.accent,
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onReEvaluateAll)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }

        // Percentage ratio bar (Worth It vs Regret)
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(12.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(colors.cardElevated)
            ) {
                if (worthFraction > 0.005f) {
                    Box(
                        modifier = Modifier
                            .weight(worthFraction)
                            .fillMaxHeight()
                            .background(colors.worthIt)
                    )
                }
                if (regretFraction > 0.005f) {
                    Box(
                        modifier = Modifier
                            .weight(regretFraction)
                            .fillMaxHeight()
                            .background(colors.regret)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "${strings.worthIt}  ${summary.worthItPercent}%",
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.worthIt
                    )
                    Text(
                        text = Localization.formatAmount(summary.worthItVnd, language),
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.textSecondary
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "${strings.regret}  ${summary.regretPercent}%",
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.regret
                    )
                    Text(
                        text = Localization.formatAmount(summary.regretVnd, language),
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.textSecondary
                    )
                }
            }
        }

        // Highest value item of the week
        summary.highestExpense?.let { highest ->
            HorizontalDivider(color = colors.border, thickness = 1.dp)

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                AsyncImage(
                    model = File(highest.imagePath),
                    contentDescription = stringResource(R.string.cd_expense_photo),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(colors.cardElevated)
                        .border(1.dp, colors.border, RoundedCornerShape(18.dp))
                )

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.highestExpenseLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.textSecondary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = Localization.formatAmount(highest.amountVnd, language),
                        style = MaterialTheme.typography.titleLarge,
                        color = colors.textPrimary
                    )
                    Text(
                        text = Localization.formatTimestamp(highest.createdAtMillis, language),
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.textSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun RatedItemsReEvaluateSection(
    ratedExpenses: List<ExpenseEntity>,
    language: AppLanguage,
    strings: AppStrings,
    onToggleRating: (ExpenseEntity) -> Unit
) {
    val colors = LocalSnapColors.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 420.dp)
            .clip(RoundedCornerShape(28.dp))
            .background(colors.card)
            .border(1.dp, colors.border, RoundedCornerShape(28.dp))
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = strings.tapToSwitchRating,
            style = MaterialTheme.typography.labelMedium,
            color = colors.textSecondary
        )

        ratedExpenses.forEachIndexed { index, expense ->
            val isWorth = expense.parsedRating == ExpenseRating.WORTH_IT
            val pillColor by animateColorAsState(
                targetValue = if (isWorth) colors.worthIt else colors.regret,
                animationSpec = tween(220, easing = FastOutSlowInEasing),
                label = "rated_pill_color_${expense.id}"
            )
            val pillText = if (isWorth) strings.worthIt else strings.regret

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .clickable { onToggleRating(expense) }
                    .padding(vertical = 4.dp)
                    .testTag("toggle_rating_${expense.id}"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AsyncImage(
                    model = File(expense.imagePath),
                    contentDescription = stringResource(R.string.cd_expense_photo),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(colors.cardElevated)
                )

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = Localization.formatAmount(expense.amountVnd, language),
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.textPrimary
                    )
                    Text(
                        text = Localization.formatTimestamp(expense.createdAtMillis, language),
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.textSecondary
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(pillColor.copy(alpha = 0.14f))
                        .border(1.dp, pillColor.copy(alpha = 0.7f), RoundedCornerShape(16.dp))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = pillText,
                        style = MaterialTheme.typography.labelMedium,
                        color = pillColor
                    )
                }
            }

            if (index < ratedExpenses.lastIndex) {
                HorizontalDivider(color = colors.border.copy(alpha = 0.6f), thickness = 1.dp)
            }
        }
    }
}
