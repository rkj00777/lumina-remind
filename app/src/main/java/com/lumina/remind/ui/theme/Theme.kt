package com.lumina.remind.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.lumina.remind.data.ReminderCategory

object LuminaColors {
    val DeepObsidian = Color(0xFF090B14)
    val MidnightIndigo = Color(0xFF0F1428)
    val GlassSurface = Color(0x1FFFFFFF)
    val GlassSurfaceStrong = Color(0x2EFFFFFF)
    val GlassBorderTop = Color(0x52FFFFFF)
    val GlassBorderBottom = Color(0x14FFFFFF)

    val TextPrimary = Color(0xFFF8FAFC)
    val TextSecondary = Color(0xFFB4C0D8)
    val TextMuted = Color(0xFF7D8AA6)

    val BillAmber = Color(0xFFFBBF24)
    val BillEmerald = Color(0xFF34D399)
    val BirthdayRose = Color(0xFFF472B6)
    val AnniversaryCoral = Color(0xFFFB7185)
    val TaskCyan = Color(0xFF38BDF8)
    val FutureViolet = Color(0xFFA78BFA)
    val OverdueRed = Color(0xFFF87171)
}

fun ReminderCategory.accentColor(): Color = when (this) {
    ReminderCategory.BILL -> LuminaColors.BillAmber
    ReminderCategory.BIRTHDAY -> LuminaColors.BirthdayRose
    ReminderCategory.ANNIVERSARY -> LuminaColors.AnniversaryCoral
    ReminderCategory.TASK -> LuminaColors.TaskCyan
    ReminderCategory.FUTURE_ACTIVITY -> LuminaColors.FutureViolet
}

private val LuminaDarkColorScheme = darkColorScheme(
    primary = LuminaColors.TaskCyan,
    onPrimary = LuminaColors.DeepObsidian,
    secondary = LuminaColors.FutureViolet,
    onSecondary = LuminaColors.DeepObsidian,
    tertiary = LuminaColors.BillAmber,
    background = LuminaColors.DeepObsidian,
    onBackground = LuminaColors.TextPrimary,
    surface = LuminaColors.MidnightIndigo,
    onSurface = LuminaColors.TextPrimary,
    surfaceVariant = Color(0xFF171E38),
    onSurfaceVariant = LuminaColors.TextSecondary,
    error = LuminaColors.OverdueRed
)

private val LuminaTypography = Typography(
    headlineLarge = TextStyle(
        fontSize = 30.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.5).sp,
        color = LuminaColors.TextPrimary
    ),
    headlineSmall = TextStyle(
        fontSize = 20.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = (-0.2).sp,
        color = LuminaColors.TextPrimary
    ),
    titleMedium = TextStyle(
        fontSize = 16.sp,
        fontWeight = FontWeight.SemiBold,
        color = LuminaColors.TextPrimary
    ),
    bodyMedium = TextStyle(
        fontSize = 14.sp,
        fontWeight = FontWeight.Normal,
        color = LuminaColors.TextSecondary
    ),
    labelMedium = TextStyle(
        fontSize = 12.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = 0.2.sp,
        color = LuminaColors.TextSecondary
    )
)

@Composable
fun LuminaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LuminaDarkColorScheme,
        typography = LuminaTypography,
        content = content
    )
}
