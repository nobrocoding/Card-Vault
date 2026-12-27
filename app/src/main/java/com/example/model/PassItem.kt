package com.example.model

import androidx.compose.ui.graphics.Color
import java.util.Calendar
import java.util.Locale

enum class PassCategory(
    val id: String,
    val displayName: String,
    val badgeLabel: String
) {
    LOYALTY("LOYALTY", "Loyalty", "LOYALTY CARD"),
    MEMBERSHIP("MEMBERSHIP", "Membership", "MEMBERSHIP"),
    MOVIE_TICKET("MOVIE_TICKET", "Movie Ticket", "MOVIE TICKET"),
    EVENT_BOARDING("EVENT_BOARDING", "Event / Boarding Pass", "EVENT PASS");

    companion object {
        fun fromId(id: String?): PassCategory {
            return entries.firstOrNull { it.name.equals(id, ignoreCase = true) || it.id.equals(id, ignoreCase = true) }
                ?: LOYALTY
        }
    }
}

enum class PassBarcodeFormat(
    val id: String,
    val displayName: String,
    val shortLabel: String,
    val isSquare: Boolean
) {
    QR_CODE("QR_CODE", "QR Code", "QR", true),
    CODE_128("CODE_128", "Code 128", "CODE 128", false),
    EAN_13("EAN_13", "EAN-13", "EAN-13", false),
    PDF_417("PDF_417", "PDF417", "PDF417", false);

    companion object {
        fun fromId(id: String?): PassBarcodeFormat {
            return entries.firstOrNull { it.name.equals(id, ignoreCase = true) || it.id.equals(id, ignoreCase = true) }
                ?: QR_CODE
        }
    }
}

enum class PassColorTheme(
    val title: String,
    val hexCode: String,
    val backgroundColor: Color,
    val textColor: Color,
    val secondaryTextColor: Color,
    val badgeBackgroundColor: Color,
    val badgeTextColor: Color,
    val dividerColor: Color
) {
    TICKET_AMBER(
        title = "Ticket Stub Amber",
        hexCode = "#FDE68A",
        backgroundColor = Color(0xFFFDE68A),
        textColor = Color(0xFF111111),
        secondaryTextColor = Color(0xFF4B3D12),
        badgeBackgroundColor = Color(0xFF111111),
        badgeTextColor = Color(0xFFFDE68A),
        dividerColor = Color(0xFFD97706)
    ),
    CINEMA_CRIMSON(
        title = "Cinema Crimson",
        hexCode = "#991B1B",
        backgroundColor = Color(0xFF991B1B),
        textColor = Color(0xFFFFFFFF),
        secondaryTextColor = Color(0xFFF3DADA),
        badgeBackgroundColor = Color(0xFFF59E0B),
        badgeTextColor = Color(0xFF111111),
        dividerColor = Color(0xFFF59E0B)
    ),
    VIP_OBSIDIAN(
        title = "VIP Pass Obsidian",
        hexCode = "#18181B",
        backgroundColor = Color(0xFF18181B),
        textColor = Color(0xFFF4F4F5),
        secondaryTextColor = Color(0xFFA1A1AA),
        badgeBackgroundColor = Color(0xFFD9A62E),
        badgeTextColor = Color(0xFF111111),
        dividerColor = Color(0xFFD9A62E)
    ),
    BOARDING_MINT(
        title = "Boarding Mint",
        hexCode = "#CCFBF1",
        backgroundColor = Color(0xFFCCFBF1),
        textColor = Color(0xFF111111),
        secondaryTextColor = Color(0xFF0F5E57),
        badgeBackgroundColor = Color(0xFF0F766E),
        badgeTextColor = Color(0xFFFFFFFF),
        dividerColor = Color(0xFF0F766E)
    ),
    CLUBHOUSE_COBALT(
        title = "Clubhouse Cobalt",
        hexCode = "#DBEAFE",
        backgroundColor = Color(0xFFDBEAFE),
        textColor = Color(0xFF1E3A8A),
        secondaryTextColor = Color(0xFF2B52AA),
        badgeBackgroundColor = Color(0xFF1D4ED8),
        badgeTextColor = Color(0xFFFFFFFF),
        dividerColor = Color(0xFF2563EB)
    );

    companion object {
        fun fromNameOrNull(value: String?): PassColorTheme? {
            val normalized = value?.trim()?.takeIf { it.isNotEmpty() } ?: return null
            return entries.firstOrNull { it.name.equals(normalized, ignoreCase = true) }
                ?: entries.firstOrNull { it.title.equals(normalized, ignoreCase = true) }
                ?: entries.firstOrNull { it.hexCode.equals(normalized, ignoreCase = true) }
        }

        fun fromName(name: String?): PassColorTheme {
            return fromNameOrNull(name) ?: TICKET_AMBER
        }

        fun resolveFromBackup(theme: String?): PassColorTheme {
            return fromNameOrNull(theme) ?: TICKET_AMBER
        }
    }
}

data class VaultPass(
    val id: Long = 0,
    val title: String,
    val issuer: String = "",
    val category: PassCategory = PassCategory.LOYALTY,
    val codeValue: String,
    val barcodeFormat: PassBarcodeFormat = PassBarcodeFormat.QR_CODE,
    val eventDate: String = "",
    val autoDeleteDate: String = "",
    val colorTheme: PassColorTheme = PassColorTheme.TICKET_AMBER,
    val isPinned: Boolean = false,
    val isDemo: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
) {
    val cleanTitle: String get() = title.trim()
    val cleanIssuer: String get() = issuer.trim()
    val cleanCode: String get() = codeValue.trim()
    val cleanEventDate: String get() = eventDate.trim()
    val cleanAutoDeleteDate: String get() = autoDeleteDate.trim()

    val formattedEventDate: String
        get() = PassDateHelper.formatDisplayDate(cleanEventDate)

    val formattedAutoDeleteShort: String
        get() = PassDateHelper.formatShortDate(cleanAutoDeleteDate)

    val formattedAutoDeleteFull: String
        get() = PassDateHelper.formatDisplayDate(cleanAutoDeleteDate)

    val metadataSummaryLine: String
        get() {
            val parts = mutableListOf<String>()
            if (cleanEventDate.isNotEmpty()) {
                parts.add(formattedEventDate)
            }
            if (cleanAutoDeleteDate.isNotEmpty()) {
                parts.add("Auto-delete: $formattedAutoDeleteShort")
            }
            return if (parts.isEmpty()) "No expiry" else parts.joinToString("  •  ")
        }

    val badgeLabel: String
        get() {
            val titleLower = cleanTitle.lowercase(Locale.US)
            return if (category == PassCategory.EVENT_BOARDING &&
                (titleLower.contains("boarding") || titleLower.contains("→") || titleLower.contains("->") || titleLower.contains("flight"))
            ) {
                "BOARDING PASS"
            } else {
                category.badgeLabel
            }
        }
}

object PassDateHelper {
    private val ISO_REGEX = Regex("^(\\d{4})-(\\d{2})-(\\d{2})$")
    private val MONTH_NAMES = arrayOf(
        "JAN", "FEB", "MAR", "APR", "MAY", "JUN",
        "JUL", "AUG", "SEP", "OCT", "NOV", "DEC"
    )

    fun currentIsoDate(): String {
        val cal = Calendar.getInstance()
        val y = cal.get(Calendar.YEAR)
        val m = cal.get(Calendar.MONTH) + 1
        val d = cal.get(Calendar.DAY_OF_MONTH)
        return formatIsoDate(y, m, d)
    }

    fun formatIsoDate(year: Int, monthOneBased: Int, day: Int): String {
        val mm = monthOneBased.coerceIn(1, 12).toString().padStart(2, '0')
        val dd = day.coerceIn(1, 31).toString().padStart(2, '0')
        return "$year-$mm-$dd"
    }

    fun parseIsoDate(raw: String): Triple<Int, Int, Int>? {
        val match = ISO_REGEX.matchEntire(raw.trim()) ?: return null
        val y = match.groupValues[1].toIntOrNull() ?: return null
        val m = match.groupValues[2].toIntOrNull() ?: return null
        val d = match.groupValues[3].toIntOrNull() ?: return null
        if (m !in 1..12 || d !in 1..31) return null
        return Triple(y, m, d)
    }

    fun isValidIsoDate(raw: String): Boolean = parseIsoDate(raw) != null

    /**
     * Returns true when [autoDeleteDate] is a valid ISO date (`YYYY-MM-DD`) and
     * [todayIso] is on or after that date (e.g., movie on Dec 24 with auto-delete Dec 25
     * gets deleted once Dec 25 arrives).
     */
    fun isDueForAutoDelete(
        autoDeleteDate: String,
        todayIso: String = currentIsoDate()
    ): Boolean {
        val target = parseIsoDate(autoDeleteDate) ?: return false
        val today = parseIsoDate(todayIso) ?: return false
        val targetKey = target.first * 10000 + target.second * 100 + target.third
        val todayKey = today.first * 10000 + today.second * 100 + today.third
        return todayKey >= targetKey
    }

    fun formatDisplayDate(raw: String): String {
        val trimmed = raw.trim()
        val parsed = parseIsoDate(trimmed) ?: return trimmed
        val monthName = MONTH_NAMES[parsed.second - 1]
        val dd = parsed.third.toString().padStart(2, '0')
        return "$dd $monthName ${parsed.first}"
    }

    fun formatShortDate(raw: String): String {
        val trimmed = raw.trim()
        val parsed = parseIsoDate(trimmed) ?: return trimmed
        val monthName = MONTH_NAMES[parsed.second - 1]
        val dd = parsed.third.toString().padStart(2, '0')
        return "$dd $monthName"
    }
}
