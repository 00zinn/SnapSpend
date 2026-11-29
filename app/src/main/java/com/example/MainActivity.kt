package com.example

import android.app.Activity
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DonutSmall
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.ViewCarousel
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.AppStrings
import com.example.data.Localization
import com.example.data.MainTab
import com.example.ui.SnapSpendViewModel
import com.example.ui.screens.CaptureScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.WeeklyScreen
import com.example.ui.theme.LightTextPrimary
import com.example.ui.theme.LightTextSecondary
import com.example.ui.theme.LocalSnapColors
import com.example.ui.theme.SnapSpendTheme
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            val viewModel: SnapSpendViewModel = viewModel()
            SnapSpendApp(viewModel = viewModel)
        }
    }
}

@Composable
fun SnapSpendApp(viewModel: SnapSpendViewModel) {
    val settings by viewModel.userSettings.collectAsStateWithLifecycle()
    val allExpenses by viewModel.allExpenses.collectAsStateWithLifecycle()
    val weeklySummary by viewModel.weeklySummary.collectAsStateWithLifecycle()
    val activeTab by viewModel.activeTab.collectAsStateWithLifecycle()
    val isSettingsOpen by viewModel.isSettingsOpen.collectAsStateWithLifecycle()
    val isFrontFlashActive by viewModel.isFrontFlashActive.collectAsStateWithLifecycle()
    val captureDraft by viewModel.captureDraft.collectAsStateWithLifecycle()
    val isProcessingPhoto by viewModel.isProcessingPhoto.collectAsStateWithLifecycle()
    val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()

    val effectiveFrontFlash = isFrontFlashActive &&
        activeTab == MainTab.CAPTURE &&
        !isSettingsOpen &&
        captureDraft == null &&
        settings.userName.isNotBlank()

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val insetsController = WindowCompat.getInsetsController(window, view)
            val useLightBars = effectiveFrontFlash || !settings.isDarkTheme
            insetsController.isAppearanceLightStatusBars = useLightBars
            insetsController.isAppearanceLightNavigationBars = useLightBars
        }

        // Safely boost screen brightness to 100% while front screen flash is active,
        // and ALWAYS restore system brightness when turned off or leaving screen.
        DisposableEffect(effectiveFrontFlash) {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val params = window.attributes
                params.screenBrightness = if (effectiveFrontFlash) {
                    WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_FULL
                } else {
                    WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE
                }
                window.attributes = params
            }
            onDispose {
                if (effectiveFrontFlash && window != null) {
                    val params = window.attributes
                    params.screenBrightness = WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE
                    window.attributes = params
                }
            }
        }
    }

    LaunchedEffect(toastMessage) {
        if (toastMessage != null) {
            delay(1_800)
            viewModel.clearToast()
        }
    }

    val strings = Localization.strings(settings.language)

    SnapSpendTheme(
        isDarkTheme = settings.isDarkTheme,
        accent = settings.accent
    ) {
        val colors = LocalSnapColors.current
        val rootSurfaceColor by animateColorAsState(
            targetValue = if (effectiveFrontFlash) {
                Color(settings.frontFlashTone.colorHex)
            } else {
                colors.background
            },
            animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing),
            label = "root_surface_fill"
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(rootSurfaceColor)
        ) {
            if (settings.isLoaded) {
                AnimatedContent(
                    targetState = settings.userName.isBlank(),
                    transitionSpec = {
                        (fadeIn(tween(280, easing = FastOutSlowInEasing)) +
                            scaleIn(
                                initialScale = 0.96f,
                                animationSpec = tween(280, easing = FastOutSlowInEasing)
                            )) togetherWith
                            (fadeOut(tween(200, easing = FastOutSlowInEasing)) +
                                scaleOut(
                                    targetScale = 0.96f,
                                    animationSpec = tween(200, easing = FastOutSlowInEasing)
                                ))
                    },
                    label = "root_onboarding_switch"
                ) { needsOnboarding ->
                    if (needsOnboarding) {
                        OnboardingScreen(
                            strings = strings,
                            currentLanguage = settings.language,
                            onLanguageChange = viewModel::setLanguage,
                            onContinue = { name ->
                                viewModel.saveUserName(name, showConfirmation = false)
                            }
                        )
                    } else {
                        Scaffold(
                            containerColor = Color.Transparent,
                            bottomBar = {
                                AnimatedVisibility(
                                    visible = captureDraft == null,
                                    enter = slideInVertically(
                                        animationSpec = spring(
                                            dampingRatio = Spring.DampingRatioNoBouncy,
                                            stiffness = Spring.StiffnessMediumLow
                                        ),
                                        initialOffsetY = { it }
                                    ) + fadeIn(tween(200)),
                                    exit = slideOutVertically(
                                        animationSpec = tween(180, easing = FastOutSlowInEasing),
                                        targetOffsetY = { it }
                                    ) + fadeOut(tween(150))
                                ) {
                                    SnapBottomBar(
                                        activeTab = activeTab,
                                        strings = strings,
                                        unratedCount = weeklySummary.unratedExpenses.size,
                                        isFrontFlashActive = effectiveFrontFlash,
                                        onSelectTab = viewModel::selectTab
                                    )
                                }
                            }
                        ) { innerPadding ->
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(innerPadding)
                            ) {
                                AnimatedContent(
                                    targetState = activeTab,
                                    transitionSpec = {
                                        val forward = targetState.ordinal > initialState.ordinal
                                        val slideSpec = tween<androidx.compose.ui.unit.IntOffset>(
                                            durationMillis = 260,
                                            easing = FastOutSlowInEasing
                                        )
                                        val fadeSpec = tween<Float>(
                                            durationMillis = 220,
                                            easing = FastOutSlowInEasing
                                        )
                                        if (forward) {
                                            (slideInHorizontally(slideSpec) { it / 8 } + fadeIn(fadeSpec))
                                                .togetherWith(
                                                    slideOutHorizontally(slideSpec) { -it / 8 } + fadeOut(fadeSpec)
                                                )
                                        } else {
                                            (slideInHorizontally(slideSpec) { -it / 8 } + fadeIn(fadeSpec))
                                                .togetherWith(
                                                    slideOutHorizontally(slideSpec) { it / 8 } + fadeOut(fadeSpec)
                                                )
                                        }
                                    },
                                    label = "main_tab_transition"
                                ) { tab ->
                                    when (tab) {
                                        MainTab.CAPTURE -> {
                                            CaptureScreen(
                                                userName = settings.userName,
                                                language = settings.language,
                                                strings = strings,
                                                draft = captureDraft,
                                                isProcessingPhoto = isProcessingPhoto,
                                                isFrontFlashActive = effectiveFrontFlash,
                                                frontFlashTone = settings.frontFlashTone,
                                                hideFrontFlashWarning = settings.hideFrontFlashWarning,
                                                onSetFrontFlashActive = viewModel::setFrontFlashActive,
                                                onSelectFrontFlashTone = viewModel::setFrontFlashTone,
                                                onDismissFrontFlashWarningForever = viewModel::dismissFrontFlashWarningForever,
                                                onOpenSettings = viewModel::openSettings,
                                                onPhotoCapturedFromFile = viewModel::onPhotoCapturedFromFile,
                                                onPhotoPickedFromUri = viewModel::onPhotoPickedFromUri,
                                                onAddQuickAmount = viewModel::addQuickAmount,
                                                onUpdateCustomAmount = viewModel::updateCustomAmountInput,
                                                onResetAmount = viewModel::resetDraftAmount,
                                                onDiscardDraft = viewModel::discardDraft,
                                                onSaveDraft = viewModel::saveDraftExpense
                                            )
                                        }

                                        MainTab.HISTORY -> {
                                            HistoryScreen(
                                                expenses = allExpenses,
                                                language = settings.language,
                                                strings = strings,
                                                onSavePhoto = viewModel::saveExpensePhotoToDevice,
                                                onDeleteExpense = viewModel::deleteExpense
                                            )
                                        }

                                        MainTab.WEEKLY -> {
                                            WeeklyScreen(
                                                userName = settings.userName,
                                                summary = weeklySummary,
                                                language = settings.language,
                                                strings = strings,
                                                onRateExpense = viewModel::rateExpense,
                                                onToggleRating = viewModel::toggleExpenseRating,
                                                onReEvaluateAll = viewModel::resetWeeklyRatings
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                AnimatedVisibility(
                    visible = isSettingsOpen && settings.userName.isNotBlank(),
                    enter = slideInHorizontally(
                        animationSpec = tween(260, easing = FastOutSlowInEasing),
                        initialOffsetX = { it / 3 }
                    ) + fadeIn(tween(220, easing = FastOutSlowInEasing)),
                    exit = slideOutHorizontally(
                        animationSpec = tween(220, easing = FastOutSlowInEasing),
                        targetOffsetX = { it / 3 }
                    ) + fadeOut(tween(180, easing = FastOutSlowInEasing))
                ) {
                    SettingsScreen(
                        settings = settings,
                        strings = strings,
                        onBack = viewModel::closeSettings,
                        onUpdateUserName = { name ->
                            viewModel.saveUserName(name, showConfirmation = true)
                        },
                        onSelectLanguage = viewModel::setLanguage,
                        onSelectDarkTheme = viewModel::setDarkTheme,
                        onSelectAccent = viewModel::setAccent,
                        onSelectFrontFlashTone = viewModel::setFrontFlashTone,
                        onClearAllExpenses = viewModel::clearAllExpenses
                    )
                }
            }

            AnimatedVisibility(
                visible = toastMessage != null,
                enter = fadeIn(tween(200)) + slideInVertically(
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioLowBouncy,
                        stiffness = Spring.StiffnessMedium
                    )
                ) { -it },
                exit = fadeOut(tween(180)) + slideOutVertically(tween(180)) { -it },
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(top = 12.dp)
            ) {
                toastMessage?.let { msg ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(24.dp))
                            .background(colors.card)
                            .border(1.dp, colors.accent, RoundedCornerShape(24.dp))
                            .padding(horizontal = 20.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = msg,
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.textPrimary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SnapBottomBar(
    activeTab: MainTab,
    strings: AppStrings,
    unratedCount: Int,
    isFrontFlashActive: Boolean,
    onSelectTab: (MainTab) -> Unit
) {
    val colors = LocalSnapColors.current
    val barBg by animateColorAsState(
        targetValue = if (isFrontFlashActive) Color.Black.copy(alpha = 0.06f) else colors.card,
        animationSpec = tween(240, easing = FastOutSlowInEasing),
        label = "bottom_bar_bg"
    )
    val barBorder by animateColorAsState(
        targetValue = if (isFrontFlashActive) Color.Black.copy(alpha = 0.14f) else colors.border,
        animationSpec = tween(240, easing = FastOutSlowInEasing),
        label = "bottom_bar_border"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 368.dp)
                .height(60.dp)
                .clip(RoundedCornerShape(30.dp))
                .background(barBg)
                .border(1.dp, barBorder, RoundedCornerShape(30.dp))
                .padding(5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            BottomNavTabItem(
                icon = Icons.Outlined.PhotoCamera,
                label = strings.tabCapture,
                selected = activeTab == MainTab.CAPTURE,
                showBadge = false,
                isFrontFlashActive = isFrontFlashActive,
                onClick = { onSelectTab(MainTab.CAPTURE) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("nav_tab_capture")
            )
            BottomNavTabItem(
                icon = Icons.Outlined.ViewCarousel,
                label = strings.tabHistory,
                selected = activeTab == MainTab.HISTORY,
                showBadge = false,
                isFrontFlashActive = isFrontFlashActive,
                onClick = { onSelectTab(MainTab.HISTORY) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("nav_tab_history")
            )
            BottomNavTabItem(
                icon = Icons.Outlined.DonutSmall,
                label = strings.tabWeekly,
                selected = activeTab == MainTab.WEEKLY,
                showBadge = unratedCount > 0,
                isFrontFlashActive = isFrontFlashActive,
                onClick = { onSelectTab(MainTab.WEEKLY) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("nav_tab_weekly")
            )
        }
    }
}

@Composable
private fun BottomNavTabItem(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    showBadge: Boolean,
    isFrontFlashActive: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalSnapColors.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.93f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "nav_tab_scale"
    )
    val selectedBg = if (isFrontFlashActive && colors.accent == Color.White) {
        LightTextPrimary
    } else {
        colors.accent
    }
    val selectedFg = if (isFrontFlashActive && colors.accent == Color.White) {
        Color.White
    } else {
        colors.onAccent
    }
    val unselectedFg = if (isFrontFlashActive) LightTextSecondary else colors.textSecondary

    val pillBackground by animateColorAsState(
        targetValue = if (selected) selectedBg else Color.Transparent,
        animationSpec = tween(220, easing = FastOutSlowInEasing),
        label = "nav_tab_bg"
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) selectedFg else unselectedFg,
        animationSpec = tween(220, easing = FastOutSlowInEasing),
        label = "nav_tab_fg"
    )

    Box(
        modifier = modifier
            .height(50.dp)
            .scale(scale)
            .clip(RoundedCornerShape(25.dp))
            .background(pillBackground)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = contentColor,
                    modifier = Modifier.size(19.dp)
                )
                if (showBadge && !selected) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .size(7.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(colors.accent)
                    )
                }
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = contentColor,
                maxLines = 1
            )
        }
    }
}
