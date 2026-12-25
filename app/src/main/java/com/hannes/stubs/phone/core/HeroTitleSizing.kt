package com.hannes.stubs.phone.core

import kotlin.math.max
import kotlin.math.min

/**
 * Shared hero title sizing (port of iOS `HeroTitleSizing.swift` + `HeroTitleFit`):
 * Both team lines share ONE font size and ONE horizontal squeeze, solved from the longer line,
 * so neither club looks subordinate. Squeeze first (down to the floor), then step the font size down.
 */
object HeroTitleSizing {
    fun solve(
        longestWidthAtBase: Double,
        baseSize: Double,
        baseScaleX: Double,
        floorScaleX: Double,
        minSize: Double,
        available: Double,
    ): Pair<Double, Double> {
        var scaleX = baseScaleX
        var size = baseSize
        if (longestWidthAtBase * scaleX > available && longestWidthAtBase > 0.0) {
            scaleX = max(floorScaleX, available / longestWidthAtBase)
            val fitted = longestWidthAtBase * scaleX
            if (fitted > available) {
                size = max(minSize, baseSize * (available / fitted))
            }
        }
        return size to scaleX
    }

    /**
     * Solves `(fontSize, scaleX, ruleWidth)` for the centred 3-beat hero poster lockup
     * (`BAYERN` / `— VS —` / `DORTMUND`), matching iOS `HomeView.swift`'s `HeroTitleFit`.
     */
    data class Fit(
        val fontSize: Float,
        val scaleX: Float,
        val ruleWidth: Float,
    )

    fun solvePosterFit(
        w1AtBasePx: Float,
        w2AtBasePx: Float,
        availablePx: Float,
        density: Float,
        baseSize: Float = PhoneTokens.TITLE_LINE1,
        baseScaleX: Float = PhoneTokens.TITLE_SCALE_X,
        floorScaleX: Float = PhoneTokens.TITLE_FLOOR_SCALE_X,
        minSize: Float = PhoneTokens.TITLE_MIN_SIZE,
        titleSlantDeg: Float = PhoneTokens.TITLE_SLANT,
        vsSize: Float = PhoneTokens.TITLE_VS,
    ): Fit {
        val slantPadDp = baseSize * kotlin.math.tan(Math.toRadians(titleSlantDeg.toDouble())).toFloat() * 0.55f
        val availableDp = max(120.0, (availablePx / density - slantPadDp * 2f).toDouble())
        val longestDp = max(w1AtBasePx, w2AtBasePx) / density

        val (solvedSize, solvedScaleX) = solve(
            longestWidthAtBase = longestDp.toDouble(),
            baseSize = baseSize.toDouble(),
            baseScaleX = baseScaleX.toDouble(),
            floorScaleX = floorScaleX.toDouble(),
            minSize = minSize.toDouble(),
            available = availableDp,
        )

        val renderedLongestDp = longestDp * (solvedSize / baseSize) * solvedScaleX
        val targetTotalDp = min(availableDp * 0.94, max(236.0, renderedLongestDp * 1.02))
        val vsAllowanceDp = vsSize * 1.3 + 28.0
        val ruleWidthDp = max(48.0, min(110.0, (targetTotalDp - vsAllowanceDp) / 2.0))

        return Fit(
            fontSize = solvedSize.toFloat(),
            scaleX = solvedScaleX.toFloat(),
            ruleWidth = ruleWidthDp.toFloat(),
        )
    }
}
