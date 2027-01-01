package com.nagopy.android.yoursystemisuptodate

internal const val MIN_WIDGET_WIDTH_DP = 40f
internal const val MIN_WIDGET_HEIGHT_DP = 40f
internal const val STANDARD_WIDGET_WIDTH_DP = 100f
internal const val TWO_COLUMN_WIDGET_WIDTH_DP = 180f
internal const val WIDE_WIDGET_WIDTH_DP = 220f
internal const val LARGE_WIDGET_WIDTH_DP = 220f
internal const val EXTRA_TALL_WIDGET_HEIGHT_DP = 280f

/**
 * What the tall layouts need for all their lines. One row on a Pixel with Android 17 is 105dp high.
 * Large text needs more height, and the short layouts stay readable there.
 */
internal fun tallWidgetHeightDp(fontScale: Float): Float = 100f * fontScale.coerceAtLeast(1f)

internal enum class AndroidVersionWidgetLayout {
    COMPACT,
    NARROW_TALL,
    NARROW_EXTRA_TALL,
    STANDARD_SHORT,
    STANDARD_TALL,
    WIDE_SHORT,
    LARGE,
}
