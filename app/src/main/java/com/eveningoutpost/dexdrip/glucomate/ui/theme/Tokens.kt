package com.eveningoutpost.dexdrip.glucomate.ui.theme

import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Design tokens — a small, consistent spacing/type/shape scale so the UI reads as one
 * coherent system rather than ad-hoc per-screen values (Apple-style 8pt rhythm + a clear
 * type hierarchy). Use these instead of sprinkling literal dp/sp.
 */
object Space {
    val xxs = 2.dp
    val xs = 4.dp
    val sm = 8.dp
    val md = 12.dp
    val lg = 16.dp
    val xl = 20.dp
    val xxl = 24.dp
}

object Type {
    // Section/eyebrow labels
    val eyebrow = 11.sp
    // Supporting/caption text
    val caption = 12.sp
    val captionSm = 10.sp
    // Body
    val body = 14.sp
    val bodySm = 13.sp
    // Numeric / emphasis (carb values etc.)
    val value = 17.sp
    val valueSm = 15.sp
    // Titles
    val title = 17.sp
}

object Radius {
    val sm = 8.dp
    val md = 12.dp
    val lg = 14.dp
    val pill = 999.dp
}

/** Minimum comfortable tap target (Material/Apple guidance ~44-48dp). */
object Touch {
    val min = 48.dp
    val row = 56.dp
}
