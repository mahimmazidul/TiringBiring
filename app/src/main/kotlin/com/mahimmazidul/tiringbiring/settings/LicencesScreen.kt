package com.mahimmazidul.tiringbiring.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.mahimmazidul.tiringbiring.R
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
    LicenceEntry("Plus Jakarta Sans", "SIL Open Font License 1.1"),
    LicenceEntry("Lora", "SIL Open Font License 1.1"),
    LicenceEntry("Truth, JUnit 5, Turbine (tests only)", "Apache-2.0 / EPL-2.0"),
)

@Composable
fun LicencesScreen(onBack: () -> Unit, modifier: Modifier = Modifier) {
    val colors = TiringTheme.colors
    val spacing = TiringTheme.spacing

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .windowInsetsPadding(WindowInsets.statusBars)
            .padding(horizontal = spacing.screenGutter),
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(R.string.settings_back),
                    tint = colors.ink,
                )
            }

            Text(
                text = stringResource(R.string.settings_licences),
                style = TiringTheme.typography.titleLarge,
                color = colors.ink,
            )
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(spacing.sm),
        ) {
            item {
                Text(
                    text = stringResource(R.string.settings_licences_body),
                    style = TiringTheme.typography.bodyMedium,
                    color = colors.mist,
                )
            }

            items(items = entries) { entry ->
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = entry.name,
                        style = TiringTheme.typography.bodyMedium,
                        color = colors.ink,
                    )
                    Text(
                        text = entry.licence,
                        style = TiringTheme.typography.labelSmall,
                        color = colors.sage,
                    )
                }
            }
        }
    }
}
