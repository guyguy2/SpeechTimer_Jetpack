package com.happypuppy.toastmasterstimer

import androidx.activity.ComponentActivity
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.rememberNavController
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.happypuppy.toastmasterstimer.data.database.repository.Speaker
import com.happypuppy.toastmasterstimer.data.preferences.AppTheme
import com.happypuppy.toastmasterstimer.data.preferences.DataStoreManager
import com.happypuppy.toastmasterstimer.ui.screens.SavedDataScreen
import com.happypuppy.toastmasterstimer.ui.screens.SortOption
import com.happypuppy.toastmasterstimer.ui.screens.SpeechDataList
import com.happypuppy.toastmasterstimer.ui.theme.SimpleSpeechTimerTheme
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.core.context.GlobalContext

/** Per-row Share and Delete must say which speaker and speech they act on. */
@RunWith(AndroidJUnit4::class)
class SavedDataSemanticsTest {

    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    private val alex = Speaker(id = 1, name = "Alex Morgan", speechType = "TABLE TOPICS", duration = "01:30")
    private val sam = Speaker(id = 2, name = "Sam Lee", speechType = "SPEECH", duration = "05:10")

    private val edited = mutableListOf<String>()
    private val shared = mutableListOf<String>()
    private val deleted = mutableListOf<String>()

    private fun show() = rule.setContent {
        MaterialTheme {
            SpeechDataList(
                speakers = listOf(alex, sam),
                onEditClick = { edited += it.name },
                onShareClick = { shared += it.name },
                onDeleteClick = { deleted += it.name }
            )
        }
    }

    @Test
    fun everyRowNamesItsSpeakerAndSpeechType() {
        show()
        rule.onNodeWithContentDescription("Edit Alex Morgan, TABLE TOPICS").assertExists()
        rule.onNodeWithContentDescription("Delete Alex Morgan, TABLE TOPICS").assertExists()
        rule.onNodeWithContentDescription("Share Alex Morgan, TABLE TOPICS").assertExists()
        rule.onNodeWithContentDescription("Edit Sam Lee, SPEECH").assertExists()
        rule.onNodeWithContentDescription("Delete Sam Lee, SPEECH").assertExists()
        rule.onNodeWithContentDescription("Share Sam Lee, SPEECH").assertExists()
    }

    @Test
    fun noRowUsesTheBareDeleteOrShareLabel() {
        show()
        rule.onAllNodesWithContentDescription("Edit").assertCountEquals(0)
        rule.onAllNodesWithContentDescription("Delete").assertCountEquals(0)
        rule.onAllNodesWithContentDescription("Share").assertCountEquals(0)
    }

    @Test
    fun labelledButtonsStillActOnTheirOwnRow() {
        show()
        rule.onNodeWithContentDescription("Edit Alex Morgan, TABLE TOPICS").performClick()
        rule.onNodeWithContentDescription("Delete Sam Lee, SPEECH").performClick()
        rule.onNodeWithContentDescription("Share Alex Morgan, TABLE TOPICS").performClick()
        assertEquals(listOf("Alex Morgan"), edited)
        assertEquals(listOf("Sam Lee"), deleted)
        assertEquals(listOf("Alex Morgan"), shared)
    }

    @Test
    fun speakerCardExposesTalkBackEditAndDeleteCustomActions() {
        show()
        val actions = rule.onNodeWithText("Alex Morgan")
            .fetchSemanticsNode()
            .config[SemanticsActions.CustomActions]
        val labels = actions.map { it.label }
        assertTrue("Expected Edit custom action, got $labels", "Edit" in labels)
        assertTrue("Expected Delete custom action, got $labels", "Delete" in labels)

        actions.first { it.label == "Edit" }.action()
        actions.first { it.label == "Delete" }.action()

        assertEquals(listOf("Alex Morgan"), edited)
        assertEquals(listOf("Alex Morgan"), deleted)
    }

    @Test
    fun sortDialog_exposesSingleSelectableRadioButtonPerOptionInGroup() {
        val dataStoreManager: DataStoreManager = GlobalContext.get().get()
        runBlocking { dataStoreManager.setSavedSortOption(SortOption.DATE_NEWEST) }

        rule.setContent {
            SimpleSpeechTimerTheme(themePreference = AppTheme.LIGHT, dynamicColor = false) {
                SavedDataScreen(navController = rememberNavController())
            }
        }
        rule.onNodeWithContentDescription("Sort Options").performClick()
        rule.waitForIdle()

        val hasSelectableGroup = SemanticsMatcher.keyIsDefined(SemanticsProperties.SelectableGroup)
        val groupNodes = rule.onAllNodes(hasSelectableGroup, useUnmergedTree = false)
            .fetchSemanticsNodes()
        assertEquals("Expected one SelectableGroup in Sort dialog", 1, groupNodes.size)

        val radioRoleMatcher = SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.RadioButton)
        val radioNodes = rule.onAllNodes(radioRoleMatcher, useUnmergedTree = false)
            .fetchSemanticsNodes()
        assertEquals(
            "Expected one Role.RadioButton node per SortOption",
            SortOption.entries.size,
            radioNodes.size
        )

        val minTouchPx = with(rule.density) { 48.dp.toPx() }
        radioNodes.forEach { node ->
            assertTrue(
                "Expected RadioButton row height >= 48.dp (${minTouchPx}px), got ${node.size.height}px",
                node.size.height >= minTouchPx - 1f
            )
            val texts = node.config.getOrNull(SemanticsProperties.Text)?.map { it.text }.orEmpty()
            assertTrue("Expected label merged into RadioButton node, got $texts", texts.isNotEmpty())
        }

        val selectedNodes = radioNodes.filter { it.config.getOrNull(SemanticsProperties.Selected) == true }
        assertEquals("Expected exactly one selected sort option", 1, selectedNodes.size)
        val unselectedNodes = radioNodes.filter { it.config.getOrNull(SemanticsProperties.Selected) == false }
        assertEquals(SortOption.entries.size - 1, unselectedNodes.size)

        val clickableRadioNodesUnmerged = rule.onAllNodes(
            SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.RadioButton) and
                SemanticsMatcher.keyIsDefined(SemanticsActions.OnClick),
            useUnmergedTree = true
        ).fetchSemanticsNodes()
        assertEquals(
            "Expected exactly one clickable Role.RadioButton node per SortOption (no nested RadioButton onClick)",
            SortOption.entries.size,
            clickableRadioNodesUnmerged.size
        )
    }
}
