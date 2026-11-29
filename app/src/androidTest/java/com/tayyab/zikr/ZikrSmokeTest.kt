package com.tayyab.zikr

import android.os.ParcelFileDescriptor
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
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
    fun home_count_undo_hashr_analysis_settings() {
        waitTag("home")
        shot("00-home")
        rule.onNodeWithTag("tab_zikr").performClick()
        waitTag("tap")
        shot("01-zikr")
        repeat(3) { rule.onNodeWithTag("tap").performClick() }
        rule.waitUntil(10_000) {
            rule.onAllNodes(androidx.compose.ui.test.hasTestTag("session") and androidx.compose.ui.test.hasText("3")).fetchSemanticsNodes().isNotEmpty()
        }
        rule.onNodeWithTag("undo").performClick()
        rule.waitUntil(10_000) {
            rule.onAllNodes(androidx.compose.ui.test.hasTestTag("session") and androidx.compose.ui.test.hasText("2")).fetchSemanticsNodes().isNotEmpty()
        }
        rule.onNodeWithTag("session").assertTextEquals("2")
        shot("02-counted")

        rule.onNodeWithTag("selector").performScrollToNode(androidx.compose.ui.test.hasTestTag("select_HASHR"))
        rule.onNodeWithTag("select_HASHR").performClick()
        rule.waitForIdle()
        rule.onNodeWithTag("tap").performClick()
        shot("02b-hashr")

        rule.onNodeWithTag("selector").performScrollToNode(androidx.compose.ui.test.hasTestTag("select_DUHA"))
        rule.onNodeWithTag("select_DUHA").performClick()
        waitTag("duha_position")
        repeat(10) { rule.onNodeWithTag("tap").performClick() }
        rule.waitUntil(10_000) {
            rule.onAllNodes(androidx.compose.ui.test.hasTestTag("duha_position") and androidx.compose.ui.test.hasText("Kaaf 2/9", substring = true)).fetchSemanticsNodes().isNotEmpty()
        }
        shot("02d-duha-wazifa")
        rule.onNodeWithTag("duha_how").performClick()
        rule.waitForIdle()
        shot("02e-duha-method")
        androidx.test.espresso.Espresso.pressBack()
        rule.waitForIdle()

        rule.onNodeWithTag("selector").performScrollToNode(androidx.compose.ui.test.hasTestTag("select_YASEEN_MUBEEN"))
        rule.onNodeWithTag("select_YASEEN_MUBEEN").performClick()
        waitTag("long_reader")
        shot("02f-yaseen-mubeen-1")
        rule.onNodeWithTag("tap").performClick()
        rule.waitUntil(10_000) {
            rule.onAllNodes(androidx.compose.ui.test.hasTestTag("mubeen_status") and androidx.compose.ui.test.hasText("Pass 2", substring = true)).fetchSemanticsNodes().isNotEmpty()
        }
        shot("02g-yaseen-mubeen-2")

        rule.onNodeWithTag("tab_home").performClick()
        waitTag("home")
        shot("02c-home-after")

        rule.onNodeWithTag("tab_analysis").performClick()
        waitTag("analysis")
        shot("03-analysis")

        rule.onNodeWithTag("tab_settings").performClick()
        waitTag("settings")
        rule.onNodeWithTag("font_SCHEHERAZADE").performClick()
        shot("04-settings")

        rule.onNodeWithTag("tab_zikr").performClick()
        waitTag("tap")
        shot("05-zikr-scheherazade")

        val has = androidx.compose.ui.test.hasTestTag("x")
        rule.onNodeWithTag("tab_settings").performClick()
        waitTag("settings")
        rule.onNodeWithTag("settings").performScrollToNode(androidx.compose.ui.test.hasTestTag("guide_mubeen"))
        rule.onNodeWithTag("guide_mubeen").performClick()
        rule.waitForIdle()
        shot("06-settings-guide")
        rule.onNodeWithTag("settings").performScrollToNode(androidx.compose.ui.test.hasTestTag("looks"))
        rule.onNodeWithTag("looks").performScrollToNode(androidx.compose.ui.test.hasTestTag("look_MIDNIGHT"))
        rule.onNodeWithTag("look_MIDNIGHT").performClick()
        rule.waitForIdle()
        shot("07-look-midnight")
        rule.onNodeWithTag("tab_home").performClick()
        waitTag("home")
        shot("08-home-midnight")
        rule.onNodeWithTag("tab_zikr").performClick()
        waitTag("tap")
        shot("09-zikr-midnight")
        rule.onNodeWithTag("tab_settings").performClick()
        waitTag("settings")
        rule.onNodeWithTag("settings").performScrollToNode(androidx.compose.ui.test.hasTestTag("looks"))
        rule.onNodeWithTag("looks").performScrollToNode(androidx.compose.ui.test.hasTestTag("look_EMERALD"))
        rule.onNodeWithTag("look_EMERALD").performClick()
        rule.onNodeWithTag("tab_home").performClick()
        waitTag("home")
        shot("10-home-emerald")
        rule.onNodeWithTag("tab_settings").performClick()
        waitTag("settings")
        rule.onNodeWithTag("settings").performScrollToNode(androidx.compose.ui.test.hasTestTag("looks"))
        rule.onNodeWithTag("looks").performScrollToNode(androidx.compose.ui.test.hasTestTag("look_ISFAHAN"))
        rule.onNodeWithTag("look_ISFAHAN").performClick()
        rule.onNodeWithTag("tab_home").performClick()
        waitTag("home")
        shot("11-home-isfahan")
        check(has.description.isNotEmpty())
    }
}
