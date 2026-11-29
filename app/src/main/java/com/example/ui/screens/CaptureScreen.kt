package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.FocusMeteringAction
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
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
import androidx.compose.material.icons.outlined.Cameraswitch
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.FlashOff
import androidx.compose.material.icons.outlined.FlashOn
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.LocalLifecycleOwner
import coil.compose.AsyncImage
import com.example.R
import com.example.data.AppLanguage
import com.example.data.AppStrings
import com.example.data.CaptureDraft
import com.example.data.FrontFlashTone
import com.example.data.ImageProcessor
import com.example.data.Localization
import com.example.ui.theme.LightTextPrimary
import com.example.ui.theme.LocalSnapColors
import com.example.ui.theme.PhotoBadgeBorder
import com.example.ui.theme.PhotoBadgeScrim
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File
import java.util.concurrent.TimeUnit
import kotlin.math.roundToInt

private enum class CameraFlashMode {
    OFF,
    ON_CAPTURE,
    TORCH;

    fun next(): CameraFlashMode = when (this) {
        OFF -> ON_CAPTURE
        ON_CAPTURE -> TORCH
        TORCH -> OFF
    }
}

private enum class ShutterTimerMode(val seconds: Int) {
    OFF(0),
    SEC_3(3),
    SEC_5(5);

    fun next(): ShutterTimerMode = when (this) {
        OFF -> SEC_3
        SEC_3 -> SEC_5
        SEC_5 -> OFF
    }
}

private enum class ShutterCenterState {
    NORMAL,
    TIMER_3,
    TIMER_5,
    COUNTING_DOWN
}

private data class FocusIndicatorState(
    val x: Float,
    val y: Float,
    val id: Int
)

private data class CameraBindings(
    val camera: Camera,
    val imageCapture: ImageCapture,
    val previewView: PreviewView,
    val hasFlashUnit: Boolean,
    val minZoomRatio: Float,
    val maxZoomRatio: Float,
    val supportsHardware2xZoom: Boolean
)

@Composable
fun CaptureScreen(
    userName: String,
    language: AppLanguage,
    strings: AppStrings,
    draft: CaptureDraft?,
    isProcessingPhoto: Boolean,
    isFrontFlashActive: Boolean,
    frontFlashTone: FrontFlashTone,
    hideFrontFlashWarning: Boolean,
    onSetFrontFlashActive: (Boolean) -> Unit,
    onSelectFrontFlashTone: (FrontFlashTone) -> Unit,
    onDismissFrontFlashWarningForever: () -> Unit,
    onOpenSettings: () -> Unit,
    onPhotoCapturedFromFile: (File, Boolean, Float) -> Unit,
    onPhotoPickedFromUri: (Uri) -> Unit,
    onAddQuickAmount: (Long) -> Unit,
    onUpdateCustomAmount: (String) -> Unit,
    onResetAmount: () -> Unit,
    onDiscardDraft: () -> Unit,
    onSaveDraft: () -> Unit
) {
    val context = LocalContext.current
    val colors = LocalSnapColors.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    var cameraUnavailable by remember { mutableStateOf(false) }
    var lensFacing by remember { mutableIntStateOf(CameraSelector.LENS_FACING_BACK) }
    var bindings by remember { mutableStateOf<CameraBindings?>(null) }
    var rearFlashMode by remember { mutableStateOf(CameraFlashMode.OFF) }
    var isZoom2x by remember { mutableStateOf(false) }
    var timerMode by remember { mutableStateOf(ShutterTimerMode.OFF) }
    var countdownRemaining by remember { mutableStateOf<Int?>(null) }
    var countdownJob by remember { mutableStateOf<Job?>(null) }
    var pendingSystemCameraFile by remember { mutableStateOf<File?>(null) }
    var showFrontFlashWarningDialog by remember { mutableStateOf(false) }
    var dontShowAgainChecked by remember { mutableStateOf(false) }

    val isFrontCamera = lensFacing == CameraSelector.LENS_FACING_FRONT

    val zoomAnimatable = remember { Animatable(1.0f) }
    val shutterFlashAlpha = remember { Animatable(0f) }
    val countdownProgress = remember { Animatable(0f) }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onPhotoPickedFromUri(uri)
        }
    }

    val systemCameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val file = pendingSystemCameraFile
        pendingSystemCameraFile = null
        if (success && file != null && file.exists()) {
            onPhotoCapturedFromFile(file, false, 1f)
        } else {
            file?.delete()
        }
    }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    fun cancelCountdown() {
        countdownJob?.cancel()
        countdownJob = null
        countdownRemaining = null
        scope.launch { countdownProgress.snapTo(0f) }
    }

    DisposableEffect(Unit) {
        onDispose {
            countdownJob?.cancel()
            countdownJob = null
        }
    }

    // Reset rear/front flash & active countdown cleanly when switching lenses or entering draft stage
    LaunchedEffect(lensFacing, draft != null) {
        if (isFrontCamera || draft != null) {
            rearFlashMode = CameraFlashMode.OFF
        }
        if (!isFrontCamera || draft != null) {
            onSetFrontFlashActive(false)
        }
        if (draft != null) {
            cancelCountdown()
            try {
                bindings?.camera?.cameraControl?.enableTorch(false)
            } catch (_: Exception) {
                // Ignore if camera unbound
            }
        }
    }

    // Sync 3-state rear Flash (OFF -> ON_CAPTURE -> TORCH) with CameraX
    LaunchedEffect(bindings, rearFlashMode, isFrontCamera) {
        val active = bindings ?: return@LaunchedEffect
        try {
            if (isFrontCamera || !active.hasFlashUnit) {
                active.camera.cameraControl.enableTorch(false)
                active.imageCapture.flashMode = ImageCapture.FLASH_MODE_OFF
            } else {
                when (rearFlashMode) {
                    CameraFlashMode.OFF -> {
                        active.camera.cameraControl.enableTorch(false)
                        active.imageCapture.flashMode = ImageCapture.FLASH_MODE_OFF
                    }
                    CameraFlashMode.ON_CAPTURE -> {
                        active.camera.cameraControl.enableTorch(false)
                        active.imageCapture.flashMode = ImageCapture.FLASH_MODE_ON
                    }
                    CameraFlashMode.TORCH -> {
                        active.imageCapture.flashMode = ImageCapture.FLASH_MODE_OFF
                        active.camera.cameraControl.enableTorch(true)
                    }
                }
            }
        } catch (_: Exception) {
            // Gracefully ignore torch/flash hardware errors
        }
    }

    // Smoothly interpolate zoom between 1.0f and 2.0f across frames (HW CameraX + SW fallback)
    LaunchedEffect(bindings, isZoom2x) {
        val active = bindings
        val targetZoom = if (isZoom2x) 2.0f else 1.0f
        if (active == null) {
            zoomAnimatable.snapTo(targetZoom)
            return@LaunchedEffect
        }
        zoomAnimatable.animateTo(
            targetValue = targetZoom,
            animationSpec = tween(
                durationMillis = 280,
                easing = FastOutSlowInEasing
            )
        ) {
            if (active.supportsHardware2xZoom) {
                try {
                    val clamped = value.coerceIn(active.minZoomRatio, active.maxZoomRatio)
                    active.camera.cameraControl.setZoomRatio(clamped)
                } catch (_: Exception) {
                    // Ignore transient zoom update error
                }
            }
        }
    }

    fun launchGalleryPicker() {
        cancelCountdown()
        onSetFrontFlashActive(false)
        photoPickerLauncher.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
        )
    }

    fun launchSystemCameraFallback() {
        cancelCountdown()
        onSetFrontFlashActive(false)
        try {
            val file = ImageProcessor.createTempCaptureFile(context)
            pendingSystemCameraFile = file
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            systemCameraLauncher.launch(uri)
        } catch (_: Exception) {
            launchGalleryPicker()
        }
    }

    fun capturePhoto() {
        if (isProcessingPhoto) return
        val active = bindings
        if (hasCameraPermission && active != null && !cameraUnavailable) {
            scope.launch {
                shutterFlashAlpha.snapTo(0.42f)
                shutterFlashAlpha.animateTo(0f, tween(160, easing = FastOutSlowInEasing))
            }
            val outputFile = ImageProcessor.createTempCaptureFile(context)
            val outputOptions = ImageCapture.OutputFileOptions.Builder(outputFile).build()
            val mirror = lensFacing == CameraSelector.LENS_FACING_FRONT
            val cropZoomFactor = if (!active.supportsHardware2xZoom) {
                zoomAnimatable.value.coerceAtLeast(1f)
            } else {
                1f
            }

            active.imageCapture.takePicture(
                outputOptions,
                ContextCompat.getMainExecutor(context),
                object : ImageCapture.OnImageSavedCallback {
                    override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                        onPhotoCapturedFromFile(outputFile, mirror, cropZoomFactor)
                    }

                    override fun onError(exception: ImageCaptureException) {
                        outputFile.delete()
                        launchSystemCameraFallback()
                    }
                }
            )
        } else if (!hasCameraPermission) {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        } else {
            launchSystemCameraFallback()
        }
    }

    fun handleShutterClick() {
        if (isProcessingPhoto) return
        if (countdownRemaining != null) {
            cancelCountdown()
            return
        }
        if (!hasCameraPermission) {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
            return
        }
        if (cameraUnavailable || bindings == null) {
            launchSystemCameraFallback()
            return
        }
        if (timerMode == ShutterTimerMode.OFF) {
            capturePhoto()
            return
        }

        val totalSeconds = timerMode.seconds
        countdownJob?.cancel()
        countdownJob = scope.launch {
            try {
                countdownProgress.snapTo(1f)
                val progressAnim = launch {
                    countdownProgress.animateTo(
                        targetValue = 0f,
                        animationSpec = tween(
                            durationMillis = totalSeconds * 1_000,
                            easing = LinearEasing
                        )
                    )
                }
                for (sec in totalSeconds downTo 1) {
                    countdownRemaining = sec
                    delay(1_000L)
                }
                progressAnim.join()
                countdownRemaining = null
                countdownJob = null
                countdownProgress.snapTo(0f)
                capturePhoto()
            } finally {
                countdownRemaining = null
            }
        }
    }

    fun handleShutterLongClick() {
        if (isProcessingPhoto || countdownRemaining != null) return
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        timerMode = timerMode.next()
    }

    fun onFlashButtonClick() {
        if (isFrontCamera) {
            if (isFrontFlashActive) {
                onSetFrontFlashActive(false)
            } else if (hideFrontFlashWarning) {
                onSetFrontFlashActive(true)
            } else {
                dontShowAgainChecked = false
                showFrontFlashWarningDialog = true
            }
        } else if (bindings?.hasFlashUnit == true) {
            rearFlashMode = rearFlashMode.next()
        }
    }

    if (draft != null) {
        BackHandler { onDiscardDraft() }
    } else if (countdownRemaining != null) {
        BackHandler { cancelCountdown() }
    }

    val headerTextColor by animateColorAsState(
        targetValue = if (isFrontFlashActive) LightTextPrimary else colors.textPrimary,
        animationSpec = tween(240, easing = FastOutSlowInEasing),
        label = "capture_header_text"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent)
            .imePadding()
            .padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Consistent 60dp symmetrical header: Greeting + Settings gear
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 420.dp)
                .height(60.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "${strings.greetingPrefix}, $userName",
                style = MaterialTheme.typography.headlineMedium,
                color = headerTextColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            TactileCircleIconButton(
                onClick = {
                    cancelCountdown()
                    onOpenSettings()
                },
                isLightOverlay = isFrontFlashActive,
                testTag = "settings_button"
            ) {
                Icon(
                    imageVector = Icons.Outlined.Settings,
                    contentDescription = stringResource(R.string.cd_settings),
                    tint = headerTextColor,
                    modifier = Modifier.size(22.dp)
                )
            }
        }

        // CRITICAL: Key AnimatedContent ONLY by Boolean (draft != null) so editing
        // customInputText or amountVnd NEVER remounts AmountSelectionStage or closes the keyboard.
        AnimatedContent(
            targetState = draft != null,
            transitionSpec = {
                (fadeIn(tween(240, easing = FastOutSlowInEasing)) +
                    scaleIn(
                        initialScale = 0.96f,
                        animationSpec = tween(240, easing = FastOutSlowInEasing)
                    )) togetherWith
                    (fadeOut(tween(170, easing = FastOutSlowInEasing)) +
                        scaleOut(
                            targetScale = 0.96f,
                            animationSpec = tween(170, easing = FastOutSlowInEasing)
                        ))
            },
            label = "capture_stage_switch",
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) { hasDraft ->
            if (!hasDraft) {
                val displayedFlashMode = if (isFrontCamera) {
                    if (isFrontFlashActive) CameraFlashMode.TORCH else CameraFlashMode.OFF
                } else {
                    rearFlashMode
                }
                val flashEnabled = isFrontCamera || bindings?.hasFlashUnit == true

                CameraViewfinderStage(
                    hasCameraPermission = hasCameraPermission,
                    cameraUnavailable = cameraUnavailable,
                    lensFacing = lensFacing,
                    flashMode = displayedFlashMode,
                    flashEnabled = flashEnabled,
                    isFrontFlashActive = isFrontFlashActive,
                    frontFlashTone = frontFlashTone,
                    isZoom2x = isZoom2x,
                    timerMode = timerMode,
                    countdownRemaining = countdownRemaining,
                    countdownProgress = countdownProgress.value,
                    softwarePreviewZoom = if (bindings?.supportsHardware2xZoom == false) {
                        zoomAnimatable.value
                    } else {
                        1.0f
                    },
                    shutterFlashAlpha = shutterFlashAlpha.value,
                    isProcessingPhoto = isProcessingPhoto,
                    strings = strings,
                    onBindingsReady = { bindings = it },
                    onCameraUnavailable = { cameraUnavailable = true },
                    onFlashClick = { onFlashButtonClick() },
                    onSelectFrontFlashTone = onSelectFrontFlashTone,
                    onToggleZoom = { isZoom2x = !isZoom2x },
                    onTapToFocus = { x, y ->
                        val active = bindings ?: return@CameraViewfinderStage
                        try {
                            val point = active.previewView.meteringPointFactory.createPoint(x, y)
                            val action = FocusMeteringAction.Builder(
                                point,
                                FocusMeteringAction.FLAG_AF or FocusMeteringAction.FLAG_AE
                            )
                                .setAutoCancelDuration(3, TimeUnit.SECONDS)
                                .build()
                            active.camera.cameraControl.startFocusAndMetering(action)
                        } catch (_: Exception) {
                            // Ignore focus errors on unsupported devices
                        }
                    },
                    onRequestPermission = {
                        cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                    },
                    onCaptureClick = { handleShutterClick() },
                    onShutterLongClick = { handleShutterLongClick() },
                    onGalleryClick = { launchGalleryPicker() },
                    onSystemCameraFallback = { launchSystemCameraFallback() },
                    onFlipCamera = {
                        cancelCountdown()
                        isZoom2x = false
                        rearFlashMode = CameraFlashMode.OFF
                        onSetFrontFlashActive(false)
                        lensFacing = if (lensFacing == CameraSelector.LENS_FACING_BACK) {
                            CameraSelector.LENS_FACING_FRONT
                        } else {
                            CameraSelector.LENS_FACING_BACK
                        }
                    }
                )
            } else {
                draft?.let { activeDraft ->
                    AmountSelectionStage(
                        draft = activeDraft,
                        language = language,
                        strings = strings,
                        onAddQuickAmount = onAddQuickAmount,
                        onUpdateCustomAmount = onUpdateCustomAmount,
                        onResetAmount = onResetAmount,
                        onDiscardDraft = onDiscardDraft,
                        onSaveDraft = onSaveDraft
                    )
                }
            }
        }
    }

    // Minimalist eye-safety warning dialog for front camera screen flash
    if (showFrontFlashWarningDialog) {
        AlertDialog(
            onDismissRequest = { showFrontFlashWarningDialog = false },
            containerColor = colors.card,
            titleContentColor = colors.textPrimary,
            textContentColor = colors.textSecondary,
            shape = RoundedCornerShape(28.dp),
            title = {
                Text(
                    text = strings.frontFlashWarningTitle,
                    style = MaterialTheme.typography.titleLarge
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text(
                        text = strings.frontFlashWarningBody,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textSecondary
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { dontShowAgainChecked = !dontShowAgainChecked }
                            .padding(vertical = 4.dp)
                            .testTag("front_flash_dont_show_again"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = dontShowAgainChecked,
                            onCheckedChange = { dontShowAgainChecked = it },
                            colors = CheckboxDefaults.colors(
                                checkedColor = colors.accent,
                                checkmarkColor = colors.onAccent,
                                uncheckedColor = colors.textSecondary
                            )
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = strings.dontShowAgain,
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.textPrimary
                        )
                    }
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showFrontFlashWarningDialog = false },
                    modifier = Modifier.testTag("front_flash_warning_cancel")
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
                        showFrontFlashWarningDialog = false
                        if (dontShowAgainChecked) {
                            onDismissFrontFlashWarningForever()
                        }
                        onSetFrontFlashActive(true)
                    },
                    modifier = Modifier.testTag("front_flash_warning_confirm")
                ) {
                    Text(
                        text = strings.turnOnFlash,
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.accent
                    )
                }
            }
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun CameraViewfinderStage(
    hasCameraPermission: Boolean,
    cameraUnavailable: Boolean,
    lensFacing: Int,
    flashMode: CameraFlashMode,
    flashEnabled: Boolean,
    isFrontFlashActive: Boolean,
    frontFlashTone: FrontFlashTone,
    isZoom2x: Boolean,
    timerMode: ShutterTimerMode,
    countdownRemaining: Int?,
    countdownProgress: Float,
    softwarePreviewZoom: Float,
    shutterFlashAlpha: Float,
    isProcessingPhoto: Boolean,
    strings: AppStrings,
    onBindingsReady: (CameraBindings?) -> Unit,
    onCameraUnavailable: () -> Unit,
    onFlashClick: () -> Unit,
    onSelectFrontFlashTone: (FrontFlashTone) -> Unit,
    onToggleZoom: () -> Unit,
    onTapToFocus: (Float, Float) -> Unit,
    onRequestPermission: () -> Unit,
    onCaptureClick: () -> Unit,
    onShutterLongClick: () -> Unit,
    onGalleryClick: () -> Unit,
    onSystemCameraFallback: () -> Unit,
    onFlipCamera: () -> Unit
) {
    val colors = LocalSnapColors.current
    val shutterInteraction = remember { MutableInteractionSource() }
    val isShutterPressed by shutterInteraction.collectIsPressedAsState()
    val shutterScale by animateFloatAsState(
        targetValue = if (isShutterPressed) 0.9f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "shutter_scale"
    )

    val iconContrastTint by animateColorAsState(
        targetValue = if (isFrontFlashActive) LightTextPrimary else colors.textPrimary,
        animationSpec = tween(240, easing = FastOutSlowInEasing),
        label = "capture_icon_tint"
    )
    val shutterRingColor by animateColorAsState(
        targetValue = if (isFrontFlashActive && colors.accent == Color.White) {
            LightTextPrimary
        } else {
            colors.accent
        },
        animationSpec = tween(240, easing = FastOutSlowInEasing),
        label = "shutter_ring_color"
    )
    val viewfinderBorderColor by animateColorAsState(
        targetValue = if (isFrontFlashActive) Color.Black.copy(alpha = 0.14f) else colors.border,
        animationSpec = tween(240, easing = FastOutSlowInEasing),
        label = "viewfinder_border"
    )

    var focusIndicator by remember { mutableStateOf<FocusIndicatorState?>(null) }
    var focusSequence by remember { mutableIntStateOf(0) }

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.weight(0.45f))

        // Large square Locket-style viewfinder
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 392.dp)
                .aspectRatio(1f)
                .clip(RoundedCornerShape(32.dp))
                .background(colors.card)
                .border(1.dp, viewfinderBorderColor, RoundedCornerShape(32.dp)),
            contentAlignment = Alignment.Center
        ) {
            if (hasCameraPermission && !cameraUnavailable) {
                LiveCameraPreview(
                    lensFacing = lensFacing,
                    onBindingsReady = onBindingsReady,
                    onCameraError = onCameraUnavailable,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            scaleX = softwarePreviewZoom
                            scaleY = softwarePreviewZoom
                        }
                )

                // Full-frame Tap-to-Focus gesture layer
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(lensFacing) {
                            detectTapGestures { offset ->
                                focusSequence += 1
                                focusIndicator = FocusIndicatorState(
                                    x = offset.x,
                                    y = offset.y,
                                    id = focusSequence
                                )
                                onTapToFocus(offset.x, offset.y)
                            }
                        }
                        .testTag("camera_focus_surface")
                )

                // Minimal geometric corner reticle
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(28.dp)
                ) {
                    val tick = 16.dp.toPx()
                    val stroke = 1.75.dp.toPx()
                    val reticleColor = Color.White.copy(alpha = 0.36f)
                    drawLine(reticleColor, Offset(0f, 0f), Offset(tick, 0f), stroke, StrokeCap.Round)
                    drawLine(reticleColor, Offset(0f, 0f), Offset(0f, tick), stroke, StrokeCap.Round)
                    drawLine(reticleColor, Offset(0f, size.height), Offset(tick, size.height), stroke, StrokeCap.Round)
                    drawLine(reticleColor, Offset(0f, size.height), Offset(0f, size.height - tick), stroke, StrokeCap.Round)
                    drawLine(reticleColor, Offset(size.width, size.height), Offset(size.width - tick, size.height), stroke, StrokeCap.Round)
                    drawLine(reticleColor, Offset(size.width, size.height), Offset(size.width, size.height - tick), stroke, StrokeCap.Round)
                }

                // Animated Tap-to-Focus square indicator (0.8s)
                focusIndicator?.let { indicator ->
                    key(indicator.id) {
                        FocusReticleOverlay(
                            indicator = indicator,
                            accentColor = colors.accent,
                            onFinished = {
                                if (focusIndicator?.id == indicator.id) {
                                    focusIndicator = null
                                }
                            }
                        )
                    }
                }

                // Center viewfinder live countdown overlay (pops smoothly each second)
                androidx.compose.animation.AnimatedVisibility(
                    visible = countdownRemaining != null,
                    enter = fadeIn(tween(150)) + scaleIn(
                        initialScale = 0.8f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioLowBouncy,
                            stiffness = Spring.StiffnessMedium
                        )
                    ),
                    exit = fadeOut(tween(140)) + scaleOut(targetScale = 0.85f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(104.dp)
                            .clip(CircleShape)
                            .background(PhotoBadgeScrim)
                            .border(1.dp, PhotoBadgeBorder, CircleShape)
                            .testTag("camera_countdown_overlay"),
                        contentAlignment = Alignment.Center
                    ) {
                        AnimatedContent(
                            targetState = countdownRemaining ?: 0,
                            transitionSpec = {
                                (fadeIn(tween(120)) + scaleIn(
                                    initialScale = 0.65f,
                                    animationSpec = spring(
                                        dampingRatio = Spring.DampingRatioLowBouncy,
                                        stiffness = Spring.StiffnessMedium
                                    )
                                )) togetherWith (fadeOut(tween(90)) + scaleOut(targetScale = 1.18f))
                            },
                            label = "countdown_number_pop"
                        ) { sec ->
                            if (sec > 0) {
                                Text(
                                    text = sec.toString(),
                                    style = MaterialTheme.typography.displayLarge.copy(
                                        fontSize = 52.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    ),
                                    color = Color.White
                                )
                            }
                        }
                    }
                }

                // Subtle shutter blink on capture
                if (shutterFlashAlpha > 0.01f) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.White.copy(alpha = shutterFlashAlpha))
                    )
                }

                // Top-Right: Flash control (3-state on Rear, Continuous Fill Light toggle on Front)
                FlashToggleControl(
                    flashMode = flashMode,
                    enabled = flashEnabled,
                    onClick = onFlashClick,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp)
                )

                // Bottom-Center: Symmetrical 1x / 2x Zoom pill
                ZoomToggleControl(
                    isZoom2x = isZoom2x,
                    onClick = onToggleZoom,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 12.dp)
                )
            } else {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (!hasCameraPermission) {
                        Button(
                            onClick = onRequestPermission,
                            shape = RoundedCornerShape(24.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colors.accent,
                                contentColor = colors.onAccent
                            ),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("enable_camera_button")
                        ) {
                            Text(
                                text = strings.cameraPermissionAction,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    } else {
                        Button(
                            onClick = onSystemCameraFallback,
                            shape = RoundedCornerShape(24.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colors.accent,
                                contentColor = colors.onAccent
                            ),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("system_camera_button")
                        ) {
                            Text(
                                text = strings.takeWithSystemCamera,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = onGalleryClick,
                        shape = RoundedCornerShape(24.dp),
                        border = BorderStroke(1.dp, colors.border),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("fallback_gallery_button")
                    ) {
                        Text(
                            text = strings.pickFromGallery,
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.textPrimary
                        )
                    }
                }
            }

            if (isProcessingPhoto) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.45f)),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        color = colors.accent,
                        strokeWidth = 3.dp,
                        modifier = Modifier.size(36.dp)
                    )
                }
            }
        }

        // Inline 4-tone white fill light swatch bar (smoothly appears only when front flash is ON)
        AnimatedVisibility(
            visible = isFrontFlashActive,
            enter = fadeIn(tween(220)) + expandVertically(
                animationSpec = tween(220, easing = FastOutSlowInEasing)
            ),
            exit = fadeOut(tween(180)) + shrinkVertically(
                animationSpec = tween(180, easing = FastOutSlowInEasing)
            )
        ) {
            Row(
                modifier = Modifier
                    .padding(top = 14.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .background(Color.Black.copy(alpha = 0.06f))
                    .border(1.dp, Color.Black.copy(alpha = 0.12f), RoundedCornerShape(28.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
                    .testTag("front_flash_tone_picker"),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FrontFlashTone.entries.forEach { tone ->
                    val isSelected = frontFlashTone == tone
                    val swatchScale by animateFloatAsState(
                        targetValue = if (isSelected) 1.08f else 0.92f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioLowBouncy,
                            stiffness = Spring.StiffnessMedium
                        ),
                        label = "inline_tone_scale_${tone.key}"
                    )
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .scale(swatchScale)
                            .clip(CircleShape)
                            .clickable { onSelectFrontFlashTone(tone) }
                            .testTag("inline_flash_tone_${tone.key}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .border(
                                    width = if (isSelected) 2.dp else 1.dp,
                                    color = if (isSelected) LightTextPrimary else Color.Black.copy(alpha = 0.22f),
                                    shape = CircleShape
                                )
                                .padding(3.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(CircleShape)
                                    .background(Color(tone.colorHex))
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.weight(0.5f))

        // Symmetrical one-handed shutter bar: Gallery | Accent-ring Shutter | Camera Flip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 312.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TactileCircleIconButton(
                onClick = onGalleryClick,
                isLightOverlay = isFrontFlashActive,
                sizeDp = 54,
                testTag = "gallery_picker_button"
            ) {
                Icon(
                    imageVector = Icons.Outlined.PhotoLibrary,
                    contentDescription = stringResource(R.string.cd_gallery),
                    tint = iconContrastTint,
                    modifier = Modifier.size(22.dp)
                )
            }

            // Large circular shutter button (tap to capture/cancel, long-press to cycle 3s -> 5s -> off)
            val shutterCenterState = when {
                countdownRemaining != null -> ShutterCenterState.COUNTING_DOWN
                timerMode == ShutterTimerMode.SEC_3 -> ShutterCenterState.TIMER_3
                timerMode == ShutterTimerMode.SEC_5 -> ShutterCenterState.TIMER_5
                else -> ShutterCenterState.NORMAL
            }
            val shutterInnerSymbolColor by animateColorAsState(
                targetValue = if (isFrontFlashActive) Color.White else colors.background,
                animationSpec = tween(240, easing = FastOutSlowInEasing),
                label = "shutter_symbol_color"
            )

            Box(
                modifier = Modifier
                    .size(82.dp)
                    .scale(shutterScale)
                    .clip(CircleShape)
                    .combinedClickable(
                        interactionSource = shutterInteraction,
                        indication = null,
                        enabled = !isProcessingPhoto,
                        onClick = onCaptureClick,
                        onLongClick = onShutterLongClick
                    )
                    .testTag("shutter_button"),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokePx = 4.dp.toPx()
                    val inset = strokePx / 2f
                    val arcSize = Size(size.width - strokePx, size.height - strokePx)
                    if (countdownRemaining != null) {
                        drawArc(
                            color = shutterRingColor.copy(alpha = 0.22f),
                            startAngle = 0f,
                            sweepAngle = 360f,
                            useCenter = false,
                            topLeft = Offset(inset, inset),
                            size = arcSize,
                            style = Stroke(width = strokePx)
                        )
                        drawArc(
                            color = shutterRingColor,
                            startAngle = -90f,
                            sweepAngle = (360f * countdownProgress).coerceIn(0f, 360f),
                            useCenter = false,
                            topLeft = Offset(inset, inset),
                            size = arcSize,
                            style = Stroke(width = strokePx, cap = StrokeCap.Round)
                        )
                    } else {
                        drawArc(
                            color = shutterRingColor,
                            startAngle = 0f,
                            sweepAngle = 360f,
                            useCenter = false,
                            topLeft = Offset(inset, inset),
                            size = arcSize,
                            style = Stroke(width = strokePx)
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(7.dp)
                        .clip(CircleShape)
                        .background(iconContrastTint),
                    contentAlignment = Alignment.Center
                ) {
                    AnimatedContent(
                        targetState = shutterCenterState,
                        transitionSpec = {
                            (fadeIn(tween(180)) + scaleIn(
                                initialScale = 0.72f,
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioLowBouncy,
                                    stiffness = Spring.StiffnessMedium
                                )
                            )) togetherWith (fadeOut(tween(130)) + scaleOut(targetScale = 0.72f))
                        },
                        label = "shutter_timer_indicator"
                    ) { state ->
                        when (state) {
                            ShutterCenterState.NORMAL -> Unit
                            ShutterCenterState.TIMER_3 -> {
                                Text(
                                    text = "3",
                                    style = MaterialTheme.typography.headlineMedium.copy(
                                        fontWeight = FontWeight.ExtraBold
                                    ),
                                    color = shutterInnerSymbolColor,
                                    modifier = Modifier.testTag("shutter_timer_badge_3")
                                )
                            }
                            ShutterCenterState.TIMER_5 -> {
                                Text(
                                    text = "5",
                                    style = MaterialTheme.typography.headlineMedium.copy(
                                        fontWeight = FontWeight.ExtraBold
                                    ),
                                    color = shutterInnerSymbolColor,
                                    modifier = Modifier.testTag("shutter_timer_badge_5")
                                )
                            }
                            ShutterCenterState.COUNTING_DOWN -> {
                                Box(
                                    modifier = Modifier
                                        .size(20.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(shutterInnerSymbolColor)
                                        .testTag("shutter_cancel_countdown")
                                )
                            }
                        }
                    }
                }
            }

            TactileCircleIconButton(
                onClick = if (hasCameraPermission && !cameraUnavailable) onFlipCamera else onSystemCameraFallback,
                isLightOverlay = isFrontFlashActive,
                sizeDp = 54,
                testTag = "flip_camera_button"
            ) {
                Icon(
                    imageVector = if (hasCameraPermission && !cameraUnavailable) {
                        Icons.Outlined.Cameraswitch
                    } else {
                        Icons.Outlined.PhotoCamera
                    },
                    contentDescription = stringResource(R.string.cd_flip_camera),
                    tint = iconContrastTint,
                    modifier = Modifier.size(22.dp)
                )
            }
        }

        Spacer(modifier = Modifier.weight(0.55f))
    }
}

@Composable
private fun TactileCircleIconButton(
    onClick: () -> Unit,
    testTag: String,
    isLightOverlay: Boolean = false,
    sizeDp: Int = 48,
    content: @Composable () -> Unit
) {
    val colors = LocalSnapColors.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.91f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "circle_btn_scale"
    )
    val bgColor by animateColorAsState(
        targetValue = if (isLightOverlay) Color.Black.copy(alpha = 0.06f) else colors.card,
        animationSpec = tween(240, easing = FastOutSlowInEasing),
        label = "circle_btn_bg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (isLightOverlay) Color.Black.copy(alpha = 0.14f) else colors.border,
        animationSpec = tween(240, easing = FastOutSlowInEasing),
        label = "circle_btn_border"
    )

    Box(
        modifier = Modifier
            .size(sizeDp.dp)
            .scale(scale)
            .clip(CircleShape)
            .background(bgColor)
            .border(1.dp, borderColor, CircleShape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

@Composable
private fun FlashToggleControl(
    flashMode: CameraFlashMode,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalSnapColors.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.9f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "flash_btn_scale"
    )
    val bgColor by animateColorAsState(
        targetValue = when {
            !enabled -> PhotoBadgeScrim
            flashMode == CameraFlashMode.TORCH -> colors.accent
            else -> PhotoBadgeScrim
        },
        animationSpec = tween(220, easing = FastOutSlowInEasing),
        label = "flash_bg"
    )
    val borderColor by animateColorAsState(
        targetValue = when {
            !enabled -> PhotoBadgeBorder
            flashMode == CameraFlashMode.OFF -> PhotoBadgeBorder
            else -> colors.accent
        },
        animationSpec = tween(220, easing = FastOutSlowInEasing),
        label = "flash_border"
    )
    val iconTint by animateColorAsState(
        targetValue = when {
            !enabled -> Color.White.copy(alpha = 0.55f)
            flashMode == CameraFlashMode.TORCH -> colors.onAccent
            flashMode == CameraFlashMode.ON_CAPTURE -> colors.accent
            else -> Color.White
        },
        animationSpec = tween(220, easing = FastOutSlowInEasing),
        label = "flash_tint"
    )
    val iconVector = if (flashMode == CameraFlashMode.OFF || !enabled) {
        Icons.Outlined.FlashOff
    } else {
        Icons.Outlined.FlashOn
    }

    Box(
        modifier = modifier
            .size(48.dp)
            .scale(scale)
            .alpha(if (enabled) 1f else 0.35f)
            .clip(CircleShape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                onClick = onClick
            )
            .testTag("camera_flash_button"),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(bgColor)
                .border(
                    width = if (flashMode == CameraFlashMode.ON_CAPTURE && enabled) 1.5.dp else 1.dp,
                    color = borderColor,
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = iconVector,
                contentDescription = stringResource(R.string.cd_flash),
                tint = iconTint,
                modifier = Modifier.size(20.dp)
            )
            if (flashMode == CameraFlashMode.ON_CAPTURE && enabled) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 4.dp)
                        .size(4.dp)
                        .clip(CircleShape)
                        .background(colors.accent)
                )
            }
        }
    }
}

@Composable
private fun ZoomToggleControl(
    isZoom2x: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalSnapColors.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.9f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "zoom_btn_scale"
    )
    val bgColor by animateColorAsState(
        targetValue = if (isZoom2x) colors.accent else PhotoBadgeScrim,
        animationSpec = tween(240, easing = FastOutSlowInEasing),
        label = "zoom_bg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (isZoom2x) colors.accent else PhotoBadgeBorder,
        animationSpec = tween(240, easing = FastOutSlowInEasing),
        label = "zoom_border"
    )
    val textColor by animateColorAsState(
        targetValue = if (isZoom2x) colors.onAccent else Color.White,
        animationSpec = tween(240, easing = FastOutSlowInEasing),
        label = "zoom_text_color"
    )

    Box(
        modifier = modifier
            .size(48.dp)
            .scale(scale)
            .clip(CircleShape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .testTag("camera_zoom_button"),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(bgColor)
                .border(1.dp, borderColor, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            AnimatedContent(
                targetState = isZoom2x,
                transitionSpec = {
                    val up = targetState
                    (slideInVertically(tween(220, easing = FastOutSlowInEasing)) { if (up) it / 2 else -it / 2 } +
                        fadeIn(tween(180))) togetherWith
                        (slideOutVertically(tween(180, easing = FastOutSlowInEasing)) { if (up) -it / 2 else it / 2 } +
                            fadeOut(tween(140)))
                },
                label = "zoom_label_switch"
            ) { zoomed ->
                Text(
                    text = if (zoomed) "2x" else "1x",
                    style = MaterialTheme.typography.labelMedium,
                    color = textColor
                )
            }
        }
    }
}

@Composable
private fun FocusReticleOverlay(
    indicator: FocusIndicatorState,
    accentColor: Color,
    onFinished: () -> Unit
) {
    val density = LocalDensity.current
    val reticleSizeDp = 52.dp
    val halfSizePx = with(density) { (reticleSizeDp / 2).toPx() }
    val scaleAnim = remember { Animatable(1.32f) }
    val alphaAnim = remember { Animatable(1f) }

    LaunchedEffect(indicator.id) {
        scaleAnim.animateTo(
            targetValue = 1.0f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioLowBouncy,
                stiffness = Spring.StiffnessMedium
            )
        )
        delay(420)
        alphaAnim.animateTo(
            targetValue = 0f,
            animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing)
        )
        onFinished()
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Canvas(
            modifier = Modifier
                .offset {
                    IntOffset(
                        x = (indicator.x - halfSizePx).roundToInt(),
                        y = (indicator.y - halfSizePx).roundToInt()
                    )
                }
                .size(reticleSizeDp)
                .scale(scaleAnim.value)
                .alpha(alphaAnim.value)
        ) {
            val stroke = 2.dp.toPx()
            val inset = stroke / 2f
            drawRoundRect(
                color = accentColor,
                topLeft = Offset(inset, inset),
                size = Size(size.width - stroke, size.height - stroke),
                cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx()),
                style = Stroke(width = stroke)
            )
        }
    }
}

@Composable
private fun LiveCameraPreview(
    lensFacing: Int,
    onBindingsReady: (CameraBindings?) -> Unit,
    onCameraError: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val previewView = remember {
        PreviewView(context).apply {
            scaleType = PreviewView.ScaleType.FILL_CENTER
            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
        }
    }

    DisposableEffect(lifecycleOwner, lensFacing) {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
        val executor = ContextCompat.getMainExecutor(context)
        var boundProvider: ProcessCameraProvider? = null
        var boundCamera: Camera? = null

        val listener = Runnable {
            try {
                val cameraProvider = cameraProviderFuture.get()
                boundProvider = cameraProvider
                val preview = Preview.Builder().build().also {
                    it.surfaceProvider = previewView.surfaceProvider
                }
                val imageCapture = ImageCapture.Builder()
                    .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                    .build()

                val desiredSelector = CameraSelector.Builder()
                    .requireLensFacing(lensFacing)
                    .build()
                val selector = when {
                    cameraProvider.hasCamera(desiredSelector) -> desiredSelector
                    cameraProvider.hasCamera(CameraSelector.DEFAULT_BACK_CAMERA) -> CameraSelector.DEFAULT_BACK_CAMERA
                    cameraProvider.hasCamera(CameraSelector.DEFAULT_FRONT_CAMERA) -> CameraSelector.DEFAULT_FRONT_CAMERA
                    else -> {
                        onCameraError()
                        return@Runnable
                    }
                }

                cameraProvider.unbindAll()
                val camera = cameraProvider.bindToLifecycle(
                    lifecycleOwner,
                    selector,
                    preview,
                    imageCapture
                )
                boundCamera = camera
                val hasFlash = camera.cameraInfo.hasFlashUnit() &&
                    lensFacing == CameraSelector.LENS_FACING_BACK
                val zoomState = camera.cameraInfo.zoomState.value
                val minZoom = zoomState?.minZoomRatio ?: 1.0f
                val maxZoom = zoomState?.maxZoomRatio ?: 1.0f
                onBindingsReady(
                    CameraBindings(
                        camera = camera,
                        imageCapture = imageCapture,
                        previewView = previewView,
                        hasFlashUnit = hasFlash,
                        minZoomRatio = minZoom,
                        maxZoomRatio = maxZoom,
                        supportsHardware2xZoom = maxZoom >= 2.0f
                    )
                )
            } catch (_: Exception) {
                onBindingsReady(null)
                onCameraError()
            }
        }

        cameraProviderFuture.addListener(listener, executor)

        onDispose {
            try {
                boundCamera?.cameraControl?.enableTorch(false)
            } catch (_: Exception) {
                // Ignore cleanup failure
            }
            boundProvider?.unbindAll()
            onBindingsReady(null)
        }
    }

    AndroidView(
        factory = { previewView },
        modifier = modifier
    )
}

@Composable
private fun AmountSelectionStage(
    draft: CaptureDraft,
    language: AppLanguage,
    strings: AppStrings,
    onAddQuickAmount: (Long) -> Unit,
    onUpdateCustomAmount: (String) -> Unit,
    onResetAmount: () -> Unit,
    onDiscardDraft: () -> Unit,
    onSaveDraft: () -> Unit
) {
    val colors = LocalSnapColors.current
    val focusManager = LocalFocusManager.current
    val quickOptions = remember(language) { Localization.quickAmounts(language) }
    val formattedTotal = Localization.formatAmount(draft.amountVnd, language)
    val canSave = draft.amountVnd > 0L

    val badgePopScale = remember { Animatable(1f) }
    LaunchedEffect(draft.amountVnd) {
        if (draft.amountVnd > 0L) {
            badgePopScale.snapTo(1.06f)
            badgePopScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessMedium
                )
            )
        }
    }

    val badgeBorderColor by animateColorAsState(
        targetValue = if (canSave) colors.accent else PhotoBadgeBorder,
        animationSpec = tween(220, easing = FastOutSlowInEasing),
        label = "badge_border_color"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(top = 4.dp, bottom = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 296.dp)
                .aspectRatio(1f)
                .clip(RoundedCornerShape(32.dp))
                .background(colors.card)
                .border(1.dp, colors.border, RoundedCornerShape(32.dp))
        ) {
            AsyncImage(
                model = File(draft.tempImagePath),
                contentDescription = stringResource(R.string.cd_expense_photo),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            IconButton(
                onClick = onDiscardDraft,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(12.dp)
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(PhotoBadgeScrim)
                    .border(1.dp, PhotoBadgeBorder, CircleShape)
                    .testTag("retake_photo_button")
            ) {
                Icon(
                    imageVector = Icons.Outlined.Close,
                    contentDescription = stringResource(R.string.cd_retake),
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }

            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 16.dp, start = 16.dp, end = 16.dp)
                    .scale(badgePopScale.value)
                    .clip(RoundedCornerShape(24.dp))
                    .background(PhotoBadgeScrim)
                    .border(1.5.dp, badgeBorderColor, RoundedCornerShape(24.dp))
                    .padding(horizontal = 22.dp, vertical = 10.dp)
                    .testTag("draft_amount_badge")
            ) {
                Text(
                    text = formattedTotal,
                    style = MaterialTheme.typography.headlineLarge,
                    color = if (canSave) Color.White else Color.White.copy(alpha = 0.65f)
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 392.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            quickOptions.chunked(3).forEach { rowOptions ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    rowOptions.forEach { option ->
                        QuickAmountPill(
                            label = option.label,
                            onClick = { onAddQuickAmount(option.amountVnd) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("quick_pill_${option.label}")
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 392.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = draft.customInputText,
                onValueChange = onUpdateCustomAmount,
                placeholder = {
                    Text(
                        text = strings.customAmountPlaceholder,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(22.dp),
                textStyle = MaterialTheme.typography.titleMedium.copy(color = colors.textPrimary),
                keyboardOptions = KeyboardOptions(
                    keyboardType = if (language == AppLanguage.VI) {
                        KeyboardType.Number
                    } else {
                        KeyboardType.Decimal
                    },
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(
                    onDone = { focusManager.clearFocus() }
                ),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = colors.card,
                    unfocusedContainerColor = colors.card,
                    focusedBorderColor = colors.accent,
                    unfocusedBorderColor = colors.border,
                    cursorColor = colors.accent
                ),
                modifier = Modifier
                    .weight(1f)
                    .testTag("custom_amount_input")
            )

            OutlinedButton(
                onClick = onResetAmount,
                shape = RoundedCornerShape(22.dp),
                contentPadding = PaddingValues(horizontal = 16.dp),
                border = BorderStroke(1.dp, colors.border),
                modifier = Modifier
                    .height(54.dp)
                    .testTag("reset_amount_button")
            ) {
                Text(
                    text = strings.reset,
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.textSecondary
                )
            }
        }

        Button(
            onClick = {
                focusManager.clearFocus()
                onSaveDraft()
            },
            enabled = canSave,
            shape = RoundedCornerShape(28.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = colors.accent,
                contentColor = colors.onAccent,
                disabledContainerColor = colors.cardElevated,
                disabledContentColor = colors.textSecondary
            ),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 392.dp)
                .height(56.dp)
                .testTag("save_expense_button")
        ) {
            Text(
                text = strings.save,
                style = MaterialTheme.typography.titleMedium
            )
        }
    }
}

@Composable
private fun QuickAmountPill(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalSnapColors.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.94f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "quick_pill_scale"
    )
    val borderColor by animateColorAsState(
        targetValue = if (isPressed) colors.accent else colors.border,
        animationSpec = tween(140),
        label = "quick_pill_border"
    )

    Box(
        modifier = modifier
            .height(48.dp)
            .scale(scale)
            .clip(RoundedCornerShape(24.dp))
            .background(colors.card)
            .border(1.dp, borderColor, RoundedCornerShape(24.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = colors.textPrimary
        )
    }
}
