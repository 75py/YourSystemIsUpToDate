package com.nagopy.android.yoursystemisuptodate

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AndroidVersionWidgetDataTest {
    @Test
    fun createAndroidVersionWidgetData_trimsSecurityPatch() {
        assertEquals(
            "2026-08-05",
            createAndroidVersionWidgetData(
                sdkInt = 37,
                version = "17",
                securityPatch = " 2026-08-05 ",
                buildId = "BP2A.260805.001",
            ).securityPatch,
        )
    }

    @Test
    fun createAndroidVersionWidgetData_normalizesOptionalValues() {
        assertEquals(
            AndroidVersionWidgetData(
                version = "17",
                securityPatch = null,
                buildId = null,
                apiLevel = 37,
            ),
            createAndroidVersionWidgetData(
                sdkInt = 37,
                version = "17",
                securityPatch = " UNKNOWN ",
                buildId = "   ",
            ),
        )
    }

    @Test
    fun formatCompactSecurityPatch_shortensIsoDateOnly() {
        assertEquals("2026-08", formatCompactSecurityPatch("2026-08-05"))
        assertEquals("2026-8-5", formatCompactSecurityPatch("2026-8-5"))
        assertNull(formatCompactSecurityPatch("unknown"))
        assertNull(formatCompactSecurityPatch("  "))
    }

    @Test
    fun selectAndroidVersionWidgetContent_limitsFieldsToEachLayout() {
        val data = AndroidVersionWidgetData(
            version = "17",
            securityPatch = "2026-08-05",
            buildId = "BP2A.260805.001",
            apiLevel = 37,
        )

        val versionOnly = AndroidVersionWidgetContent(version = "17")
        assertEquals(
            versionOnly,
            selectAndroidVersionWidgetContent(data, AndroidVersionWidgetLayout.COMPACT),
        )
        assertEquals(
            versionOnly,
            selectAndroidVersionWidgetContent(data, AndroidVersionWidgetLayout.STANDARD_SHORT),
        )
        assertEquals(
            AndroidVersionWidgetContent(version = "17", securityPatch = "2026-08"),
            selectAndroidVersionWidgetContent(data, AndroidVersionWidgetLayout.NARROW_TALL),
        )
        assertEquals(
            AndroidVersionWidgetContent(
                version = "17",
                securityPatch = "2026-08",
                apiLevel = 37,
            ),
            selectAndroidVersionWidgetContent(data, AndroidVersionWidgetLayout.NARROW_EXTRA_TALL),
        )

        assertEquals(
            AndroidVersionWidgetContent(
                version = "17",
                securityPatch = "2026-08-05",
                buildId = "BP2A.260805.001",
            ),
            selectAndroidVersionWidgetContent(data, AndroidVersionWidgetLayout.WIDE_SHORT),
        )
        for (layout in listOf(
            AndroidVersionWidgetLayout.STANDARD_LOW,
            AndroidVersionWidgetLayout.STANDARD_TALL,
            AndroidVersionWidgetLayout.WIDE_LOW,
            AndroidVersionWidgetLayout.LARGE,
        )) {
            assertEquals(
                AndroidVersionWidgetContent(
                    version = "17",
                    securityPatch = "2026-08-05",
                    buildId = "BP2A.260805.001",
                    apiLevel = 37,
                ),
                selectAndroidVersionWidgetContent(data, layout),
            )
        }
    }
}
