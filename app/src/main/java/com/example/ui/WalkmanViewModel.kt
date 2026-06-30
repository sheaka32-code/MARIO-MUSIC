package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.audio.WalkmanSynthPlayer
import com.example.data.AppDatabase
import com.example.data.MusicRepository
import com.example.data.PlaylistEntity
import com.example.data.Track
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class WalkmanViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application)
    private val repository = MusicRepository(
        database.favoriteTrackDao(),
        database.playlistDao(),
        database.playHistoryDao()
    )

    private val player = WalkmanSynthPlayer()

    // --- UI State: Playback ---
    private val _currentTrack = MutableStateFlow<Track>(Track.PRESETS[0])
    val currentTrack: StateFlow<Track> = _currentTrack.asStateFlow()

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private val _playPositionMs = MutableStateFlow(0L)
    val playPositionMs: StateFlow<Long> = _playPositionMs.asStateFlow()

    private val _volume = MutableStateFlow(0.6f)
    val volume: StateFlow<Float> = _volume.asStateFlow()

    private val _isShuffle = MutableStateFlow(false)
    val isShuffle: StateFlow<Boolean> = _isShuffle.asStateFlow()

    private val _isRepeat = MutableStateFlow(false)
    val isRepeat: StateFlow<Boolean> = _isRepeat.asStateFlow()

    private val _visualizerBands = MutableStateFlow(List(8) { 0.05f })
    val visualizerBands: StateFlow<List<Float>> = _visualizerBands.asStateFlow()

    // --- UI State: Sound Enhancement ---
    private val _isClearAudioPlus = MutableStateFlow(true)
    val isClearAudioPlus: StateFlow<Boolean> = _isClearAudioPlus.asStateFlow()

    private val _isDynamicNormalizer = MutableStateFlow(false)
    val isDynamicNormalizer: StateFlow<Boolean> = _isDynamicNormalizer.asStateFlow()

    // Equalizer sliders: Bass, LowMid, Mid, HighMid, Treble
    // Range 0.0f (min) to 2.0f (max), default 1.0f (normal)
    private val _eqBass = MutableStateFlow(1.2f)
    val eqBass = _eqBass.asStateFlow()

    private val _eqLowMid = MutableStateFlow(1.0f)
    val eqLowMid = _eqLowMid.asStateFlow()

    private val _eqMid = MutableStateFlow(0.9f)
    val eqMid = _eqMid.asStateFlow()

    private val _eqHighMid = MutableStateFlow(1.1f)
    val eqHighMid = _eqHighMid.asStateFlow()

    private val _eqTreble = MutableStateFlow(1.3f)
    val eqTreble = _eqTreble.asStateFlow()

    enum class EqPreset(val displayName: String, val bass: Float, val lowMid: Float, val mid: Float, val highMid: Float, val treble: Float) {
        FLAT("Plano", 1.0f, 1.0f, 1.0f, 1.0f, 1.0f),
        BASS_BOOST("Súper Bajos", 1.7f, 1.3f, 1.0f, 0.9f, 0.9f),
        VOCAL("Voz Nitidez", 0.7f, 1.1f, 1.6f, 1.4f, 1.1f),
        ELECTRONIC("Club Nocturno", 1.6f, 1.2f, 0.8f, 1.1f, 1.5f),
        ROCK("Heavy Rock", 1.4f, 1.2f, 0.9f, 1.1f, 1.3f),
        POP("Pop Suave", 1.1f, 1.0f, 1.1f, 1.3f, 1.4f),
        JAZZ("Jazz Cálido", 1.3f, 1.1f, 1.2f, 1.0f, 1.1f),
        CUSTOM("Personalizado", 1.2f, 1.0f, 0.9f, 1.1f, 1.3f)
    }

    private val _selectedPreset = MutableStateFlow(EqPreset.CUSTOM)
    val selectedPreset = _selectedPreset.asStateFlow()

    fun selectPreset(preset: EqPreset) {
        _selectedPreset.value = preset
        if (preset != EqPreset.CUSTOM) {
            _eqBass.value = preset.bass
            _eqLowMid.value = preset.lowMid
            _eqMid.value = preset.mid
            _eqHighMid.value = preset.highMid
            _eqTreble.value = preset.treble
            updatePlayerEqualizer()
        }
    }

    // --- UI State: Search & Tabs ---
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedLibraryTab = MutableStateFlow("canciones") // "canciones", "favoritos", "playlists", "historial"
    val selectedLibraryTab: StateFlow<String> = _selectedLibraryTab.asStateFlow()

    // --- Reactive Data Streams from Room DB ---
    val favoriteTrackIds: StateFlow<List<Int>> = repository.favoriteTrackIds
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val playlists: StateFlow<List<PlaylistEntity>> = repository.playlists
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val playHistory = repository.playHistory
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        // Configure player listener callbacks
        player.onProgressUpdate = { progressMs ->
            _playPositionMs.value = progressMs
        }
        player.onVisualizerUpdate = { bands ->
            _visualizerBands.value = bands.toList()
        }

        // Apply initial audio settings
        player.setTrack(_currentTrack.value)
        player.setVolume(_volume.value)
        updatePlayerEqualizer()
        player.setClearAudio(_isClearAudioPlus.value)
    }

    // --- Playback Controls ---
    fun togglePlayPause() {
        if (_isPlaying.value) {
            player.pause()
            _isPlaying.value = false
            // clear visualizer bars
            _visualizerBands.value = List(8) { 0.05f }
        } else {
            viewModelScope.launch {
                // Add to play history in DB
                repository.addToHistory(_currentTrack.value.id)
            }
            player.play()
            _isPlaying.value = true
        }
    }

    fun playTrack(track: Track) {
        viewModelScope.launch {
            repository.addToHistory(track.id)
        }
        _currentTrack.value = track
        _playPositionMs.value = 0L
        player.stop()
        player.setTrack(track, 0L)
        player.play()
        _isPlaying.value = true
    }

    fun seekTo(positionMs: Long) {
        _playPositionMs.value = positionMs
        player.seekTo(positionMs)
    }

    fun playNextTrack() {
        val tracks = Track.PRESETS
        val currentIndex = tracks.indexOfFirst { it.id == _currentTrack.value.id }
        val nextIndex = if (_isShuffle.value) {
            (tracks.indices).random()
        } else {
            if (currentIndex == -1 || currentIndex == tracks.size - 1) 0 else currentIndex + 1
        }
        playTrack(tracks[nextIndex])
    }

    fun playPreviousTrack() {
        val tracks = Track.PRESETS
        val currentIndex = tracks.indexOfFirst { it.id == _currentTrack.value.id }
        val prevIndex = if (_isShuffle.value) {
            (tracks.indices).random()
        } else {
            if (currentIndex <= 0) tracks.size - 1 else currentIndex - 1
        }
        playTrack(tracks[prevIndex])
    }

    fun toggleShuffle() {
        _isShuffle.value = !_isShuffle.value
    }

    fun toggleRepeat() {
        _isRepeat.value = !_isRepeat.value
    }

    fun setVolume(vol: Float) {
        _volume.value = vol
        player.setVolume(vol)
    }

    // --- Database Favorites ---
    fun toggleFavorite(trackId: Int) {
        viewModelScope.launch {
            val favs = favoriteTrackIds.value
            if (favs.contains(trackId)) {
                repository.removeFavorite(trackId)
            } else {
                repository.addFavorite(trackId)
            }
        }
    }

    // --- Database Playlists ---
    fun createPlaylist(name: String) {
        viewModelScope.launch {
            repository.createPlaylist(name)
        }
    }

    fun deletePlaylist(playlist: PlaylistEntity) {
        viewModelScope.launch {
            repository.deletePlaylist(playlist)
        }
    }

    fun addTrackToPlaylist(playlistId: Int, trackId: Int) {
        viewModelScope.launch {
            repository.addTrackToPlaylist(playlistId, trackId)
        }
    }

    fun removeTrackFromPlaylist(playlistId: Int, trackId: Int) {
        viewModelScope.launch {
            repository.removeTrackFromPlaylist(playlistId, trackId)
        }
    }

    fun getPlaylistTracks(playlist: PlaylistEntity): List<Track> {
        val ids = repository.deserializeTrackIds(playlist.trackIdsJson)
        return ids.mapNotNull { repository.getTrackById(it) }
    }

    // --- Database Play History ---
    fun clearPlayHistory() {
        viewModelScope.launch {
            repository.clearHistory()
        }
    }

    // --- Audio Settings & Equalizer ---
    fun setClearAudioPlus(enabled: Boolean) {
        _isClearAudioPlus.value = enabled
        player.setClearAudio(enabled)
    }

    fun setDynamicNormalizer(enabled: Boolean) {
        _isDynamicNormalizer.value = enabled
    }

    fun updateEqBand(bandIndex: Int, value: Float) {
        _selectedPreset.value = EqPreset.CUSTOM
        val clamped = value.coerceIn(0.0f, 2.0f)
        when (bandIndex) {
            0 -> _eqBass.value = clamped
            1 -> _eqLowMid.value = clamped
            2 -> _eqMid.value = clamped
            3 -> _eqHighMid.value = clamped
            4 -> _eqTreble.value = clamped
        }
        updatePlayerEqualizer()
    }

    private fun updatePlayerEqualizer() {
        player.setEqualizer(
            bass = _eqBass.value,
            lowMid = _eqLowMid.value,
            mid = _eqMid.value,
            highMid = _eqHighMid.value,
            treble = _eqTreble.value
        )
    }

    // --- Search & Filtering ---
    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectLibraryTab(tab: String) {
        _selectedLibraryTab.value = tab
    }

    override fun onCleared() {
        super.onCleared()
        player.release()
    }
}

class WalkmanViewModelFactory(private val application: Application) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(WalkmanViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return WalkmanViewModel(application) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
