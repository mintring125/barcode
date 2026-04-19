package com.naeneun.librarycard.util

import android.graphics.Color
import androidx.core.graphics.toColorInt

object CardColorPalette {
    private val palettes = listOf(
        Palette("#1F3C88", "#102A62", "#FFF8E8"),
        Palette("#0E7490", "#155E75", "#F3FCFF"),
        Palette("#9A3412", "#7C2D12", "#FFF6ED"),
        Palette("#166534", "#14532D", "#F3FFF6"),
        Palette("#7C3AED", "#5B21B6", "#FBF7FF"),
        Palette("#BE185D", "#9D174D", "#FFF1F7"),
        Palette("#B45309", "#92400E", "#FFF8EB"),
        Palette("#334155", "#1E293B", "#F8FAFC")
    )

    fun pickFor(libraryName: String, memberName: String, memberNumber: String): PaletteColors {
        val seed = "$libraryName|$memberName|$memberNumber"
        val palette = palettes[(seed.hashCode() and Int.MAX_VALUE) % palettes.size]
        return palette.toColors()
    }

    fun from(cardColorHex: String, accentColorHex: String): PaletteColors {
        val cardColor = cardColorHex.parseColor("#2D3A4B")
        val barcodeColor = accentColorHex.parseColor("#111111")
        return PaletteColors(
            cardColorHex = cardColor.toHex(),
            barcodeColorHex = barcodeColor.toHex(),
            barcodeBackgroundHex = "#FFFDF7",
            cardColor = cardColor,
            barcodeColor = barcodeColor,
            barcodeBackgroundColor = "#FFFDF7".toColorInt()
        )
    }

    private fun Palette.toColors(): PaletteColors {
        return PaletteColors(
            cardColorHex = cardColorHex,
            barcodeColorHex = barcodeColorHex,
            barcodeBackgroundHex = barcodeBackgroundHex,
            cardColor = cardColorHex.toColorInt(),
            barcodeColor = barcodeColorHex.toColorInt(),
            barcodeBackgroundColor = barcodeBackgroundHex.toColorInt()
        )
    }

    private fun String.parseColor(fallback: String): Int {
        return runCatching { toColorInt() }.getOrDefault(Color.parseColor(fallback))
    }

    private fun Int.toHex(): String {
        return String.format("#%06X", 0xFFFFFF and this)
    }
}

data class PaletteColors(
    val cardColorHex: String,
    val barcodeColorHex: String,
    val barcodeBackgroundHex: String,
    val cardColor: Int,
    val barcodeColor: Int,
    val barcodeBackgroundColor: Int
)

private data class Palette(
    val cardColorHex: String,
    val barcodeColorHex: String,
    val barcodeBackgroundHex: String
)
