@file:Suppress("MagicNumber")

package com.mahimmazidul.tiringbiring.screenshots

import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import com.mahimmazidul.tiringbiring.core.domain.model.Person
import com.mahimmazidul.tiringbiring.core.domain.model.PersonAccent
import com.mahimmazidul.tiringbiring.core.domain.model.Priority
import com.mahimmazidul.tiringbiring.core.domain.model.Task
import com.mahimmazidul.tiringbiring.core.domain.model.VoiceNote
import com.mahimmazidul.tiringbiring.core.domain.preferences.ThemeMode
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringBiringTheme
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringSection
import com.mahimmazidul.tiringbiring.feature.people.presentation.PeopleScreen
import com.mahimmazidul.tiringbiring.feature.people.presentation.PeopleUiState
import com.mahimmazidul.tiringbiring.feature.people.presentation.PersonCardUi
import com.mahimmazidul.tiringbiring.feature.people.presentation.SinceContact
import com.mahimmazidul.tiringbiring.feature.reminders.presentation.RemindersScreen
import com.mahimmazidul.tiringbiring.feature.reminders.presentation.RemindersUiState
import com.mahimmazidul.tiringbiring.feature.tasks.presentation.TasksScreen
import com.mahimmazidul.tiringbiring.feature.tasks.presentation.detail.TaskDetailScreen
import com.mahimmazidul.tiringbiring.feature.tasks.presentation.detail.TaskDetailUiState
import com.mahimmazidul.tiringbiring.feature.tasks.presentation.TasksUiState
import java.time.Instant
import java.time.MonthDay
import org.junit.Rule
import org.junit.Test

/**
 * The same screens with the data real people actually have: names longer than a card, tasks
 * typed in a hurry at midnight, and nothing in the list at all — all of it at 1.5× text, which
 * is where a tight layout shows its seams. These are for looking at, not for the README.
 */
class EdgeCaseGalleryTest {

    @get:Rule
    val paparazzi = Paparazzi(
        deviceConfig = DeviceConfig.PIXEL_5.copy(fontScale = LARGE_FONT_SCALE),
    )

    @Test
    fun edgeTasks() {
        paparazzi.snapshot {
            TiringBiringTheme(
                themeMode = ThemeMode.DARK,
                reduceMotion = true,
                section = TiringSection.TASKS,
            ) {
                TasksScreen(
                    uiState = TasksUiState(isLoading = false, tasks = HOSTILE_TASKS),
                    onIntent = {},
                    onOpenTask = {},
                )
            }
        }
    }

    @Test
    fun edgePeople() {
        paparazzi.snapshot {
            TiringBiringTheme(
                themeMode = ThemeMode.DARK,
                reduceMotion = true,
                section = TiringSection.PEOPLE,
            ) {
                PeopleScreen(
                    uiState = PeopleUiState(
                        isLoading = false,
                        cards = HOSTILE_PEOPLE.map { person ->
                            PersonCardUi(
                                person = person,
                                sinceContact = SinceContact.Never,
                                overdueDays = 0,
                            )
                        },
                        reachOut = listOf(
                            PersonCardUi(
                                person = HOSTILE_PEOPLE.first(),
                                sinceContact = SinceContact.DaysAgo(4_018),
                                overdueDays = 3_988,
                            ),
                        ),
                    ),
                    onIntent = {},
                    onOpenPerson = {},
                )
            }
        }
    }

    @Test
    fun edgeTaskDetailWithVoiceNotes() {
        paparazzi.snapshot {
            TiringBiringTheme(
                themeMode = ThemeMode.DARK,
                reduceMotion = true,
                section = TiringSection.TASKS,
            ) {
                TaskDetailScreen(
                    uiState = TaskDetailUiState.Ready(
                        task = HOSTILE_TASKS.first(),
                        voiceNotes = listOf(
                            VoiceNote(
                                id = "v1",
                                taskId = "x1",
                                filePath = "/nonexistent/note-1.m4a",
                                durationMillis = 42_000,
                                createdAt = NOW,
                            ),
                            VoiceNote(
                                id = "v2",
                                taskId = "x1",
                                filePath = "/nonexistent/note-2.m4a",
                                durationMillis = 3_600_000,
                                createdAt = NOW,
                            ),
                        ),
                    ),
                    onBack = {},
                    onToggleCompletion = {},
                    onDelete = {},
                )
            }
        }
    }

    @Test
    fun edgeEmptyStates() {
        paparazzi.snapshot {
            TiringBiringTheme(
                themeMode = ThemeMode.LIGHT,
                reduceMotion = true,
                section = TiringSection.REMINDERS,
            ) {
                RemindersScreen(
                    uiState = RemindersUiState(isLoading = false),
                    onIntent = {},
                )
            }
        }
    }

    private companion object {
        const val LARGE_FONT_SCALE = 1.5f

        val NOW: Instant = Instant.parse("2026-12-25T09:00:00Z")

        /** Midnight typing: no capitals, a wall of words, a due date four years gone. */
        val HOSTILE_TASKS = listOf(
            Task(
                id = "x1",
                title = "reply to the landlord about the boiler and also ask whether the deposit " +
                    "covers the hallway paint before friday",
                priority = Priority.P1,
                dueAt = Instant.parse("2022-01-04T09:00:00Z"),
                sortIndex = 0.0,
                createdAt = NOW,
                updatedAt = NOW,
            ),
            Task(
                id = "x2",
                title = "milk",
                priority = Priority.P4,
                sortIndex = 1.0,
                createdAt = NOW,
                updatedAt = NOW,
            ),
            Task(
                id = "x3",
                title = "Send Ammu the photos from Cox's Bazar — the ones with the boat, not the " +
                    "sunset ones",
                priority = Priority.P3,
                dueAt = NOW,
                sortIndex = 2.0,
                createdAt = NOW,
                updatedAt = NOW,
            ),
        )

        val HOSTILE_PEOPLE = listOf(
            person("e1", "Mohammad Rafiqul Islam Chowdhury", ""),
            person("e2", "Nusrat", "the cousin from Toronto who only answers on Fridays"),
            person("e3", "A", ""),
        )

        fun person(id: String, name: String, relationship: String) = Person(
            id = id,
            name = name,
            relationship = relationship.takeIf(String::isNotBlank),
            birthday = MonthDay.of(1, 1),
            birthYear = null,
            lastContactedAt = null,
            contactCadenceDays = null,
            accent = PersonAccent.SAGE,
            notes = null,
            createdAt = NOW,
            updatedAt = NOW,
        )
    }
}
