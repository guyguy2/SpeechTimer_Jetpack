package com.happypuppy.toastmasterstimer.platform

import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.input.key.KeyEvent
import com.happypuppy.toastmasterstimer.alert.AlertPlayer
import com.happypuppy.toastmasterstimer.alert.IosAlertPlayer
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.useContents
import platform.CoreGraphics.CGRectMake
import platform.Foundation.NSBundle
import platform.Foundation.NSDate
import platform.Foundation.NSDateFormatter
import platform.Foundation.NSDateFormatterMediumStyle
import platform.Foundation.NSDateFormatterShortStyle
import platform.Foundation.NSNotificationCenter
import platform.Foundation.NSOperationQueue
import platform.Foundation.NSRecursiveLock
import platform.Foundation.NSURL
import platform.Foundation.dateWithTimeIntervalSince1970
import platform.StoreKit.SKStoreReviewController
import platform.UIKit.UIAccessibilityIsReduceMotionEnabled
import platform.UIKit.UIActivityViewController
import platform.UIKit.UIApplication
import platform.UIKit.UIApplicationDidBecomeActiveNotification
import platform.UIKit.UIApplicationDidEnterBackgroundNotification
import platform.UIKit.UIApplicationWillEnterForegroundNotification
import platform.UIKit.UIApplicationWillResignActiveNotification
import platform.UIKit.UISceneActivationStateForegroundActive
import platform.UIKit.UIViewController
import platform.UIKit.UIWindow
import platform.UIKit.UIWindowScene
import platform.UIKit.popoverPresentationController
import kotlin.time.Instant

actual class PlatformLock {
    private val lock = NSRecursiveLock()
    actual fun <T> withLock(block: () -> T): T {
        lock.lock()
        return try {
            block()
        } finally {
            lock.unlock()
        }
    }
}

class IosAppVersionProvider : AppVersionProvider {
    override val versionName: String
        get() = (NSBundle.mainBundle.infoDictionary?.get("CFBundleShortVersionString") as? String)
            ?.takeIf { it.isNotBlank() }
            ?: "1.0.0"

    override val versionCode: String
        get() = (NSBundle.mainBundle.infoDictionary?.get("CFBundleVersion") as? String)
            ?.takeIf { it.isNotBlank() }
            ?: "1"
}

private const val APPLE_APP_ID = ""

class IosStoreReviewOpener : StoreReviewOpener {
    override fun openStoreReview() {
        IosExternalLinkOpener().openStoreReview(onError = {})
    }
}

class IosExternalLinkOpener : ExternalLinkOpener {
    override fun openUrl(url: String, onError: () -> Unit) {
        val nsUrl = NSURL.URLWithString(url)
        if (nsUrl == null) {
            onError()
            return
        }
        UIApplication.sharedApplication.openURL(
            url = nsUrl,
            options = emptyMap<Any?, Any?>(),
            completionHandler = { opened ->
                if (!opened) onError()
            }
        )
    }

    override fun openStoreReview(onError: () -> Unit) {
        if (APPLE_APP_ID.isNotBlank()) {
            openUrl("https://apps.apple.com/app/id$APPLE_APP_ID?action=write-review", onError)
            return
        }
        val activeScene = activeWindowScene()
        if (activeScene != null) {
            SKStoreReviewController.requestReviewInScene(activeScene)
        } else {
            onError()
        }
    }
}

@OptIn(ExperimentalForeignApi::class)
class IosShareController : ShareController {
    override fun shareText(text: String, chooserTitle: String): Boolean {
        val presenter = topViewController() ?: return false
        val activityController = UIActivityViewController(
            activityItems = listOf(text),
            applicationActivities = null
        )
        // Configure popover anchor for iPad so UIActivityViewController never throws.
        activityController.popoverPresentationController?.let { popover ->
            popover.sourceView = presenter.view
            val bounds = presenter.view.bounds
            val anchorRect = bounds.useContents {
                CGRectMake(size.width / 2.0, size.height / 2.0, 0.0, 0.0)
            }
            popover.sourceRect = anchorRect
            popover.permittedArrowDirections = 0u
        }
        presenter.presentViewController(activityController, animated = true, completion = null)
        return true
    }
}

private fun activeWindowScene(): UIWindowScene? =
    UIApplication.sharedApplication.connectedScenes
        .filterIsInstance<UIWindowScene>()
        .firstOrNull { it.activationState == UISceneActivationStateForegroundActive }
        ?: UIApplication.sharedApplication.connectedScenes
            .filterIsInstance<UIWindowScene>()
            .firstOrNull()

private fun topViewController(): UIViewController? {
    val window = activeWindowScene()?.windows
        ?.filterIsInstance<UIWindow>()
        ?.firstOrNull { it.isKeyWindow() }
        ?: activeWindowScene()?.windows?.filterIsInstance<UIWindow>()?.firstOrNull()
    var current = window?.rootViewController
    while (current?.presentedViewController != null) {
        current = current.presentedViewController
    }
    return current
}

@Composable
actual fun rememberPlatformServices(): PlatformServices = remember {
    PlatformServices(
        appVersion = IosAppVersionProvider(),
        storeReview = IosStoreReviewOpener(),
        share = IosShareController(),
        capabilities = PlatformCapabilities(
            supportsDynamicColor = false,
            useAndroidShareFooter = false,
            isIos = true
        ),
        externalLink = IosExternalLinkOpener()
    )
}

@Composable
actual fun rememberAlertPlayer(): AlertPlayer = remember { IosAlertPlayer() }

@Composable
actual fun PlatformScreenAwakeController(keepAwake: Boolean) {
    DisposableEffect(keepAwake) {
        val app = UIApplication.sharedApplication
        app.idleTimerDisabled = keepAwake
        val center = NSNotificationCenter.defaultCenter
        val queue = NSOperationQueue.mainQueue
        val resignObserver = center.addObserverForName(
            name = UIApplicationWillResignActiveNotification,
            `object` = null,
            queue = queue,
            usingBlock = { _ -> app.idleTimerDisabled = false }
        )
        val bgObserver = center.addObserverForName(
            name = UIApplicationDidEnterBackgroundNotification,
            `object` = null,
            queue = queue,
            usingBlock = { _ -> app.idleTimerDisabled = false }
        )
        val activeObserver = center.addObserverForName(
            name = UIApplicationDidBecomeActiveNotification,
            `object` = null,
            queue = queue,
            usingBlock = { _ -> app.idleTimerDisabled = keepAwake }
        )
        onDispose {
            center.removeObserver(resignObserver)
            center.removeObserver(bgObserver)
            center.removeObserver(activeObserver)
            app.idleTimerDisabled = false
        }
    }
}

@Composable
actual fun PlatformSystemBarStyle(lightIcons: Boolean, restoreLightIcons: Boolean) {
    // Managed by UIKit/ComposeUIViewController status bar appearance on iOS.
}

@Composable
actual fun PlatformBackHandler(enabled: Boolean, onBack: () -> Unit) {
    // Hardware back button is Android-specific; iOS uses TopAppBar Back button and Escape key.
}

@Composable
actual fun ObserveAppLifecycle(
    onBackgrounded: () -> Unit,
    onForegrounded: () -> Unit
) {
    DisposableEffect(onBackgrounded, onForegrounded) {
        val center = NSNotificationCenter.defaultCenter
        val queue = NSOperationQueue.mainQueue
        val bgObservers = listOf(
            UIApplicationWillResignActiveNotification,
            UIApplicationDidEnterBackgroundNotification
        ).map { name ->
            center.addObserverForName(
                name = name,
                `object` = null,
                queue = queue,
                usingBlock = { _ -> onBackgrounded() }
            )
        }
        val fgObservers = listOf(
            UIApplicationWillEnterForegroundNotification,
            UIApplicationDidBecomeActiveNotification
        ).map { name ->
            center.addObserverForName(
                name = name,
                `object` = null,
                queue = queue,
                usingBlock = { _ -> onForegrounded() }
            )
        }
        onDispose {
            (bgObservers + fgObservers).forEach { observer ->
                center.removeObserver(observer)
            }
        }
    }
}

@Composable
actual fun platformDynamicColorScheme(darkTheme: Boolean): ColorScheme? = null

@Composable
actual fun rememberReducedMotion(): Boolean = remember {
    UIAccessibilityIsReduceMotionEnabled()
}

actual fun KeyEvent.isInitialPress(): Boolean = true

actual fun formatDateTime(instant: Instant): String {
    val formatter = NSDateFormatter().apply {
        dateStyle = NSDateFormatterMediumStyle
        timeStyle = NSDateFormatterShortStyle
    }
    val date = NSDate.dateWithTimeIntervalSince1970(instant.toEpochMilliseconds() / 1000.0)
    return formatter.stringFromDate(date)
}
