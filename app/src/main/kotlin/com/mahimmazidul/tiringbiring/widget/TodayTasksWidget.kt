@file:Suppress("MagicNumber")

package com.mahimmazidul.tiringbiring.widget

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Column
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import java.util.Locale
import com.mahimmazidul.tiringbiring.MainActivity
import com.mahimmazidul.tiringbiring.R
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.flow.first

/**
 * The home-screen widget answers one question — what is left today — and nothing else. It reads
 * the same open-task flow the Tasks screen does, so the two can never disagree.
 */
class TodayTasksWidget : GlanceAppWidget() {

    override val sizeMode: SizeMode = SizeMode.Responsive(setOf(TALL_SIZE, SHORT_SIZE))

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val titles = loadTitles(context)
        // Uppercased outside the composable: lint is right that reading the locale inside one is
        // not observable state.
        val heading = context.getString(R.string.widget_today_title).uppercase(Locale.getDefault())
        val empty = context.getString(R.string.widget_today_empty)
        val refresh = context.getString(R.string.widget_today_refresh)

        val launchIntent = Intent(context, MainActivity::class.java)

        provideContent {
            WidgetBody(
                titles = titles,
                heading = heading,
                emptyText = empty,
                refreshLabel = refresh,
                launchIntent = launchIntent,
            )
        }
    }

    private suspend fun loadTitles(context: Context): List<String> {
        val entryPoint = EntryPointAccessors.fromApplication(
            context.applicationContext,
            TasksWidgetEntryPoint::class.java,
        )

        val tasks = entryPoint.observeOpenTasks()

        return tasks().first().take(MAX_TASKS).map { task -> task.title }
    }

    private companion object {
        val TALL_SIZE = DpSize(250.dp, 180.dp)
        val SHORT_SIZE = DpSize(180.dp, 110.dp)
        const val MAX_TASKS = 4
    }
}

@Composable
private fun WidgetBody(
    titles: List<String>,
    heading: String,
    emptyText: String,
    refreshLabel: String,
    launchIntent: Intent,
) {
    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(Background)
            .cornerRadius(SpotCorner)
            .padding(SpotPadding)
            .clickable(actionStartActivity(launchIntent)),
    ) {
        Text(
            text = heading,
            style = TextStyle(color = Tomato, fontSize = 11.sp, fontWeight = FontWeight.Bold),
        )

        Spacer(modifier = GlanceModifier.height(ItemSpacing))

        if (titles.isEmpty()) {
            Text(text = emptyText, style = TextStyle(color = Mist, fontSize = 14.sp), maxLines = 2)
        } else {
            titles.forEach { title ->
                Text(text = "\u00B7 $title", style = TextStyle(color = Ink, fontSize = 14.sp), maxLines = 1)
                Spacer(modifier = GlanceModifier.height(ItemSpacing))
            }
        }

        Spacer(modifier = GlanceModifier.height(ItemSpacing))

        Text(
            text = refreshLabel,
            modifier = GlanceModifier.clickable(actionRunCallback<RefreshTasksAction>()),
            style = TextStyle(color = Tomato, fontSize = 12.sp),
        )
    }
}

/** The same paper-and-ink tokens the app uses, in their dark cut — the widget is not a different app. */
private val Background = ColorProvider(Color(0xFF1D1B16))
private val Ink = ColorProvider(Color(0xFFF3EEE2))
private val Mist = ColorProvider(Color(0xFFB5AE9C))
private val Tomato = ColorProvider(Color(0xFFFF6B47))
private val SpotPadding = 18.dp
private val SpotCorner = 24.dp
private val ItemSpacing = 6.dp
