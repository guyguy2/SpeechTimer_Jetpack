package com.happypuppy.toastmasterstimer.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = SETTINGS_DATASTORE_NAME)

/** Convenience constructor preserving existing Android callers (`DataStoreManager(context)`). */
fun DataStoreManager(context: Context): DataStoreManager = DataStoreManager(context.dataStore)
