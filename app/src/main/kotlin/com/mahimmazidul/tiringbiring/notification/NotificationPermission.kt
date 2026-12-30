package com.mahimmazidul.tiringbiring.notification

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.LocalActivityResultRegistryOwner
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.app.NotificationManagerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect

/**
 * What the app can do about notifications right now. `Askable` means the system dialog will still
 * appear; `NeedsSettings` means it will not — the user said no twice, or turned notifications off
 * in the system settings — so the only honest thing to offer is a way into those settings.
 */
enum class NotificationAccess {
    Allowed,
    Askable,
    NeedsSettings,
}

class NotificationPermissionState(
    val access: NotificationAccess,
    val ask: () -> Unit,
)

/**
 * Notifications are asked for where the question belongs — a button the person actually pressed —
 * and never on launch. A request fired from a cold start spends one of the two system dialogs
 * before anyone has read why it is being asked, and two spent dialogs is the point at which
 * Android stops showing it at all, which makes the button on the permission page do nothing.
 *
 * The state is re-read whenever the screen comes back to the front, so coming back from the system
 * settings page leaves the row telling the truth.
 */
@Composable
fun rememberNotificationPermission(): NotificationPermissionState {
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }
    val registryOwner = LocalActivityResultRegistryOwner.current

    var asked by rememberSaveable { mutableStateOf(false) }
    var allowed by remember { mutableStateOf(context.canNotify()) }
    var rationale by remember { mutableStateOf(activity.notificationRationale()) }

    val refresh: () -> Unit = {
        allowed = context.canNotify()
        rationale = activity.notificationRationale()
    }

    val launcher = if (registryOwner == null) {
        null
    } else {
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestPermission(),
        ) {
            asked = true
            refresh()
        }
    }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { refresh() }

    val access = notificationAccess(
        allowed = allowed,
        sdkInt = Build.VERSION.SDK_INT,
        rationale = rationale,
        asked = asked,
    )

    return remember(access, launcher) {
        NotificationPermissionState(access) {
            if (access == NotificationAccess.Askable && launcher != null) {
                launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                context.openNotificationSettings()
            }
        }
    }
}

/**
 * The whole decision, in one place and with nothing Android in it, so the table in `docs/QA.md` can
 * be a test rather than a claim. `asked` matters only on Android 13 and later: before that the
 * permission is granted at install, so an app that cannot post had the switch turned off by hand and
 * only the system settings can turn it back on.
 */
internal fun notificationAccess(
    allowed: Boolean,
    sdkInt: Int,
    rationale: Boolean,
    asked: Boolean,
): NotificationAccess = when {
    allowed -> NotificationAccess.Allowed
    sdkInt < Build.VERSION_CODES.TIRAMISU -> NotificationAccess.NeedsSettings
    rationale -> NotificationAccess.Askable
    asked -> NotificationAccess.NeedsSettings
    else -> NotificationAccess.Askable
}

private fun Context.canNotify(): Boolean = NotificationManagerCompat.from(this).areNotificationsEnabled()

private fun Activity?.notificationRationale(): Boolean =
    this != null &&
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
        shouldShowRequestPermissionRationale(Manifest.permission.POST_NOTIFICATIONS)

private fun Context.openNotificationSettings() {
    val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
        .putExtra(Settings.EXTRA_APP_PACKAGE, packageName)
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    runCatching { startActivity(intent) }
}

/** Compose is handed a wrapper, not the activity itself, so walk down to the one that can ask. */
private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
