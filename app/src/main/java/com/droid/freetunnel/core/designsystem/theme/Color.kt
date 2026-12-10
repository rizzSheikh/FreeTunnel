package com.droid.freetunnel.core.designsystem.theme

import androidx.compose.ui.graphics.Color

// Mirrors the "Color" variable collection in the Figma file.
object OG {
    val Bg = Color(0xFF0B1220)
    val Surface = Color(0xFF141C2F)
    val Surface2 = Color(0xFF1E2840)
    val Primary = Color(0xFF4F7CFF)
    val PrimaryTint18 = Color(0x2E4F7CFF) // color/tint/primary-18
    val Success = Color(0xFF3DDC97)
    val Warning = Color(0xFFF5B84A)
    val Danger = Color(0xFFFF6B6B)
    val Text = Color(0xFFE9EDF5)
    val TextMuted = Color(0xFF8C97AD)
    val Border = Color(0xFF26314A)

    fun pingColor(ms: Int?): Color = when {
        ms == null -> TextMuted
        ms < 100 -> Success
        ms < 200 -> Warning
        else -> Danger
    }
}
