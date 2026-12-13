package com.nagopy.android.yoursystemisuptodate

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SystemUpdateActivitySelectionTest {
    @Test
    fun usesOnlyZeroPriorityCandidateWhenNoPositiveExists() {
        val candidates = listOf(
            candidate("negative", -1),
            candidate("default", 0),
        )

        assertEquals("default", selectSystemUpdateActivity(candidates)?.className)
        assertEquals("default", selectSystemUpdateActivity(listOf(candidate("default", 0)))?.className)
    }

    @Test
    fun avoidsAmbiguousZeroPriorityActivities() {
        assertNull(selectSystemUpdateActivity(listOf(candidate("a", 0), candidate("b", 0))))
    }

    @Test
    fun rejectsNegativeOrMissingActivities() {
        assertNull(selectSystemUpdateActivity(listOf(candidate("negative", -1))))
        assertNull(selectSystemUpdateActivity(emptyList()))
    }

    @Test
    fun selectSystemUpdateActivity_returnsHighestPositivePriority() {
        val candidates = listOf(
            candidate("lower", 1),
            candidate("default", 0),
            candidate("highest", 10),
            candidate("middle", 5),
        )

        assertEquals("highest", selectSystemUpdateActivity(candidates)?.className)
    }

    private fun candidate(className: String, priority: Int) = SystemUpdateActivityCandidate(
        packageName = "com.android.settings",
        className = className,
        priority = priority,
    )
}
