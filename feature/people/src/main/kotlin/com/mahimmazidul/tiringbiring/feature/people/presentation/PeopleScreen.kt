package com.mahimmazidul.tiringbiring.feature.people.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.mahimmazidul.tiringbiring.core.domain.model.Person
import com.mahimmazidul.tiringbiring.core.domain.model.PersonAccent
import com.mahimmazidul.tiringbiring.core.domain.model.UpcomingBirthday
import com.mahimmazidul.tiringbiring.core.ui.adaptive.LocalChromeTopInset
import com.mahimmazidul.tiringbiring.core.ui.components.Kicker
import com.mahimmazidul.tiringbiring.core.ui.components.PageIntro
import com.mahimmazidul.tiringbiring.core.ui.components.PillButton
import com.mahimmazidul.tiringbiring.core.ui.components.PillSize
import com.mahimmazidul.tiringbiring.core.ui.components.PillStyle
import com.mahimmazidul.tiringbiring.core.ui.components.StaggeredEntrance
import com.mahimmazidul.tiringbiring.core.ui.theme.Edges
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
            .background(colors.paper)
            .padding(horizontal = spacing.screenGutter),
    ) {
        Spacer(modifier = Modifier.height(spacing.sm + LocalChromeTopInset.current))

        PageIntro(
            kicker = stringResource(R.string.people_eyebrow),
            title = stringResource(R.string.people_title),
            accent = stringResource(R.string.people_title_accent),
            description = stringResource(R.string.people_description),
            bar = stringResource(R.string.people_add),
            onBar = { onIntent(PeopleIntent.AddPerson) },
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
    val colors = TiringTheme.colors

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .border(Edges.hairline, colors.line, TiringTheme.shapes.large)
            .padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            text = stringResource(R.string.people_empty_title),
            style = TiringTheme.type.title,
            color = colors.ink,
        )
        Text(
            text = stringResource(R.string.people_empty_body),
            style = TiringTheme.type.meta,
            color = colors.soft,
        )
        PillButton(onClick = { onIntent(PeopleIntent.AddPerson) }, style = PillStyle.Primary) {
            Text(text = stringResource(R.string.people_add))
        }
    }
}

@Composable
private fun PeopleContent(
    uiState: PeopleUiState,
    onIntent: (PeopleIntent) -> Unit,
    onOpenPerson: (String) -> Unit,
) {
    val spacing = TiringTheme.spacing

    // Two up on a phone at normal text, one up once the type is large enough that two cards
    // would each be a single word wide.
    val columns = if (LocalDensity.current.fontScale >= LARGE_TYPE_SCALE) 1 else GRID_COLUMNS

    LazyVerticalGrid(
        columns = GridCells.Fixed(columns),
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(bottom = spacing.xxl + spacing.xl),
    ) {
        if (uiState.hasReachOut) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                ReachOutBand(cards = uiState.reachOut, onIntent = onIntent)
            }
        }

        if (uiState.birthdays.isNotEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                BirthdayBand(birthdays = uiState.birthdays)
            }
        }

        item(span = { GridItemSpan(maxLineSpan) }) {
            Kicker(
                text = stringResource(R.string.people_section_everyone),
                modifier = Modifier.padding(top = 10.dp, bottom = 2.dp),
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

        if (uiState.hasArchived) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                ArchivedBand(people = uiState.archived, onIntent = onIntent)
            }
        }
    }
}

/**
 * The drawer at the bottom of the grid. Archiving used to be a one-way door: the record stayed in
 * the database with nothing on screen pointing at it. Every row here is a way back.
 */
@Composable
private fun ArchivedBand(people: List<Person>, onIntent: (PeopleIntent) -> Unit) {
    val colors = TiringTheme.colors

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Kicker(
            text = stringResource(R.string.people_section_archived),
            modifier = Modifier.padding(top = 14.dp, bottom = 2.dp),
        )

        people.forEach { person ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(Edges.hairline, colors.line, TiringTheme.shapes.large)
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = person.name,
                    style = TiringTheme.type.body,
                    color = colors.soft,
                    modifier = Modifier.weight(WEIGHT_FILL),
                )

                PillButton(
                    onClick = { onIntent(PeopleIntent.Restore(person.id)) },
                    style = PillStyle.Outline,
                    size = PillSize.Small,
                ) {
                    Text(text = stringResource(R.string.people_archived_restore))
                }
            }
        }
    }
}

/** The three people the rhythm has run out on, each with a one-tap way to fix it. */
@Composable
private fun ReachOutBand(cards: List<PersonCardUi>, onIntent: (PeopleIntent) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Kicker(
            text = stringResource(R.string.people_section_reach_out),
            modifier = Modifier.padding(top = 4.dp, bottom = 2.dp),
        )

        cards.take(REACH_OUT_LIMIT).forEach { card ->
            ReachOutRow(
                card = card,
                onMarkContacted = { onIntent(PeopleIntent.MarkContacted(card.person.id)) },
            )
        }
    }
}

@Composable
private fun BirthdayBand(birthdays: List<UpcomingBirthday>) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Kicker(
            text = stringResource(R.string.people_section_birthdays),
            modifier = Modifier.padding(top = 10.dp, bottom = 2.dp),
        )

        birthdays.take(BIRTHDAY_LIMIT).forEach { birthday ->
            BirthdayRow(
                name = birthday.person.name,
                daysAway = birthday.daysAway,
                ageTurning = birthday.ageTurning,
            )
        }
    }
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

    TiringBiringTheme(themeMode = com.mahimmazidul.tiringbiring.core.domain.preferences.ThemeMode.LIGHT) {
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
private const val LARGE_TYPE_SCALE = 1.3f
private const val REACH_OUT_LIMIT = 3
private const val WEIGHT_FILL = 1f
private const val BIRTHDAY_LIMIT = 3
