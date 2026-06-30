package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class MusicRepository(
    private val favoriteTrackDao: FavoriteTrackDao,
    private val playlistDao: PlaylistDao,
    private val playHistoryDao: PlayHistoryDao
) {
    // Live stream of favorite track IDs
    val favoriteTrackIds: Flow<List<Int>> = favoriteTrackDao.getAllFavoritesFlow()
        .map { list -> list.map { it.trackId } }

    // Live stream of playlists
    val playlists: Flow<List<PlaylistEntity>> = playlistDao.getAllPlaylistsFlow()

    // Live stream of play history
    val playHistory: Flow<List<PlayHistoryEntity>> = playHistoryDao.getHistoryFlow()

    // Query helper for list of Tracks
    fun getTrackById(id: Int): Track? {
        return Track.PRESETS.find { it.id == id }
    }

    fun getAllTracks(): List<Track> {
        return Track.PRESETS
    }

    suspend fun addFavorite(trackId: Int) {
        favoriteTrackDao.addFavorite(FavoriteTrackEntity(trackId))
    }

    suspend fun removeFavorite(trackId: Int) {
        favoriteTrackDao.removeFavorite(trackId)
    }

    suspend fun isFavorite(trackId: Int): Boolean {
        return favoriteTrackDao.isFavorite(trackId)
    }

    suspend fun createPlaylist(name: String, trackIds: List<Int> = emptyList()): Long {
        val json = serializeTrackIds(trackIds)
        return playlistDao.insertPlaylist(PlaylistEntity(name = name, trackIdsJson = json))
    }

    suspend fun updatePlaylist(playlistId: Int, name: String, trackIds: List<Int>) {
        val existing = playlistDao.getPlaylistById(playlistId) ?: return
        val updated = existing.copy(name = name, trackIdsJson = serializeTrackIds(trackIds))
        playlistDao.updatePlaylist(updated)
    }

    suspend fun deletePlaylist(playlist: PlaylistEntity) {
        playlistDao.deletePlaylist(playlist)
    }

    suspend fun addTrackToPlaylist(playlistId: Int, trackId: Int) {
        val existing = playlistDao.getPlaylistById(playlistId) ?: return
        val currentIds = deserializeTrackIds(existing.trackIdsJson).toMutableList()
        if (!currentIds.contains(trackId)) {
            currentIds.add(trackId)
            playlistDao.updatePlaylist(existing.copy(trackIdsJson = serializeTrackIds(currentIds)))
        }
    }

    suspend fun removeTrackFromPlaylist(playlistId: Int, trackId: Int) {
        val existing = playlistDao.getPlaylistById(playlistId) ?: return
        val currentIds = deserializeTrackIds(existing.trackIdsJson).toMutableList()
        if (currentIds.remove(trackId)) {
            playlistDao.updatePlaylist(existing.copy(trackIdsJson = serializeTrackIds(currentIds)))
        }
    }

    suspend fun addToHistory(trackId: Int) {
        playHistoryDao.insertHistory(PlayHistoryEntity(trackId = trackId))
    }

    suspend fun clearHistory() {
        playHistoryDao.clearHistory()
    }

    // Simple JSON serializer/deserializer to avoid heavy reflection/gson/moshi boilerplates
    fun serializeTrackIds(ids: List<Int>): String {
        return ids.joinToString(separator = ",", prefix = "[", postfix = "]")
    }

    fun deserializeTrackIds(json: String): List<Int> {
        val cleaned = json.trim().removePrefix("[").removeSuffix("]")
        if (cleaned.isEmpty()) return emptyList()
        return cleaned.split(",").mapNotNull { it.trim().toIntOrNull() }
    }
}
