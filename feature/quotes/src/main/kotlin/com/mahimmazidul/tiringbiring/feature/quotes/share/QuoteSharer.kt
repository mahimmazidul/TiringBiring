package com.mahimmazidul.tiringbiring.feature.quotes.share

import android.content.Context
import android.content.Intent
import com.mahimmazidul.tiringbiring.core.domain.model.Quote
import com.mahimmazidul.tiringbiring.feature.quotes.R

/**
 * Hands the rendered card to whatever the user actually sends things with. The text rides along
 * so apps that only take plain text still get the line.
 */
object QuoteSharer {

    fun share(context: Context, quote: Quote) {
        val uri = QuoteShareImage.write(context, quote)

        val send = Intent(Intent.ACTION_SEND).apply {
            type = MIME_TYPE
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, "\u201C${quote.text}\u201D — ${quote.author}")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        context.startActivity(
            Intent.createChooser(send, context.getString(R.string.quotes_share_title)),
        )
    }

    private const val MIME_TYPE = "image/png"
}
