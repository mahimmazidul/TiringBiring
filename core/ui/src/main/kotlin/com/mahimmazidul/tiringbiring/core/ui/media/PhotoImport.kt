@file:Suppress("MagicNumber")

package com.mahimmazidul.tiringbiring.core.ui.media

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Rect
import android.net.Uri
import java.io.File
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Takes whatever the photo picker hands back and keeps a square 256-pixel JPEG in the app's own
 * files directory — Kindred's avatar, but stored instead of linked.
 *
 * Storing a copy rather than the content URI is deliberate: a URI from the picker is a permission
 * to a file the gallery can reorganise, and a person detail page that loses its face when a photo
 * is moved is worse than a few hundred kilobytes of our own. The file is decoded twice (bounds,
 * then a sampled decode) so a 40-megapixel photo does not become a 40-megapixel bitmap.
 */
suspend fun importAvatarPhoto(
    context: Context,
    uri: Uri,
    directory: String = DEFAULT_PEOPLE_DIRECTORY,
): String? = withContext(Dispatchers.IO) {
    runCatching {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        val sample = sampleSizeFor(bounds.outWidth, bounds.outHeight)

        val options = BitmapFactory.Options().apply { inSampleSize = sample }
        val decoded = context.contentResolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, options)
        } ?: return@runCatching null

        val square = decoded.squareCrop(AVATAR_PIXELS)
        val folder = File(context.filesDir, directory).apply { mkdirs() }
        val file = File(folder, "avatar-${UUID.randomUUID()}.jpg")
        file.outputStream().use { stream -> square.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, stream) }
        if (square !== decoded) square.recycle()
        decoded.recycle()
        file.absolutePath
    }.getOrNull()
}

private fun Bitmap.squareCrop(target: Int): Bitmap {
    val edge = minOf(width, height)
    val left = (width - edge) / 2
    val top = (height - edge) / 2
    val output = Bitmap.createBitmap(target, target, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(output)
    val source = Rect(left, top, left + edge, top + edge)
    val destination = Rect(0, 0, target, target)
    canvas.drawBitmap(this, source, destination, Paint(Paint.FILTER_BITMAP_FLAG))
    return output
}

/** Halve until the decoded image is at most four times the size we will keep. */
private fun sampleSizeFor(width: Int, height: Int): Int {
    var sample = 1
    var longest = maxOf(width, height)
    while (longest > AVATAR_PIXELS * 4) {
        longest /= 2
        sample *= 2
    }
    return sample
}

const val AVATAR_PIXELS = 256
private const val JPEG_QUALITY = 88
const val DEFAULT_PEOPLE_DIRECTORY = "people"
