package com.happypuppy.toastmasterstimer.di

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.room.Room
import com.happypuppy.toastmasterstimer.data.database.repository.APP_DATABASE_NAME
import com.happypuppy.toastmasterstimer.data.database.repository.AppDatabase
import com.happypuppy.toastmasterstimer.data.database.repository.MIGRATION_2_3
import com.happypuppy.toastmasterstimer.data.preferences.dataStore
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val appModule = module {
    includes(sharedModule)

    // Room database: only allow destructive fallback from legacy schema v1; v2+ requires explicit Migration.
    single {
        Room.databaseBuilder(
            androidContext(),
            AppDatabase::class.java,
            APP_DATABASE_NAME
        )
            .addMigrations(MIGRATION_2_3)
            .fallbackToDestructiveMigrationFrom(dropAllTables = true, 1)
            .build()
    }

    single<DataStore<Preferences>> { androidContext().dataStore }
}
