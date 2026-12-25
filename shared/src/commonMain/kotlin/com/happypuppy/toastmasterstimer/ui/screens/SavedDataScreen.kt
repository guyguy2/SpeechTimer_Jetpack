package com.happypuppy.toastmasterstimer.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.happypuppy.toastmasterstimer.data.database.repository.Speaker
import com.happypuppy.toastmasterstimer.data.preferences.DataStoreManager
import com.happypuppy.toastmasterstimer.navigation.Screen
import com.happypuppy.toastmasterstimer.platform.LocalPlatformCapabilities
import com.happypuppy.toastmasterstimer.platform.LocalShareController
import com.happypuppy.toastmasterstimer.platform.formatDateTime
import com.happypuppy.toastmasterstimer.platform.isInitialPress
import com.happypuppy.toastmasterstimer.resources.Res
import com.happypuppy.toastmasterstimer.resources.common_cancel
import com.happypuppy.toastmasterstimer.resources.common_delete
import com.happypuppy.toastmasterstimer.resources.common_dismiss
import com.happypuppy.toastmasterstimer.resources.common_edit
import com.happypuppy.toastmasterstimer.resources.podium_24px
import com.happypuppy.toastmasterstimer.resources.saved_all_deleted_snackbar
import com.happypuppy.toastmasterstimer.resources.saved_clear_all_cd
import com.happypuppy.toastmasterstimer.resources.saved_clear_all_confirm
import com.happypuppy.toastmasterstimer.resources.saved_clear_all_message
import com.happypuppy.toastmasterstimer.resources.saved_clear_all_title
import com.happypuppy.toastmasterstimer.resources.saved_deleted_snackbar
import com.happypuppy.toastmasterstimer.resources.saved_edit_dialog_title
import com.happypuppy.toastmasterstimer.resources.saved_empty_add_cta
import com.happypuppy.toastmasterstimer.resources.saved_empty_subtitle
import com.happypuppy.toastmasterstimer.resources.saved_empty_title
import com.happypuppy.toastmasterstimer.resources.saved_error_prefix
import com.happypuppy.toastmasterstimer.resources.saved_row_delete
import com.happypuppy.toastmasterstimer.resources.saved_row_edit
import com.happypuppy.toastmasterstimer.resources.saved_row_share
import com.happypuppy.toastmasterstimer.resources.saved_share_all_cd
import com.happypuppy.toastmasterstimer.resources.saved_share_no_app
import com.happypuppy.toastmasterstimer.resources.saved_sharing_all
import com.happypuppy.toastmasterstimer.resources.saved_sharing_single
import com.happypuppy.toastmasterstimer.resources.saved_sort_date_newest
import com.happypuppy.toastmasterstimer.resources.saved_sort_date_oldest
import com.happypuppy.toastmasterstimer.resources.saved_sort_dialog_title
import com.happypuppy.toastmasterstimer.resources.saved_sort_name_asc
import com.happypuppy.toastmasterstimer.resources.saved_sort_name_desc
import com.happypuppy.toastmasterstimer.resources.saved_sort_options_cd
import com.happypuppy.toastmasterstimer.resources.saved_sort_type_asc
import com.happypuppy.toastmasterstimer.resources.saved_sort_type_desc
import com.happypuppy.toastmasterstimer.resources.saved_target_range_minutes
import com.happypuppy.toastmasterstimer.resources.saved_title
import com.happypuppy.toastmasterstimer.resources.saved_undo
import com.happypuppy.toastmasterstimer.resources.share_chooser_all
import com.happypuppy.toastmasterstimer.resources.share_chooser_single
import com.happypuppy.toastmasterstimer.resources.sort_24px
import com.happypuppy.toastmasterstimer.resources.timer_24px
import com.happypuppy.toastmasterstimer.ui.components.InputDialog
import com.happypuppy.toastmasterstimer.ui.components.SwipeToDeleteSpeakerItem
import com.happypuppy.toastmasterstimer.ui.components.speakerSpeechTypeDisplayName
import com.happypuppy.toastmasterstimer.ui.layout.ADAPTIVE_CONTENT_MAX_WIDTH
import com.happypuppy.toastmasterstimer.ui.layout.ADAPTIVE_GRID_MIN_CELL_WIDTH
import com.happypuppy.toastmasterstimer.ui.layout.rememberAdaptiveLayoutSpec
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel

enum class SortOption(val labelRes: StringResource) {
    DATE_NEWEST(Res.string.saved_sort_date_newest),
    DATE_OLDEST(Res.string.saved_sort_date_oldest),
    NAME_ASC(Res.string.saved_sort_name_asc),
    NAME_DESC(Res.string.saved_sort_name_desc),
    TYPE_ASC(Res.string.saved_sort_type_asc),
    TYPE_DESC(Res.string.saved_sort_type_desc);

    companion object {
        fun fromName(raw: String?): SortOption = entries.firstOrNull { it.name == raw } ?: DATE_NEWEST
    }
}

fun sortSpeakers(speakers: List<Speaker>, option: SortOption): List<Speaker> = when (option) {
    SortOption.DATE_NEWEST -> speakers.sortedByDescending { it.createdAt }
    SortOption.DATE_OLDEST -> speakers.sortedBy { it.createdAt }
    SortOption.NAME_ASC -> speakers.sortedBy { it.name.lowercase() }
    SortOption.NAME_DESC -> speakers.sortedByDescending { it.name.lowercase() }
    SortOption.TYPE_ASC -> speakers.sortedBy { it.speechType.lowercase() }
    SortOption.TYPE_DESC -> speakers.sortedByDescending { it.speechType.lowercase() }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SavedDataScreen(
    navController: NavHostController,
    viewModel: SpeechTimerViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val speakers = uiState.speakers
    val isLoading = uiState.isLoading
    val error = uiState.error
    val shareController = LocalShareController.current
    val capabilities = LocalPlatformCapabilities.current
    val dataStoreManager = koinInject<DataStoreManager>()
    val isVibrationEnabled by dataStoreManager.vibrateEnabledFlow.collectAsStateWithLifecycle(initialValue = true)
    val layoutSpec = rememberAdaptiveLayoutSpec()

    var showSortOptions by rememberSaveable { mutableStateOf(false) }
    var currentSortOption by rememberSaveable { mutableStateOf(SortOption.DATE_NEWEST) }
    LaunchedEffect(dataStoreManager) {
        dataStoreManager.savedSortOptionFlow.collect { stored ->
            currentSortOption = stored
        }
    }

    val sortedSpeakers = remember(speakers, currentSortOption) {
        sortSpeakers(speakers, currentSortOption)
    }

    var editingSpeakerId by rememberSaveable { mutableStateOf<Int?>(null) }
    var showConfirmDialog by rememberSaveable { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val errorSnackbarState = remember { ErrorSnackbarState() }
    var isEventSnackbarActive by remember { mutableStateOf(false) }
    var undoDismissedByEvent by remember { mutableStateOf(false) }
    var retryRestoreAttempt by remember { mutableIntStateOf(0) }

    LaunchedEffect(viewModel, snackbarHostState) {
        viewModel.events.collectLatest { event ->
            isEventSnackbarActive = true
            undoDismissedByEvent = false
            try {
                errorSnackbarState.activeToken?.let { token ->
                    errorSnackbarState.supersededToken = token
                    viewModel.clearError()
                }
                snackbarHostState.currentSnackbarData?.dismiss()
                val message = when (event) {
                    is SpeakerEvent.Deleted ->
                        getString(Res.string.saved_deleted_snackbar, event.speakerName)
                    SpeakerEvent.AllDeleted ->
                        getString(Res.string.saved_all_deleted_snackbar)
                }
                val result = snackbarHostState.showSnackbar(
                    message = message,
                    actionLabel = getString(Res.string.saved_undo),
                    duration = SnackbarDuration.Long
                )
                when (result) {
                    SnackbarResult.ActionPerformed -> {
                        if (viewModel.uiState.value.error == SpeakerError.RestoreFailed) {
                            viewModel.clearError()
                            retryRestoreAttempt++
                        }
                        viewModel.undoDelete()
                    }
                    SnackbarResult.Dismissed -> {
                        undoDismissedByEvent = true
                        viewModel.dismissUndoSnackbar()
                    }
                }
            } finally {
                isEventSnackbarActive = false
            }
        }
    }

    LaunchedEffect(
        error,
        uiState.canUndo,
        sortedSpeakers.isNotEmpty(),
        retryRestoreAttempt,
        isEventSnackbarActive,
        undoDismissedByEvent
    ) {
        if (error == null) {
            undoDismissedByEvent = false
            return@LaunchedEffect
        }
        if (sortedSpeakers.isNotEmpty() && !isEventSnackbarActive) {
            val canRetryRestore =
                error == SpeakerError.RestoreFailed &&
                    uiState.canUndo &&
                    viewModel.uiState.value.canUndo &&
                    !undoDismissedByEvent
            val token = Any()
            errorSnackbarState.activeToken = token
            var wasSuperseded = false
            val result = try {
                val resolvedError = error.message.resolve()
                snackbarHostState.showSnackbar(
                    message = getString(Res.string.saved_error_prefix, resolvedError),
                    actionLabel = if (canRetryRestore) getString(Res.string.saved_undo) else null,
                    duration = if (canRetryRestore) SnackbarDuration.Long else SnackbarDuration.Short
                )
            } finally {
                if (errorSnackbarState.activeToken === token) {
                    errorSnackbarState.activeToken = null
                }
                if (errorSnackbarState.supersededToken === token) {
                    wasSuperseded = true
                    errorSnackbarState.supersededToken = null
                }
            }
            if (canRetryRestore) {
                when (result) {
                    SnackbarResult.ActionPerformed -> {
                        viewModel.clearError()
                        retryRestoreAttempt++
                        viewModel.undoDelete()
                    }
                    SnackbarResult.Dismissed -> {
                        if (!wasSuperseded && viewModel.uiState.value.error == SpeakerError.RestoreFailed) {
                            viewModel.dismissUndoSnackbar()
                        }
                        viewModel.clearError()
                    }
                }
            } else {
                viewModel.clearError()
            }
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(Res.string.saved_title),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                actions = {
                    IconButton(onClick = { showSortOptions = true }) {
                        Icon(
                            painter = painterResource(Res.drawable.sort_24px),
                            contentDescription = stringResource(Res.string.saved_sort_options_cd)
                        )
                    }

                    IconButton(
                        onClick = {
                            if (sortedSpeakers.isNotEmpty()) {
                                val snapshot = sortedSpeakers.toList()
                                scope.launch {
                                    val labels = SpeakerShareLabels.resolve(capabilities.useAndroidShareFooter)
                                    val shareText = formatAllSpeakersShareText(snapshot, ::formatDateTime, labels)
                                    val launched = shareController.shareText(
                                        text = shareText,
                                        chooserTitle = getString(Res.string.share_chooser_all)
                                    )
                                    snackbarHostState.showSnackbar(
                                        if (launched) getString(Res.string.saved_sharing_all)
                                        else getString(Res.string.saved_share_no_app)
                                    )
                                }
                            }
                        },
                        enabled = sortedSpeakers.isNotEmpty()
                    ) {
                        Icon(
                            Icons.Filled.Share,
                            contentDescription = stringResource(Res.string.saved_share_all_cd)
                        )
                    }

                    IconButton(
                        onClick = { showConfirmDialog = true },
                        enabled = sortedSpeakers.isNotEmpty()
                    ) {
                        Icon(
                            Icons.Filled.Delete,
                            contentDescription = stringResource(Res.string.saved_clear_all_cd)
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentAlignment = Alignment.TopCenter
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center)
                )
            } else if (error != null && sortedSpeakers.isEmpty()) {
                Column(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .widthIn(max = ADAPTIVE_CONTENT_MAX_WIDTH)
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = stringResource(Res.string.saved_error_prefix, error.message.asString()),
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.error
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        if (error == SpeakerError.RestoreFailed && uiState.canUndo) {
                            Button(onClick = { viewModel.undoDelete() }) {
                                Text(stringResource(Res.string.saved_undo))
                            }
                        }
                        OutlinedButton(onClick = {
                            if (error == SpeakerError.RestoreFailed) {
                                viewModel.dismissUndoSnackbar()
                            }
                            viewModel.clearError()
                        }) {
                            Text(stringResource(Res.string.common_dismiss))
                        }
                    }
                }
            } else if (sortedSpeakers.isEmpty()) {
                EmptyStateContent(
                    onAddSpeech = {
                        navController.navigate(Screen.Main.route) {
                            popUpTo(Screen.Main.route) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    modifier = Modifier.align(Alignment.Center)
                )
            } else {
                SpeechDataList(
                    speakers = sortedSpeakers,
                    onEditClick = { speaker ->
                        editingSpeakerId = speaker.id
                    },
                    onShareClick = { speaker ->
                        scope.launch {
                            val labels = SpeakerShareLabels.resolve(capabilities.useAndroidShareFooter)
                            val shareText = formatSingleSpeakerShareText(
                                speaker = speaker,
                                formattedDate = formatDateTime(speaker.createdAt),
                                labels = labels
                            )
                            val launched = shareController.shareText(
                                text = shareText,
                                chooserTitle = getString(Res.string.share_chooser_single)
                            )
                            snackbarHostState.showSnackbar(
                                if (launched) getString(Res.string.saved_sharing_single, speaker.name)
                                else getString(Res.string.saved_share_no_app)
                            )
                        }
                    },
                    onDeleteClick = { speaker ->
                        viewModel.deleteSpeaker(speaker)
                    },
                    restoreVersions = uiState.restoreVersions,
                    useGrid = layoutSpec.useSavedDataGrid,
                    enableSwipeToDelete = layoutSpec.enableSwipeToDelete,
                    isVibrationEnabled = isVibrationEnabled
                )
            }

            val editingSpeaker = editingSpeakerId?.let { id -> speakers.firstOrNull { it.id == id } }
            if (editingSpeaker != null) {
                InputDialog(
                    onDismiss = { editingSpeakerId = null },
                    onConfirm = { newName ->
                        viewModel.updateSpeakerName(editingSpeaker, newName)
                        editingSpeakerId = null
                    },
                    title = stringResource(Res.string.saved_edit_dialog_title),
                    initialText = editingSpeaker.name
                )
            }

            if (showConfirmDialog) {
                AlertDialog(
                    onDismissRequest = { showConfirmDialog = false },
                    title = { Text(stringResource(Res.string.saved_clear_all_title)) },
                    text = { Text(stringResource(Res.string.saved_clear_all_message)) },
                    confirmButton = {
                        Button(
                            onClick = {
                                viewModel.deleteAllSpeakers()
                                showConfirmDialog = false
                            }
                        ) {
                            Text(stringResource(Res.string.saved_clear_all_confirm))
                        }
                    },
                    dismissButton = {
                        OutlinedButton(
                            onClick = { showConfirmDialog = false }
                        ) {
                            Text(stringResource(Res.string.common_cancel))
                        }
                    }
                )
            }

            if (showSortOptions) {
                AlertDialog(
                    onDismissRequest = { showSortOptions = false },
                    title = { Text(stringResource(Res.string.saved_sort_dialog_title)) },
                    text = {
                        Column(modifier = Modifier.selectableGroup()) {
                            SortOption.entries.forEach { option ->
                                val selectOption: () -> Unit = {
                                    currentSortOption = option
                                    showSortOptions = false
                                    scope.launch { dataStoreManager.setSavedSortOption(option) }
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .selectable(
                                            selected = currentSortOption == option,
                                            role = Role.RadioButton,
                                            onClick = selectOption
                                        )
                                        .padding(vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(
                                        selected = currentSortOption == option,
                                        onClick = null
                                    )
                                    Text(
                                        text = stringResource(option.labelRes),
                                        modifier = Modifier.padding(start = 8.dp)
                                    )
                                }
                            }
                        }
                    },
                    confirmButton = {},
                    dismissButton = {
                        TextButton(onClick = { showSortOptions = false }) {
                            Text(stringResource(Res.string.common_cancel))
                        }
                    }
                )
            }
        }
    }
}

const val SAVED_LIST_TAG = "saved_data_list"
const val SAVED_GRID_TAG = "saved_data_grid"

@Composable
fun SpeechDataList(
    speakers: List<Speaker>,
    onEditClick: (Speaker) -> Unit,
    onShareClick: (Speaker) -> Unit,
    onDeleteClick: (Speaker) -> Unit,
    modifier: Modifier = Modifier,
    restoreVersions: Map<Int, Int> = emptyMap(),
    useGrid: Boolean = false,
    enableSwipeToDelete: Boolean = true,
    isVibrationEnabled: Boolean = true
) {
    if (useGrid) {
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = ADAPTIVE_GRID_MIN_CELL_WIDTH),
            modifier = modifier
                .widthIn(max = ADAPTIVE_CONTENT_MAX_WIDTH)
                .fillMaxSize()
                .testTag(SAVED_GRID_TAG),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            gridItems(
                items = speakers,
                key = { speaker -> "${speaker.id}_${restoreVersions[speaker.id] ?: 0}" }
            ) { speaker ->
                SpeakerCard(
                    speaker = speaker,
                    onEditClick = { onEditClick(speaker) },
                    onShareClick = { onShareClick(speaker) },
                    onDeleteClick = { onDeleteClick(speaker) }
                )
            }
        }
    } else {
        LazyColumn(
            modifier = modifier
                .widthIn(max = ADAPTIVE_CONTENT_MAX_WIDTH)
                .fillMaxSize()
                .testTag(SAVED_LIST_TAG),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(
                items = speakers,
                key = { speaker -> "${speaker.id}_${restoreVersions[speaker.id] ?: 0}" }
            ) { speaker ->
                if (enableSwipeToDelete) {
                    SwipeToDeleteSpeakerItem(
                        speaker = speaker,
                        isVibrationEnabled = isVibrationEnabled,
                        onEditClick = { onEditClick(speaker) },
                        onShareClick = { onShareClick(speaker) },
                        onDelete = { onDeleteClick(speaker) },
                        restoreVersion = restoreVersions[speaker.id] ?: 0
                    )
                } else {
                    SpeakerCard(
                        speaker = speaker,
                        onEditClick = { onEditClick(speaker) },
                        onShareClick = { onShareClick(speaker) },
                        onDeleteClick = { onDeleteClick(speaker) }
                    )
                }
            }
        }
    }
}

@Composable
fun SpeakerCard(
    speaker: Speaker,
    onEditClick: () -> Unit,
    onShareClick: () -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val formattedDate = remember(speaker.createdAt) { formatDateTime(speaker.createdAt) }
    val targetRange = remember(speaker.minSeconds, speaker.maxSeconds) {
        formatTargetRangeMinutes(speaker.minSeconds, speaker.maxSeconds)
    }
    val phase = remember(speaker.phaseReached) { parseTimerPhase(speaker.phaseReached) }
    val displaySpeechType = speakerSpeechTypeDisplayName(speaker)

    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val editLabel = stringResource(Res.string.common_edit)
    val deleteLabel = stringResource(Res.string.common_delete)

    Card(
        modifier = modifier
            .fillMaxWidth()
            .onKeyEvent { keyEvent ->
                if (keyEvent.type == KeyEventType.KeyDown &&
                    keyEvent.isInitialPress() &&
                    (keyEvent.key == Key.Delete ||
                        keyEvent.key == Key.Backspace ||
                        keyEvent.key == Key.NumPadDelete)
                ) {
                    onDeleteClick()
                    true
                } else {
                    false
                }
            }
            .focusable(interactionSource = interactionSource)
            .semantics(mergeDescendants = true) {
                customActions = listOf(
                    CustomAccessibilityAction(editLabel) {
                        onEditClick()
                        true
                    },
                    CustomAccessibilityAction(deleteLabel) {
                        onDeleteClick()
                        true
                    }
                )
            },
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        border = if (isFocused) {
            BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
        } else {
            null
        }
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = speaker.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = speaker.duration,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = displaySpeechType,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (targetRange != null) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = stringResource(Res.string.saved_target_range_minutes, targetRange),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (phase != null) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = stringResource(phaseCue(phase).labelRes),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = formattedDate,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                IconButton(onClick = onEditClick) {
                    Icon(
                        Icons.Default.Edit,
                        contentDescription = stringResource(Res.string.saved_row_edit, speaker.name, displaySpeechType),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }

                IconButton(onClick = onShareClick) {
                    Icon(
                        Icons.Default.Share,
                        contentDescription = stringResource(Res.string.saved_row_share, speaker.name, displaySpeechType),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }

                IconButton(onClick = onDeleteClick) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = stringResource(Res.string.saved_row_delete, speaker.name, displaySpeechType),
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

@Composable
fun EmptyStateContent(
    onAddSpeech: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .widthIn(max = ADAPTIVE_CONTENT_MAX_WIDTH)
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            painter = painterResource(Res.drawable.podium_24px),
            contentDescription = null,
            modifier = Modifier.size(72.dp),
            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = stringResource(Res.string.saved_empty_title),
            style = MaterialTheme.typography.headlineSmall,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = stringResource(Res.string.saved_empty_subtitle),
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = onAddSpeech,
            modifier = Modifier.padding(horizontal = 32.dp)
        ) {
            Icon(
                painter = painterResource(Res.drawable.timer_24px),
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(stringResource(Res.string.saved_empty_add_cta))
        }
    }
}

private class ErrorSnackbarState {
    var activeToken: Any? = null
    var supersededToken: Any? = null
}
