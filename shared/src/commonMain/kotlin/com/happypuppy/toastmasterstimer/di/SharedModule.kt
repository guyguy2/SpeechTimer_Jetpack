package com.happypuppy.toastmasterstimer.di

import com.happypuppy.toastmasterstimer.data.database.repository.AppDatabase
import com.happypuppy.toastmasterstimer.data.database.repository.SpeakerRepository
import com.happypuppy.toastmasterstimer.data.preferences.DataStoreManager
import com.happypuppy.toastmasterstimer.ui.screens.SpeechTimerViewModel
import com.happypuppy.toastmasterstimer.ui.screens.TimerViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

/**
 * Shared Koin bindings common to Android and iOS.
 * Platform modules provide [AppDatabase] and `DataStore<Preferences>`.
 */
val sharedModule = module {
    single { get<AppDatabase>().speakerDao() }
    single { SpeakerRepository(get()) }
    single { DataStoreManager(get()) }

    viewModelOf(::SpeechTimerViewModel)
    viewModel { TimerViewModel(savedStateHandle = get()) }
}
