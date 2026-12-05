package com.example.shopsystem.ui.theme

import androidx.compose.ui.graphics.Color

/*
 * لوحة ألوان موحدة للتطبيق، مصممة للاستخدام لساعات طويلة:
 *  - خلفيات رمادية مخضرة هادئة (مش أبيض ساطع) لتقليل إجهاد العين.
 *  - نص غامق جداً على خلفية فاتحة (والعكس في الداكن) بنسبة تباين لا تقل عن 4.5:1 لكل النصوص.
 *  - معنى ثابت لكل لون في كل الشاشات:
 *      التيل (Primary)     = هوية التطبيق والتنقل والأزرار الرئيسية
 *      الأخضر (Tertiary)   = إيراد / سداد / ربح
 *      الأحمر (Error)      = مصروف / مديونية / حذف / خسارة
 *      الرمادي المزرق (Secondary) = معلومات محايدة (إجماليات السنة)
 */

// ───────────── الوضع الفاتح ─────────────
val LightBackground = Color(0xFFF2F5F5)
val LightSurface = Color(0xFFFFFFFF)
val LightSurfaceVariant = Color(0xFFE4ECED)
val LightOnSurface = Color(0xFF162226)
val LightOnSurfaceVariant = Color(0xFF41555A)
val LightOutline = Color(0xFF6A7C80)
val LightOutlineVariant = Color(0xFFC6D3D5)

val LightPrimary = Color(0xFF0B6372)
val LightPrimaryContainer = Color(0xFFD3EAEE)
val LightOnPrimaryContainer = Color(0xFF07323A)

val LightSecondary = Color(0xFF465A66)
val LightSecondaryContainer = Color(0xFFE0E7EB)
val LightOnSecondaryContainer = Color(0xFF1E2C35)

val LightTertiary = Color(0xFF1B6E43)
val LightTertiaryContainer = Color(0xFFD6EEDF)
val LightOnTertiaryContainer = Color(0xFF0B3A21)

val LightError = Color(0xFFB3261E)
val LightErrorContainer = Color(0xFFFADCD8)
val LightOnErrorContainer = Color(0xFF5A120E)

// ───────────── الوضع الداكن ─────────────
val DarkBackground = Color(0xFF0F1719)
val DarkSurface = Color(0xFF152024)
val DarkSurfaceVariant = Color(0xFF243236)
val DarkOnSurface = Color(0xFFE2EBED)
val DarkOnSurfaceVariant = Color(0xFFB4C4C8)
val DarkOutline = Color(0xFF7D9095)
val DarkOutlineVariant = Color(0xFF34464B)

val DarkPrimary = Color(0xFF6CC4D2)
val DarkOnPrimary = Color(0xFF00363E)
val DarkPrimaryContainer = Color(0xFF1E4A53)
val DarkOnPrimaryContainer = Color(0xFFD0EEF2)

val DarkSecondary = Color(0xFFAFC3CC)
val DarkOnSecondary = Color(0xFF1B2E36)
val DarkSecondaryContainer = Color(0xFF33444C)
val DarkOnSecondaryContainer = Color(0xFFDCE7EB)

val DarkTertiary = Color(0xFF7FD1A0)
val DarkOnTertiary = Color(0xFF05301A)
val DarkTertiaryContainer = Color(0xFF1F4A33)
val DarkOnTertiaryContainer = Color(0xFFD1F0DD)

val DarkError = Color(0xFFFF9D93)
val DarkOnError = Color(0xFF4A0D09)
val DarkErrorContainer = Color(0xFF5E2420)
val DarkOnErrorContainer = Color(0xFFFFDAD6)

// ───────────── أسماء قديمة (للتوافق فقط) ─────────────
// لو مفيش أي ملف تاني في المشروع بيستخدمها تقدر تحذف الجزء ده.
val Purple80 = DarkPrimary
val PurpleGrey80 = DarkSecondary
val Pink80 = DarkError
val Purple40 = LightPrimary
val PurpleGrey40 = LightSecondary
val Pink40 = LightError
val SuccessGreen = LightTertiary
val WarmBackground = LightBackground
val SoftSurfaceVariant = LightSurfaceVariant
