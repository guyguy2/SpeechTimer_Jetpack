package com.happypuppy.toastmasterstimer

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.text.TextLayoutResult
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.happypuppy.toastmasterstimer.data.preferences.DataStoreManager
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.core.context.GlobalContext

/**
 * Verifies About Licenses and Timer Leave dialogs remain scrollable, unclipped, and accessible
 * at 2.0x system font scale. Resets system font_scale to 1.0 in @After.
 */
@RunWith(AndroidJUnit4::class)
class DialogFontScaleInstrumentedTest {

    @get:Rule
    val rule = createAndroidComposeRule<MainActivity>()

    private val automation get() = InstrumentationRegistry.getInstrumentation().uiAutomation

    @Before
    fun prepare() = runBlocking {
        GlobalContext.get().get<DataStoreManager>().clearLastCustomRange()
    }

    private fun setFontScale(scale: String) {
        automation.executeShellCommand("settings put system font_scale $scale").close()
        Thread.sleep(500)
    }

    @After
    fun resetFontScale() = setFontScale("1.0")

    private fun waitForText(text: String) =
        rule.waitUntil(15_000) { rule.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty() }

    private fun assertTextNotClippedOrEllipsized(text: String) {
        val results = mutableListOf<TextLayoutResult>()
        rule.onNodeWithText(text).fetchSemanticsNode().config[SemanticsActions.GetTextLayoutResult]
            .action!!.invoke(results)
        val layout = results.first()
        assertTrue("'$text' clipped vertically at 2.0x", !layout.didOverflowHeight)
        assertTrue(
            "'$text' ellipsized at 2.0x",
            (0 until layout.lineCount).none { layout.isLineEllipsized(it) }
        )
    }

    @Test
    fun aboutLicensesDialog_fontScale2_0_isScrollableAndCloseButtonVisible() {
        setFontScale("2.0")
        rule.activityRule.scenario.recreate()

        waitForText("Table Topics")
        rule.onNodeWithContentDescription("Settings").performClick()
        waitForText("About Simple Speech Timer")
        rule.onNodeWithText("About Simple Speech Timer").performScrollTo().performClick()
        waitForText("Open-source licenses")
        rule.onNodeWithText("Open-source licenses").performScrollTo().performClick()
        waitForText("Close")
        rule.waitForIdle()

        // Confirm the dialog body itself has vertical scroll semantics attached
        val dialogScrollables = rule.onAllNodes(hasAnyAncestor(isDialog()) and hasScrollAction())
            .fetchSemanticsNodes()
        assertTrue(
            "Expected scrollable dialog body in Licenses AlertDialog",
            dialogScrollables.any { node ->
                node.config.contains(SemanticsProperties.VerticalScrollAxisRange)
            }
        )

        rule.onNodeWithText("Close").assertIsDisplayed()
        assertTextNotClippedOrEllipsized("Close")
        rule.onNodeWithText("Close").performClick()
        waitForText("Privacy Policy")
    }

    @Test
    fun leaveTimerDialog_fontScale2_0_isScrollableUnclippedAndStayBeforeLeave() {
        setFontScale("2.0")
        rule.activityRule.scenario.recreate()

        waitForText("Table Topics")
        rule.onNodeWithText("Table Topics").performClick()
        waitForText("00:00")
        rule.onNodeWithContentDescription("Start timer").performClick()
        rule.waitUntil(15_000) {
            rule.onAllNodesWithText("00:00").fetchSemanticsNodes().isEmpty()
        }
        rule.runOnUiThread { rule.activity.onBackPressedDispatcher.onBackPressed() }
        waitForText("Leave timer?")
        rule.waitForIdle()

        // Confirm vertical scroll is attached inside the Leave dialog itself
        val dialogScrollables = rule.onAllNodes(hasAnyAncestor(isDialog()) and hasScrollAction())
            .fetchSemanticsNodes()
        assertTrue(
            "Expected scrollable Column in Leave BasicAlertDialog",
            dialogScrollables.any { node ->
                node.config.contains(SemanticsProperties.VerticalScrollAxisRange)
            }
        )

        rule.onNodeWithText("Stay").assertIsDisplayed()
        rule.onNodeWithText("Leave").assertIsDisplayed()
        assertTextNotClippedOrEllipsized("Stay")
        assertTextNotClippedOrEllipsized("Leave")

        // Verify Stay still precedes Leave in accessibility tree order
        val stayBounds = rule.onNodeWithText("Stay").fetchSemanticsNode()
        val parent = requireNotNull(stayBounds.parent) { "Expected Stay parent node" }
        val childTexts = parent.children.flatMap { child ->
            child.config.getOrElse(SemanticsProperties.Text) { emptyList() }.map { it.text }
        }
        assertTrue(
            "Expected Stay before Leave in dialog actions, got $childTexts",
            childTexts.indexOf("Stay") in 0 until childTexts.indexOf("Leave")
        )

        rule.onNodeWithText("Stay").performClick()
        rule.waitUntil(15_000) {
            rule.onAllNodesWithText("Leave timer?").fetchSemanticsNodes().isEmpty()
        }
        rule.onNodeWithContentDescription("Pause timer").assertIsDisplayed()
    }
}
