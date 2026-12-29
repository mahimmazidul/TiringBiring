package com.mahimmazidul.tiringbiring.feature.tasks.presentation.components

import android.widget.Toast
import androidx.activity.compose.LocalActivityResultRegistryOwner
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.mahimmazidul.tiringbiring.core.domain.model.TaskAttachment
import com.mahimmazidul.tiringbiring.core.ui.components.Kicker
import com.mahimmazidul.tiringbiring.core.ui.components.PaperCard
import com.mahimmazidul.tiringbiring.core.ui.components.PillButton
import com.mahimmazidul.tiringbiring.core.ui.components.PillSize
import com.mahimmazidul.tiringbiring.core.ui.components.PillStyle
import com.mahimmazidul.tiringbiring.core.ui.media.importAttachment
import com.mahimmazidul.tiringbiring.core.ui.media.openAttachment
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringTheme
import com.mahimmazidul.tiringbiring.feature.tasks.R
import kotlinx.coroutines.launch

/**
 * The files a task needs to finish: the form, the receipt, the photo of the meter reading. A copy is
 * kept in the app's own directory, so the row still opens after the phone tidies its downloads.
 */
@Composable
fun AttachmentsCard(
    attachments: List<TaskAttachment>,
    onAttach: (label: String, path: String, sizeBytes: Long) -> Unit,
    onRemove: (TaskAttachment) -> Unit,
) {
    val colors = TiringTheme.colors
    val context = LocalContext.current
    // Resolved here rather than through the context, which lint rightly calls stale after a
    // configuration change.
    val openFailed = stringResource(R.string.task_attachment_open_failed)

    // A preview or a screenshot has no activity behind it to hand back a file, so the launcher is
    // only asked for where there is one.
    val canPick = LocalActivityResultRegistryOwner.current != null

    PaperCard(modifier = Modifier.fillMaxWidth()) {
        Kicker(text = stringResource(R.string.task_detail_attachments))
        Spacer(modifier = Modifier.height(8.dp))

        if (attachments.isEmpty()) {
            Text(
                text = stringResource(R.string.task_detail_attachments_empty),
                style = TiringTheme.type.body,
                color = colors.faint,
            )
        } else {
            attachments.forEach { attachment ->
                AttachmentRow(
                    attachment = attachment,
                    onOpen = {
                        val opened = openAttachment(context, attachment.path, attachment.label)
                        if (!opened) {
                            Toast.makeText(context, openFailed, Toast.LENGTH_SHORT).show()
                        }
                    },
                    onRemove = { onRemove(attachment) },
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (canPick) {
            AttachPill(onAttach = onAttach)
        }
    }
}

/** The pill that opens the picker, kept apart so its launcher only exists where one can answer. */
@Composable
private fun AttachPill(onAttach: (label: String, path: String, sizeBytes: Long) -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val picker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            scope.launch {
                importAttachment(context, uri)?.let { imported ->
                    onAttach(imported.label, imported.path, imported.sizeBytes)
                }
            }
        }
    }

    PillButton(
        onClick = { picker.launch(arrayOf(ANY_FILE)) },
        style = PillStyle.Outline,
        size = PillSize.Small,
    ) {
        Text(text = stringResource(R.string.task_detail_attach))
    }
}

@Composable
private fun AttachmentRow(
    attachment: TaskAttachment,
    onOpen: () -> Unit,
    onRemove: () -> Unit,
) {
    val colors = TiringTheme.colors

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(44.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Column(modifier = Modifier.weight(FILL_WEIGHT)) {
            Text(
                text = attachment.label,
                style = TiringTheme.type.body,
                color = colors.ink,
                maxLines = 1,
            )
            Text(
                text = fileSize(attachment.sizeBytes),
                style = TiringTheme.type.meta,
                color = colors.faint,
            )
        }

        PillButton(onClick = onOpen, style = PillStyle.Ghost, size = PillSize.Small) {
            Text(text = stringResource(R.string.task_attachment_open))
        }
        PillButton(onClick = onRemove, style = PillStyle.Ghost, size = PillSize.Small) {
            Text(text = stringResource(R.string.task_attachment_remove), color = colors.faint)
        }
    }
}

/** Kilobytes and megabytes, because "1,048,576" tells nobody anything. */
private fun fileSize(bytes: Long): String {
    val kilobytes = bytes / BYTES_PER_KILOBYTE
    if (kilobytes < KILOBYTES_PER_MEGABYTE) return "$kilobytes KB"

    val tenths = bytes * TEN / BYTES_PER_MEGABYTE
    return "${tenths / TEN}.${tenths % TEN} MB"
}

private const val ANY_FILE = "*/*"
private const val FILL_WEIGHT = 1f
private const val BYTES_PER_KILOBYTE = 1024L
private const val KILOBYTES_PER_MEGABYTE = 1024L
private const val BYTES_PER_MEGABYTE = BYTES_PER_KILOBYTE * KILOBYTES_PER_MEGABYTE
private const val TEN = 10L
