package com.example.localworkconnect.ui

/**
 * Utility functions for standardizing wage formatting, shifts, and job badges
 * aligned with industry standards (Apna, WorkIndia, Job Hai).
 */
object JobUiUtils {

    /**
     * Formats raw wage string into clean, readable currency representation.
     * E.g. "500" -> "₹500/day", "650" -> "₹650/day", "₹800/day" -> "₹800/day"
     */
    fun formatWage(raw: String?): String {
        if (raw.isNullOrBlank()) return "₹500/day"
        val trimmed = raw.trim()

        // Extract digits and decimals
        val cleaned = trimmed
            .replace("₹", "")
            .replace("/day", "")
            .replace("/ day", "")
            .replace("per day", "", ignoreCase = true)
            .replace("per task", "", ignoreCase = true)
            .replace("rupees", "", ignoreCase = true)
            .replace("rs.", "", ignoreCase = true)
            .replace("rs", "", ignoreCase = true)
            .trim()

        return if (cleaned.isNotEmpty() && cleaned.all { it.isDigit() || it == ',' || it == '.' }) {
            "₹$cleaned/day"
        } else if (!trimmed.startsWith("₹")) {
            "₹$trimmed"
        } else {
            trimmed
        }
    }
}
