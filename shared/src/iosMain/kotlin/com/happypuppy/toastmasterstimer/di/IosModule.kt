package com.happypuppy.toastmasterstimer.di

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import com.happypuppy.toastmasterstimer.data.database.repository.AppDatabase
import com.happypuppy.toastmasterstimer.data.database.repository.getIosDatabaseBuilder
import com.happypuppy.toastmasterstimer.data.preferences.createIosDataStore
import org.koin.core.context.startKoin
import org.koin.dsl.module
import org.koin.mp.KoinPlatformTools

val iosModule = module {
    includes(sharedModule)

    single<AppDatabase> { getIosDatabaseBuilder().build() }
    single<DataStore<Preferences>> { createIosDataStore() }
}

fun initIosKoin() {
    if (KoinPlatformTools.defaultContext().getOrNull() == null) {
        startKoin {
            modules(iosModule)
        }
    }
}
