package com.example.data

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.roundToLong

data class QuickAmountOption(
    val label: String,
    val amountVnd: Long
)

data class AppStrings(
    val appName: String,
    val onboardingPrompt: String,
    val onboardingPlaceholder: String,
    val onboardingContinue: String,
    val greetingPrefix: String,
    val tabCapture: String,
    val tabHistory: String,
    val tabWeekly: String,
    val cameraPermissionAction: String,
    val pickFromGallery: String,
    val takeWithSystemCamera: String,
    val reset: String,
    val customAmountPlaceholder: String,
    val save: String,
    val savedToast: String,
    val historyTitle: String,
    val historyEmpty: String,
    val deleteTitle: String,
    val deleteConfirm: String,
    val cancel: String,
    val delete: String,
    val savePhotoToDevice: String,
    val photoSavedToGallery: String,
    val photoSaveFailed: String,
    val weeklyTitle: (String) -> String,
    val weeklyTotalLabel: String,
    val weeklyEmpty: String,
    val worthIt: String,
    val regret: String,
    val reviewDone: String,
    val reEvaluateAll: String,
    val tapToSwitchRating: String,
    val summaryTitle: String,
    val highestExpenseLabel: String,
    val unratedRemaining: (Int) -> String,
    val itemsCount: (Int) -> String,
    val settingsTitle: String,
    val sectionProfile: String,
    val saveName: String,
    val nameUpdated: String,
    val sectionLanguage: String,
    val languageVietnamese: String,
    val languageEnglish: String,
    val sectionTheme: String,
    val themeDark: String,
    val themeLight: String,
    val accentLabel: String,
    val frontFlashToneLabel: String,
    val frontFlashWarningTitle: String,
    val frontFlashWarningBody: String,
    val dontShowAgain: String,
    val turnOnFlash: String,
    val sectionData: String,
    val clearAllData: String,
    val clearAllDialogTitle: String,
    val clearAllDialogBody: String,
    val clearAllConfirm: String,
    val clearedToast: String,
    val versionLabel: String,
    val developedByLabel: String,
    val todayLabel: String,
    val yesterdayLabel: String
)

object Localization {
    const val VND_PER_USD = 25_000L

    private val viStrings = AppStrings(
        appName = "SnapSpend",
        onboardingPrompt = "Tên của bạn là gì?",
        onboardingPlaceholder = "Nhập tên...",
        onboardingContinue = "Tiếp tục",
        greetingPrefix = "Chào",
        tabCapture = "Chụp",
        tabHistory = "Lịch sử",
        tabWeekly = "Tuần",
        cameraPermissionAction = "Bật Camera",
        pickFromGallery = "Chọn ảnh",
        takeWithSystemCamera = "Camera máy",
        reset = "Đặt lại",
        customAmountPlaceholder = "Nhập số tiền (VNĐ)",
        save = "Lưu",
        savedToast = "Đã lưu chi tiêu",
        historyTitle = "Lịch sử",
        historyEmpty = "Chưa có khoản chi nào",
        deleteTitle = "Xóa khoản chi này?",
        deleteConfirm = "Thao tác này không thể hoàn tác.",
        cancel = "Hủy",
        delete = "Xóa",
        savePhotoToDevice = "Lưu ảnh về máy",
        photoSavedToGallery = "Đã lưu ảnh về máy",
        photoSaveFailed = "Không thể lưu ảnh",
        weeklyTitle = { name -> if (name.isNotBlank()) "Tuần của $name" else "Tổng kết tuần" },
        weeklyTotalLabel = "Tổng chi tiêu tuần",
        weeklyEmpty = "Chưa có chi tiêu tuần này",
        worthIt = "Đáng tiền",
        regret = "Hối hận",
        reviewDone = "Đã đánh giá hết tuần này",
        reEvaluateAll = "Đánh giá lại",
        tapToSwitchRating = "Chạm để đổi đánh giá",
        summaryTitle = "Tổng kết",
        highestExpenseLabel = "Cao nhất tuần",
        unratedRemaining = { count -> "Còn $count món chưa đánh giá" },
        itemsCount = { count -> "$count khoản chi" },
        settingsTitle = "Cài đặt",
        sectionProfile = "Hồ sơ",
        saveName = "Lưu tên",
        nameUpdated = "Đã cập nhật tên",
        sectionLanguage = "Ngôn ngữ",
        languageVietnamese = "Tiếng Việt (VNĐ)",
        languageEnglish = "English (USD)",
        sectionTheme = "Tông màu",
        themeDark = "Tối",
        themeLight = "Sáng",
        accentLabel = "Màu nhấn",
        frontFlashToneLabel = "Màu đèn camera trước",
        frontFlashWarningTitle = "Bật đèn sáng màn hình?",
        frontFlashWarningBody = "Màn hình sẽ tăng độ sáng lên mức tối đa và đổi nền trắng sáng để trợ sáng khi chụp bằng camera trước.",
        dontShowAgain = "Không hiển thị lại",
        turnOnFlash = "Bật đèn",
        sectionData = "Dữ liệu",
        clearAllData = "Xóa toàn bộ dữ liệu chi tiêu",
        clearAllDialogTitle = "Xóa toàn bộ dữ liệu?",
        clearAllDialogBody = "Toàn bộ lịch sử ảnh và thống kê chi tiêu sẽ bị xóa vĩnh viễn.",
        clearAllConfirm = "Xóa tất cả",
        clearedToast = "Đã xóa toàn bộ dữ liệu",
        versionLabel = "Phiên bản v1.0.0",
        developedByLabel = "Phát triển bởi ToZinn",
        todayLabel = "Hôm nay",
        yesterdayLabel = "Hôm qua"
    )

    private val enStrings = AppStrings(
        appName = "SnapSpend",
        onboardingPrompt = "What is your name?",
        onboardingPlaceholder = "Enter your name...",
        onboardingContinue = "Continue",
        greetingPrefix = "Hi",
        tabCapture = "Snap",
        tabHistory = "History",
        tabWeekly = "Weekly",
        cameraPermissionAction = "Enable Camera",
        pickFromGallery = "Gallery",
        takeWithSystemCamera = "System Camera",
        reset = "Reset",
        customAmountPlaceholder = "Custom amount (USD)",
        save = "Save",
        savedToast = "Expense saved",
        historyTitle = "History",
        historyEmpty = "No expenses yet",
        deleteTitle = "Delete this expense?",
        deleteConfirm = "This action cannot be undone.",
        cancel = "Cancel",
        delete = "Delete",
        savePhotoToDevice = "Save to device",
        photoSavedToGallery = "Saved to Photos",
        photoSaveFailed = "Unable to save photo",
        weeklyTitle = { name -> if (name.isNotBlank()) "$name's Week" else "Weekly Summary" },
        weeklyTotalLabel = "Weekly Spend",
        weeklyEmpty = "No expenses this week",
        worthIt = "Worth It",
        regret = "Regret",
        reviewDone = "All items reviewed this week",
        reEvaluateAll = "Re-evaluate",
        tapToSwitchRating = "Tap to toggle rating",
        summaryTitle = "Summary",
        highestExpenseLabel = "Highest this week",
        unratedRemaining = { count -> "$count left to review" },
        itemsCount = { count -> if (count == 1) "1 item" else "$count items" },
        settingsTitle = "Settings",
        sectionProfile = "Profile",
        saveName = "Save name",
        nameUpdated = "Name updated",
        sectionLanguage = "Language",
        languageVietnamese = "Tiếng Việt (VNĐ)",
        languageEnglish = "English (USD)",
        sectionTheme = "Appearance",
        themeDark = "Dark",
        themeLight = "Light",
        accentLabel = "Accent",
        frontFlashToneLabel = "Front flash tone",
        frontFlashWarningTitle = "Enable screen flash?",
        frontFlashWarningBody = "Your screen will rise to maximum brightness with a bright white glow to light up front-camera photos.",
        dontShowAgain = "Don't show again",
        turnOnFlash = "Turn on",
        sectionData = "Data",
        clearAllData = "Clear all expense data",
        clearAllDialogTitle = "Clear all data?",
        clearAllDialogBody = "All saved expense photos and weekly records will be permanently deleted.",
        clearAllConfirm = "Clear all",
        clearedToast = "All data cleared",
        versionLabel = "Version v1.0.0",
        developedByLabel = "Developed by ToZinn",
        todayLabel = "Today",
        yesterdayLabel = "Yesterday"
    )

    fun strings(language: AppLanguage): AppStrings = when (language) {
        AppLanguage.VI -> viStrings
        AppLanguage.EN -> enStrings
    }

    fun quickAmounts(language: AppLanguage): List<QuickAmountOption> = when (language) {
        AppLanguage.VI -> listOf(
            QuickAmountOption("+10k", 10_000L),
            QuickAmountOption("+20k", 20_000L),
            QuickAmountOption("+50k", 50_000L),
            QuickAmountOption("+100k", 100_000L),
            QuickAmountOption("+200k", 200_000L),
            QuickAmountOption("+500k", 500_000L)
        )
        AppLanguage.EN -> listOf(
            QuickAmountOption("+$1", 1L * VND_PER_USD),
            QuickAmountOption("+$2", 2L * VND_PER_USD),
            QuickAmountOption("+$5", 5L * VND_PER_USD),
            QuickAmountOption("+$10", 10L * VND_PER_USD),
            QuickAmountOption("+$20", 20L * VND_PER_USD),
            QuickAmountOption("+$50", 50L * VND_PER_USD)
        )
    }

    fun formatAmount(amountVnd: Long, language: AppLanguage, compact: Boolean = false): String {
        return when (language) {
            AppLanguage.VI -> {
                if (compact && amountVnd >= 1_000L && amountVnd % 1_000L == 0L) {
                    val thousands = amountVnd / 1_000L
                    if (thousands >= 1_000L) {
                        val millions = amountVnd / 1_000_000.0
                        val df = DecimalFormat("#.#", DecimalFormatSymbols(Locale("vi", "VN")))
                        "${df.format(millions)}tr"
                    } else {
                        "${thousands}k"
                    }
                } else {
                    val symbols = DecimalFormatSymbols(Locale("vi", "VN")).apply {
                        groupingSeparator = '.'
                    }
                    val df = DecimalFormat("#,###", symbols)
                    "${df.format(amountVnd)}đ"
                }
            }
            AppLanguage.EN -> {
                val usd = amountVnd.toDouble() / VND_PER_USD.toDouble()
                val isWhole = kotlin.math.abs(usd - usd.roundToLong().toDouble()) < 0.005
                val symbols = DecimalFormatSymbols(Locale.US)
                val df = if (compact && isWhole) {
                    DecimalFormat("#,##0", symbols)
                } else {
                    DecimalFormat("#,##0.00", symbols)
                }
                "$${df.format(usd)}"
            }
        }
    }

    fun parseCustomInputToVnd(input: String, language: AppLanguage): Long? {
        val cleaned = input.trim().replace(",", ".")
        if (cleaned.isEmpty()) return 0L
        return when (language) {
            AppLanguage.VI -> {
                val digitsOnly = input.filter { it.isDigit() }
                digitsOnly.toLongOrNull()
            }
            AppLanguage.EN -> {
                val usd = cleaned.toDoubleOrNull() ?: return null
                if (usd < 0.0) return null
                (usd * VND_PER_USD).roundToLong()
            }
        }
    }

    fun formatTimestamp(millis: Long, language: AppLanguage): String {
        val strings = strings(language)
        val now = Calendar.getInstance()
        val target = Calendar.getInstance().apply { timeInMillis = millis }
        val timeFmt = SimpleDateFormat("HH:mm", Locale.getDefault())
        val timeText = timeFmt.format(Date(millis))

        val sameYear = now.get(Calendar.YEAR) == target.get(Calendar.YEAR)
        val dayDiff = now.get(Calendar.DAY_OF_YEAR) - target.get(Calendar.DAY_OF_YEAR)

        return when {
            sameYear && dayDiff == 0 -> "${strings.todayLabel}, $timeText"
            sameYear && dayDiff == 1 -> "${strings.yesterdayLabel}, $timeText"
            else -> {
                val locale = if (language == AppLanguage.VI) Locale("vi", "VN") else Locale.US
                val pattern = if (language == AppLanguage.VI) "dd/MM, HH:mm" else "MMM d, HH:mm"
                SimpleDateFormat(pattern, locale).format(Date(millis))
            }
        }
    }

    fun formatWeekRange(startMillis: Long, endMillis: Long, language: AppLanguage): String {
        if (startMillis <= 0L || endMillis <= 0L) return ""
        val locale = if (language == AppLanguage.VI) Locale("vi", "VN") else Locale.US
        val pattern = if (language == AppLanguage.VI) "dd/MM" else "MMM d"
        val fmt = SimpleDateFormat(pattern, locale)
        return "${fmt.format(Date(startMillis))} – ${fmt.format(Date(endMillis))}"
    }
}
