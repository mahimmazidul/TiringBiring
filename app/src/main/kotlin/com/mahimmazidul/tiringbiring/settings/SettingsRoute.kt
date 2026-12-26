package com.mahimmazidul.tiringbiring.settings

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun SettingsRoute(
    onBack: () -> Unit,
    onOpenLicences: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val createDocument = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument(JSON_MIME_TYPE),
    ) { uri -> uri?.let { viewModel.onIntent(SettingsIntent.ExportRequested(it.toString())) } }

    val openDocument = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri -> uri?.let { viewModel.onIntent(SettingsIntent.ImportRequested(it.toString())) } }

    SettingsScreen(
        uiState = uiState,
        onIntent = viewModel::onIntent,
        onBack = onBack,
        onExport = { createDocument.launch(BACKUP_FILE_NAME) },
        onImport = { openDocument.launch(arrayOf(JSON_MIME_TYPE)) },
        onOpenLicences = onOpenLicences,
        modifier = modifier,
    )
}

private const val JSON_MIME_TYPE = "application/json"
private const val BACKUP_FILE_NAME = "tiringbiring-backup.json"
