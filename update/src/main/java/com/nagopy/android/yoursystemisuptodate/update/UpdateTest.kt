package com.nagopy.android.yoursystemisuptodate.update

import android.os.Build
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.uiautomator.By
import androidx.test.uiautomator.BySelector
import androidx.test.uiautomator.Direction
import androidx.test.uiautomator.StaleObjectException
import androidx.test.uiautomator.UiObject2
import androidx.test.uiautomator.Until
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Each test uses the version that is on Google Play now and then installs the new one over it, like Google Play does.
 * What a person has put on the home screen must still be there and work.
 */
@RunWith(AndroidJUnit4::class)
class UpdateTest : UpdateDevice() {
    @Before
    fun installThePublishedVersion() {
        shell("pm clear $LAUNCHER")
        goHome()
        installPublished()
    }

    @Test
    fun androidVersionWidgetStays() {
        placeWidget("Android version")
        val before = find(ANDROID_WIDGET)
        val place = before.visibleBounds
        screenshot("before")

        update()
        waitForTheUpdateOfTheWidgets()
        val after = find(ANDROID_WIDGET)
        // The published version may show less. Only a widget that was drawn again shows all of this.
        assertEquals(ALL_DETAILS, after.contentDescription)
        assertEquals("The widget moved", place, after.visibleBounds)
        screenshot("after")
        unfold()
        assertEquals(ALL_DETAILS, find(ANDROID_WIDGET).contentDescription)
        screenshot("unfolded")
        assertOpensSystemUpdate { tap(ANDROID_WIDGET) }
        screenshot("widget-tapped")
    }

    @Test
    fun googlePlayWidgetStays() {
        placeWidget("Google Play update")
        val before = find(PLAY_WIDGET)
        val text = before.contentDescription
        val place = before.visibleBounds
        screenshot("before")

        update()
        waitForTheUpdateOfTheWidgets()
        val after = find(PLAY_WIDGET)
        assertEquals("The widget shows something else", text, after.contentDescription)
        assertEquals("The widget moved", place, after.visibleBounds)
        screenshot("after")
        // The Play Store of the emulator has no such screen. Then the app has to say so.
        instrumentation.uiAutomation.executeAndWaitForEvent(
            { tap(PLAY_WIDGET) },
            { event -> event.text.any { "Unable to open Google Play system update" in it } },
            TIMEOUT,
        )
    }

    /** Right after the update, the home screen can still show the picture that the old version drew. */
    private fun waitForTheUpdateOfTheWidgets() {
        Thread.sleep(3 * SHORT)
        device.waitForIdle()
    }

    /** The app's icon in the launcher's app list. */
    private fun appIcon(): UiObject2 {
        val icon = By.text("System Update Shortcut").clickable(true)
        // Right after it was cleared, the launcher may ignore the first swipe.
        repeat(5) {
            device.pressHome()
            if (!device.wait(Until.hasObject(By.text("Gmail")), 2 * TIMEOUT)) {
                // The cleared launcher can stay empty. Stopping it too early only makes it start over.
                shell("am force-stop $LAUNCHER")
                return@repeat
            }
            device.waitForIdle()
            device.swipe(device.displayWidth / 2, device.displayHeight * 3 / 4, device.displayWidth / 2, device.displayHeight / 8, 20)
            if (device.wait(Until.hasObject(icon), SHORT)) return find(icon)
            device.findObject(By.scrollable(true))?.scrollUntil(Direction.DOWN, Until.hasObject(icon))
            if (device.hasObject(icon)) return find(icon)
        }
        return find(icon)
    }

    /** Finds it again when the list was redrawn between finding and pressing. */
    private fun longPressAppIcon() {
        repeat(3) {
            try {
                return appIcon().longClick()
            } catch (_: StaleObjectException) {
                device.waitForIdle()
            }
        }
        appIcon().longClick()
    }

    private fun placeWidget(name: String) {
        longPressAppIcon()
        // The home app sometimes misses the first one.
        if (!device.wait(Until.hasObject(By.text("Widgets")), SHORT)) longPressAppIcon()
        tap(By.text("Widgets"))
        tap(By.text(name))
        tap(By.desc("Add $name widget"))
        // The launcher shows a frame for resizing a little later. The first tap would only close it.
        repeat(2) {
            device.pressHome()
            device.waitForIdle()
        }
    }

    /**
     * The screen belongs to Google Play services. It closes when they end their own process or when the Play Store
     * updates them. Only then, open it again.
     */
    private fun assertOpensSystemUpdate(open: () -> Unit) {
        val screen = By.pkg(GOOGLE_PLAY_SERVICES).text("Check for update")
        repeat(2) {
            shell("logcat -b events -c")
            open()
            if (device.wait(Until.hasObject(screen), TIMEOUT)) return
            val ended = ",$GOOGLE_PLAY_SERVICES" in shell("logcat -b events -d -s am_proc_died")
            assertTrue("The screen did not open", ended)
            goHome()
        }
        open()
        assertNotNull("The screen did not open", device.wait(Until.findObject(screen), TIMEOUT))
    }

    private companion object {
        const val GOOGLE_PLAY_SERVICES = "com.google.android.gms"
        const val LAUNCHER = "com.google.android.apps.nexuslauncher"
        val ANDROID_WIDGET: BySelector = By.descContains("Opens system update settings")
        val ALL_DETAILS = "Android ${Build.VERSION.RELEASE}. Security patch ${Build.VERSION.SECURITY_PATCH}. " +
            "Build ${Build.ID}. API level ${Build.VERSION.SDK_INT}. Opens system update settings"
        val PLAY_WIDGET: BySelector = By.descContains("Opens Google Play system update settings")
    }
}
