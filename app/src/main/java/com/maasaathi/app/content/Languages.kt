package com.maasaathi.app.content

/**
 * Languages Bloom offers. English is the default; Hindi is fully
 * supported. More languages are listed as "coming soon" until a
 * reviewed translation exists — they never silently fall back.
 * UI copy itself lives inline as primary(hindi, english) pairs at
 * each call site; see docs/I18N.md for the strings decision.
 */
data class LanguageOption(
    val code: String,
    val nativeName: String,
    val englishName: String,
    val available: Boolean,
)

/** Global language architecture: en + hi shipped; the rest coming soon. */
val supportedLanguages: List<LanguageOption> = listOf(
    LanguageOption("en", "English", "English", available = true),
    LanguageOption("es", "Español", "Spanish", available = false),
    LanguageOption("fr", "Français", "French", available = false),
    LanguageOption("pt", "Português", "Portuguese", available = false),
    LanguageOption("ar", "العربية", "Arabic", available = false),
    LanguageOption("hi", "हिन्दी", "Hindi", available = true),
    LanguageOption("sw", "Kiswahili", "Swahili", available = false),
)

fun languageOption(code: String): LanguageOption? =
    supportedLanguages.firstOrNull { it.code == code }
