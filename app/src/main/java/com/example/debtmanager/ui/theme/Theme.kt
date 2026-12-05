package com.example.shopsystem.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val DarkColorScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = DarkOnPrimaryContainer,
    secondary = DarkSecondary,
    onSecondary = DarkOnSecondary,
    secondaryContainer = DarkSecondaryContainer,
    onSecondaryContainer = DarkOnSecondaryContainer,
    tertiary = DarkTertiary,
    onTertiary = DarkOnTertiary,
    tertiaryContainer = DarkTertiaryContainer,
    onTertiaryContainer = DarkOnTertiaryContainer,
    error = DarkError,
    onError = DarkOnError,
    errorContainer = DarkErrorContainer,
    onErrorContainer = DarkOnErrorContainer,
    background = DarkBackground,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
    surfaceContainerLowest = Color(0xFF0B1214),
    surfaceContainerLow = Color(0xFF121C1F),
    surfaceContainer = Color(0xFF172327),
    surfaceContainerHigh = Color(0xFF1E2B2F),
    surfaceContainerHighest = Color(0xFF243236)
)

private val LightColorScheme = lightColorScheme(
    primary = LightPrimary,
    onPrimary = Color.White,
    primaryContainer = LightPrimaryContainer,
    onPrimaryContainer = LightOnPrimaryContainer,
    secondary = LightSecondary,
    onSecondary = Color.White,
    secondaryContainer = LightSecondaryContainer,
    onSecondaryContainer = LightOnSecondaryContainer,
    tertiary = LightTertiary,
    onTertiary = Color.White,
    tertiaryContainer = LightTertiaryContainer,
    onTertiaryContainer = LightOnTertiaryContainer,
    error = LightError,
    onError = Color.White,
    errorContainer = LightErrorContainer,
    onErrorContainer = LightOnErrorContainer,
    background = LightBackground,
    onBackground = LightOnSurface,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    outline = LightOutline,
    outlineVariant = LightOutlineVariant,
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF7FAFA),
    surfaceContainer = Color(0xFFF0F4F4),
    surfaceContainerHigh = Color(0xFFE9EFF0),
    surfaceContainerHighest = Color(0xFFE4ECED)
)

// حواف موحدة ومريحة لكل العناصر (كروت، أزرار، حقول، قوائم)
private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp), // حقول الإدخال
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),     // الكروت والأزرار
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

// نفس الخط الموجود في Typography.kt مع رفع الأحجام بحيث لا يوجد أي نص أصغر من 14sp
private val AppTypography = Typography.copy(
    headlineMedium = Typography.headlineMedium.copy(fontSize = 28.sp, lineHeight = 36.sp),
    headlineSmall = Typography.headlineSmall.copy(fontSize = 24.sp, lineHeight = 32.sp),
    titleLarge = Typography.titleLarge.copy(fontSize = 22.sp, lineHeight = 30.sp),
    titleMedium = Typography.titleMedium.copy(fontSize = 18.sp, lineHeight = 26.sp),
    titleSmall = Typography.titleSmall.copy(fontSize = 16.sp, lineHeight = 24.sp),
    bodyLarge = Typography.bodyLarge.copy(fontSize = 17.sp, lineHeight = 26.sp),
    bodyMedium = Typography.bodyMedium.copy(fontSize = 16.sp, lineHeight = 24.sp),
    bodySmall = Typography.bodySmall.copy(fontSize = 14.sp, lineHeight = 20.sp),
    labelLarge = Typography.labelLarge.copy(fontSize = 16.sp, lineHeight = 22.sp),
    labelMedium = Typography.labelMedium.copy(fontSize = 14.sp, lineHeight = 20.sp),
    labelSmall = Typography.labelSmall.copy(fontSize = 14.sp, lineHeight = 20.sp)
)

@Composable
fun ShopSystemTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
