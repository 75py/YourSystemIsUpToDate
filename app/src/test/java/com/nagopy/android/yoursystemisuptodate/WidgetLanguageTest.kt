package com.nagopy.android.yoursystemisuptodate

import android.appwidget.AppWidgetManager
import android.content.Intent
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf

@RunWith(RobolectricTestRunner::class)
class WidgetLanguageTest {
    @Test
    fun googlePlayWidget_followsTheLanguageOfTheDevice() {
        val context = RuntimeEnvironment.getApplication()
        val manager = shadowOf(AppWidgetManager.getInstance(context))
        val id = manager.createWidget(
            GooglePlayUpdateWidgetProvider::class.java,
            R.layout.widget_google_play_update,
        )
        RuntimeEnvironment.setQualifiers("+ja")
        // As the system does it, so the manifest has to ask for it.
        context.sendBroadcast(Intent(Intent.ACTION_LOCALE_CHANGED))
        shadowOf(android.os.Looper.getMainLooper()).idle()
        assertEquals(
            "Google Playシステム更新：取得できません。Google Playシステム更新の設定を開きます。",
            manager.getViewFor(id).contentDescription,
        )
    }
}
