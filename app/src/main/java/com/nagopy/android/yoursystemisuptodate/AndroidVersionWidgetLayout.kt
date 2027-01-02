package com.nagopy.android.yoursystemisuptodate

import android.util.SizeF

private const val MIN_SIZE_DP = 40f
private const val STANDARD_WIDTH_DP = 100f
private const val TWO_COLUMN_WIDTH_DP = 180f
private const val WIDE_WIDTH_DP = 220f
private const val EXTRA_TALL_HEIGHT_DP = 280f

/**
 * The low layouts share any height from here on between their lines, with texts of about 10dp at this height.
 * One row of a home screen is often lower than what the tall layouts need, and differs between devices,
 * displays and settings: 92dp to 105dp on a Pixel with Android 17 alone.
 */
internal const val LOW_LAYOUT_HEIGHT_DP = 72f
internal const val LOW_LAYOUT_WIDTH_DP = 130f

/** What the tall layouts need for all their lines. Large text needs more height. */
internal fun tallWidgetHeightDp(fontScale: Float): Float = 100f * fontScale.coerceAtLeast(1f)
internal fun standardTallWidgetHeightDp(fontScale: Float): Float = 120f * fontScale.coerceAtLeast(1f)

internal enum class AndroidVersionWidgetLayout {
    COMPACT,
    NARROW_TALL,
    NARROW_EXTRA_TALL,
    STANDARD_SHORT,
    STANDARD_LOW,
    STANDARD_TALL,
    WIDE_SHORT,
    WIDE_LOW,
    LARGE,
}

/**
 * Of the sizes that fit into the widget, the home screen takes the one closest to it, in both directions.
 * That is why the same layout is here for several sizes. Android allows 16 at most.
 */
internal fun androidVersionWidgetLayouts(fontScale: Float): Map<SizeF, AndroidVersionWidgetLayout> {
    val tall = tallWidgetHeightDp(fontScale)
    val standardTall = standardTallWidgetHeightDp(fontScale)
    return linkedMapOf(
        SizeF(MIN_SIZE_DP, MIN_SIZE_DP) to AndroidVersionWidgetLayout.COMPACT,
        SizeF(MIN_SIZE_DP, tall) to AndroidVersionWidgetLayout.NARROW_TALL,
        SizeF(MIN_SIZE_DP, EXTRA_TALL_HEIGHT_DP) to AndroidVersionWidgetLayout.NARROW_EXTRA_TALL,
        SizeF(STANDARD_WIDTH_DP, MIN_SIZE_DP) to AndroidVersionWidgetLayout.STANDARD_SHORT,
        SizeF(LOW_LAYOUT_WIDTH_DP, LOW_LAYOUT_HEIGHT_DP) to AndroidVersionWidgetLayout.STANDARD_LOW,
        SizeF(STANDARD_WIDTH_DP, tall) to AndroidVersionWidgetLayout.STANDARD_LOW,
        SizeF(STANDARD_WIDTH_DP, standardTall) to AndroidVersionWidgetLayout.STANDARD_TALL,
        SizeF(STANDARD_WIDTH_DP, EXTRA_TALL_HEIGHT_DP) to AndroidVersionWidgetLayout.STANDARD_TALL,
        SizeF(TWO_COLUMN_WIDTH_DP, MIN_SIZE_DP) to AndroidVersionWidgetLayout.STANDARD_SHORT,
        SizeF(TWO_COLUMN_WIDTH_DP, LOW_LAYOUT_HEIGHT_DP) to AndroidVersionWidgetLayout.STANDARD_LOW,
        SizeF(TWO_COLUMN_WIDTH_DP, standardTall) to AndroidVersionWidgetLayout.STANDARD_TALL,
        SizeF(TWO_COLUMN_WIDTH_DP, EXTRA_TALL_HEIGHT_DP) to AndroidVersionWidgetLayout.STANDARD_TALL,
        SizeF(WIDE_WIDTH_DP, MIN_SIZE_DP) to AndroidVersionWidgetLayout.WIDE_SHORT,
        SizeF(WIDE_WIDTH_DP, LOW_LAYOUT_HEIGHT_DP) to AndroidVersionWidgetLayout.WIDE_LOW,
        SizeF(WIDE_WIDTH_DP, tall) to AndroidVersionWidgetLayout.LARGE,
        SizeF(WIDE_WIDTH_DP, EXTRA_TALL_HEIGHT_DP) to AndroidVersionWidgetLayout.LARGE,
    )
}
