package com.example.data

enum class ExpenseRating {
    UNRATED,
    WORTH_IT,
    REGRET;

    companion object {
        fun fromString(value: String): ExpenseRating =
            entries.firstOrNull { it.name == value } ?: UNRATED
    }
}

enum class AppLanguage(val code: String) {
    VI("vi"),
    EN("en");

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code == code } ?: VI
    }
}

enum class AccentOption(
    val key: String,
    val darkColorHex: Long,
    val lightColorHex: Long,
    val swatchHex: Long
) {
    GOLD(
        key = "gold",
        darkColorHex = 0xFFFFB800,
        lightColorHex = 0xFFE5A400,
        swatchHex = 0xFFFFB800
    ),
    GREEN(
        key = "green",
        darkColorHex = 0xFF22C55E,
        lightColorHex = 0xFF16A34A,
        swatchHex = 0xFF22C55E
    ),
    BLUE(
        key = "blue",
        darkColorHex = 0xFF3B82F6,
        lightColorHex = 0xFF2563EB,
        swatchHex = 0xFF3B82F6
    ),
    PURPLE(
        key = "purple",
        darkColorHex = 0xFFA855F7,
        lightColorHex = 0xFF9333EA,
        swatchHex = 0xFFA855F7
    ),
    MONOCHROME(
        key = "white",
        darkColorHex = 0xFFFFFFFF,
        lightColorHex = 0xFF18181B,
        swatchHex = 0xFFFFFFFF
    );

    companion object {
        fun fromKey(key: String?): AccentOption =
            entries.firstOrNull { it.key == key } ?: GOLD
    }
}

enum class FrontFlashTone(
    val key: String,
    val colorHex: Long
) {
    PURE_WHITE("pure_white", 0xFFFFFFFF),
    ROSE_WHITE("rose_white", 0xFFFFEBF2),
    COOL_WHITE("cool_white", 0xFFEBF6FF),
    WARM_WHITE("warm_white", 0xFFFFF7E0);

    companion object {
        fun fromKey(key: String?): FrontFlashTone =
            entries.firstOrNull { it.key == key } ?: PURE_WHITE
    }
}

enum class MainTab {
    CAPTURE,
    HISTORY,
    WEEKLY
}

data class UserSettings(
    val userName: String = "",
    val language: AppLanguage = AppLanguage.VI,
    val isDarkTheme: Boolean = true,
    val accent: AccentOption = AccentOption.GOLD,
    val frontFlashTone: FrontFlashTone = FrontFlashTone.PURE_WHITE,
    val hideFrontFlashWarning: Boolean = false,
    val isLoaded: Boolean = false
)

data class CaptureDraft(
    val tempImagePath: String,
    val amountVnd: Long = 0L,
    val customInputText: String = ""
)

data class WeeklySummary(
    val weekStartMillis: Long = 0L,
    val weekEndMillis: Long = 0L,
    val weekExpenses: List<ExpenseEntity> = emptyList(),
    val unratedExpenses: List<ExpenseEntity> = emptyList(),
    val ratedExpenses: List<ExpenseEntity> = emptyList(),
    val totalVnd: Long = 0L,
    val worthItCount: Int = 0,
    val regretCount: Int = 0,
    val worthItVnd: Long = 0L,
    val regretVnd: Long = 0L,
    val worthItPercent: Int = 0,
    val regretPercent: Int = 0,
    val highestExpense: ExpenseEntity? = null
)
