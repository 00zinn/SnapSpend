package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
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
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.ViewAgenda
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.AppLanguage
import com.example.data.AppStrings
import com.example.data.ExpenseEntity
import com.example.data.ExpenseRating
import com.example.data.Localization
import com.example.ui.theme.LocalSnapColors
import com.example.ui.theme.PhotoBadgeBorder
import com.example.ui.theme.PhotoBadgeScrim
import java.io.File
import kotlin.math.absoluteValue

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    expenses: List<ExpenseEntity>,
    language: AppLanguage,
    strings: AppStrings,
    onSavePhoto: (ExpenseEntity) -> Unit,
    onDeleteExpense: (ExpenseEntity) -> Unit
) {
    val colors = LocalSnapColors.current
    var isGridMode by rememberSaveable { mutableStateOf(false) }
    var targetFeedPage by rememberSaveable { mutableIntStateOf(0) }
    var actionMenuExpense by remember { mutableStateOf<ExpenseEntity?>(null) }
    var pendingDeleteExpense by remember { mutableStateOf<ExpenseEntity?>(null) }

    if (isGridMode) {
        BackHandler { isGridMode = false }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Consistent 60dp symmetrical header with animated layout switch
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 420.dp)
                .height(60.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = strings.historyTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    color = colors.textPrimary
                )
                Text(
                    text = strings.itemsCount(expenses.size),
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.textSecondary
                )
            }

            IconButton(
                onClick = { isGridMode = !isGridMode },
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(colors.card)
                    .border(1.dp, colors.border, CircleShape)
                    .testTag("history_toggle_view_button")
            ) {
                AnimatedContent(
                    targetState = isGridMode,
                    transitionSpec = {
                        (fadeIn(tween(180)) + scaleIn(initialScale = 0.85f, animationSpec = tween(180)))
                            .togetherWith(
                                fadeOut(tween(140)) + scaleOut(targetScale = 0.85f, animationSpec = tween(140))
                            )
                    },
                    label = "history_toggle_icon"
                ) { grid ->
                    Icon(
                        imageVector = if (grid) Icons.Outlined.ViewAgenda else Icons.Outlined.GridView,
                        contentDescription = stringResource(R.string.cd_toggle_view),
                        tint = colors.textPrimary,
                        modifier = Modifier.size(21.dp)
                    )
                }
            }
        }

        if (expenses.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 320.dp)
                        .clip(RoundedCornerShape(32.dp))
                        .background(colors.card)
                        .border(1.dp, colors.border, RoundedCornerShape(32.dp))
                        .padding(vertical = 48.dp, horizontal = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = strings.historyEmpty,
                        style = MaterialTheme.typography.bodyLarge,
                        color = colors.textSecondary
                    )
                }
            }
        } else {
            // Smooth scale + fade transition between Locket Vertical Feed and 3-Column Grid
            AnimatedContent(
                targetState = isGridMode,
                transitionSpec = {
                    (fadeIn(tween(240, easing = FastOutSlowInEasing)) +
                        scaleIn(
                            initialScale = 0.95f,
                            animationSpec = tween(240, easing = FastOutSlowInEasing)
                        )) togetherWith
                        (fadeOut(tween(180, easing = FastOutSlowInEasing)) +
                            scaleOut(
                                targetScale = 0.95f,
                                animationSpec = tween(180, easing = FastOutSlowInEasing)
                            ))
                },
                label = "history_mode_switch",
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .widthIn(max = 420.dp)
            ) { gridMode ->
                if (gridMode) {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(3),
                        contentPadding = PaddingValues(top = 8.dp, bottom = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("history_grid")
                    ) {
                        itemsIndexed(
                            items = expenses,
                            key = { _, item -> item.id }
                        ) { index, expense ->
                            HistoryGridTile(
                                expense = expense,
                                language = language,
                                onClick = {
                                    targetFeedPage = index
                                    isGridMode = false
                                },
                                onLongPress = { actionMenuExpense = expense }
                            )
                        }
                    }
                } else {
                    val safeInitial = targetFeedPage.coerceIn(0, (expenses.size - 1).coerceAtLeast(0))
                    val pagerState = rememberPagerState(
                        initialPage = safeInitial,
                        pageCount = { expenses.size }
                    )

                    LaunchedEffect(targetFeedPage, expenses.size) {
                        val bounded = targetFeedPage.coerceIn(0, (expenses.size - 1).coerceAtLeast(0))
                        if (pagerState.currentPage != bounded) {
                            pagerState.scrollToPage(bounded)
                        }
                    }

                    VerticalPager(
                        state = pagerState,
                        beyondViewportPageCount = 1,
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("history_vertical_pager")
                    ) { page ->
                        val expense = expenses[page]
                        val pageOffset = (
                            (pagerState.currentPage - page) + pagerState.currentPageOffsetFraction
                            ).absoluteValue.coerceIn(0f, 1f)
                        val cardScale = 1f - (0.09f * pageOffset)
                        val cardAlpha = 1f - (0.42f * pageOffset)

                        LaunchedEffect(pagerState.currentPage) {
                            targetFeedPage = pagerState.currentPage
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    scaleX = cardScale
                                    scaleY = cardScale
                                    alpha = cardAlpha
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            LocketExpenseCard(
                                expense = expense,
                                pageIndex = page,
                                totalCount = expenses.size,
                                language = language,
                                strings = strings,
                                onLongPress = { actionMenuExpense = expense }
                            )
                        }
                    }
                }
            }
        }
    }

    // Minimalist long-press action sheet with exactly 2 actions: Save photo & Delete
    actionMenuExpense?.let { selectedExpense ->
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { actionMenuExpense = null },
            sheetState = sheetState,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            containerColor = colors.card,
            scrimColor = Color.Black.copy(alpha = 0.62f),
            dragHandle = {
                Box(
                    modifier = Modifier
                        .padding(top = 12.dp, bottom = 8.dp)
                        .size(width = 38.dp, height = 4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(colors.border)
                )
            }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp)
                    .padding(top = 6.dp, bottom = 20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Compact selected item header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AsyncImage(
                        model = File(selectedExpense.imagePath),
                        contentDescription = stringResource(R.string.cd_expense_photo),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .border(1.dp, colors.border, RoundedCornerShape(14.dp))
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = Localization.formatAmount(selectedExpense.amountVnd, language),
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.textPrimary
                        )
                        Text(
                            text = Localization.formatTimestamp(selectedExpense.createdAtMillis, language),
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.textSecondary
                        )
                    }
                }

                HorizontalDivider(
                    color = colors.border,
                    thickness = 1.dp,
                    modifier = Modifier.padding(vertical = 2.dp)
                )

                HistoryActionRow(
                    icon = Icons.Outlined.Download,
                    label = strings.savePhotoToDevice,
                    tint = colors.textPrimary,
                    backgroundColor = colors.background,
                    borderColor = colors.border,
                    testTag = "history_action_save",
                    onClick = {
                        actionMenuExpense = null
                        onSavePhoto(selectedExpense)
                    }
                )

                HistoryActionRow(
                    icon = Icons.Outlined.DeleteOutline,
                    label = strings.delete,
                    tint = colors.regret,
                    backgroundColor = colors.regret.copy(alpha = 0.08f),
                    borderColor = colors.regret.copy(alpha = 0.28f),
                    testTag = "history_action_delete",
                    onClick = {
                        actionMenuExpense = null
                        pendingDeleteExpense = selectedExpense
                    }
                )
            }
        }
    }

    pendingDeleteExpense?.let { expenseToDelete ->
        AlertDialog(
            onDismissRequest = { pendingDeleteExpense = null },
            containerColor = colors.card,
            titleContentColor = colors.textPrimary,
            textContentColor = colors.textSecondary,
            shape = RoundedCornerShape(28.dp),
            title = {
                Text(
                    text = strings.deleteTitle,
                    style = MaterialTheme.typography.titleLarge
                )
            },
            text = {
                Text(
                    text = strings.deleteConfirm,
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            dismissButton = {
                TextButton(
                    onClick = { pendingDeleteExpense = null },
                    modifier = Modifier.testTag("delete_cancel_button")
                ) {
                    Text(
                        text = strings.cancel,
                        color = colors.textSecondary
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteExpense(expenseToDelete)
                        pendingDeleteExpense = null
                    },
                    modifier = Modifier.testTag("delete_confirm_button")
                ) {
                    Text(
                        text = strings.delete,
                        color = colors.regret
                    )
                }
            }
        )
    }
}

@Composable
private fun HistoryActionRow(
    icon: ImageVector,
    label: String,
    tint: Color,
    backgroundColor: Color,
    borderColor: Color,
    testTag: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(backgroundColor)
            .border(1.dp, borderColor, RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = tint,
            modifier = Modifier.size(22.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium,
            color = tint
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun LocketExpenseCard(
    expense: ExpenseEntity,
    pageIndex: Int,
    totalCount: Int,
    language: AppLanguage,
    strings: AppStrings,
    onLongPress: () -> Unit
) {
    val colors = LocalSnapColors.current
    val haptic = LocalHapticFeedback.current
    val amountText = Localization.formatAmount(expense.amountVnd, language)
    val timeText = Localization.formatTimestamp(expense.createdAtMillis, language)
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed) 0.97f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "feed_card_press_scale"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 392.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .scale(pressScale)
                .clip(RoundedCornerShape(32.dp))
                .background(colors.card)
                .border(1.dp, colors.border, RoundedCornerShape(32.dp))
                .combinedClickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = {},
                    onLongClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onLongPress()
                    }
                )
                .testTag("history_photo_card_${expense.id}")
        ) {
            AsyncImage(
                model = File(expense.imagePath),
                contentDescription = stringResource(R.string.cd_expense_photo),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            // Bottom gradient scrim for crisp text legibility
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.78f))
                        )
                    )
            )

            // Subtle page counter top-left
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(14.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(PhotoBadgeScrim)
                    .border(1.dp, PhotoBadgeBorder, RoundedCornerShape(16.dp))
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "${pageIndex + 1} / $totalCount",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.9f)
                )
            }

            // Price badge + optional rating pill bottom-center
            Row(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(PhotoBadgeScrim)
                        .border(1.dp, PhotoBadgeBorder, RoundedCornerShape(20.dp))
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = amountText,
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White
                    )
                }

                when (expense.parsedRating) {
                    ExpenseRating.WORTH_IT -> {
                        RatingTagPill(label = strings.worthIt, tint = colors.worthIt)
                    }
                    ExpenseRating.REGRET -> {
                        RatingTagPill(label = strings.regret, tint = colors.regret)
                    }
                    ExpenseRating.UNRATED -> Unit
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = timeText,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.textSecondary
        )
    }
}

@Composable
private fun RatingTagPill(label: String, tint: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(tint.copy(alpha = 0.2f))
            .border(1.dp, tint.copy(alpha = 0.7f), RoundedCornerShape(16.dp))
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = Color.White
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun HistoryGridTile(
    expense: ExpenseEntity,
    language: AppLanguage,
    onClick: () -> Unit,
    onLongPress: () -> Unit
) {
    val colors = LocalSnapColors.current
    val haptic = LocalHapticFeedback.current
    val compactAmount = Localization.formatAmount(expense.amountVnd, language, compact = true)
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.94f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "grid_tile_scale"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .scale(scale)
            .clip(RoundedCornerShape(18.dp))
            .background(colors.card)
            .border(1.dp, colors.border, RoundedCornerShape(18.dp))
            .combinedClickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
                onLongClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onLongPress()
                }
            )
            .testTag("grid_expense_${expense.id}")
    ) {
        AsyncImage(
            model = File(expense.imagePath),
            contentDescription = stringResource(R.string.cd_expense_photo),
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.78f))
                    )
                )
        )

        Text(
            text = compactAmount,
            style = MaterialTheme.typography.labelMedium,
            color = Color.White,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(horizontal = 8.dp, vertical = 6.dp)
        )

        val dotColor = when (expense.parsedRating) {
            ExpenseRating.WORTH_IT -> colors.worthIt
            ExpenseRating.REGRET -> colors.regret
            ExpenseRating.UNRATED -> null
        }
        if (dotColor != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp)
                    .size(9.dp)
                    .clip(CircleShape)
                    .background(dotColor)
                    .border(1.dp, Color.Black.copy(alpha = 0.5f), CircleShape)
            )
        }
    }
}
