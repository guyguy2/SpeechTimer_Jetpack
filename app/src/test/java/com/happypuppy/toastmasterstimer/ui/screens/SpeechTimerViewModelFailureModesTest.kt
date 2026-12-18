package com.happypuppy.toastmasterstimer.ui.screens

import com.happypuppy.toastmasterstimer.MainDispatcherRule
import com.happypuppy.toastmasterstimer.data.database.FakeSpeakerDao
import com.happypuppy.toastmasterstimer.data.database.repository.Speaker
import com.happypuppy.toastmasterstimer.data.database.repository.SpeakerDao
import com.happypuppy.toastmasterstimer.data.database.repository.SpeakerRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import kotlin.time.Instant

/**
 * Failure-mode and fallback behaviour of [SpeechTimerViewModel] that the main test does not
 * cover: null error messages, cancellation, retry after failure, and stored field fidelity.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class SpeechTimerViewModelFailureModesTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private fun viewModel(dao: FakeSpeakerDao) = SpeechTimerViewModel(SpeakerRepository(dao))

    private fun speaker(id: Int, name: String) = Speaker(
        id = id,
        name = name,
        speechType = "SPEECH",
        duration = "05:30",
        createdAt = Instant.fromEpochMilliseconds(id * 1_000L)
    )

    @Test
    fun queryFailureWithoutMessage_surfacesTypedLoadError() = runTest {
        val dao = FakeSpeakerDao().apply { queryError = RuntimeException() }

        val state = viewModel(dao).uiState.value

        assertEquals(SpeakerError.LoadFailed, state.error)
        assertTrue(state.speakers.isEmpty())
    }

    @Test
    fun insertFailureWithoutMessage_surfacesTypedSaveError() = runTest {
        val dao = FakeSpeakerDao().apply { insertError = RuntimeException() }
        val vm = viewModel(dao)

        vm.saveSpeaker("Dana", "SPEECH", "05:30")

        assertEquals(SpeakerError.SaveFailed, vm.uiState.value.error)
        assertTrue(dao.current.isEmpty())
    }

    @Test
    fun restoreFailure_surfacesTypedRestoreErrorWithoutLeakingExceptionMessage() = runTest {
        val dao = FakeSpeakerDao().apply { insertError = java.io.IOException("raw sqlite detail") }
        val vm = viewModel(dao)

        vm.restoreSpeaker(speaker(1, "Ann"))

        assertEquals(SpeakerError.RestoreFailed, vm.uiState.value.error)
    }

    @Test
    fun cancellationDuringWrite_isNotSurfacedAsAnErrorOrEvent() = runTest {
        val dao = FakeSpeakerDao(listOf(speaker(1, "Ann")))
        dao.deleteError = CancellationException("scope cancelled")
        val vm = viewModel(dao)
        val events = mutableListOf<SpeakerEvent>()
        val job = launch(UnconfinedTestDispatcher(testScheduler)) {
            vm.events.collect { events.add(it) }
        }

        vm.deleteSpeaker(vm.uiState.value.speakers.single())

        assertNull(vm.uiState.value.error)
        assertTrue(events.isEmpty())
        assertEquals(1, dao.current.size)
        job.cancel()
    }

    @Test
    fun successfulRetryAfterFailedInsert_clearsTheErrorViaTheListEmission() = runTest {
        val dao = FakeSpeakerDao().apply { insertError = java.io.IOException("disk full") }
        val vm = viewModel(dao)

        vm.saveSpeaker("Eli", "SPEECH", "05:30")
        assertEquals(SpeakerError.SaveFailed, vm.uiState.value.error)

        vm.saveSpeaker("Eli", "SPEECH", "05:30")

        assertEquals(listOf("Eli"), vm.uiState.value.speakers.map { it.name })
        // Characterization: the next successful list emission supersedes the earlier error.
        assertNull(vm.uiState.value.error)
    }

    @Test
    fun saveSpeaker_storesTypeAndDurationVerbatimWithFreshTimestamp() = runTest {
        val dao = FakeSpeakerDao()
        val vm = viewModel(dao)
        val before = System.currentTimeMillis()

        vm.saveSpeaker("  Fay  ", "ICE BREAKER", "04:59")

        val saved = dao.current.single()
        assertEquals("Fay", saved.name)
        assertEquals("ICE BREAKER", saved.speechType)
        assertEquals("04:59", saved.duration)
        assertNotNull(saved.createdAt)
        assertTrue(saved.createdAt.toEpochMilliseconds() >= before)
        assertTrue(saved.id > 0)
    }

    @Test
    fun whitespaceOnlyName_neverReachesTheDao() = runTest {
        val dao = FakeSpeakerDao()
        val vm = viewModel(dao)

        vm.saveSpeaker("   \t ", "SPEECH", "05:30")

        assertTrue(dao.current.isEmpty())
        assertNull(vm.uiState.value.error)
    }

    @Test
    fun deleteAll_thenSave_listRecoversWithoutStaleRows() = runTest {
        val dao = FakeSpeakerDao(listOf(speaker(1, "Ann"), speaker(2, "Bob")))
        val vm = viewModel(dao)

        vm.deleteAllSpeakers()
        assertTrue(vm.uiState.value.speakers.isEmpty())

        vm.saveSpeaker("Cy", "SPEECH", "05:30")
        assertEquals(listOf("Cy"), vm.uiState.value.speakers.map { it.name })
    }

    @Test
    fun clearError_whenNoErrorIsHarmless() = runTest {
        val vm = viewModel(FakeSpeakerDao())

        vm.clearError()
        vm.clearError()

        assertNull(vm.uiState.value.error)
    }

    @Test
    fun undoDelete_failedSingleRestoreRetainsEntryAndSucceedsOnRetry() = runTest {
        val ann = speaker(1, "Ann")
        val dao = FakeSpeakerDao(listOf(ann))
        val vm = viewModel(dao)

        vm.deleteSpeaker(ann)
        assertTrue(vm.uiState.value.speakers.isEmpty())
        assertTrue(vm.uiState.value.canUndo)

        dao.insertError = java.io.IOException("disk locked")
        vm.undoDelete()

        assertEquals(SpeakerError.RestoreFailed, vm.uiState.value.error)
        assertTrue(vm.uiState.value.canUndo)
        assertTrue(vm.uiState.value.speakers.isEmpty())

        vm.undoDelete()

        assertNull(vm.uiState.value.error)
        assertFalse(vm.uiState.value.canUndo)
        assertEquals(listOf("Ann"), vm.uiState.value.speakers.map { it.name })
        assertEquals(1, vm.uiState.value.restoreVersions[ann.id])
    }

    @Test
    fun undoDelete_failedBulkRestoreRetainsBulkEntryAndSucceedsOnRetry() = runTest {
        val ann = speaker(1, "Ann")
        val bob = speaker(2, "Bob")
        val dao = FakeSpeakerDao(listOf(ann, bob))
        val vm = viewModel(dao)

        vm.deleteAllSpeakers()
        assertTrue(vm.uiState.value.canUndo)

        dao.insertError = java.io.IOException("disk locked")
        vm.undoDelete()

        assertEquals(SpeakerError.RestoreFailed, vm.uiState.value.error)
        assertTrue(vm.uiState.value.canUndo)

        vm.undoDelete()

        assertNull(vm.uiState.value.error)
        assertFalse(vm.uiState.value.canUndo)
        assertEquals(setOf("Ann", "Bob"), vm.uiState.value.speakers.map { it.name }.toSet())
    }

    @Test
    fun deleteAllSpeakers_whenEmpty_isNoOp() = runTest {
        val dao = FakeSpeakerDao()
        val vm = viewModel(dao)
        val events = mutableListOf<SpeakerEvent>()
        val job = launch(UnconfinedTestDispatcher(testScheduler)) {
            vm.events.collect { events.add(it) }
        }

        vm.deleteAllSpeakers()

        assertFalse(vm.uiState.value.canUndo)
        assertTrue(events.isEmpty())
        assertNull(vm.uiState.value.error)
        job.cancel()
    }

    @Test
    fun deleteSpeaker_failureIncrementsRestoreVersionsAndAllowsSubsequentRetry() = runTest {
        val ann = speaker(1, "Ann")
        val dao = FakeSpeakerDao(listOf(ann)).apply {
            deleteError = java.io.IOException("locked")
        }
        val vm = viewModel(dao)

        vm.deleteSpeaker(ann)

        assertEquals(SpeakerError.DeleteFailed, vm.uiState.value.error)
        assertEquals(1, vm.uiState.value.restoreVersions[ann.id])
        assertFalse(vm.uiState.value.canUndo)
        assertEquals(listOf("Ann"), vm.uiState.value.speakers.map { it.name })

        vm.deleteSpeaker(ann)

        assertNull(vm.uiState.value.error)
        assertTrue(vm.uiState.value.canUndo)
        assertTrue(vm.uiState.value.speakers.isEmpty())
    }

    @Test
    fun undoDelete_whenDismissUndoSnackbarRacesDuringRestore_doesNotThrowAndRestoresRow() = runTest {
        val ann = speaker(1, "Ann")
        val bob = speaker(2, "Bob")
        val backingDao = FakeSpeakerDao(listOf(ann, bob))
        val insertGate = CompletableDeferred<Unit>()
        val suspendingDao = object : SpeakerDao by backingDao {
            override suspend fun insertSpeaker(speaker: Speaker) {
                insertGate.await()
                backingDao.insertSpeaker(speaker)
            }
        }
        val vm = SpeechTimerViewModel(SpeakerRepository(suspendingDao))
        val events = mutableListOf<SpeakerEvent>()
        val job = launch(UnconfinedTestDispatcher(testScheduler)) {
            vm.events.collect { events.add(it) }
        }

        vm.deleteSpeaker(ann)
        vm.deleteSpeaker(bob)
        assertEquals(2, events.size)

        vm.undoDelete()
        // Simulate snackbar dismissal racing while insertSpeaker(bob) is suspended
        vm.dismissUndoSnackbar()
        insertGate.complete(Unit)
        advanceUntilIdle()

        assertNull(vm.uiState.value.error)
        assertFalse(vm.uiState.value.canUndo)
        assertEquals(listOf("Bob"), vm.uiState.value.speakers.map { it.name })
        assertEquals(1, vm.uiState.value.restoreVersions[bob.id])
        assertEquals(2, events.size)
        job.cancel()
    }

    @Test
    fun deleteSpeakerSuspended_thenDeleteAllSpeakers_thenDeleteSpeakerFails_preservesDataInBulkUndo() = runTest {
        val ann = speaker(1, "Ann")
        val bob = speaker(2, "Bob")
        val backingDao = FakeSpeakerDao(listOf(ann, bob))
        val deleteGate = CompletableDeferred<Unit>()
        val suspendingDao = object : SpeakerDao by backingDao {
            override suspend fun deleteSpeaker(speaker: Speaker) {
                deleteGate.await()
                backingDao.deleteSpeaker(speaker)
            }
        }
        val vm = SpeechTimerViewModel(SpeakerRepository(suspendingDao))

        vm.deleteSpeaker(ann)
        vm.deleteAllSpeakers()

        deleteGate.completeExceptionally(java.io.IOException("disk locked"))
        advanceUntilIdle()

        assertTrue(backingDao.current.isEmpty())
        assertTrue(vm.uiState.value.speakers.isEmpty())
        assertTrue(vm.uiState.value.canUndo)
        assertNull(vm.uiState.value.error)

        vm.undoDelete()
        advanceUntilIdle()

        assertEquals(setOf("Ann", "Bob"), backingDao.current.map { it.name }.toSet())
        assertEquals(setOf("Ann", "Bob"), vm.uiState.value.speakers.map { it.name }.toSet())
        assertFalse(vm.uiState.value.canUndo)
        assertNull(vm.uiState.value.error)
    }

    @Test
    fun deleteSpeakerSuspended_thenUndoDeleteBeforeDeleteFinishes_doesNotEmitStaleDeletedEvent() = runTest {
        val ann = speaker(1, "Ann")
        val backingDao = FakeSpeakerDao(listOf(ann))
        val deleteGate = CompletableDeferred<Unit>()
        val suspendingDao = object : SpeakerDao by backingDao {
            override suspend fun deleteSpeaker(speaker: Speaker) {
                deleteGate.await()
                backingDao.deleteSpeaker(speaker)
            }
        }
        val vm = SpeechTimerViewModel(SpeakerRepository(suspendingDao))
        val events = mutableListOf<SpeakerEvent>()
        val job = launch(UnconfinedTestDispatcher(testScheduler)) {
            vm.events.collect { events.add(it) }
        }

        vm.deleteSpeaker(ann)
        vm.undoDelete()

        deleteGate.complete(Unit)
        advanceUntilIdle()

        assertEquals(listOf("Ann"), vm.uiState.value.speakers.map { it.name })
        assertFalse(vm.uiState.value.canUndo)
        assertNull(vm.uiState.value.error)
        assertTrue(events.isEmpty())
        job.cancel()
    }

    @Test
    fun undoDeleteSuspended_thenDeleteAnotherSpeaker_thenRestoreFails_preservesRestoreFailedError() = runTest {
        val ann = speaker(1, "Ann")
        val bob = speaker(2, "Bob")
        val carl = speaker(3, "Carl")
        val backingDao = FakeSpeakerDao(listOf(ann, bob, carl))
        var insertGate: CompletableDeferred<Unit>? = CompletableDeferred()
        val suspendingDao = object : SpeakerDao by backingDao {
            override suspend fun insertSpeaker(speaker: Speaker) {
                insertGate?.await()
                backingDao.insertSpeaker(speaker)
            }
        }
        val vm = SpeechTimerViewModel(SpeakerRepository(suspendingDao))
        val events = mutableListOf<SpeakerEvent>()
        val job = launch(UnconfinedTestDispatcher(testScheduler)) {
            vm.events.collect { events.add(it) }
        }

        vm.deleteSpeaker(bob)
        assertEquals(listOf(SpeakerEvent.Deleted(bob)), events)

        vm.undoDelete()
        vm.deleteSpeaker(carl)

        insertGate?.completeExceptionally(java.io.IOException("disk locked"))
        advanceUntilIdle()

        assertEquals(listOf("Ann"), backingDao.current.map { it.name })
        assertEquals(listOf("Ann"), vm.uiState.value.speakers.map { it.name })
        assertTrue(vm.uiState.value.canUndo)
        assertEquals(SpeakerError.RestoreFailed, vm.uiState.value.error)
        assertEquals(
            listOf(SpeakerEvent.Deleted(bob), SpeakerEvent.Deleted(carl)),
            events
        )

        // Verify both Carl and Bob remain cleanly recoverable via subsequent undo retries.
        insertGate = null
        vm.undoDelete()
        advanceUntilIdle()
        assertTrue(vm.uiState.value.canUndo)
        assertEquals(setOf("Ann", "Carl"), vm.uiState.value.speakers.map { it.name }.toSet())
        assertEquals(SpeakerEvent.Deleted(bob), events.last())

        vm.undoDelete()
        advanceUntilIdle()
        assertFalse(vm.uiState.value.canUndo)
        assertNull(vm.uiState.value.error)
        assertEquals(setOf("Ann", "Bob", "Carl"), vm.uiState.value.speakers.map { it.name }.toSet())
        job.cancel()
    }
}
