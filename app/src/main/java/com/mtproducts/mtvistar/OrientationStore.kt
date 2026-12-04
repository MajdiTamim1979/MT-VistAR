package com.mtproducts.mtvistar

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.mtVistDataStore by preferencesDataStore(name = "mt_vist_settings")

enum class OrientationMode { AUTO, LANDSCAPE, PORTRAIT }

class OrientationStore(private val context: Context) {
    private val key = stringPreferencesKey("orientation_mode")

    val mode: Flow<OrientationMode> = context.mtVistDataStore.data.map { preferences ->
        runCatching {
            OrientationMode.valueOf(preferences[key] ?: OrientationMode.AUTO.name)
        }.getOrDefault(OrientationMode.AUTO)
    }

    suspend fun save(mode: OrientationMode) {
        context.mtVistDataStore.edit { it[key] = mode.name }
    }
}
