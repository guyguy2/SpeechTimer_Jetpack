package com.happypuppy.toastmasterstimer.platform

import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.input.key.KeyEvent
import com.happypuppy.toastmasterstimer.alert.AlertPlayer
import kotlin.time.Instant

interface AppVersionProvider {
    val versionName: String
    val versionCode: String
    val fullVersionInfo: String
        get() = "$versionName ($versionCode)"
}

interface StoreReviewOpener {
    fun openStoreReview()
}

interface ExternalLinkOpener {
    fun openUrl(url: String, onError: () -> Unit)
    fun openStoreReview(onError: () -> Unit)
}

interface ShareController {
    fun shareText(text: String, chooserTitle: String): Boolean
}

@Immutable
data class PlatformCapabilities(
    val supportsDynamicColor: Boolean,
    val useAndroidShareFooter: Boolean = false,
    val isIos: Boolean = false
)

@Immutable
data class PlatformServices(
    val appVersion: AppVersionProvider,
    val storeReview: StoreReviewOpener,
    val share: ShareController,
    val capabilities: PlatformCapabilities,
    val externalLink: ExternalLinkOpener = NoOpExternalLinkOpener
)

object FallbackAppVersionProvider : AppVersionProvider {
    override val versionName: String = "1.0.0"
    override val versionCode: String = "1"
}

object NoOpStoreReviewOpener : StoreReviewOpener {
    override fun openStoreReview() = Unit
}

object NoOpExternalLinkOpener : ExternalLinkOpener {
    override fun openUrl(url: String, onError: () -> Unit) = Unit
    override fun openStoreReview(onError: () -> Unit) = Unit
}

object NoOpShareController : ShareController {
    override fun shareText(text: String, chooserTitle: String): Boolean = false
}

val LocalAppVersionProvider = staticCompositionLocalOf<AppVersionProvider> {
    FallbackAppVersionProvider
}

val LocalStoreReviewOpener = staticCompositionLocalOf<StoreReviewOpener> {
    NoOpStoreReviewOpener
}

val LocalExternalLinkOpener = staticCompositionLocalOf<ExternalLinkOpener> {
    NoOpExternalLinkOpener
}

val LocalShareController = staticCompositionLocalOf<ShareController> {
    NoOpShareController
}

val LocalPlatformCapabilities = staticCompositionLocalOf<PlatformCapabilities> {
    PlatformCapabilities(supportsDynamicColor = false, useAndroidShareFooter = false)
}

expect class PlatformLock() {
    fun <T> withLock(block: () -> T): T
}

@Composable
expect fun rememberPlatformServices(): PlatformServices

@Composable
expect fun rememberAlertPlayer(): AlertPlayer

@Composable
expect fun PlatformScreenAwakeController(keepAwake: Boolean)

@Composable
expect fun PlatformSystemBarStyle(lightIcons: Boolean, restoreLightIcons: Boolean = lightIcons)

@Composable
expect fun PlatformBackHandler(enabled: Boolean, onBack: () -> Unit)

@Composable
expect fun ObserveAppLifecycle(
    onBackgrounded: () -> Unit,
    onForegrounded: () -> Unit
)

@Composable
expect fun platformDynamicColorScheme(darkTheme: Boolean): ColorScheme?

@Composable
expect fun rememberReducedMotion(): Boolean

expect fun KeyEvent.isInitialPress(): Boolean

expect fun formatDateTime(instant: Instant): String
