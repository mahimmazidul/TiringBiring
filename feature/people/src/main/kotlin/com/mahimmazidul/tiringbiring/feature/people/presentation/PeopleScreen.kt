package com.mahimmazidul.tiringbiring.feature.people.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.mahimmazidul.tiringbiring.core.domain.model.Person
import com.mahimmazidul.tiringbiring.core.domain.model.PersonAccent
import com.mahimmazidul.tiringbiring.core.domain.model.UpcomingBirthday
import com.mahimmazidul.tiringbiring.core.ui.components.AnimatedEmptyState
import com.mahimmazidul.tiringbiring.core.ui.components.PageIntro
import com.mahimmazidul.tiringbiring.core.ui.components.StaggeredEntrance
import com.mahimmazidul.tiringbiring.core.ui.components.TiringButton
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringBiringTheme
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringTheme
import com.mahimmazidul.tiringbiring.feature.people.R
import com.mahimmazidul.tiringbiring.feature.people.presentation.components.BirthdayRow
import com.mahimmazidul.tiringbiring.feature.people.presentation.components.PersonCard
import com.mahimmazidul.tiringbiring.feature.people.presentation.components.PersonEditorSheet
import com.mahimmazidul.tiringbiring.feature.people.presentation.components.ReachOutRow
import java.time.Instant
import java.time.LocalDate
import java.time.MonthDay

@Composable
fun PeopleScreen(
    uiState: PeopleUiState,
    onIntent: (PeopleIntent) -> Unit,
    onOpenPerson: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = TiringTheme.colors
    val spacing = TiringTheme.spacing

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .windowInsetsPadding(WindowInsets.statusBars)
            .padding(horizontal = spacing.screenGutter),
    ) {
        Spacer(modifier = Modifier.height(spacing.lg))

        PageIntro(
            eyebrow = stringResource(R.string.people_eyebrow),
            title = stringResource(R.string.people_title),
            description = stringResource(R.string.people_description),
            action = {
                TiringButton(onClick = { onIntent(PeopleIntent.AddPerson) }) {
                    Text(text = stringResource(R.string.people_add))
                }
            },
        )

        Spacer(modifier = Modifier.height(spacing.md))

        when {
            uiState.isLoading -> Unit
            uiState.isEmpty -> EmptyPeople(onIntent = onIntent)
            else -> PeopleContent(uiState = uiState, onIntent = onIntent, onOpenPerson = onOpenPerson)
        }
    }

    val editor = uiState.editor
    if (editor != null) {
        PersonEditorSheet(editor = editor, onIntent = onIntent)
    }
}

@Composable
private fun EmptyPeople(onIntent: (PeopleIntent) -> Unit) {
    AnimatedEmptyState(
        title = stringResource(R.string.people_empty_title),
        body = stringResource(R.string.people_empty_body),
        modifier = Modifier.fillMaxWidth(),
        action = {
            TiringButton(onClick = { onIntent(PeopleIntent.AddPerson) }) {
                Text(text = stringResource(R.string.people_add))
            }
        },
    )
}

@Composable
private fun PeopleContent(
    uiState: PeopleUiState,
    onIntent: (PeopleIntent) -> Unit,
    onOpenPerson: (String) -> Unit,
) {
    val spacing = TiringTheme.spacing

    LazyVerticalGrid(
        columns = GridCells.Fixed(GRID_COLUMNS),
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(spacing.sm),
        horizontalArrangement = Arrangement.spacedBy(spacing.sm),
        contentPadding = PaddingValues(bottom = spacing.xxl),
    ) {
        if (uiState.hasReachOut) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
                    SectionTitle(text = stringResource(R.string.people_section_reach_out))

                    uiState.reachOut.forEach { card ->
                        ReachOutRow(
                            card = card,
                            onMarkContacted = { onIntent(PeopleIntent.MarkContacted(card.person.id)) },
                        )
                    }
                }
            }
        }

        if (uiState.birthdays.isNotEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
                    SectionTitle(text = stringResource(R.string.people_section_birthdays))

                    uiState.birthdays.forEach { birthday ->
                        BirthdayRow(
                            name = birthday.person.name,
                            daysAway = birthday.daysAway,
                            ageTurning = birthday.ageTurning,
                        )
                    }
                }
            }
        }

        item(span = { GridItemSpan(maxLineSpan) }) {
            SectionTitle(
                text = stringResource(R.string.people_section_everyone),
                modifier = Modifier.padding(top = spacing.sm, bottom = spacing.xs),
            )
        }

        itemsIndexed(items = uiState.cards, key = { _, card -> card.person.id }) { index, card ->
            StaggeredEntrance(index = index, modifier = Modifier.animateItem()) {
                PersonCard(
                    card = card,
                    onClick = { onOpenPerson(card.person.id) },
                    onLongClick = { onIntent(PeopleIntent.EditPerson(card.person.id)) },
                )
            }
        }
    }
}

@Composable
private fun SectionTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = TiringTheme.typography.labelMedium,
        color = TiringTheme.colors.mist,
        modifier = modifier.fillMaxWidth(),
    )
}

@Preview(name = "People — filled", showBackground = true)
@Composable
private fun PeopleScreenPreview() {
    val now = Instant.parse("2026-12-25T09:00:00Z")
    val person = Person(
        id = "1",
        name = "Ayesha",
        relationship = "Sister",
        birthday = MonthDay.of(1, 9),
        contactCadenceDays = 14,
        accent = PersonAccent.LAVENDER,
        createdAt = now,
        updatedAt = now,
    )
    val card = PersonCardUi(
        person = person,
        sinceContact = SinceContact.DaysAgo(days = 20),
        overdueDays = 6,
    )

    TiringBiringTheme {
        PeopleScreen(
            uiState = PeopleUiState(
                cards = listOf(card),
                reachOut = listOf(card),
                birthdays = listOf(
                    UpcomingBirthday(
                        person = person,
                        date = LocalDate.of(2027, 1, 9),
                        daysAway = 15,
                        ageTurning = 33,
                    ),
                ),
                isLoading = false,
            ),
            onIntent = {},
            onOpenPerson = {},
        )
    }
}

private const val GRID_COLUMNS = 2
