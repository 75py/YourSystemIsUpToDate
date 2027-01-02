package com.nagopy.android.yoursystemisuptodate

import android.graphics.Rect
import android.util.SizeF
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.TextView
import com.nagopy.android.yoursystemisuptodate.AndroidVersionWidgetProvider.Companion.layoutResource
import kotlin.math.pow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.GraphicsMode

/** Draws the widget with real fonts and looks for texts that end with "…". */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class AndroidVersionWidgetFitTest {
    @Test
    fun texts_fitInEnglishAndJapanese() {
        val cut = mutableListOf<String>()
        for (language in listOf("en", "ja")) {
            RuntimeEnvironment.setQualifiers("+$language-xxhdpi")
            for ((layout, sizes) in SIZES) {
                for ((width, height) in sizes) {
                    cut += cutTexts(layout, width, height).map { "$language ${width}x$height: $it" }
                }
            }
        }
        assertEquals(emptyList<String>(), cut)
    }

    /** The home screen picks a tall layout from this height on. All lines must have room there. */
    @Test
    fun tallLayouts_fitLargeText() {
        for (scale in listOf(1f, 1.3f)) {
            RuntimeEnvironment.setQualifiers("+ja-xxhdpi")
            RuntimeEnvironment.setFontScale(scale)
            val height = tallWidgetHeightDp(scale).toInt()
            val standardHeight = standardTallWidgetHeightDp(scale).toInt()
            assertEquals(emptyList<String>(), cutTexts(R.layout.widget_android_version_standard_tall, 193, standardHeight))
            assertEquals(emptyList<String>(), cutTexts(R.layout.widget_android_version_large, 298, height))
            assertEquals(emptyList<String>(), cutTexts(R.layout.widget_android_version_narrow_tall, 90, height))
        }
    }

    /**
     * One row of a home screen has a different height on every device and display, and changes with the
     * settings. So this goes through all sizes instead of the ones of some devices.
     */
    @Test
    fun everyUsualSize_showsAllDetails() {
        val wrong = mutableListOf<String>()
        for (scale in listOf(1f, 1.3f, 2f)) {
            RuntimeEnvironment.setQualifiers("+ja-xxhdpi")
            RuntimeEnvironment.setFontScale(scale)
            val layouts = androidVersionWidgetLayouts(scale)
            assertTrue("Android allows 16 sizes", layouts.size <= 16)
            for (width in 150..400 step 10) {
                for (height in LOWEST_ROW_DP..240 step 4) {
                    val layout = chooseLikeTheHomeScreen(layouts, width, height)
                    if (layout !in WITH_ALL_DETAILS) wrong += "$scale ${width}x$height: $layout"
                    // Drawing is slow, so only what one row can be.
                    if (height <= 120 && width % 50 == 0) {
                        wrong += cutTexts(layout.layoutResource, width, height).map { "$scale ${width}x$height $layout: $it" }
                    }
                }
            }
        }
        assertEquals(emptyList<String>(), wrong)
    }

    /** What AppWidgetHostView does with a map of sizes. */
    private fun chooseLikeTheHomeScreen(
        layouts: Map<SizeF, AndroidVersionWidgetLayout>,
        width: Int,
        height: Int,
    ): AndroidVersionWidgetLayout = layouts.entries
        .filter { (size, _) -> size.width <= width && size.height <= height }
        .minBy { (size, _) -> (width - size.width).pow(2) + (height - size.height).pow(2) }
        .value

    private fun cutTexts(layout: Int, width: Int, height: Int): List<String> {
        val context = RuntimeEnvironment.getApplication()
        val density = context.resources.displayMetrics.density
        val parent = FrameLayout(context)
        val widget = LayoutInflater.from(context).inflate(layout, parent, false)
        parent.addView(widget)
        // The preview has its own sample, without ids.
        widget.findViewById<TextView>(R.id.widget_version)?.text = "17"
        widget.findViewById<TextView>(R.id.widget_security_patch)?.text = "2026-08-05"
        widget.findViewById<TextView>(R.id.widget_build_id)?.text = "CE2A.260420.051.A2"
        widget.findViewById<TextView>(R.id.widget_api_level)?.text = "37"
        parent.measure(
            View.MeasureSpec.makeMeasureSpec((width * density).toInt(), View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec((height * density).toInt(), View.MeasureSpec.EXACTLY),
        )
        parent.layout(0, 0, parent.measuredWidth, parent.measuredHeight)
        return texts(widget).filter { view ->
            val line = view.layout ?: return@filter true
            val bounds = Rect(0, 0, view.width, view.height).also { parent.offsetDescendantRectToMyCoords(view, it) }
            line.getEllipsisCount(0) > 0 || line.height > view.height || bounds.top < 0 || bounds.bottom > parent.height
        }.map { "${it.text} (${it.textSize / density}dp)" }
    }

    private fun texts(view: View): List<TextView> = when (view) {
        is TextView -> listOf(view)
        is ViewGroup -> (0 until view.childCount).flatMap { texts(view.getChildAt(it)) }
        else -> emptyList()
    }

    private companion object {
        /** Not the constant of the app: raising that one must fail here. */
        const val LOWEST_ROW_DP = 72

        val WITH_ALL_DETAILS = setOf(
            AndroidVersionWidgetLayout.STANDARD_LOW,
            AndroidVersionWidgetLayout.STANDARD_TALL,
            AndroidVersionWidgetLayout.WIDE_LOW,
            AndroidVersionWidgetLayout.LARGE,
        )

        /** The smallest size of each layout that a home screen offers, and the usual ones. */
        val SIZES = mapOf(
            R.layout.widget_android_version_preview to listOf(100 to 60, 130 to 60, 193 to 105),
            R.layout.widget_android_version_standard_short to listOf(100 to 60, 130 to 60, 193 to 90),
            R.layout.widget_android_version_standard_tall to listOf(130 to 120, 160 to 120, 193 to 120),
            R.layout.widget_android_version_standard_low to listOf(130 to 72, 179 to 92, 193 to 99),
            R.layout.widget_android_version_wide_low to listOf(220 to 72, 292 to 92),
            R.layout.widget_android_version_wide_short to listOf(220 to 80, 298 to 90),
            R.layout.widget_android_version_large to listOf(220 to 100, 298 to 220),
        )
    }
}
