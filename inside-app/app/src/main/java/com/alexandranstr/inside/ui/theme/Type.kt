package com.alexandranstr.inside.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import com.alexandranstr.inside.R

val LogoFontFamily = FontFamily(
    Font(
        resId = R.font.kalnia,
        weight = FontWeight.Bold,
        variationSettings = FontVariation.Settings(
            FontVariation.weight(700),
            FontVariation.width(100f),
        ),
    ),
)

val ThinFontFamily = FontFamily(
    Font(
        resId = R.font.kalnia,
        weight = FontWeight.Light,
        variationSettings = FontVariation.Settings(
            FontVariation.weight(300),
            FontVariation.width(100f),
        ),
    ),
)

val Typography = Typography()
