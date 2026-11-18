package com.example.localworkconnect.model

import java.util.Locale

enum class AppLanguage(
    val code: String,
    val displayName: String,
    val nativeName: String,
    val shortBadge: String,
    val ttsLocale: Locale,
    val speechLocaleCode: String
) {
    ENGLISH(
        code = "en",
        displayName = "English",
        nativeName = "English",
        shortBadge = "EN",
        ttsLocale = Locale("en", "IN"),
        speechLocaleCode = "en-IN"
    ),
    HINDI(
        code = "hi",
        displayName = "Hindi",
        nativeName = "हिंदी",
        shortBadge = "हिं",
        ttsLocale = Locale("hi", "IN"),
        speechLocaleCode = "hi-IN"
    ),
    TELUGU(
        code = "te",
        displayName = "Telugu",
        nativeName = "తెలుగు",
        shortBadge = "తె",
        ttsLocale = Locale("te", "IN"),
        speechLocaleCode = "te-IN"
    );

    companion object {
        fun fromCode(code: String): AppLanguage {
            return entries.find { it.code.equals(code, ignoreCase = true) } ?: ENGLISH
        }
    }
}
