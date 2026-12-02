package com.group11.cafe.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.font.*
import com.group11.cafe.R

private val display = FontFamily(Font(R.font.fraunces_semibold, FontWeight.SemiBold), Font(R.font.fraunces_bold, FontWeight.Bold))
private val body = FontFamily(Font(R.font.dmsans_regular), Font(R.font.dmsans_medium, FontWeight.Medium), Font(R.font.dmsans_bold, FontWeight.Bold))
private val base = Typography()
val Typography = Typography(
    displaySmall = base.displaySmall.copy(fontFamily = display, fontWeight = FontWeight.SemiBold),
    headlineLarge = base.headlineLarge.copy(fontFamily = display, fontWeight = FontWeight.SemiBold),
    headlineMedium = base.headlineMedium.copy(fontFamily = display, fontWeight = FontWeight.SemiBold),
    headlineSmall = base.headlineSmall.copy(fontFamily = display, fontWeight = FontWeight.SemiBold),
    titleLarge = base.titleLarge.copy(fontFamily = display, fontWeight = FontWeight.SemiBold),
    titleMedium = base.titleMedium.copy(fontFamily = body),
    titleSmall = base.titleSmall.copy(fontFamily = body),
    bodyLarge = base.bodyLarge.copy(fontFamily = body),
    bodyMedium = base.bodyMedium.copy(fontFamily = body),
    bodySmall = base.bodySmall.copy(fontFamily = body),
    labelLarge = base.labelLarge.copy(fontFamily = body),
    labelMedium = base.labelMedium.copy(fontFamily = body),
    labelSmall = base.labelSmall.copy(fontFamily = body)
)
