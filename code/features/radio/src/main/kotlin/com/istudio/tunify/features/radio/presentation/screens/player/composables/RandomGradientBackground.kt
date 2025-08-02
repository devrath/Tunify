package com.istudio.tunify.features.radio.presentation.screens.player.composables

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import kotlin.random.Random


fun randomGradientBackground(): Brush {

    val colors = List(Random.nextInt(2, 5)) {
        Color(
            red = Random.nextInt(100, 256),
            green = Random.nextInt(100, 256),
            blue = Random.nextInt(100, 256),
            alpha = 255
        )
    }
    /*val gradientType = Brush.verticalGradient(colors)

    return when (gradientType) {
        GradientType.VERTICAL -> Brush.verticalGradient(colors)
        GradientType.HORIZONTAL -> Brush.horizontalGradient(colors)
        GradientType.RADIAL -> Brush.radialGradient(colors)
        GradientType.SWEEP -> Brush.sweepGradient(colors)
    }*/

    return  Brush.verticalGradient(colors)
}

enum class GradientType {
    VERTICAL, HORIZONTAL, RADIAL, SWEEP
}