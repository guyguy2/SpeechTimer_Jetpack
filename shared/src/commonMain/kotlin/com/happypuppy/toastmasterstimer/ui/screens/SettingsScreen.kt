package com.happypuppy.toastmasterstimer.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Vibration
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.happypuppy.toastmasterstimer.alert.AlertVibration
import com.happypuppy.toastmasterstimer.data.preferences.AppTheme
import com.happypuppy.toastmasterstimer.data.preferences.DataStoreManager
import com.happypuppy.toastmasterstimer.navigation.Screen
import com.happypuppy.toastmasterstimer.platform.LocalAppVersionProvider
import com.happypuppy.toastmasterstimer.platform.LocalPlatformCapabilities
import com.happypuppy.toastmasterstimer.platform.LocalStoreReviewOpener
import com.happypuppy.toastmasterstimer.platform.rememberAlertPlayer
import com.happypuppy.toastmasterstimer.resources.Res
import com.happypuppy.toastmasterstimer.resources.about_rate_app
import com.happypuppy.toastmasterstimer.resources.about_rate_app_ios
import com.happypuppy.toastmasterstimer.resources.about_version_format
import com.happypuppy.toastmasterstimer.resources.common_back
import com.happypuppy.toastmasterstimer.resources.dark_mode_24px
import com.happypuppy.toastmasterstimer.resources.happy_puppy_logo_badge
import com.happypuppy.toastmasterstimer.resources.light_mode_24px
import com.happypuppy.toastmasterstimer.resources.settings_about_title
import com.happypuppy.toastmasterstimer.resources.settings_dynamic_color
import com.happypuppy.toastmasterstimer.resources.settings_dynamic_color_description
import com.happypuppy.toastmasterstimer.resources.settings_foreground_only_note
import com.happypuppy.toastmasterstimer.resources.settings_keep_screen_on
import com.happypuppy.toastmasterstimer.resources.settings_keep_screen_on_description
import com.happypuppy.toastmasterstimer.resources.settings_sound
import com.happypuppy.toastmasterstimer.resources.settings_sound_description
import com.happypuppy.toastmasterstimer.resources.settings_stop_sound
import com.happypuppy.toastmasterstimer.resources.settings_studio_brand
import com.happypuppy.toastmasterstimer.resources.settings_test_sound
import com.happypuppy.toastmasterstimer.resources.settings_test_vibration
import com.happypuppy.toastmasterstimer.resources.settings_theme
import com.happypuppy.toastmasterstimer.resources.settings_theme_dark
import com.happypuppy.toastmasterstimer.resources.settings_theme_light
import com.happypuppy.toastmasterstimer.resources.settings_theme_system
import com.happypuppy.toastmasterstimer.resources.settings_title
import com.happypuppy.toastmasterstimer.resources.settings_vibration
import com.happypuppy.toastmasterstimer.resources.settings_vibration_description
import com.happypuppy.toastmasterstimer.resources.smartphone_24px
import com.happypuppy.toastmasterstimer.resources.stop_24px
import com.happypuppy.toastmasterstimer.ui.components.ExpressiveTonalToggleAction
import com.happypuppy.toastmasterstimer.ui.layout.ADAPTIVE_CONTENT_MAX_WIDTH
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject

@Composable
fun SettingsScreen(navController: NavHostController) {
    val dataStoreManager = koinInject<DataStoreManager>()
    val capabilities = LocalPlatformCapabilities.current
    val storeReviewOpener = LocalStoreReviewOpener.current
    val scope = rememberCoroutineScope()

    val alertPlayer = rememberAlertPlayer()
    DisposableEffect(alertPlayer) {
        onDispose { alertPlayer.stopSound() }
    }

    val currentTheme by dataStoreManager.themeFlow.collectAsStateWithLifecycle(
        initialValue = AppTheme.SYSTEM_DEFAULT
    )
    val dynamicColorEnabled by dataStoreManager.dynamicColorEnabledFlow.collectAsStateWithLifecycle(
        initialValue = false
    )
    val keepScreenOnEnabled by dataStoreManager.keepScreenOnEnabledFlow.collectAsStateWithLifecycle(
        initialValue = true
    )
    val vibrationEnabled by dataStoreManager.vibrateEnabledFlow.collectAsStateWithLifecycle(
        initialValue = true
    )
    val soundEnabled by dataStoreManager.soundEnabledFlow.collectAsStateWithLifecycle(
        initialValue = false
    )
    val isSoundPlaying by alertPlayer.isSoundPlaying.collectAsStateWithLifecycle()

    SettingsScreenContent(
        currentTheme = currentTheme,
        dynamicColorEnabled = dynamicColorEnabled,
        supportsDynamicColor = capabilities.supportsDynamicColor,
        keepScreenOnEnabled = keepScreenOnEnabled,
        vibrationEnabled = vibrationEnabled,
        soundEnabled = soundEnabled,
        isSoundPlaying = isSoundPlaying,
        onNavigateBack = { navController.navigateUp() },
        onThemeSelect = { theme ->
            scope.launch { dataStoreManager.setTheme(theme) }
        },
        onDynamicColorChange = { enabled ->
            scope.launch { dataStoreManager.setDynamicColorEnabled(enabled) }
        },
        onKeepScreenOnChange = { enabled ->
            scope.launch { dataStoreManager.setKeepScreenOnEnabled(enabled) }
        },
        onVibrationChange = { enabled ->
            scope.launch {
                dataStoreManager.setVibrateEnabled(enabled)
                if (enabled) {
                    alertPlayer.vibrate(AlertVibration.PREVIEW)
                }
            }
        },
        onSoundChange = { enabled ->
            scope.launch {
                dataStoreManager.setSoundEnabled(enabled)
                if (enabled) {
                    alertPlayer.playSound()
                } else {
                    alertPlayer.stopSound()
                }
            }
        },
        onTestVibration = { alertPlayer.vibrate(AlertVibration.PREVIEW) },
        onTestSound = { alertPlayer.playSound() },
        onStopSound = { alertPlayer.stopSound() },
        onRateApp = { storeReviewOpener.openStoreReview() },
        onOpenAbout = { navController.navigate(Screen.About.route) }
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SettingsScreenContent(
    currentTheme: AppTheme,
    dynamicColorEnabled: Boolean,
    keepScreenOnEnabled: Boolean,
    vibrationEnabled: Boolean,
    soundEnabled: Boolean,
    isSoundPlaying: Boolean,
    onNavigateBack: () -> Unit,
    onThemeSelect: (AppTheme) -> Unit,
    onDynamicColorChange: (Boolean) -> Unit,
    onKeepScreenOnChange: (Boolean) -> Unit,
    onVibrationChange: (Boolean) -> Unit,
    onSoundChange: (Boolean) -> Unit,
    onTestVibration: () -> Unit,
    onTestSound: () -> Unit,
    onStopSound: () -> Unit,
    onRateApp: () -> Unit,
    onOpenAbout: () -> Unit,
    modifier: Modifier = Modifier,
    supportsDynamicColor: Boolean = true
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(Res.string.settings_title),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(Res.string.common_back)
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = ADAPTIVE_CONTENT_MAX_WIDTH)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                ThemeSelector(
                    currentTheme = currentTheme,
                    onThemeSelect = onThemeSelect
                )

                if (supportsDynamicColor) {
                    SettingSwitch(
                        title = stringResource(Res.string.settings_dynamic_color),
                        description = stringResource(Res.string.settings_dynamic_color_description),
                        checked = dynamicColorEnabled,
                        icon = Icons.Outlined.Palette,
                        onCheckedChange = onDynamicColorChange
                    )
                }

                SettingSwitch(
                    title = stringResource(Res.string.settings_keep_screen_on),
                    description = stringResource(Res.string.settings_keep_screen_on_description),
                    checked = keepScreenOnEnabled,
                    icon = Icons.Outlined.Lightbulb,
                    iconTint = if (keepScreenOnEnabled) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    onCheckedChange = onKeepScreenOnChange
                )

                HorizontalDivider()

                SettingSwitch(
                    title = stringResource(Res.string.settings_vibration),
                    description = stringResource(Res.string.settings_vibration_description),
                    checked = vibrationEnabled,
                    icon = Icons.Outlined.Vibration,
                    iconTint = if (vibrationEnabled) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    onCheckedChange = onVibrationChange
                )

                SettingSwitch(
                    title = stringResource(Res.string.settings_sound),
                    description = stringResource(Res.string.settings_sound_description),
                    checked = soundEnabled,
                    icon = if (soundEnabled) {
                        Icons.AutoMirrored.Rounded.VolumeUp
                    } else {
                        Icons.AutoMirrored.Rounded.VolumeOff
                    },
                    iconTint = if (soundEnabled) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    onCheckedChange = onSoundChange
                )

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onTestVibration,
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Vibration,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(stringResource(Res.string.settings_test_vibration))
                    }

                    ExpressiveTonalToggleAction(
                        checked = isSoundPlaying,
                        onCheckedChange = { shouldPlay ->
                            if (shouldPlay) onTestSound() else onStopSound()
                        }
                    ) {
                        if (isSoundPlaying) {
                            Icon(
                                painter = painterResource(Res.drawable.stop_24px),
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(stringResource(Res.string.settings_stop_sound))
                        } else {
                            Icon(
                                imageVector = Icons.Filled.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(stringResource(Res.string.settings_test_sound))
                        }
                    }
                }

                Text(
                    text = stringResource(Res.string.settings_foreground_only_note),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                HorizontalDivider()

                RateAppSetting(onClick = onRateApp)

                AboutSetting(onClick = onOpenAbout)

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp, bottom = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Image(
                        painter = painterResource(Res.drawable.happy_puppy_logo_badge),
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(68.dp)
                    )
                    Text(
                        text = stringResource(Res.string.settings_studio_brand),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
fun ThemeSelector(
    currentTheme: AppTheme,
    onThemeSelect: (AppTheme) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .selectableGroup()
    ) {
        Text(
            text = stringResource(Res.string.settings_theme),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        ThemeOption(
            title = stringResource(Res.string.settings_theme_system),
            icon = painterResource(Res.drawable.smartphone_24px),
            selected = currentTheme == AppTheme.SYSTEM_DEFAULT,
            onClick = { onThemeSelect(AppTheme.SYSTEM_DEFAULT) }
        )

        ThemeOption(
            title = stringResource(Res.string.settings_theme_light),
            icon = painterResource(Res.drawable.light_mode_24px),
            selected = currentTheme == AppTheme.LIGHT,
            onClick = { onThemeSelect(AppTheme.LIGHT) }
        )

        ThemeOption(
            title = stringResource(Res.string.settings_theme_dark),
            icon = painterResource(Res.drawable.dark_mode_24px),
            selected = currentTheme == AppTheme.DARK,
            onClick = { onThemeSelect(AppTheme.DARK) }
        )
    }
}

@Composable
fun ThemeOption(
    title: String,
    icon: Painter,
    selected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .selectable(
                selected = selected,
                role = Role.RadioButton,
                onClick = onClick
            )
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(
            selected = selected,
            onClick = null,
            modifier = Modifier.padding(horizontal = 8.dp)
        )
        Icon(
            painter = icon,
            contentDescription = null,
            modifier = Modifier
                .padding(horizontal = 8.dp)
                .size(24.dp)
        )
        Text(title, modifier = Modifier.weight(1f))
    }
}

@Composable
fun SettingSwitch(
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    icon: ImageVector? = null,
    iconTint: Color = MaterialTheme.colorScheme.primary
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .toggleable(
                value = checked,
                role = Role.Switch,
                onValueChange = onCheckedChange
            )
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier
                    .padding(end = 16.dp)
                    .size(24.dp)
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Switch(
            checked = checked,
            onCheckedChange = null,
            thumbContent = if (checked) {
                {
                    Icon(
                        imageVector = Icons.Filled.Check,
                        contentDescription = null,
                        modifier = Modifier.size(SwitchDefaults.IconSize)
                    )
                }
            } else {
                null
            }
        )
    }
}

@Composable
fun RateAppSetting(onClick: () -> Unit) {
    val isIos = LocalPlatformCapabilities.current.isIos

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 56.dp)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Default.Star,
            contentDescription = null,
            modifier = Modifier
                .padding(end = 16.dp)
                .size(24.dp),
            tint = MaterialTheme.colorScheme.primary
        )
        Text(
            text = stringResource(
                if (isIos) Res.string.about_rate_app_ios else Res.string.about_rate_app
            ),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.weight(1f)
        )
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
fun AboutSetting(onClick: () -> Unit) {
    val versionInfo = LocalAppVersionProvider.current.fullVersionInfo

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 56.dp)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Default.Info,
            contentDescription = null,
            modifier = Modifier
                .padding(end = 16.dp)
                .size(24.dp),
            tint = MaterialTheme.colorScheme.primary
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(Res.string.settings_about_title),
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = stringResource(Res.string.about_version_format, versionInfo),
                style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp)
        )
    }
}
