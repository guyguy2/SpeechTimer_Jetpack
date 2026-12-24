package com.happypuppy.toastmasterstimer.platform

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.net.toUri
import androidx.core.view.WindowCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.happypuppy.toastmasterstimer.alert.AlertPlayer
import com.happypuppy.toastmasterstimer.alert.AndroidAlertPlayer
import com.happypuppy.toastmasterstimer.util.AppVersionInfo
import java.text.DateFormat
import java.util.Date
import java.util.Locale
import kotlin.time.Instant

actual class PlatformLock {
    private val monitor = Any()
    actual fun <T> withLock(block: () -> T): T = synchronized(monitor, block)
}

class AndroidAppVersionProvider(private val context: Context) : AppVersionProvider {
    override val versionName: String
        get() = AppVersionInfo.getVersionName(context)

    override val versionCode: String
        get() = AppVersionInfo.getVersionCode(context)
}

class AndroidStoreReviewOpener(private val context: Context) : StoreReviewOpener {
    override fun openStoreReview() {
        AndroidExternalLinkOpener(context).openStoreReview(onError = {})
    }
}

class AndroidExternalLinkOpener(private val context: Context) : ExternalLinkOpener {
    override fun openUrl(url: String, onError: () -> Unit) {
        val webIntent = Intent(Intent.ACTION_VIEW).apply {
            data = url.toUri()
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(webIntent)
        } catch (_: ActivityNotFoundException) {
            onError()
        }
    }

    override fun openStoreReview(onError: () -> Unit) {
        val marketIntent = Intent(Intent.ACTION_VIEW).apply {
            data = "market://details?id=${context.packageName}".toUri()
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(marketIntent)
        } catch (_: ActivityNotFoundException) {
            openUrl(
                url = "https://play.google.com/store/apps/details?id=${context.packageName}",
                onError = onError
            )
        }
    }
}

class AndroidShareController(private val context: Context) : ShareController {
    override fun shareText(text: String, chooserTitle: String): Boolean {
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            putExtra(Intent.EXTRA_TEXT, text)
            type = "text/plain"
        }
        val chooser = Intent.createChooser(sendIntent, chooserTitle).apply {
            if (context !is Activity) {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        }
        return try {
            context.startActivity(chooser)
            true
        } catch (_: ActivityNotFoundException) {
            false
        }
    }
}

@Composable
actual fun rememberPlatformServices(): PlatformServices {
    val context = LocalContext.current
    return remember(context) {
        val appContext = context.applicationContext ?: context
        PlatformServices(
            appVersion = AndroidAppVersionProvider(appContext),
            storeReview = AndroidStoreReviewOpener(appContext),
            share = AndroidShareController(context),
            capabilities = PlatformCapabilities(
                supportsDynamicColor = true,
                useAndroidShareFooter = true,
                isIos = false
            ),
            externalLink = AndroidExternalLinkOpener(appContext)
        )
    }
}

@Composable
actual fun rememberAlertPlayer(): AlertPlayer {
    val context = LocalContext.current
    return remember(context) { AndroidAlertPlayer(context) }
}

@Composable
actual fun PlatformScreenAwakeController(keepAwake: Boolean) {
    val view = LocalView.current
    DisposableEffect(view, keepAwake) {
        view.keepScreenOn = keepAwake
        onDispose {
            view.keepScreenOn = false
        }
    }
}

@Composable
actual fun PlatformSystemBarStyle(lightIcons: Boolean, restoreLightIcons: Boolean) {
    val view = LocalView.current
    if (view.isInEditMode) return
    DisposableEffect(view, lightIcons, restoreLightIcons) {
        val window = (view.context as? Activity)?.window
        if (window != null) {
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = lightIcons
            controller.isAppearanceLightNavigationBars = lightIcons
        }
        onDispose {
            val restoreWindow = (view.context as? Activity)?.window
            if (restoreWindow != null) {
                val controller = WindowCompat.getInsetsController(restoreWindow, view)
                controller.isAppearanceLightStatusBars = restoreLightIcons
                controller.isAppearanceLightNavigationBars = restoreLightIcons
            }
        }
    }
}

@Composable
actual fun PlatformBackHandler(enabled: Boolean, onBack: () -> Unit) {
    BackHandler(enabled = enabled, onBack = onBack)
}

@Composable
actual fun ObserveAppLifecycle(
    onBackgrounded: () -> Unit,
    onForegrounded: () -> Unit
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, onBackgrounded, onForegrounded) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_STOP -> onBackgrounded()
                Lifecycle.Event.ON_START -> onForegrounded()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
}

@Composable
actual fun platformDynamicColorScheme(darkTheme: Boolean): ColorScheme? {
    val context = LocalContext.current
    return if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
}

@Composable
actual fun rememberReducedMotion(): Boolean {
    val context = LocalContext.current
    return remember(context) {
        val scale = try {
            Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f
            )
        } catch (_: Throwable) {
            1f
        }
        scale == 0f
    }
}

actual fun KeyEvent.isInitialPress(): Boolean = nativeKeyEvent.repeatCount == 0

actual fun formatDateTime(instant: Instant): String {
    val dateFormat = DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT, Locale.getDefault())
    return dateFormat.format(Date(instant.toEpochMilliseconds()))
}
