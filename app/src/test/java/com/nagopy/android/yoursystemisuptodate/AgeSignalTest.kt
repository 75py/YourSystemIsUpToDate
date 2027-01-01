package com.nagopy.android.yoursystemisuptodate

import android.app.Activity
import com.google.android.gms.tasks.TaskCompletionSource
import com.google.android.play.agesignals.AgeSignalsAccessRequest
import com.google.android.play.agesignals.AgeSignalsAccessResult
import com.google.android.play.agesignals.AgeSignalsManager
import com.google.android.play.agesignals.AgeSignalsRequest
import com.google.android.play.agesignals.AgeSignalsResult
import com.google.android.play.agesignals.ApplicableAgeFeaturesRequest
import com.google.android.play.agesignals.ApplicableAgeFeaturesResult
import com.google.android.play.agesignals.model.AgeSignalsStatus
import com.google.android.play.agesignals.model.ApplicableAgeFeature
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.shadows.ShadowLooper

@RunWith(RobolectricTestRunner::class)
class AgeSignalTest {

    private val features = TaskCompletionSource<ApplicableAgeFeaturesResult>()
    private val access = TaskCompletionSource<AgeSignalsAccessResult>()
    private val calls = mutableListOf<String>()
    private val manager = object : AgeSignalsManager {
        override fun getApplicableAgeFeatures(request: ApplicableAgeFeaturesRequest) =
            features.task.also { calls += "features" }

        override fun requestAgeSignalsAccess(request: AgeSignalsAccessRequest) =
            access.task.also { calls += "access" }

        override fun checkAgeSignals(request: AgeSignalsRequest) =
            TaskCompletionSource<AgeSignalsResult>().task.also { calls += "check" }
    }

    @Test
    fun requestsNothingWhereSharingIsNotMandatory() {
        features.setResult(ApplicableAgeFeaturesResult.builder().setFeatures(emptySet()).build())
        request()
        assertEquals(listOf("features"), calls)
    }

    @Test
    fun stopsWhenTheSignalIsNotShared() {
        features.setResult(mandatorySharing())
        access.setResult(
            AgeSignalsAccessResult.builder().setAgeSignalsStatus(AgeSignalsStatus.VERIFICATION_REQUIRED).build(),
        )
        request()
        assertEquals(listOf("features", "access"), calls)
    }

    @Test
    fun ignoresFailures() {
        features.setException(IllegalStateException("No Play Store"))
        request()
        assertEquals(listOf("features"), calls)
    }

    private fun request() {
        requestAgeSignal(Robolectric.buildActivity(Activity::class.java).get(), manager)
        repeat(5) { ShadowLooper.idleMainLooper() }
    }

    private fun mandatorySharing() = ApplicableAgeFeaturesResult.builder()
        .setFeatures(setOf(ApplicableAgeFeature.MANDATORY_SHARING))
        .build()

    /** StartActivity finishes at once, so every answer arrives after it is gone. */
    @Test
    fun completesAfterTheActivityIsDestroyed() {
        val controller = Robolectric.buildActivity(Activity::class.java).create()

        requestAgeSignal(controller.get(), manager)
        controller.get().finish()
        controller.destroy()
        ShadowLooper.idleMainLooper()
        assertEquals(listOf("features"), calls)

        features.setResult(mandatorySharing())
        ShadowLooper.idleMainLooper()
        assertEquals(listOf("features", "access"), calls)

        access.setResult(
            AgeSignalsAccessResult.builder().setAgeSignalsStatus(AgeSignalsStatus.SHARED).build(),
        )
        ShadowLooper.idleMainLooper()
        assertEquals(listOf("features", "access", "check"), calls)
    }
}
