package com.banglatrac.tmss.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

// Corner radii per the redesign mock: inputs 14px, cards 16px, icon badges 10px, screen frame 20px.
val Shapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

/** Fully-rounded pill shape used for buttons, toggles, filter chips, and status badges in the mock. */
val PillShape = RoundedCornerShape(percent = 50)
