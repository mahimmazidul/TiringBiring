package com.mahimmazidul.tiringbiring.settings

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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.mahimmazidul.tiringbiring.R
import com.mahimmazidul.tiringbiring.core.ui.components.IconAction
import com.mahimmazidul.tiringbiring.core.ui.components.Kicker
import com.mahimmazidul.tiringbiring.core.ui.components.PaperCard
import com.mahimmazidul.tiringbiring.core.ui.components.PillChip
import com.mahimmazidul.tiringbiring.core.ui.theme.Edges
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringTheme

private data class LicenceEntry(val name: String, val licence: String)

private val entries = listOf(
    LicenceEntry("TiringBiring", "GPL-3.0-or-later"),
    LicenceEntry("AndroidX core, activity, lifecycle, navigation", "Apache-2.0"),
    LicenceEntry("Jetpack Compose (UI, Material 3, foundation)", "Apache-2.0"),
    LicenceEntry("Hilt and Dagger", "Apache-2.0"),
    LicenceEntry("Room", "Apache-2.0"),
    LicenceEntry("WorkManager", "Apache-2.0"),
    LicenceEntry("DataStore", "Apache-2.0"),
    LicenceEntry("Kotlin, kotlinx.coroutines, kotlinx.serialization", "Apache-2.0"),
    LicenceEntry("Bricolage Grotesque", "SIL Open Font License 1.1"),
    LicenceEntry("Instrument Serif", "SIL Open Font License 1.1"),
    LicenceEntry("JetBrains Mono", "SIL Open Font License 1.1"),
    LicenceEntry("Truth, JUnit 5, Turbine (tests only)", "Apache-2.0 / EPL-2.0"),
)

@Composable
fun LicencesScreen(onBack: () -> Unit, modifier: Modifier = Modifier) {
    val colors = TiringTheme.colors
    val spacing = TiringTheme.spacing
    val type = TiringTheme.type

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.paper)
            .statusBarsPadding()
            .padding(horizontal = spacing.screenGutter),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            IconAction(
                icon = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = stringResource(R.string.settings_back),
                onClick = onBack,
                tint = colors.ink,
                background = colors.card,
            )
            Kicker(text = stringResource(R.string.settings_licences), dotColor = colors.accent)
        }

        LazyColumn(
            modifier = Modifier.weight(WEIGHT_FILL),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(top = spacing.sm, bottom = spacing.xxl),
        ) {
            item {
                PaperCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = stringResource(R.string.settings_licences_body),
                        style = type.meta,
                        color = colors.soft,
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    PillChip(text = stringResource(R.string.settings_licences_count, entries.size))
                }
            }

            items(items = entries) { entry ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(Edges.hairline, colors.line, TiringTheme.shapes.medium)
                        .padding(horizontal = 14.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = entry.name,
                        style = type.subtitle,
                        color = colors.ink,
                        modifier = Modifier.weight(WEIGHT_FILL),
                    )
                    Text(
                        text = entry.licence,
                        style = type.mono,
                        color = colors.faint,
                    )
                }
            }
        }
    }
}

private const val WEIGHT_FILL = 1f
