package com.nagopy.android.yoursystemisuptodate.acceptance

import android.app.UiAutomation
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Rect
import android.net.Uri
import android.os.Build
import android.os.LocaleList
import android.provider.Settings
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.BySelector
import androidx.test.uiautomator.Direction
import androidx.test.uiautomator.StaleObjectException
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.UiObject2
import androidx.test.uiautomator.Until
import java.io.File
import java.net.Socket
import org.junit.AfterClass
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.BeforeClass
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TestName
import org.junit.rules.TestWatcher
import org.junit.runner.Description
import org.junit.runner.RunWith

/** One test per thing a person can do with the app. Every step leaves a screenshot. */
@RunWith(AndroidJUnit4::class)
class AcceptanceTest {
    @get:Rule
    val testName = TestName()

    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val device = UiDevice.getInstance(instrumentation)
    private var shots = 0

    /** On a failure, keep what was on the screen and what the app logged. */
    @get:Rule
    val evidence = object : TestWatcher() {
        override fun failed(e: Throwable, description: Description) {
            // Without a screenshot, the rest still says what went wrong.
            runCatching { screenshot("failed") }
            device.dumpWindowHierarchy(output("screen.xml"))
            output("log.txt").writeText(
                device.executeShellCommand("logcat -d -s StartActivity GooglePlaySystemUpdate AgeSignal ActivityTaskManager AndroidRuntime ChimeraProxyRslvr") +
                    device.executeShellCommand("logcat -b events -d -s am_proc_start am_proc_died am_kill wm_finish_activity") +
                    device.executeShellCommand("dumpsys activity activities").lines().filter { "ResumedActivity" in it }.joinToString("\n", "\n") +
                    device.executeShellCommand("dumpsys package com.android.vending").lines()
                        .filter { "MODULE_UPDATE" in it || "versionName" in it }.joinToString("\n", "\n") +
                    device.executeShellCommand("cmd package query-activities -a android.settings.MODULE_UPDATE_SETTINGS"),
            )
        }

        /** Here and not in `@After`, which runs before [failed] and would change the screen that it keeps. */
        override fun finished(description: Description) {
            device.executeShellCommand("pm enable $GOOGLE_PLAY_SERVICES")
            setLanguage("en-US")
            fold()
        }
    }

    @Before
    fun startWithAnEmptyHomeScreen() {
        fold()
        device.wakeUp()
        device.executeShellCommand("pm clear $LAUNCHER")
        goHome()
    }

    private fun goHome() {
        device.executeShellCommand("logcat -c")
        device.pressHome()
        device.waitForIdle()
        // Twice: the first one may only close a menu or the app list.
        repeat(2) {
            device.pressHome()
            device.waitForIdle()
        }
    }

    @OldestAndroid
    @Test
    fun iconOpensSystemUpdate() {
        assertOpensSystemUpdate { appIcon().click() }
        screenshot("system-update")
    }

    @OldestAndroid
    @Test
    fun longPressOffersPlayUpdateAndPrivacyPolicy() {
        openMenu()
        find(By.text("Play update"))
        screenshot("menu")
        assertOpensPlayUpdate(By.text("Play update"))
    }

    @Test
    fun longPressOpensPrivacyPolicy() {
        catchLinks()
        openMenu()
        tap(By.text("Privacy policy"))
        assertOpensAddress(PRIVACY_POLICY)
        screenshot("privacy-policy")
    }

    @Test
    fun appInfoLeadsToPrivacyPolicy() {
        instrumentation.context.startActivity(
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$APP"))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK),
        )
        find(By.pkg(SETTINGS).scrollable(true)).scrollUntil(
            Direction.DOWN,
            Until.hasObject(By.text("Additional settings in the app")),
        )
        screenshot("app-info")
        tap(By.text("Additional settings in the app"))
        find(By.pkg(APP).text("Privacy policy"))
        screenshot("privacy-link")
        catchLinks()
        tap(By.pkg(APP).text(PRIVACY_POLICY))
        assertOpensAddress(PRIVACY_POLICY)
        screenshot("privacy-policy")
    }

    @OldestAndroid
    @Test
    fun androidVersionWidgetOpensSystemUpdate() {
        placeWidget("Android version")
        find(By.descStartsWith("Android ${Build.VERSION.RELEASE}. "))
        // The default size is one row, and a row may be too low on the emulator with the oldest Android.
        if (Build.VERSION.SDK_INT >= 36) find(ALL_DETAILS)
        screenshot("placed")
        assertOpensSystemUpdate { tap(ANDROID_WIDGET) }
        screenshot("widget-tapped")
    }

    @OldestAndroid
    @Test
    fun googlePlayWidgetOpensPlayUpdate() {
        placeWidget("Google Play update")
        val installed = instrumentation.context.packageManager.getPackageInfo(PLAY_UPDATE_PACKAGE, 0).versionName
        find(By.descStartsWith("Google Play system update: $installed. "))
        screenshot("placed")
        assertOpensPlayUpdate(By.descContains("Opens Google Play system update settings"))
    }

    @Test
    fun largerWidgetShowsMore() {
        placeWidget("Android version")
        widenAndroidWidget()
        screenshot("wide")
        resizeAndroidWidget { wide ->
            device.swipe(wide.centerX(), wide.bottom, wide.centerX(), wide.bottom + 2 * wide.height(), 50)
        }
        find(ALL_DETAILS)
        screenshot("large")
    }

    /**
     * One row has a different height on every display: 92dp on the inner one of this emulator, 105dp on its cover
     * display. A real phone once showed only the version, because a row was lower there than where the tests looked.
     */
    @Test
    fun defaultSizeShowsTheSameOnOtherDisplays() {
        placeWidget("Android version")
        unfold()
        find(ALL_DETAILS)
        screenshot("unfolded")
        fold()
        try {
            // The cover display of a Pixel 11 Pro Fold, with the usual and with a larger display size.
            for (density in listOf(390, 420)) {
                device.executeShellCommand("wm size 1080x2342")
                device.executeShellCommand("wm density $density")
                Thread.sleep(SHORT)
                device.executeShellCommand("pm clear $LAUNCHER") // A row keeps its height otherwise.
                goHome()
                placeWidget("Android version")
                find(ALL_DETAILS)
                screenshot("pixel-11-pro-fold-$density")
            }
            device.executeShellCommand("settings put system font_scale 1.3")
            Thread.sleep(SHORT)
            device.executeShellCommand("pm clear $LAUNCHER")
            goHome()
            placeWidget("Android version")
            find(ALL_DETAILS)
            screenshot("large-text")
        } finally {
            device.executeShellCommand("settings put system font_scale 1.0")
            device.executeShellCommand("wm density reset")
            device.executeShellCommand("wm size reset")
        }
    }

    @Test
    fun widgetStaysWhenTheDeviceChanges() {
        placeWidget("Android version")
        widenAndroidWidget()
        unfold()
        find(ANDROID_WIDGET)
        screenshot("unfolded")
        fold()
        setLanguage("ja-JP")
        find(By.text("パッチ"))
        // What is read out follows the language too, before the app is opened again.
        find(By.descContains("システム アップデート設定を開きます"))
        screenshot("japanese")
        assertOpensSystemUpdate(By.pkg(GOOGLE_PLAY_SERVICES)) { tap(By.descContains("Android ${Build.VERSION.RELEASE}")) }
        // Its words are in Japanese now, so look at its name. Google Play services have many other screens.
        val open = device.executeShellCommand("dumpsys activity activities").lines().filter { "ResumedActivity" in it }
        assertTrue("Another screen: $open", open.any { "$GOOGLE_PLAY_SERVICES/" in it && "SystemUpdate" in it })
        screenshot("japanese-system-update")
        goHome()
        find(By.descContains("システム アップデート設定を開きます"))
        screenshot("japanese-after-a-tap")
    }

    /** Some devices have no such screen. Then the app opens the device information and says why. */
    @Test
    fun iconOpensDeviceInformationWithoutAnUpdateScreen() {
        // Let the cleared launcher show its icons first. Stopping Google Play services could slow it down.
        appIcon()
        device.executeShellCommand("pm disable-user --user 0 $GOOGLE_PLAY_SERVICES")
        val icon = appIcon()
        instrumentation.uiAutomation.executeAndWaitForEvent(
            { icon.click() },
            { event -> event.text.any { "Opened device info" in it } },
            TIMEOUT,
        )
        assertOpens(By.pkg(SETTINGS))
        screenshot("device-information")
    }

    private fun openMenu() {
        appIcon().longClick()
        if (!device.wait(Until.hasObject(By.text("Privacy policy")), SHORT)) {
            // Right after the installation, the launcher may not have loaded the shortcuts yet.
            goHome()
            appIcon().longClick()
        }
        find(By.text("Privacy policy"))
    }

    /** The app's icon in the launcher's app list. */
    private fun appIcon(): UiObject2 {
        val icon = By.text("System Update Shortcut").clickable(true)
        // Right after it was cleared, the launcher may ignore the first swipe.
        repeat(5) {
            device.pressHome()
            if (!device.wait(Until.hasObject(By.text("Gmail")), 2 * TIMEOUT)) {
                // The cleared launcher can stay empty, mostly in the first test after the emulator started.
                // Stopping it too early only makes it start over.
                device.executeShellCommand("am force-stop $LAUNCHER")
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

    private fun placeWidget(name: String) {
        val label = By.text(name)
        openWidgetPicker()
        if (Build.VERSION.SDK_INT >= 36) {
            tap(label)
            screenshot("picker")
            // The button shows "Add", but since Android 17 it only has this description.
            tap(By.desc("Add $name widget"))
            finishPlacing()
            return
        }
        showInOlderPicker(label)
        screenshot("picker")
        dragFromOlderPicker(label)
        // The older home app sometimes misses the start of the drag, and nothing is added.
        forgetTheScreen()
        if (!device.wait(Until.hasObject(By.descContains("update settings")), SHORT)) {
            openWidgetPicker()
            showInOlderPicker(label)
            dragFromOlderPicker(label)
        }
    }

    private fun widenAndroidWidget() {
        resizeAndroidWidget { small ->
            device.swipe(small.right, small.centerY(), device.displayWidth - 1, small.centerY(), 50)
        }
    }

    /** Drags an edge of the frame that a long press shows. Since Android 17, the test cannot see the widget meanwhile. */
    private fun resizeAndroidWidget(dragFrom: (Rect) -> Unit) {
        val widget = find(ANDROID_WIDGET)
        val bounds = widget.visibleBounds
        widget.longClick()
        // The frame comes with a menu, which hides the frame from the test. Sometimes only the frame is there.
        val end = System.currentTimeMillis() + TIMEOUT
        while (!device.hasObject(By.text("Remove")) && !device.hasObject(By.desc("Right resize handle"))) {
            assertTrue("The widget cannot be resized", System.currentTimeMillis() < end)
            letTheHomeAppContinue()
            Thread.sleep(POLL)
        }
        dragFrom(bounds)
        finishPlacing() // Closes the frame.
        val resized = find(ANDROID_WIDGET).visibleBounds
        assertTrue("The widget is not larger: $bounds, $resized", resized.width() > bounds.width() || resized.height() > bounds.height())
    }

    private fun openWidgetPicker() {
        appIcon().longClick()
        // The home app sometimes misses the first one.
        if (!device.wait(Until.hasObject(By.text("Widgets")), SHORT)) appIcon().longClick()
        tap(By.text("Widgets"))
    }

    /** The older home app may show the first widgets only. */
    private fun showInOlderPicker(label: BySelector) {
        repeat(3) {
            if (!device.wait(Until.hasObject(label), TIMEOUT / 2)) {
                device.swipe(device.displayWidth / 2, device.displayHeight * 3 / 4, device.displayWidth / 2, device.displayHeight * 5 / 8, 20)
            }
        }
        device.waitForIdle() // The list may still move.
    }

    /** The older home app has no button for adding a widget. The picture above its name is what can be dragged. */
    private fun dragFromOlderPicker(label: BySelector) {
        val top = find(label).visibleBounds.top
        val from = device.findObjects(By.longClickable(true)).map { it.visibleBounds }.filter { it.centerY() < top }.maxBy { it.centerY() }
        device.executeShellCommand(
            "input draganddrop ${from.centerX()} ${from.centerY()} ${device.displayWidth / 2} ${device.displayHeight / 2} 2000",
        )
        Thread.sleep(SHORT) // Adding it takes a moment.
        finishPlacing()
    }

    private fun finishPlacing() {
        device.pressHome()
        device.waitForIdle()
        // The launcher shows a frame for resizing a little later. The first tap would only close it.
        device.pressHome()
        device.waitForIdle()
    }

    /** Makes [LinkActivity] the browser. Call it before tapping a link. */
    private fun catchLinks() = device.executeShellCommand(
        "cmd role add-role-holder android.app.role.BROWSER ${instrumentation.context.packageName}",
    )

    private fun assertOpensAddress(address: String) {
        find(By.pkg(instrumentation.context.packageName).text(address))
    }

    /** Finds it again when the screen was redrawn between finding and tapping. */
    private fun tap(selector: BySelector) {
        repeat(3) {
            try {
                return find(selector).click()
            } catch (_: StaleObjectException) {
                device.waitForIdle()
            }
        }
        find(selector).click()
    }

    /** Closes the device with its hinge, so Android switches to the cover display. */
    private fun fold() = moveHinge("fold") { it < INNER_WIDTH_DP }

    private fun unfold() = moveHinge("unfold") { it >= INNER_WIDTH_DP }

    private fun moveHinge(command: String, expected: (Int) -> Boolean) {
        if (Build.VERSION.SDK_INT < 36) return // The emulator with the oldest Android is no foldable.
        val answer = Socket("10.0.2.2", CONSOLE_PORT).use { console ->
            console.soTimeout = TIMEOUT.toInt()
            val token = device.executeShellCommand("cat /data/local/tmp/console-token").trim()
            console.outputStream.write("auth $token\n$command\nquit\n".toByteArray())
            console.inputStream.bufferedReader().readText()
        }
        assertFalse("The emulator did not $command: $answer", "KO" in answer)
        val end = System.currentTimeMillis() + TIMEOUT
        while (!expected(device.displaySizeDp.run { minOf(x, y) })) {
            assertTrue(
                "The display did not change after $command: ${device.displaySizeDp}, " +
                    device.executeShellCommand("cmd device_state state"),
                System.currentTimeMillis() < end,
            )
            Thread.sleep(POLL)
        }
        // Closing can turn the screen off.
        device.wakeUp()
        device.executeShellCommand("wm dismiss-keyguard")
        device.waitForIdle()
    }

    /** Changes the language of the whole device, like a person does in the settings. */
    private fun setLanguage(tag: String) {
        if (instrumentation.context.resources.configuration.locales.toLanguageTags() == tag) return
        val automation = instrumentation.uiAutomation
        device.executeShellCommand("appops set ${instrumentation.context.packageName} WRITE_SETTINGS allow")
        automation.adoptShellPermissionIdentity("android.permission.CHANGE_CONFIGURATION", "android.permission.WRITE_SETTINGS")
        try {
            Class.forName("com.android.internal.app.LocalePicker")
                .getMethod("updateLocales", LocaleList::class.java)
                .invoke(null, LocaleList.forLanguageTags(tag))
        } finally {
            automation.dropShellPermissionIdentity()
        }
        device.waitForIdle()
    }

    /**
     * On a busy machine, Android can ask whether to close the home app, and this covers every other screen.
     * Only for the home app: when the tested app does not respond, the test must fail.
     */
    private fun letTheHomeAppContinue() {
        if (!device.hasObject(By.text("Pixel Launcher isn't responding"))) return
        device.findObject(By.text("Wait"))?.click()
        device.waitForIdle()
    }

    private fun find(selector: BySelector): UiObject2 {
        val found = findOrNull(selector)
        assertNotNull("Not on the screen: $selector", found)
        return found!!
    }

    private fun findOrNull(selector: BySelector): UiObject2? {
        val end = System.currentTimeMillis() + TIMEOUT
        var found: UiObject2?
        do {
            letTheHomeAppContinue() // Android can ask at any moment.
            found = device.wait(Until.findObject(selector), SHORT)
            if (found == null) forgetTheScreen()
        } while (found == null && System.currentTimeMillis() < end)
        return found
    }

    /**
     * The test keeps a copy of what is on the screen. On Android 12, the copy twice lacked the description of
     * a widget, even after a minute and after emptying it. Another connection to the screen did see it.
     */
    private fun forgetTheScreen() {
        if (Build.VERSION.SDK_INT < 36) {
            // Other flags end the connection. The next use of the screen connects again.
            instrumentation.getUiAutomation(UiAutomation.FLAG_DONT_SUPPRESS_ACCESSIBILITY_SERVICES)
        }
        instrumentation.uiAutomation.serviceInfo = instrumentation.uiAutomation.serviceInfo
    }

    /** The screen must open and stay: a screen that closes at once is a failure for the person. */
    private fun assertOpens(screen: BySelector) {
        find(screen)
        assertTrue("The screen closed again: $screen", staysOpen(screen))
    }

    /**
     * The screen belongs to Google Play services. It closes when they end their own process, which happened after
     * a language change, or when the Play Store updates them. Only then, open it again, and only once.
     * The page with the results says so.
     */
    private fun assertOpensSystemUpdate(
        screen: BySelector = By.pkg(GOOGLE_PLAY_SERVICES).text("Check for update"),
        open: () -> Unit,
    ) {
        device.executeShellCommand("logcat -b events -c")
        open()
        if (findOrNull(screen) != null && staysOpen(screen)) return
        val log = device.executeShellCommand("logcat -d -s ActivityTaskManager")
        val closedByAndroid = log.lines().any {
            "PackageUpdateActivity" in it || ("Force removing" in it && "$GOOGLE_PLAY_SERVICES/" in it)
        }
        assertTrue("The screen did not open and stay: $screen", closedByAndroid || processOfSystemUpdateDied())
        output("retries.txt").appendText("The system update screen closed when Google Play services ended, and was opened again\n")
        device.pressHome()
        device.waitForIdle()
        open()
        assertOpens(screen)
    }

    /**
     * On Android 17, the screen twice never came and "Force removing" was not in the log. The event log names
     * every process that ended: "am_proc_died: [user,pid,process,...]".
     */
    private fun processOfSystemUpdateDied(): Boolean {
        val activity = device.executeShellCommand(
            "cmd package resolve-activity -a android.settings.SYSTEM_UPDATE_SETTINGS $GOOGLE_PLAY_SERVICES",
        )
        val process = Regex("processName=(\\S+)").find(activity)?.groupValues?.get(1) ?: GOOGLE_PLAY_SERVICES
        return ",$process," in device.executeShellCommand("logcat -b events -d -s am_proc_died")
    }

    private fun staysOpen(screen: BySelector): Boolean {
        if (!device.wait(Until.hasObject(screen), TIMEOUT)) return false
        Thread.sleep(SHORT)
        return device.hasObject(screen)
    }

    /**
     * The Play Store in the emulator image does not offer its update screen. There, the app must
     * say so instead of doing nothing or crashing. Where the screen exists, it must open.
     */
    private fun assertOpensPlayUpdate(button: BySelector) {
        val available = PLAY_UPDATE_ACTIONS.any {
            instrumentation.context.packageManager.resolveActivity(
                Intent(it).setPackage(PLAY_STORE),
                PackageManager.MATCH_DEFAULT_ONLY,
            ) != null
        }
        if (available) {
            tap(button)
            assertOpens(By.pkg(PLAY_STORE).textContains("system update"))
            screenshot("play-update")
        } else {
            instrumentation.uiAutomation.executeAndWaitForEvent(
                { tap(button) },
                { event -> event.text.any { "Unable to open Google Play system update" in it } },
                TIMEOUT,
            )
            screenshot("no-play-update-screen-here")
        }
    }

    private fun screenshot(step: String) {
        // The same status bar each time, so that the screenshots of two runs can be compared.
        for (demo in STATUS_BAR) device.executeShellCommand("am broadcast -a com.android.systemui.demo -e command $demo")
        device.waitForIdle()
        Thread.sleep(SETTLE) // Rotation, switches and tiles are drawn a little later.
        val file = output("%02d-%s.png".format(++shots, step))
        assertTrue("No screenshot: $step", device.takeScreenshot(file, 0.5f, 90) && file.length() > 0)
    }

    /** Gradle copies this directory to acceptance/build/outputs. */
    private fun output(name: String): File {
        val dir = File(InstrumentationRegistry.getArguments().getString("additionalTestOutputDir")!!)
        dir.mkdirs()
        return File(dir, "${testName.methodName}-$name")
    }

    private companion object {
        /**
         * On a new emulator, the Play Store soon updates Google Play services. The system update screen
         * belongs to Google Play services, and closes when that happens while it is open. Without a
         * network, the Play Store cannot start the update. Nothing else loses the network.
         */
        @BeforeClass
        @JvmStatic
        fun keepGooglePlayServicesAsTheyAre() {
            // The oldest Android that the tests run on does not have the command.
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
            shell("cmd connectivity set-chain3-enabled true")
            shell("cmd connectivity set-package-networking-enabled false $PLAY_STORE")
            val state = shell("cmd connectivity get-chain3-enabled") +
                shell("cmd connectivity get-package-networking-enabled $PLAY_STORE")
            assertTrue("The Play Store still has the network: $state", "chain:enabled" in state && "$PLAY_STORE:deny" in state)
        }

        @AfterClass
        @JvmStatic
        fun giveTheNetworkBack() {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
            shell("cmd connectivity set-package-networking-enabled true $PLAY_STORE")
            shell("cmd connectivity set-chain3-enabled false")
        }

        private fun shell(command: String): String =
            UiDevice.getInstance(InstrumentationRegistry.getInstrumentation()).executeShellCommand(command)

        const val PRIVACY_POLICY = "https://www.nagopy.com/privacy-policy/"
        const val APP = "com.nagopy.android.yoursystemisuptodate"
        const val GOOGLE_PLAY_SERVICES = "com.google.android.gms"
        const val LAUNCHER = "com.google.android.apps.nexuslauncher"
        const val PLAY_STORE = "com.android.vending"
        const val PLAY_UPDATE_PACKAGE = "com.google.android.modulemetadata"
        val ANDROID_WIDGET: BySelector = By.descContains("Opens system update settings")
        val ALL_DETAILS: BySelector = By.desc(
            "Android ${Build.VERSION.RELEASE}. Security patch ${Build.VERSION.SECURITY_PATCH}. " +
                "Build ${Build.ID}. API level ${Build.VERSION.SDK_INT}. Opens system update settings",
        )
        val PLAY_UPDATE_ACTIONS =
            listOf("android.settings.MODULE_UPDATE_VERSIONS", "android.settings.MODULE_UPDATE_SETTINGS")
        const val SETTINGS = "com.android.settings"
        const val SETTLE = 1_500L
        const val SHORT = 3_000L
        const val TIMEOUT = 20_000L
        const val POLL = 500L
        const val INNER_WIDTH_DP = 600
        const val CONSOLE_PORT = 5554
        val STATUS_BAR = listOf(
            "enter",
            "clock -e hhmm 1200",
            "network -e wifi show -e level 4 -e fully true -e mobile hide",
            "battery -e level 100 -e plugged false",
            "notifications -e visible false",
        )
    }
}

/** The test also runs on the oldest Android that the emulator can start. The others run on Android 17 only. */
annotation class OldestAndroid
