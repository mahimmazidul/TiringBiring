@file:Suppress("MagicNumber")

package com.mahimmazidul.tiringbiring.feature.quotes.share

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Shader
import android.graphics.Typeface
import android.net.Uri
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import com.mahimmazidul.tiringbiring.core.domain.model.Quote
import java.io.File

/**
 * Renders a quote to a shareable PNG. The card is drawn with plain Canvas rather than by
 * screenshotting Compose: the output does not depend on the current theme, the device's font
 * scale, or whether the card happened to be on screen.
 */
object QuoteShareImage {

    private const val WIDTH = 1080
    private const val HEIGHT = 1350
    private const val MARGIN = 108f
    private const val TOP_OFFSET = 0.26f
    private const val QUOTE_TEXT_SIZE = 64f
    private const val AUTHOR_TEXT_SIZE = 36f
    private const val FOOTER_TEXT_SIZE = 28f
    private const val LINE_SPACING_MULTIPLIER = 1.25f
    private const val RULE_WIDTH = 96f
    private const val RULE_HEIGHT = 4f
    private const val RULE_GAP = 56f
    private const val PNG_QUALITY = 100
    private const val DIR_NAME = "quote-shares"
    private const val AUTHORITY_SUFFIX = ".fileprovider"
    private const val SCHEME_QUOTE = 0xFF2F3B2F.toInt()
    private const val SCHEME_QUOTE_DEEP = 0xFF1A221A.toInt()
    private const val SCHEME_INK = 0xFFF4EFE4.toInt()
    private const val SCHEME_AMBER = 0xFFE0A458.toInt()
    private const val SCHEME_MIST = 0xFFB9BFAE.toInt()

    fun write(context: Context, quote: Quote): Uri {
        val bitmap = render(quote)

        val file = destination(context, quote)
        file.outputStream().use { stream -> bitmap.compress(Bitmap.CompressFormat.PNG, PNG_QUALITY, stream) }
        bitmap.recycle()

        return FileProvider.getUriForFile(context, context.packageName + AUTHORITY_SUFFIX, file)
    }

    /**
     * The card itself, as a bitmap: no theme, no font scale, no screen. Split out from [write] so
     * the image can be looked at — in the gallery, on a JVM, without a share sheet or a phone.
     */
    fun render(quote: Quote): Bitmap {
        val bitmap = Bitmap.createBitmap(WIDTH, HEIGHT, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        drawBackground(canvas)
        drawRule(canvas)

        var cursor = (HEIGHT * TOP_OFFSET).toInt()
        cursor += drawBlock(
            canvas = canvas,
            text = "\u201C${quote.text}\u201D",
            paint = bodyPaint(),
            startY = cursor,
        ) + RULE_GAP.toInt()

        drawBlock(canvas = canvas, text = quote.author, paint = authorPaint(), startY = cursor)
        drawBlock(canvas = canvas, text = FOOTER, paint = footerPaint(), startY = (HEIGHT - MARGIN * 2).toInt())

        return bitmap
    }

    private fun drawBackground(canvas: Canvas) {
        val paint = Paint().apply {
            shader = LinearGradient(
                0f,
                0f,
                0f,
                HEIGHT.toFloat(),
                SCHEME_QUOTE,
                SCHEME_QUOTE_DEEP,
                Shader.TileMode.CLAMP,
            )
        }
        canvas.drawRect(0f, 0f, WIDTH.toFloat(), HEIGHT.toFloat(), paint)
    }

    private fun drawRule(canvas: Canvas) {
        val paint = Paint().apply {
            color = SCHEME_AMBER
            isAntiAlias = true
        }
        val top = HEIGHT * TOP_OFFSET - RULE_GAP - RULE_HEIGHT
        canvas.drawRect(MARGIN, top, MARGIN + RULE_WIDTH, top + RULE_HEIGHT, paint)
    }

    private fun drawBlock(canvas: Canvas, text: String, paint: TextPaint, startY: Int): Int {
        val layout = StaticLayout.Builder
            .obtain(text, 0, text.length, paint, (WIDTH - MARGIN * 2).toInt())
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .setLineSpacing(0f, LINE_SPACING_MULTIPLIER)
            .build()

        canvas.save()
        canvas.translate(MARGIN, startY.toFloat())
        layout.draw(canvas)
        canvas.restore()

        return layout.height
    }

    private fun bodyPaint(): TextPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        color = SCHEME_INK
        textSize = QUOTE_TEXT_SIZE
        typeface = Typeface.create(Typeface.SERIF, Typeface.NORMAL)
    }

    private fun authorPaint(): TextPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        color = SCHEME_AMBER
        textSize = AUTHOR_TEXT_SIZE
        typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
    }

    private fun footerPaint(): TextPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        color = SCHEME_MIST
        textSize = FOOTER_TEXT_SIZE
        typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
    }

    private fun destination(context: Context, quote: Quote): File {
        val directory = File(context.cacheDir, DIR_NAME).apply { mkdirs() }
        return File(directory, "quote-${quote.id}.png")
    }

    private const val FOOTER = "TiringBiring"
}
