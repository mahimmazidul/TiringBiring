package com.mahimmazidul.tiringbiring

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.mahimmazidul.tiringbiring.core.domain.model.Priority
import com.mahimmazidul.tiringbiring.core.domain.model.Task
import com.mahimmazidul.tiringbiring.core.domain.preferences.ThemeMode
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringBiringTheme
import com.mahimmazidul.tiringbiring.feature.tasks.R
import com.mahimmazidul.tiringbiring.feature.tasks.presentation.TasksIntent
import com.mahimmazidul.tiringbiring.feature.tasks.presentation.TasksScreen
import com.mahimmazidul.tiringbiring.feature.tasks.presentation.TasksUiState
import java.time.Instant
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * The undo offer, exercised the way a thumb meets it. The behaviour behind the bar — what is held,
 * what comes back, what is dropped — is covered by the use-case tests; this is the half a unit test
 * cannot see: that the bar is there at all, that it says something plain, and that its two controls
 * send the two intents the screen is waiting for.
 */
@RunWith(AndroidJUnit4::class)
class TasksUndoBarTest {

    @get:Rule
    val compose = createComposeRule()

    private val strings = InstrumentationRegistry.getInstrumentation().targetContext
    private val intents = mutableListOf<TasksIntent>()

    @Test
    fun nothingIsOfferedWhenNothingWasDeleted() {
        compose.setContent { Screen(pending = emptyList()) }

        compose.onNodeWithText(strings.getString(R.string.tasks_deleted_one)).assertDoesNotExist()
        compose.onNodeWithText(strings.getString(R.string.tasks_undo)).assertDoesNotExist()
    }

    @Test
    fun theOfferAppearsWhenSomethingIsWaitingAndTakesItBack() {
        compose.setContent { Screen(pending = listOf(TASK)) }

        compose.onNodeWithText(strings.getString(R.string.tasks_deleted_one)).assertIsDisplayed()

        compose.onNodeWithText(strings.getString(R.string.tasks_undo)).performClick()

        assertTrue("undo sent", intents.contains(TasksIntent.UndoDelete))
    }

    @Test
    fun theOfferCanBeWavedAwayWithoutUndoingAnything() {
        compose.setContent { Screen(pending = listOf(TASK)) }

        compose.onNodeWithContentDescription(strings.getString(R.string.tasks_undo_dismiss)).performClick()

        assertTrue("dismiss sent", intents.contains(TasksIntent.DismissUndo))
        assertTrue("no undo sent", intents.none { it == TasksIntent.UndoDelete })
    }

    @Composable
    private fun Screen(pending: List<Task>) {
        var state by remember {
            mutableStateOf(
                TasksUiState(
                    isLoading = false,
                    tasks = listOf(TASK),
                    pendingUndo = pending,
                ),
            )
        }

        TiringBiringTheme(themeMode = ThemeMode.LIGHT) {
            TasksScreen(
                uiState = state,
                onIntent = { intent ->
                    intents += intent
                    // What the view model does with it: the bar goes when the offer is answered.
                    if (intent is TasksIntent.UndoDelete || intent is TasksIntent.DismissUndo) {
                        state = state.copy(pendingUndo = emptyList())
                    }
                },
                onOpenTask = {},
            )
        }
    }

    private companion object {
        val TASK = Task(
            id = "plan",
            title = "Plan the quarter",
            priority = Priority.P2,
            createdAt = Instant.parse("2026-12-30T09:00:00Z"),
            updatedAt = Instant.parse("2026-12-30T09:00:00Z"),
        )
    }
}
