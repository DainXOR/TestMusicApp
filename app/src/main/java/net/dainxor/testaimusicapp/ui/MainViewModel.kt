package net.dainxor.testaimusicapp.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import net.dainxor.testaimusicapp.data.MediaRepository
import net.dainxor.testaimusicapp.data.Song
import net.dainxor.testaimusicapp.data.UserPreferencesRepository

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val userPreferencesRepository = UserPreferencesRepository(application)
    private val mediaRepository = MediaRepository(application)

    private val _songs = MutableStateFlow<List<Song>>(emptyList())
    val songs: StateFlow<List<Song>> = _songs.asStateFlow()

    private val _backgroundImageUri = MutableStateFlow<String?>(null)
    val backgroundImageUri: StateFlow<String?> = _backgroundImageUri.asStateFlow()

    private val _musicFolders = MutableStateFlow<Set<String>>(emptySet())
    val musicFolders: StateFlow<Set<String>> = _musicFolders.asStateFlow()

    init {
        viewModelScope.launch {
            userPreferencesRepository.backgroundImageUri.collectLatest { uri ->
                _backgroundImageUri.value = uri
            }
        }
        viewModelScope.launch {
            userPreferencesRepository.musicFolders.collectLatest { folders ->
                _musicFolders.value = folders
                loadSongs(folders)
            }
        }
    }

    fun loadSongs(folders: Set<String> = _musicFolders.value) {
        viewModelScope.launch {
            _songs.value = mediaRepository.fetchSongs(folders)
        }
    }

    fun refreshMediaStore() {
        viewModelScope.launch {
            mediaRepository.scanForMedia()
            // Wait a bit for system to index before reloading
            kotlinx.coroutines.delay(1000)
            loadSongs()
        }
    }

    fun updateBackgroundImage(uri: String) {
        viewModelScope.launch {
            userPreferencesRepository.updateBackgroundImageUri(uri)
        }
    }

    fun addMusicFolder(path: String) {
        viewModelScope.launch {
            val currentFolders = _musicFolders.value.toMutableSet()
            if (currentFolders.add(path)) {
                userPreferencesRepository.updateMusicFolders(currentFolders)
            }
        }
    }
    
    fun removeMusicFolder(path: String) {
        viewModelScope.launch {
            val currentFolders = _musicFolders.value.toMutableSet()
            if (currentFolders.remove(path)) {
                userPreferencesRepository.updateMusicFolders(currentFolders)
            }
        }
    }
}
