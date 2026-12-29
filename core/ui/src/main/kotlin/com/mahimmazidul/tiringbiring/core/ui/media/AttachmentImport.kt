package com.mahimmazidul.tiringbiring.core.ui.media

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import android.webkit.MimeTypeMap
import androidx.core.content.FileProvider
import java.io.File
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** A file that has been copied into the app's own directory: what the row says, and where it is. */
data class ImportedAttachment(
    val label: String,
    val path: String,
    val sizeBytes: Long,
)

/**
 * Copies whatever the file picker handed back into the app's own files directory. The same reasoning
 * as the avatar: a content URI is a permission to somebody else's file, and a task that loses its
 * receipt because Downloads was cleared is worse than a few hundred kilobytes of our own.
 *
 * The name is taken from the picker when the provider offers one, and from the URI when it does not,
 * so a row is never blank.
 */
suspend fun importAttachment(
    context: Context,
    uri: Uri,
    directory: String = DEFAULT_ATTACHMENT_DIRECTORY,
): ImportedAttachment? = withContext(Dispatchers.IO) {
    runCatching {
        val name = context.displayName(uri) ?: uri.lastPathSegment ?: DEFAULT_ATTACHMENT_NAME
        val folder = File(context.filesDir, directory).apply { mkdirs() }
        val target = File(folder, "${UUID.randomUUID()}-${name.safeFileName()}")

        context.contentResolver.openInputStream(uri)?.use { input ->
            target.outputStream().use { output -> input.copyTo(output) }
        } ?: return@runCatching null

        ImportedAttachment(
            label = name,
            path = target.absolutePath,
            sizeBytes = target.length(),
        )
    }.getOrNull()
}

private fun Context.displayName(uri: Uri): String? = runCatching {
    contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
        ?.use { cursor ->
            val index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (index >= 0 && cursor.moveToFirst()) cursor.getString(index) else null
        }
}.getOrNull()

/** Anything a file system dislikes becomes a dash; the label keeps the original name. */
private fun String.safeFileName(): String = map { character ->
    if (character.isLetterOrDigit() || character in ALLOWED_PUNCTUATION) character else '-'
}.joinToString("")

private const val DEFAULT_ATTACHMENT_NAME = "attachment"
private const val ALLOWED_PUNCTUATION = "._-"
const val DEFAULT_ATTACHMENT_DIRECTORY = "attachments"

/**
 * Hands the file to whatever app can open it. The copy is in our own directory, so it goes out
 * through the app's own provider with a read grant for that one file.
 */
fun openAttachment(context: Context, path: String, label: String): Boolean {
    val file = File(path)
    if (!file.exists()) return false

    return runCatching {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val mime = MimeTypeMap.getSingleton()
            .getMimeTypeFromExtension(label.substringAfterLast('.', "").lowercase())
            ?: DEFAULT_MIME_TYPE
        val intent = Intent(Intent.ACTION_VIEW)
            .setDataAndType(uri, mime)
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        context.startActivity(intent)
        true
    }.getOrDefault(false)
}

private const val DEFAULT_MIME_TYPE = "application/octet-stream"
