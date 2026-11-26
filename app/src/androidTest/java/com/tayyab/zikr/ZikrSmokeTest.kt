package com.tayyab.zikr

import android.os.ParcelFileDescriptor
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeDown
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ZikrSmokeTest {
    @get:Rule
    val rule = createAndroidComposeRule<MainActivity>()

    private fun shell(cmd: String) {
        val pfd = InstrumentationRegistry.getInstrumentation().uiAutomation.executeShellCommand(cmd)
        ParcelFileDescriptor.AutoCloseInputStream(pfd).use { it.readBytes() }
    }

    private fun shot(name: String) {
        rule.waitForIdle()
        Thread.sleep(700)
        shell("mkdir -p /sdcard/Download/zikr")
        shell("screencap -p /sdcard/Download/zikr/$name.png")
    }

    private fun waitTag(tag: String) = rule.waitUntil(15_000) {
        rule.onAllNodes(androidx.compose.ui.test.hasTestTag(tag)).fetchSemanticsNodes().isNotEmpty()
    }

    private fun closeSheet() {
        androidx.test.espresso.Espresso.pressBack()
        rule.waitForIdle()
    }

    @Test
    fun count_undo_themes_focus_stats() {
        waitTag("tap")
        shot("01-home")
        repeat(3) { rule.onNodeWithTag("tap").performClick() }
        rule.onNodeWithTag("undo").performClick()
        rule.waitUntil(5_000) {
            rule.onAllNodes(androidx.compose.ui.test.hasTestTag("session") and androidx.compose.ui.test.hasText("2")).fetchSemanticsNodes().isNotEmpty()
        }
        rule.onNodeWithTag("session").assertTextEquals("2")
        shot("02-counted")

        rule.onNodeWithTag("open_settings").performClick()
        waitTag("theme_MIDNIGHT_GOLD")
        shot("03-settings")
        rule.onNodeWithTag("theme_MIDNIGHT_GOLD").performClick()
        closeSheet()
        shot("04-midnight-gold")
        rule.onNodeWithTag("open_settings").performClick()
        waitTag("theme_DESERT_SAND")
        rule.onNodeWithTag("theme_DESERT_SAND").performClick()
        closeSheet()
        shot("05-desert-sand")
        rule.onNodeWithTag("open_settings").performClick()
        waitTag("theme_PEARL_TEAL")
        rule.onNodeWithTag("theme_PEARL_TEAL").performClick()
        closeSheet()
        shot("06-pearl-teal")
        rule.onNodeWithTag("open_settings").performClick()
        waitTag("theme_EMERALD_ROYAL")
        rule.onNodeWithTag("theme_EMERALD_ROYAL").performClick()
        rule.onNodeWithTag("font_SCHEHERAZADE").performClick()
        closeSheet()
        shot("07-scheherazade")

        rule.onNodeWithTag("focus").performClick()
        waitTag("focus_screen")
        repeat(5) { rule.onNodeWithTag("focus_screen").performClick() }
        shot("08-focus")
        androidx.test.espresso.Espresso.pressBack()
        rule.waitForIdle()

        rule.onNodeWithTag("open_stats").performClick()
        waitTag("stats")
        shot("09-stats")
    }
}
