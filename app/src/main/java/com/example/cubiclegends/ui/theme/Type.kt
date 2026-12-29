package com.example.cubiclegends.ui.theme
import androidx.compose.material3.Typography
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import com.example.cubiclegends.R

private val GameFont = FontFamily(Font(R.font.oswald))
private val base = Typography()

val Typography = Typography(
    displayLarge = base.displayLarge.copy(fontFamily = GameFont),
    displayMedium = base.displayMedium.copy(fontFamily = GameFont),
    displaySmall = base.displaySmall.copy(fontFamily = GameFont),
    headlineLarge = base.headlineLarge.copy(fontFamily = GameFont),
    headlineMedium = base.headlineMedium.copy(fontFamily = GameFont),
    headlineSmall = base.headlineSmall.copy(fontFamily = GameFont),
    titleLarge = base.titleLarge.copy(fontFamily = GameFont),
    titleMedium = base.titleMedium.copy(fontFamily = GameFont),
    titleSmall = base.titleSmall.copy(fontFamily = GameFont),
    bodyLarge = base.bodyLarge.copy(fontFamily = GameFont),
    bodyMedium = base.bodyMedium.copy(fontFamily = GameFont),
    bodySmall = base.bodySmall.copy(fontFamily = GameFont),
    labelLarge = base.labelLarge.copy(fontFamily = GameFont),
    labelMedium = base.labelMedium.copy(fontFamily = GameFont),
    labelSmall = base.labelSmall.copy(fontFamily = GameFont)
)