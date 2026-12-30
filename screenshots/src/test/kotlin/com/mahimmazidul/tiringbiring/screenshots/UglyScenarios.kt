@file:Suppress("MagicNumber")

package com.mahimmazidul.tiringbiring.screenshots

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.mahimmazidul.tiringbiring.core.domain.model.Person
import com.mahimmazidul.tiringbiring.core.domain.model.PersonAccent
import com.mahimmazidul.tiringbiring.core.domain.model.Priority
import com.mahimmazidul.tiringbiring.core.domain.model.Task
import com.mahimmazidul.tiringbiring.core.domain.preferences.ThemeMode
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringBiringTheme
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringSection
import com.mahimmazidul.tiringbiring.feature.people.presentation.PeopleScreen
import com.mahimmazidul.tiringbiring.feature.people.presentation.PeopleUiState
import com.mahimmazidul.tiringbiring.feature.people.presentation.PersonCardUi
import com.mahimmazidul.tiringbiring.feature.people.presentation.SinceContact
import com.mahimmazidul.tiringbiring.feature.tasks.presentation.TasksScreen
import com.mahimmazidul.tiringbiring.feature.tasks.presentation.TasksUiState
import com.mahimmazidul.tiringbiring.feature.tasks.presentation.detail.TaskDetailScreen
import com.mahimmazidul.tiringbiring.feature.tasks.presentation.detail.TaskDetailUiState
import java.time.Instant
import java.time.MonthDay

/**
 * The three screens that carry the most furniture — a scrolling list, a card with an avatar, and a
 * detail pane with a bar pinned to its foot — filled with the text that breaks layouts: a word with
 * nowhere to wrap, a name longer than the card, and a line of Arabic so a right-to-left run has
 * something to say. Rendered once per awkward condition, never shipped.
 */
object UglyScenarios {

    /** Runs the content in a given reading direction, whatever the device would have said. */
    @Composable
    fun WithDirection(direction: LayoutDirection, content: @Composable () -> Unit) {
        CompositionLocalProvider(LocalLayoutDirection provides direction) { content() }
    }

    @Composable
    fun Themed(
        section: TiringSection,
        light: Boolean = true,
        dynamic: Boolean = false,
        content: @Composable () -> Unit,
    ) {
        TiringBiringTheme(
            themeMode = if (light) ThemeMode.LIGHT else ThemeMode.DARK,
            useDynamicColor = dynamic,
            reduceMotion = true,
            section = section,
            content = content,
        )
    }

    @Composable
    fun Tasks(light: Boolean = true, dynamic: Boolean = false) {
        Themed(section = TiringSection.TASKS, light = light, dynamic = dynamic) {
            TasksScreen(
                uiState = TasksUiState(
                    isLoading = false,
                    tasks = AWKWARD_TASKS,
                    // The undo bar is furniture too, and it sits above the list rather than in it.
                    pendingUndo = listOf(AWKWARD_TASKS.first()),
                ),
                onIntent = {},
                onOpenTask = {},
            )
        }
    }

    @Composable
    fun People(light: Boolean = true, dynamic: Boolean = false) {
        Themed(section = TiringSection.PEOPLE, light = light, dynamic = dynamic) {
            PeopleScreen(
                uiState = PeopleUiState(
                    isLoading = false,
                    cards = AWKWARD_PEOPLE.map { person ->
                        PersonCardUi(person = person, sinceContact = SinceContact.Never, overdueDays = 0)
                    },
                    reachOut = listOf(
                        PersonCardUi(
                            person = AWKWARD_PEOPLE.first(),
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

    @Composable
    fun Detail(light: Boolean = true) {
        Themed(section = TiringSection.TASKS, light = light) {
            TaskDetailScreen(
                uiState = TaskDetailUiState.Ready(task = AWKWARD_TASKS.first()),
                onBack = {},
                onToggleCompletion = {},
                onDelete = {},
            )
        }
    }

    private val NOW: Instant = Instant.parse("2026-12-25T09:00:00Z")

    private fun task(id: String, title: String, description: String?, priority: Priority, done: Boolean) =
        Task(
            id = id,
            title = title,
            description = description,
            dueAt = NOW.plusSeconds(86_400),
            priority = priority,
            isCompleted = done,
            completedAt = if (done) NOW else null,
            sortIndex = 1.0,
            createdAt = NOW,
            updatedAt = NOW,
        )

    /**
     * A word with no spaces in it is the classic overflow: the compose layer will happily run it off
     * the edge unless the text is told to break. The Arabic line is here so the same list can be
     * rendered right-to-left without inventing a second fixture.
     */
    private val AWKWARD_TASKS: List<Task> = listOf(
        task(
            id = "url",
            title = "Read https://example.com/a/very/long/path/that/never/ends/and/keeps/going/article",
            description = null,
            priority = Priority.P1,
            done = false,
        ),
        task(
            id = "compound",
            title = "Rindfleischetikettierungsüberwachungsaufgabenübertragungsgesetz",
            description = "Wörterbuch, dann Kaffee",
            priority = Priority.P2,
            done = false,
        ),
        task(
            id = "arabic",
            title = "اكتب ملاحظات الاجتماع قبل يوم الخميس",
            description = "اثنتان من الفقرات فقط",
            priority = Priority.P3,
            done = false,
        ),
        task(
            id = "done",
            title = "Buy milk, the big bottle, the one from the shop by the corner",
            description = null,
            priority = Priority.P4,
            done = true,
        ),
    )

    private fun person(id: String, name: String, relationship: String?) = Person(
        id = id,
        name = name,
        relationship = relationship,
        birthday = MonthDay.of(1, 1),
        birthYear = null,
        lastContactedAt = null,
        contactCadenceDays = null,
        accent = PersonAccent.SAGE,
        notes = null,
        createdAt = NOW,
        updatedAt = NOW,
    )

    private val AWKWARD_PEOPLE: List<Person> = listOf(
        person(
            id = "long",
            name = "Bartholomew Fitzgerald-Montgomery the Third",
            relationship = "Great-uncle on my mother's side, second marriage",
        ),
        person(
            id = "bare",
            name = "সাদিয়া রহমান",
            relationship = null,
        ),
    )
}
