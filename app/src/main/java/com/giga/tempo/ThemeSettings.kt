package com.giga.tempo

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "tempo_settings")

enum class AccentPalette(val title: String, val hex: Long) {
    BLUE_VIOLET("Блювиолет", 0xFF8580F5),
    RED("Красный", 0xFFFF626B),
    YELLOW("Жёлтый", 0xFFFFD166);

    companion object {
        fun fromName(name: String?): AccentPalette =
            entries.firstOrNull { it.name == name } ?: BLUE_VIOLET
    }
}

class ThemeSettings(private val context: Context) {
    private val key = stringPreferencesKey("accent_palette")
    val palette: Flow<AccentPalette> = context.dataStore.data.map {
        AccentPalette.fromName(it[key])
    }

    suspend fun setPalette(palette: AccentPalette) {
        context.dataStore.edit { it[key] = palette.name }
    }
}
