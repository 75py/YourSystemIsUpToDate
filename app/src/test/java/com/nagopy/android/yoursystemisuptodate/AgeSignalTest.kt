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

    /** StartActivity finishes at once, so every answer arrives after it is gone. */
    @Test
    fun completesAfterTheActivityIsDestroyed() {
        val features = TaskCompletionSource<ApplicableAgeFeaturesResult>()
        val access = TaskCompletionSource<AgeSignalsAccessResult>()
        val calls = mutableListOf<String>()
        val manager = object : AgeSignalsManager {
            override fun getApplicableAgeFeatures(request: ApplicableAgeFeaturesRequest) =
                features.task.also { calls += "features" }

            override fun requestAgeSignalsAccess(request: AgeSignalsAccessRequest) =
                access.task.also { calls += "access" }

            override fun checkAgeSignals(request: AgeSignalsRequest) =
                TaskCompletionSource<AgeSignalsResult>().task.also { calls += "check" }
        }
        val controller = Robolectric.buildActivity(Activity::class.java).create()

        requestAgeSignal(controller.get(), manager)
        controller.get().finish()
        controller.destroy()
        ShadowLooper.idleMainLooper()
        assertEquals(listOf("features"), calls)

        features.setResult(
            ApplicableAgeFeaturesResult.builder()
                .setFeatures(setOf(ApplicableAgeFeature.MANDATORY_SHARING))
                .build(),
        )
        ShadowLooper.idleMainLooper()
        assertEquals(listOf("features", "access"), calls)

        access.setResult(
            AgeSignalsAccessResult.builder().setAgeSignalsStatus(AgeSignalsStatus.SHARED).build(),
        )
        ShadowLooper.idleMainLooper()
        assertEquals(listOf("features", "access", "check"), calls)
    }
}
