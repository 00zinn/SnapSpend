package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AccentOption
import com.example.data.AppLanguage
import com.example.data.AppStrings
import com.example.data.FrontFlashTone
import com.example.data.UserSettings
import com.example.ui.theme.LocalSnapColors

@Composable
fun SettingsScreen(
    settings: UserSettings,
    strings: AppStrings,
    onBack: () -> Unit,
    onUpdateUserName: (String) -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onSelectDarkTheme: (Boolean) -> Unit,
    onSelectAccent: (AccentOption) -> Unit,
    onSelectFrontFlashTone: (FrontFlashTone) -> Unit,
    onClearAllExpenses: () -> Unit
) {
    val colors = LocalSnapColors.current
    var nameDraft by remember(settings.userName) { mutableStateOf(settings.userName) }
    var showClearConfirm by remember { mutableStateOf(false) }

    BackHandler { onBack() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .safeDrawingPadding()
            .imePadding()
            .padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Consistent 60dp top bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 460.dp)
                .height(60.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(colors.card)
                    .border(1.dp, colors.border, CircleShape)
                    .testTag("settings_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                    contentDescription = stringResource(R.string.cd_back),
                    tint = colors.textPrimary,
                    modifier = Modifier.size(21.dp)
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Text(
                text = strings.settingsTitle,
                style = MaterialTheme.typography.headlineMedium,
                color = colors.textPrimary
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .widthIn(max = 460.dp)
                .verticalScroll(rememberScrollState())
                .padding(top = 6.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Profile Card
            SettingsCard(title = strings.sectionProfile) {
                val trimmed = nameDraft.trim()
                val canSaveName = trimmed.isNotEmpty() && trimmed != settings.userName
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = nameDraft,
                        onValueChange = { if (it.length <= 24) nameDraft = it },
                        singleLine = true,
                        shape = RoundedCornerShape(18.dp),
                        textStyle = MaterialTheme.typography.bodyLarge.copy(color = colors.textPrimary),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = colors.background,
                            unfocusedContainerColor = colors.background,
                            focusedBorderColor = colors.accent,
                            unfocusedBorderColor = colors.border,
                            cursorColor = colors.accent
                        ),
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Words,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = {
                                if (canSaveName) onUpdateUserName(trimmed)
                            }
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("settings_name_input")
                    )

                    Button(
                        onClick = { if (canSaveName) onUpdateUserName(trimmed) },
                        enabled = canSaveName,
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.accent,
                            contentColor = colors.onAccent,
                            disabledContainerColor = colors.cardElevated,
                            disabledContentColor = colors.textSecondary
                        ),
                        modifier = Modifier
                            .height(54.dp)
                            .testTag("settings_save_name_button")
                    ) {
                        Text(
                            text = strings.saveName,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }

            // 2. Language Card
            SettingsCard(title = strings.sectionLanguage) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SegmentedChoicePill(
                        label = strings.languageVietnamese,
                        selected = settings.language == AppLanguage.VI,
                        onClick = { onSelectLanguage(AppLanguage.VI) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("settings_lang_vi")
                    )
                    SegmentedChoicePill(
                        label = strings.languageEnglish,
                        selected = settings.language == AppLanguage.EN,
                        onClick = { onSelectLanguage(AppLanguage.EN) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("settings_lang_en")
                    )
                }
            }

            // 3. Theme, Accent & Front Flash Tone Card
            SettingsCard(title = strings.sectionTheme) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SegmentedChoicePill(
                        label = strings.themeDark,
                        selected = settings.isDarkTheme,
                        onClick = { onSelectDarkTheme(true) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("settings_theme_dark")
                    )
                    SegmentedChoicePill(
                        label = strings.themeLight,
                        selected = !settings.isDarkTheme,
                        onClick = { onSelectDarkTheme(false) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("settings_theme_light")
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = strings.accentLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.textSecondary
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AccentOption.entries.forEach { option ->
                        val isSelected = settings.accent == option
                        val swatchColor = Color(option.swatchHex)
                        val swatchScale by animateFloatAsState(
                            targetValue = if (isSelected) 1.06f else 0.92f,
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioLowBouncy,
                                stiffness = Spring.StiffnessMedium
                            ),
                            label = "swatch_scale_${option.key}"
                        )
                        val ringColor by animateColorAsState(
                            targetValue = if (isSelected) colors.textPrimary else Color.Transparent,
                            animationSpec = tween(220, easing = FastOutSlowInEasing),
                            label = "swatch_ring_${option.key}"
                        )

                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .scale(swatchScale)
                                .clip(CircleShape)
                                .clickable { onSelectAccent(option) }
                                .testTag("settings_accent_${option.key}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .border(2.5.dp, ringColor, CircleShape)
                                    .padding(4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(CircleShape)
                                        .background(swatchColor)
                                        .border(
                                            width = 1.dp,
                                            color = if (option == AccentOption.MONOCHROME) {
                                                colors.border
                                            } else {
                                                Color.Transparent
                                            },
                                            shape = CircleShape
                                        )
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = strings.frontFlashToneLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.textSecondary
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FrontFlashTone.entries.forEach { tone ->
                        val isSelected = settings.frontFlashTone == tone
                        val toneScale by animateFloatAsState(
                            targetValue = if (isSelected) 1.06f else 0.92f,
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioLowBouncy,
                                stiffness = Spring.StiffnessMedium
                            ),
                            label = "flash_tone_scale_${tone.key}"
                        )
                        val ringColor by animateColorAsState(
                            targetValue = if (isSelected) colors.accent else Color.Transparent,
                            animationSpec = tween(220, easing = FastOutSlowInEasing),
                            label = "flash_tone_ring_${tone.key}"
                        )

                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .scale(toneScale)
                                .clip(CircleShape)
                                .clickable { onSelectFrontFlashTone(tone) }
                                .testTag("settings_flash_tone_${tone.key}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .border(2.5.dp, ringColor, CircleShape)
                                    .padding(4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(CircleShape)
                                        .background(Color(tone.colorHex))
                                        .border(1.dp, colors.border, CircleShape)
                                )
                            }
                        }
                    }
                }
            }

            // 4. Data Card
            SettingsCard(title = strings.sectionData) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(colors.regret.copy(alpha = 0.12f))
                        .border(1.dp, colors.regret.copy(alpha = 0.55f), RoundedCornerShape(20.dp))
                        .clickable { showClearConfirm = true }
                        .testTag("settings_clear_all_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = strings.clearAllData,
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.regret
                    )
                }
            }

            // 5. App Info Footer
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "${strings.appName} · ${strings.versionLabel}",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.textSecondary
                )
                Text(
                    text = strings.developedByLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.textPrimary
                )
            }
        }
    }

    if (showClearConfirm) {
        AlertDialog(
            onDismissRequest = { showClearConfirm = false },
            containerColor = colors.card,
            titleContentColor = colors.textPrimary,
            textContentColor = colors.textSecondary,
            shape = RoundedCornerShape(28.dp),
            title = {
                Text(
                    text = strings.clearAllDialogTitle,
                    style = MaterialTheme.typography.titleLarge
                )
            },
            text = {
                Text(
                    text = strings.clearAllDialogBody,
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            dismissButton = {
                TextButton(
                    onClick = { showClearConfirm = false },
                    modifier = Modifier.testTag("clear_all_cancel_button")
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
                        showClearConfirm = false
                        onClearAllExpenses()
                    },
                    modifier = Modifier.testTag("clear_all_confirm_button")
                ) {
                    Text(
                        text = strings.clearAllConfirm,
                        color = colors.regret
                    )
                }
            }
        )
    }
}

@Composable
private fun SettingsCard(
    title: String,
    content: @Composable () -> Unit
) {
    val colors = LocalSnapColors.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(colors.card)
            .border(1.dp, colors.border, RoundedCornerShape(24.dp))
            .padding(18.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            color = colors.textSecondary
        )
        Spacer(modifier = Modifier.height(12.dp))
        content()
    }
}

@Composable
private fun SegmentedChoicePill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalSnapColors.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.95f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "segment_pill_scale"
    )
    val bgColor by animateColorAsState(
        targetValue = if (selected) colors.accent else colors.background,
        animationSpec = tween(220, easing = FastOutSlowInEasing),
        label = "segment_bg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) colors.accent else colors.border,
        animationSpec = tween(220, easing = FastOutSlowInEasing),
        label = "segment_border"
    )
    val textColor by animateColorAsState(
        targetValue = if (selected) colors.onAccent else colors.textPrimary,
        animationSpec = tween(220, easing = FastOutSlowInEasing),
        label = "segment_text"
    )

    Box(
        modifier = modifier
            .height(48.dp)
            .scale(scale)
            .clip(RoundedCornerShape(20.dp))
            .background(bgColor)
            .border(1.dp, borderColor, RoundedCornerShape(20.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = textColor,
            maxLines = 1
        )
    }
}
