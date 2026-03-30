package net.dainxor.testaimusicapp.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_preferences")

class UserPreferencesRepository(private val context: Context) {

    private object PreferencesKeys {
        val MUSIC_FOLDERS = stringSetPreferencesKey("music_folders")
        val BACKGROUND_IMAGE_URI = stringPreferencesKey("background_image_uri")
    }

    val musicFolders: Flow<Set<String>> = context.dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }.map { preferences ->
            preferences[PreferencesKeys.MUSIC_FOLDERS] ?: emptySet()
        }

    val backgroundImageUri: Flow<String?> = context.dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }.map { preferences ->
            preferences[PreferencesKeys.BACKGROUND_IMAGE_URI]
        }

    suspend fun updateMusicFolders(folders: Set<String>) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.MUSIC_FOLDERS] = folders
        }
    }

    suspend fun updateBackgroundImageUri(uri: String) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.BACKGROUND_IMAGE_URI] = uri
        }
    }
}
