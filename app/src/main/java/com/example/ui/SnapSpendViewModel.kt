package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AccentOption
import com.example.data.AppLanguage
import com.example.data.CaptureDraft
import com.example.data.ExpenseEntity
import com.example.data.ExpenseRating
import com.example.data.ExpenseRepository
import com.example.data.FrontFlashTone
import com.example.data.ImageProcessor
import com.example.data.Localization
import com.example.data.MainTab
import com.example.data.PreferencesRepository
import com.example.data.SnapSpendDatabase
import com.example.data.UserSettings
import com.example.data.WeeklySummary
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File
import kotlin.math.roundToInt

class SnapSpendViewModel(application: Application) : AndroidViewModel(application) {

    private val appContext = application.applicationContext
    private val preferencesRepository = PreferencesRepository(appContext)
    private val database = SnapSpendDatabase.getInstance(appContext)
    private val expenseRepository = ExpenseRepository(
        context = appContext,
        dao = database.expenseDao()
    )

    val userSettings: StateFlow<UserSettings> = preferencesRepository.userSettings
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = UserSettings()
        )

    val allExpenses: StateFlow<List<ExpenseEntity>> = expenseRepository.allExpenses
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    val weeklySummary: StateFlow<WeeklySummary> = allExpenses
        .map { expenses -> computeWeeklySummary(expenses) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = WeeklySummary()
        )

    private val _activeTab = MutableStateFlow(MainTab.CAPTURE)
    val activeTab: StateFlow<MainTab> = _activeTab.asStateFlow()

    private val _isSettingsOpen = MutableStateFlow(false)
    val isSettingsOpen: StateFlow<Boolean> = _isSettingsOpen.asStateFlow()

    private val _isFrontFlashActive = MutableStateFlow(false)
    val isFrontFlashActive: StateFlow<Boolean> = _isFrontFlashActive.asStateFlow()

    private val _captureDraft = MutableStateFlow<CaptureDraft?>(null)
    val captureDraft: StateFlow<CaptureDraft?> = _captureDraft.asStateFlow()

    private val _isProcessingPhoto = MutableStateFlow(false)
    val isProcessingPhoto: StateFlow<Boolean> = _isProcessingPhoto.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    init {
        viewModelScope.launch {
            expenseRepository.removeLegacySamplesIfPresent()
        }
    }

    fun saveUserName(name: String, showConfirmation: Boolean = false) {
        val cleaned = name.trim()
        if (cleaned.isEmpty()) return
        viewModelScope.launch {
            preferencesRepository.setUserName(cleaned)
            if (showConfirmation) {
                val strings = Localization.strings(userSettings.value.language)
                _toastMessage.value = strings.nameUpdated
            }
        }
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch {
            preferencesRepository.setLanguage(language)
            _captureDraft.update { draft ->
                draft?.copy(customInputText = "")
            }
        }
    }

    fun setDarkTheme(isDark: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setDarkTheme(isDark)
        }
    }

    fun setAccent(accent: AccentOption) {
        viewModelScope.launch {
            preferencesRepository.setAccent(accent)
        }
    }

    fun setFrontFlashTone(tone: FrontFlashTone) {
        viewModelScope.launch {
            preferencesRepository.setFrontFlashTone(tone)
        }
    }

    fun dismissFrontFlashWarningForever() {
        viewModelScope.launch {
            preferencesRepository.setHideFrontFlashWarning(true)
        }
    }

    fun setFrontFlashActive(active: Boolean) {
        _isFrontFlashActive.value = active
    }

    fun selectTab(tab: MainTab) {
        if (tab != MainTab.CAPTURE) {
            _isFrontFlashActive.value = false
        }
        _activeTab.value = tab
    }

    fun openSettings() {
        _isFrontFlashActive.value = false
        _isSettingsOpen.value = true
    }

    fun closeSettings() {
        _isSettingsOpen.value = false
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    fun onPhotoCapturedFromFile(
        file: File,
        mirrorHorizontally: Boolean,
        cropZoomFactor: Float = 1f
    ) {
        if (_isProcessingPhoto.value) return
        _isFrontFlashActive.value = false
        viewModelScope.launch {
            _isProcessingPhoto.value = true
            val compressedPath = ImageProcessor.compressFileToSquareJpeg(
                context = appContext,
                sourceFile = file,
                mirrorHorizontally = mirrorHorizontally,
                cropZoomFactor = cropZoomFactor
            )
            _isProcessingPhoto.value = false
            if (compressedPath != null) {
                _captureDraft.value?.let { old -> ImageProcessor.deleteImageFile(old.tempImagePath) }
                _captureDraft.value = CaptureDraft(tempImagePath = compressedPath)
            }
        }
    }

    fun onPhotoPickedFromUri(uri: Uri) {
        if (_isProcessingPhoto.value) return
        _isFrontFlashActive.value = false
        viewModelScope.launch {
            _isProcessingPhoto.value = true
            val compressedPath = ImageProcessor.compressUriToSquareJpeg(
                context = appContext,
                uri = uri
            )
            _isProcessingPhoto.value = false
            if (compressedPath != null) {
                _captureDraft.value?.let { old -> ImageProcessor.deleteImageFile(old.tempImagePath) }
                _captureDraft.value = CaptureDraft(tempImagePath = compressedPath)
            }
        }
    }

    fun addQuickAmount(deltaVnd: Long) {
        _captureDraft.update { draft ->
            if (draft == null) null
            else {
                val next = (draft.amountVnd + deltaVnd).coerceAtMost(999_000_000L)
                draft.copy(amountVnd = next, customInputText = "")
            }
        }
    }

    fun updateCustomAmountInput(rawInput: String) {
        val language = userSettings.value.language
        val filtered = when (language) {
            AppLanguage.VI -> rawInput.filter { it.isDigit() }.take(10)
            AppLanguage.EN -> {
                var dotSeen = false
                buildString {
                    for (ch in rawInput) {
                        if (ch.isDigit()) {
                            append(ch)
                        } else if ((ch == '.' || ch == ',') && !dotSeen) {
                            dotSeen = true
                            append('.')
                        }
                    }
                }.take(9)
            }
        }

        val parsedVnd = Localization.parseCustomInputToVnd(filtered, language) ?: 0L
        _captureDraft.update { draft ->
            draft?.copy(
                amountVnd = parsedVnd.coerceAtMost(999_000_000L),
                customInputText = filtered
            )
        }
    }

    fun resetDraftAmount() {
        _captureDraft.update { draft ->
            draft?.copy(amountVnd = 0L, customInputText = "")
        }
    }

    fun discardDraft() {
        val current = _captureDraft.value
        _captureDraft.value = null
        if (current != null) {
            ImageProcessor.deleteImageFile(current.tempImagePath)
        }
    }

    fun saveDraftExpense() {
        val draft = _captureDraft.value ?: return
        if (draft.amountVnd <= 0L) return
        viewModelScope.launch {
            expenseRepository.insertExpense(
                imagePath = draft.tempImagePath,
                amountVnd = draft.amountVnd
            )
            _captureDraft.value = null
            val strings = Localization.strings(userSettings.value.language)
            _toastMessage.value = strings.savedToast
        }
    }

    fun deleteExpense(expense: ExpenseEntity) {
        viewModelScope.launch {
            expenseRepository.deleteExpense(expense)
        }
    }

    fun saveExpensePhotoToDevice(expense: ExpenseEntity) {
        viewModelScope.launch {
            val saved = ImageProcessor.saveExpensePhotoToGallery(appContext, expense.imagePath)
            val strings = Localization.strings(userSettings.value.language)
            _toastMessage.value = if (saved) {
                strings.photoSavedToGallery
            } else {
                strings.photoSaveFailed
            }
        }
    }

    fun rateExpense(expenseId: Long, rating: ExpenseRating) {
        viewModelScope.launch {
            expenseRepository.updateRating(expenseId, rating)
        }
    }

    fun toggleExpenseRating(expense: ExpenseEntity) {
        val next = when (expense.parsedRating) {
            ExpenseRating.WORTH_IT -> ExpenseRating.REGRET
            ExpenseRating.REGRET -> ExpenseRating.WORTH_IT
            ExpenseRating.UNRATED -> ExpenseRating.WORTH_IT
        }
        rateExpense(expense.id, next)
    }

    fun resetWeeklyRatings() {
        val weekIds = weeklySummary.value.weekExpenses.map { it.id }
        if (weekIds.isEmpty()) return
        viewModelScope.launch {
            expenseRepository.resetRatings(weekIds)
        }
    }

    fun clearAllExpenses() {
        viewModelScope.launch {
            expenseRepository.clearAllExpenses()
            val strings = Localization.strings(userSettings.value.language)
            _toastMessage.value = strings.clearedToast
        }
    }

    private fun computeWeeklySummary(expenses: List<ExpenseEntity>): WeeklySummary {
        val (weekStart, weekEnd) = ExpenseRepository.currentWeekBoundsMillis()
        val weekItems = expenses.filter { it.createdAtMillis in weekStart..weekEnd }
        val unrated = weekItems.filter { it.parsedRating == ExpenseRating.UNRATED }
        val rated = weekItems.filter { it.parsedRating != ExpenseRating.UNRATED }
        val worthItems = rated.filter { it.parsedRating == ExpenseRating.WORTH_IT }
        val regretItems = rated.filter { it.parsedRating == ExpenseRating.REGRET }

        val totalVnd = weekItems.sumOf { it.amountVnd }
        val worthVnd = worthItems.sumOf { it.amountVnd }
        val regretVnd = regretItems.sumOf { it.amountVnd }
        val ratedTotalVnd = worthVnd + regretVnd

        val worthPercent = when {
            ratedTotalVnd > 0L -> ((worthVnd.toDouble() / ratedTotalVnd.toDouble()) * 100.0).roundToInt()
            rated.isNotEmpty() -> ((worthItems.size.toDouble() / rated.size.toDouble()) * 100.0).roundToInt()
            else -> 0
        }
        val regretPercent = if (rated.isEmpty()) 0 else (100 - worthPercent)

        val highest = weekItems.maxByOrNull { it.amountVnd }

        return WeeklySummary(
            weekStartMillis = weekStart,
            weekEndMillis = weekEnd,
            weekExpenses = weekItems,
            unratedExpenses = unrated,
            ratedExpenses = rated,
            totalVnd = totalVnd,
            worthItCount = worthItems.size,
            regretCount = regretItems.size,
            worthItVnd = worthVnd,
            regretVnd = regretVnd,
            worthItPercent = worthPercent,
            regretPercent = regretPercent,
            highestExpense = highest
        )
    }
}
