package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.PlaylistEntity
import com.example.data.Track
import com.example.ui.WalkmanViewModel
import com.example.ui.theme.*
import kotlinx.coroutines.launch
import kotlin.math.sin

@Composable
fun MarioMusicBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(WalkmanDarkBg)
    ) {
        // 1. Glowing cyan-teal top-right background light
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(Color(0xFF004D40).copy(alpha = 0.55f), Color.Transparent),
                        center = Offset(1000f, 150f),
                        radius = 1100f
                    )
                )
        )
        // 2. Glowing cyan sweep bottom-right/center background light
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(Color(0xFF006064).copy(alpha = 0.45f), Color.Transparent),
                        center = Offset(300f, 1100f),
                        radius = 1200f
                    )
                )
        )
        // 3. Glowing purple-magenta bottom-left background light
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(Color(0xFF4A148C).copy(alpha = 0.5f), Color.Transparent),
                        center = Offset(50f, 1800f),
                        radius = 900f
                    )
                )
        )
        
        content()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainWalkmanScreen(
    viewModel: WalkmanViewModel,
    modifier: Modifier = Modifier
) {
    val currentTrack by viewModel.currentTrack.collectAsStateWithLifecycle()
    val isPlaying by viewModel.isPlaying.collectAsStateWithLifecycle()
    val playPositionMs by viewModel.playPositionMs.collectAsStateWithLifecycle()
    val volume by viewModel.volume.collectAsStateWithLifecycle()
    val isShuffle by viewModel.isShuffle.collectAsStateWithLifecycle()
    val isRepeat by viewModel.isRepeat.collectAsStateWithLifecycle()
    val visualizerBands by viewModel.visualizerBands.collectAsStateWithLifecycle()

    val favoriteTrackIds by viewModel.favoriteTrackIds.collectAsStateWithLifecycle()
    val playlists by viewModel.playlists.collectAsStateWithLifecycle()
    val playHistory by viewModel.playHistory.collectAsStateWithLifecycle()

    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedTab by viewModel.selectedLibraryTab.collectAsStateWithLifecycle()

    // Screen navigation state (Now Playing expanded)
    var isPlayerExpanded by remember { mutableStateOf(false) }
    var showPlaylistCreateDialog by remember { mutableStateOf(false) }
    var showAddToPlaylistDialog by remember { mutableStateOf<Track?>(null) }
    var showSoundEnhancementDialog by remember { mutableStateOf(false) }

    val coroutineScope = rememberCoroutineScope()

    MarioMusicBackground(
        modifier = modifier
    ) {
        // --- PRIMARY CONTENT (Main Library view) ---
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 80.dp) // Leave space for bottom player bar
                .statusBarsPadding()
        ) {
            // Xperia Header Logo
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 15.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    WalkmanWLogo(
                        size = 36,
                        modifier = Modifier
                            .padding(end = 12.dp)
                            .shadow(8.dp, CircleShape)
                    )
                    Column {
                        Text(
                            text = "MARIO MUSIC",
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 3.sp,
                            fontFamily = FontFamily.SansSerif
                        )
                        Text(
                            text = "PREMIUM AUDIO EXPERIENCE",
                            color = WalkmanPink,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.5.sp
                        )
                    }
                }

                Row {
                    // Sound effects (EQ) button
                    IconButton(
                        onClick = { showSoundEnhancementDialog = true },
                        modifier = Modifier.testTag("sound_fx_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Tune,
                            contentDescription = "Efectos de Sonido",
                            tint = WalkmanPink
                        )
                    }
                    // Playlist creator button
                    IconButton(
                        onClick = { showPlaylistCreateDialog = true },
                        modifier = Modifier.testTag("new_playlist_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Nueva Lista",
                            tint = Color.White
                        )
                    }
                }
            }

            // Search bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { viewModel.updateSearchQuery(it) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 5.dp)
                    .testTag("search_bar"),
                placeholder = { Text("Buscar canciones, álbumes...", color = WalkmanMutedText) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Buscar", tint = WalkmanPink) },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = WalkmanPink,
                    unfocusedBorderColor = WalkmanSurface,
                    focusedContainerColor = WalkmanSurface.copy(alpha = 0.6f),
                    unfocusedContainerColor = WalkmanSurface.copy(alpha = 0.3f),
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                ),
                shape = RoundedCornerShape(25.dp)
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Navigation Tabs (Canciones, Favoritos, Playlists, Historial)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                val tabs = listOf(
                    Triple("canciones", "Canciones", Icons.Default.MusicNote),
                    Triple("favoritos", "Favoritos", Icons.Default.Favorite),
                    Triple("playlists", "Playlists", Icons.Default.QueueMusic),
                    Triple("historial", "Historial", Icons.Default.History)
                )

                tabs.forEach { (tabId, label, icon) ->
                    val isSelected = selectedTab == tabId
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { viewModel.selectLibraryTab(tabId) }
                            .padding(horizontal = 10.dp, vertical = 8.dp)
                            .testTag("tab_$tabId")
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = label,
                            tint = if (isSelected) WalkmanPink else WalkmanMutedText,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = label,
                            color = if (isSelected) Color.White else WalkmanMutedText,
                            fontSize = 11.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        // Selection pill
                        AnimatedVisibility(
                            visible = isSelected,
                            enter = fadeIn() + scaleIn(),
                            exit = fadeOut() + scaleOut()
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(18.dp)
                                    .height(3.dp)
                                    .background(WalkmanPink, RoundedCornerShape(50))
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Tab Content
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 16.dp)
            ) {
                when (selectedTab) {
                    "canciones" -> {
                        val filteredTracks = Track.PRESETS.filter {
                            it.title.contains(searchQuery, ignoreCase = true) ||
                                    it.artist.contains(searchQuery, ignoreCase = true)
                        }
                        if (filteredTracks.isEmpty()) {
                            EmptyState(msg = "No se encontraron canciones.")
                        } else {
                            SongList(
                                tracks = filteredTracks,
                                playingTrack = currentTrack,
                                isPlaying = isPlaying,
                                favorites = favoriteTrackIds,
                                onTrackSelect = { viewModel.playTrack(it) },
                                onFavoriteToggle = { viewModel.toggleFavorite(it) },
                                onAddToPlaylist = { showAddToPlaylistDialog = it }
                            )
                        }
                    }
                    "favoritos" -> {
                        val favTracks = Track.PRESETS.filter { favoriteTrackIds.contains(it.id) &&
                                (it.title.contains(searchQuery, ignoreCase = true) ||
                                 it.artist.contains(searchQuery, ignoreCase = true))
                        }
                        if (favTracks.isEmpty()) {
                            EmptyState(msg = "Aún no tienes canciones favoritas.\nPulsa el corazón rosa en las canciones para guardarlas.")
                        } else {
                            SongList(
                                tracks = favTracks,
                                playingTrack = currentTrack,
                                isPlaying = isPlaying,
                                favorites = favoriteTrackIds,
                                onTrackSelect = { viewModel.playTrack(it) },
                                onFavoriteToggle = { viewModel.toggleFavorite(it) },
                                onAddToPlaylist = { showAddToPlaylistDialog = it }
                            )
                        }
                    }
                    "playlists" -> {
                        val filteredPlaylists = playlists.filter {
                            it.name.contains(searchQuery, ignoreCase = true)
                        }
                        if (filteredPlaylists.isEmpty()) {
                            EmptyState(msg = "No hay listas de reproducción.\nCrea una nueva pulsando el botón + arriba a la derecha.")
                        } else {
                            LazyColumn(
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.fillMaxSize()
                            ) {
                                items(filteredPlaylists) { playlist ->
                                    PlaylistItemCard(
                                        playlist = playlist,
                                        tracksCount = viewModel.getPlaylistTracks(playlist).size,
                                        onDelete = { viewModel.deletePlaylist(playlist) },
                                        onSelect = {
                                            // Play all tracks in playlist
                                            val pTracks = viewModel.getPlaylistTracks(playlist)
                                            if (pTracks.isNotEmpty()) {
                                                viewModel.playTrack(pTracks[0])
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    }
                    "historial" -> {
                        val historyTracks = playHistory.mapNotNull { hist ->
                            Track.PRESETS.find { it.id == hist.trackId }
                        }.distinct().filter {
                            it.title.contains(searchQuery, ignoreCase = true)
                        }

                        if (historyTracks.isEmpty()) {
                            EmptyState(msg = "No hay historial de reproducción reciente.")
                        } else {
                            Column(modifier = Modifier.fillMaxSize()) {
                                Button(
                                    onClick = { viewModel.clearPlayHistory() },
                                    colors = ButtonDefaults.buttonColors(containerColor = WalkmanSurface),
                                    modifier = Modifier
                                        .align(Alignment.End)
                                        .padding(bottom = 8.dp)
                                        .testTag("clear_history_button"),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text("Borrar Historial", color = WalkmanPink, fontSize = 12.sp)
                                }
                                SongList(
                                    tracks = historyTracks,
                                    playingTrack = currentTrack,
                                    isPlaying = isPlaying,
                                    favorites = favoriteTrackIds,
                                    onTrackSelect = { viewModel.playTrack(it) },
                                    onFavoriteToggle = { viewModel.toggleFavorite(it) },
                                    onAddToPlaylist = { showAddToPlaylistDialog = it }
                                )
                            }
                        }
                    }
                }
            }
        }

        // --- COLLAPSED MINI-PLAYER (Bottom bar) ---
        AnimatedVisibility(
            visible = !isPlayerExpanded,
            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .windowInsetsPadding(WindowInsets.navigationBars)
        ) {
            MiniPlayerBar(
                track = currentTrack,
                isPlaying = isPlaying,
                progress = if (currentTrack.duration > 0) playPositionMs.toFloat() / currentTrack.duration else 0f,
                onPlayPauseToggle = { viewModel.togglePlayPause() },
                onNext = { viewModel.playNextTrack() },
                onExpand = { isPlayerExpanded = true }
            )
        }

        // --- FULL-SCREEN EXPANDED PLAYER ---
        AnimatedVisibility(
            visible = isPlayerExpanded,
            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
            modifier = Modifier.fillMaxSize()
        ) {
            ExpandedPlayerScreen(
                track = currentTrack,
                isPlaying = isPlaying,
                positionMs = playPositionMs,
                volume = volume,
                isShuffle = isShuffle,
                isRepeat = isRepeat,
                visualizerBands = visualizerBands,
                isFavorite = favoriteTrackIds.contains(currentTrack.id),
                onCollapse = { isPlayerExpanded = false },
                onPlayPauseToggle = { viewModel.togglePlayPause() },
                onNext = { viewModel.playNextTrack() },
                onPrevious = { viewModel.playPreviousTrack() },
                onShuffleToggle = { viewModel.toggleShuffle() },
                onRepeatToggle = { viewModel.toggleRepeat() },
                onFavoriteToggle = { viewModel.toggleFavorite(currentTrack.id) },
                onSeek = { viewModel.seekTo(it) },
                onVolumeChange = { viewModel.setVolume(it) },
                isClearAudioPlus = viewModel.isClearAudioPlus.collectAsStateWithLifecycle().value,
                onClearAudioPlusToggle = { viewModel.setClearAudioPlus(!viewModel.isClearAudioPlus.value) }
            )
        }

        // --- DIALOGS ---

        // 1. Create Playlist Dialog
        if (showPlaylistCreateDialog) {
            var playlistName by remember { mutableStateOf("") }
            AlertDialog(
                onDismissRequest = { showPlaylistCreateDialog = false },
                title = { Text("Crear Lista de Reproducción", color = Color.White) },
                text = {
                    Column {
                        Text("Introduce el nombre de la lista:", color = WalkmanMutedText)
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedTextField(
                            value = playlistName,
                            onValueChange = { playlistName = it },
                            placeholder = { Text("Ej. Favoritas del Coche") },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = WalkmanPink,
                                unfocusedBorderColor = WalkmanMutedText,
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            )
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (playlistName.isNotBlank()) {
                                viewModel.createPlaylist(playlistName)
                                showPlaylistCreateDialog = false
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = WalkmanPink)
                    ) {
                        Text("Crear")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showPlaylistCreateDialog = false }) {
                        Text("Cancelar", color = WalkmanPink)
                    }
                },
                containerColor = WalkmanSurface
            )
        }

        // 2. Add Song To Playlist Dialog
        showAddToPlaylistDialog?.let { track ->
            Dialog(onDismissRequest = { showAddToPlaylistDialog = null }) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = WalkmanSurface)
                ) {
                    Column(
                        modifier = Modifier
                            .padding(16.dp)
                            .fillMaxWidth()
                    ) {
                        Text(
                            text = "Añadir a lista",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = track.title,
                            fontSize = 14.sp,
                            color = WalkmanPink,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(15.dp))

                        if (playlists.isEmpty()) {
                            Text(
                                "No tienes listas creadas.\nCrea una lista primero.",
                                color = WalkmanMutedText,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp)
                            )
                        } else {
                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(max = 200.dp)
                            ) {
                                items(playlists) { playlist ->
                                    val contains = viewModel.getPlaylistTracks(playlist).any { it.id == track.id }
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                if (contains) {
                                                    viewModel.removeTrackFromPlaylist(playlist.id, track.id)
                                                } else {
                                                    viewModel.addTrackToPlaylist(playlist.id, track.id)
                                                }
                                                showAddToPlaylistDialog = null
                                            }
                                            .padding(vertical = 10.dp, horizontal = 5.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(playlist.name, color = Color.White)
                                        Checkbox(
                                            checked = contains,
                                            onCheckedChange = null,
                                            colors = CheckboxDefaults.colors(checkedColor = WalkmanPink)
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(15.dp))
                        TextButton(
                            onClick = { showAddToPlaylistDialog = null },
                            modifier = Modifier.align(Alignment.End)
                        ) {
                            Text("Cerrar", color = WalkmanPink)
                        }
                    }
                }
            }
        }

        // 3. Sound Enhancement / EQ Dialog
        if (showSoundEnhancementDialog) {
            SoundEnhancementsDialog(
                viewModel = viewModel,
                onDismiss = { showSoundEnhancementDialog = false }
            )
        }
    }
}

// --- COMPOSE SUB-COMPONENTS ---

@Composable
fun EmptyState(msg: String) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = Icons.Default.MusicNote,
                contentDescription = null,
                tint = WalkmanMutedText.copy(alpha = 0.5f),
                modifier = Modifier.size(64.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = msg,
                color = WalkmanMutedText,
                fontSize = 14.sp,
                textAlign = TextAlign.Center,
                lineHeight = 20.sp
            )
        }
    }
}

@Composable
fun WalkmanWLogo(
    size: Int,
    modifier: Modifier = Modifier
) {
    // Custom MARIO MUSIC Dial & Notes Logo corresponding to our adaptive launcher icon
    Canvas(
        modifier = modifier
            .size(size.dp)
            .background(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF111422), Color(0xFF03050A))
                ),
                shape = CircleShape
            )
            .border(1.dp, Color.White.copy(alpha = 0.15f), CircleShape)
    ) {
        val w = this.size.width
        val h = this.size.height

        // 1. Draw the 16 segmented visualizer ring
        val segmentColors = listOf(
            Color(0xFF9FA2A6),
            Color(0xFF8A8D91),
            Color(0xFF74777A),
            Color(0xFF5F6265),
            Color(0xFF4A4D50),
            Color(0xFF3C3F41),
            Color(0xFF2F3133),
            Color(0xFF242628),
            Color(0xFF1C1D1E),
            Color(0xFF242628),
            Color(0xFF303234),
            Color(0xFF45484B),
            Color(0xFF5C5F62),
            Color(0xFFB5B9BD),
            Color(0xFFFFFFFF), // Highlight active segment (1:30 position)
            Color(0xFFD5D9DD)
        )

        val radius = 31f / 108f * w
        val strokeWidth = 5.5f / 108f * w
        val arcSize = androidx.compose.ui.geometry.Size(radius * 2, radius * 2)
        val topLeft = Offset((w - radius * 2) / 2f, (h - radius * 2) / 2f)

        for (i in 0 until 16) {
            val centerAngle = i * 22.5f
            val startAngle = centerAngle - 7f
            drawArc(
                color = segmentColors[i],
                startAngle = startAngle,
                sweepAngle = 14f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = androidx.compose.ui.graphics.StrokeCap.Round)
            )
        }

        // 2. Draw Central Salmon-Pink Circular Disk
        drawCircle(
            color = WalkmanPink, // Salmon-Pink (0xFFED647C)
            radius = 21f / 108f * w,
            center = Offset(w / 2f, h / 2f)
        )

        // 3. Draw Solid Dark Eighth Note in Center
        val path = Path().apply {
            val scaleX = { x: Float -> x / 108f * w }
            val scaleY = { y: Float -> y / 108f * h }

            moveTo(scaleX(49f), scaleY(65f))
            cubicTo(scaleX(45.7f), scaleY(65f), scaleX(43f), scaleY(62.3f), scaleX(43f), scaleY(59f))
            cubicTo(scaleX(43f), scaleY(55.7f), scaleX(45.7f), scaleY(53f), scaleX(49f), scaleY(53f))
            cubicTo(scaleX(51.5f), scaleY(53f), scaleX(53.6f), scaleY(54.6f), scaleX(54.5f), scaleY(56.8f))
            lineTo(scaleX(54.5f), scaleY(41f))
            cubicTo(scaleX(54.5f), scaleY(40.2f), scaleX(55.1f), scaleY(39.5f), scaleX(55.9f), scaleY(39.5f))
            cubicTo(scaleX(56.1f), scaleY(39.5f), scaleX(58f), scaleY(40f), scaleX(61f), scaleY(43.5f))
            cubicTo(scaleX(64f), scaleY(47f), scaleX(63.5f), scaleY(48.5f), scaleX(62f), scaleY(48f))
            cubicTo(scaleX(59.5f), scaleY(47.2f), scaleX(56.5f), scaleY(45.5f), scaleX(54.5f), scaleY(45.5f))
            lineTo(scaleX(54.5f), scaleY(59f))
            cubicTo(scaleX(54.5f), scaleY(62.3f), scaleX(51.8f), scaleY(65f), scaleX(49f), scaleY(65f))
            close()
        }

        drawPath(
            path = path,
            color = Color(0xFF121212)
        )
    }
}

@Composable
fun SongList(
    tracks: List<Track>,
    playingTrack: Track,
    isPlaying: Boolean,
    favorites: List<Int>,
    onTrackSelect: (Track) -> Unit,
    onFavoriteToggle: (Int) -> Unit,
    onAddToPlaylist: (Track) -> Unit
) {
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(tracks) { track ->
            val isCurrent = track.id == playingTrack.id
            val isFav = favorites.contains(track.id)

            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (isCurrent) WalkmanSurface else WalkmanSurface.copy(alpha = 0.4f)
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onTrackSelect(track) }
                    .border(
                        width = 1.dp,
                        color = if (isCurrent) WalkmanPink.copy(alpha = 0.5f) else Color.Transparent,
                        shape = RoundedCornerShape(12.dp)
                    )
                    .testTag("song_card_${track.id}")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Track cover art disc
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(Color.White.copy(alpha = 0.1f), Color.Black),
                                    radius = 100f
                                )
                            )
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            // Circular Vinyl grooving lines
                            drawCircle(
                                color = Color.Gray.copy(alpha = 0.2f),
                                radius = size.width * 0.48f,
                                style = Stroke(width = 1.dp.toPx())
                            )
                            drawCircle(
                                color = Color.Gray.copy(alpha = 0.15f),
                                radius = size.width * 0.35f,
                                style = Stroke(width = 1.dp.toPx())
                            )
                            // Core center label colored specifically for this song
                            drawCircle(
                                color = Color.parse(track.color),
                                radius = size.width * 0.22f
                            )
                            // Middle spindle hole
                            drawCircle(
                                color = WalkmanDarkBg,
                                radius = size.width * 0.06f
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(15.dp))

                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = track.title,
                                color = Color.White,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (isCurrent && isPlaying) {
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "REPRODUCIENDO",
                                    color = WalkmanYellowAccent,
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier
                                        .background(WalkmanPink.copy(alpha = 0.3f), RoundedCornerShape(4.dp))
                                        .padding(horizontal = 4.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            text = "${track.artist}  •  ${track.album}",
                            color = WalkmanMutedText,
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    // Track actions
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Play duration
                        Text(
                            text = formatDuration(track.duration),
                            color = WalkmanMutedText,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(end = 8.dp)
                        )
                        // Favorite Corazón Button
                        IconButton(
                            onClick = { onFavoriteToggle(track.id) },
                            modifier = Modifier.testTag("fav_btn_${track.id}")
                        ) {
                            Icon(
                                imageVector = if (isFav) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                contentDescription = "Favorito",
                                tint = if (isFav) WalkmanPink else WalkmanMutedText
                            )
                        }
                        // Add to list option
                        IconButton(
                            onClick = { onAddToPlaylist(track) },
                            modifier = Modifier.testTag("add_to_playlist_${track.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "Añadir a lista",
                                tint = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PlaylistItemCard(
    playlist: PlaylistEntity,
    tracksCount: Int,
    onDelete: () -> Unit,
    onSelect: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = WalkmanSurface.copy(alpha = 0.5f)),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onSelect() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // List Folder Icon
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(8.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(WalkmanPurple, WalkmanDarkBg)
                        )
                    ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.QueueMusic,
                        contentDescription = null,
                        tint = WalkmanPink,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Spacer(modifier = Modifier.width(15.dp))

                Column {
                    Text(
                        playlist.name,
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "$tracksCount canciones en esta lista",
                        color = WalkmanMutedText,
                        fontSize = 12.sp
                    )
                }
            }

            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Borrar lista",
                    tint = WalkmanMutedText
                )
            }
        }
    }
}

@Composable
fun MiniPlayerBar(
    track: Track,
    isPlaying: Boolean,
    progress: Float,
    onPlayPauseToggle: () -> Unit,
    onNext: () -> Unit,
    onExpand: () -> Unit
) {
    // Rotating cover art state
    val infiniteTransition = rememberInfiniteTransition()
    val rotationAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(8000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        )
    )

    Card(
        colors = CardDefaults.cardColors(containerColor = WalkmanSurface),
        shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 10.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(72.dp)
            .clickable { onExpand() }
            .testTag("mini_player")
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Linear miniature progress line
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp),
                color = WalkmanPink,
                trackColor = WalkmanMutedText.copy(alpha = 0.2f),
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    // Small Rotating CD
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .rotate(if (isPlaying) rotationAngle else 0f)
                            .background(Color.Black),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawCircle(
                                color = Color.parse(track.color),
                                radius = size.width * 0.3f
                            )
                            drawCircle(
                                color = WalkmanDarkBg,
                                radius = size.width * 0.1f
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Text(
                            text = track.title,
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = track.artist,
                            color = WalkmanMutedText,
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onPlayPauseToggle,
                        modifier = Modifier.testTag("mini_play_pause")
                    ) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = if (isPlaying) "Pausa" else "Reproducir",
                            tint = WalkmanPink,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    IconButton(
                        onClick = onNext,
                        modifier = Modifier.testTag("mini_next")
                    ) {
                        Icon(
                            imageVector = Icons.Default.SkipNext,
                            contentDescription = "Siguiente",
                            tint = Color.White,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ExpandedPlayerScreen(
    track: Track,
    isPlaying: Boolean,
    positionMs: Long,
    volume: Float,
    isShuffle: Boolean,
    isRepeat: Boolean,
    visualizerBands: List<Float>,
    isFavorite: Boolean,
    onCollapse: () -> Unit,
    onPlayPauseToggle: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onShuffleToggle: () -> Unit,
    onRepeatToggle: () -> Unit,
    onFavoriteToggle: () -> Unit,
    onSeek: (Long) -> Unit,
    onVolumeChange: (Float) -> Unit,
    isClearAudioPlus: Boolean,
    onClearAudioPlusToggle: () -> Unit
) {
    val coroutineScope = rememberCoroutineScope()

    // Rotación infinita del disco vinilo grande
    val infiniteTransition = rememberInfiniteTransition()
    val rotationAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        )
    )

    // Pulsing glow for play button
    val pulsingScale by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        )
    )

    MarioMusicBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp)
        ) {
        // --- 1. Top Header ---
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(onClick = onCollapse) {
                Icon(
                    imageVector = Icons.Default.ArrowDownward,
                    contentDescription = "Minimizar",
                    tint = Color.White
                )
            }

            Text(
                text = "REPRODUCIENDO",
                color = Color.White,
                fontSize = 12.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 2.sp,
                textAlign = TextAlign.Center
            )

            // Dynamic Xperia audio toggle
            Button(
                onClick = onClearAudioPlusToggle,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isClearAudioPlus) WalkmanPink else WalkmanSurface
                ),
                shape = RoundedCornerShape(8.dp),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                modifier = Modifier.height(26.dp)
            ) {
                Text(
                    "ClearAudio+",
                    fontSize = 8.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
            }
        }

        Spacer(modifier = Modifier.weight(0.1f))

        // --- 2. Vinyl Disk Artwork and Glow effect ---
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1.1f),
            contentAlignment = Alignment.Center
        ) {
            // Neon backglow ring
            Box(
                modifier = Modifier
                    .size(240.dp)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                Color.parse(track.color).copy(alpha = 0.25f),
                                Color.Transparent
                            )
                        )
                    )
            )

            // Huge glossy Vinyl Disc
            Box(
                modifier = Modifier
                    .size(220.dp)
                    .rotate(if (isPlaying) rotationAngle else 0f)
                    .shadow(16.dp, CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(Color(0xFF333333), Color(0xFF0F0F0F)),
                            radius = 400f
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                // Vinyl grooves
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val stroke = Stroke(width = 1.2.dp.toPx())

                    // Groove concentric circles
                    drawCircle(Color.Black.copy(alpha = 0.5f), radius = w * 0.46f, style = stroke)
                    drawCircle(Color.Gray.copy(alpha = 0.1f), radius = w * 0.43f, style = stroke)
                    drawCircle(Color.Gray.copy(alpha = 0.1f), radius = w * 0.38f, style = stroke)
                    drawCircle(Color.Gray.copy(alpha = 0.1f), radius = w * 0.32f, style = stroke)

                    // Big center custom colored track core artwork label
                    drawCircle(Color.parse(track.color), radius = w * 0.25f)

                    // Glass gloss reflection overlay lines across center label
                    drawLine(
                        color = Color.White.copy(alpha = 0.2f),
                        start = Offset(w * 0.2f, w * 0.2f),
                        end = Offset(w * 0.8f, w * 0.8f),
                        strokeWidth = 3.dp.toPx()
                    )
                }

                // Inner sticker brand/title
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(10.dp)
                ) {
                    WalkmanWLogo(size = 28)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "SONY",
                        color = Color.White,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                }

                // Small center spindle hole
                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .background(WalkmanDarkBg, CircleShape)
                        .border(1.dp, Color.Gray.copy(alpha = 0.4f), CircleShape)
                )
            }
        }

        Spacer(modifier = Modifier.weight(0.1f))

        // --- 3. Dynamic Real-time Audio Spectrum Visualizer ---
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
                .padding(horizontal = 24.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            visualizerBands.forEach { amp ->
                val animatedHeight by animateFloatAsState(
                    targetValue = (amp * 40f).coerceAtLeast(4f),
                    animationSpec = spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessLow)
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 3.dp)
                        .height(animatedHeight.dp)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(WalkmanGlossyPink, WalkmanPink, WalkmanPurple)
                            ),
                            shape = RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp)
                        )
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // --- 4. Title & Artist details ---
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = track.title,
                color = Color.White,
                fontSize = 22.sp,
                fontWeight = FontWeight.Black,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "${track.artist}  •  ${track.album}",
                color = WalkmanPink,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(modifier = Modifier.weight(0.1f))

        // --- 5. Real-time Scrolling Lyrics Panel ---
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(65.dp)
                .background(WalkmanSurface.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                .border(0.5.dp, WalkmanPink.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
                .padding(8.dp),
            contentAlignment = Alignment.Center
        ) {
            val activeLyricIndex = track.lyrics.indexOfLast { positionMs >= it.timestampMs }.coerceAtLeast(0)
            val currentLine = track.lyrics.getOrNull(activeLyricIndex)

            AnimatedContent(
                targetState = currentLine,
                transitionSpec = {
                    slideInVertically { height -> height } + fadeIn() togetherWith
                            slideOutVertically { height -> -height } + fadeOut()
                }
            ) { line ->
                Text(
                    text = line?.text ?: "♫ MARIO MUSIC ♫",
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center,
                    lineHeight = 18.sp,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        Spacer(modifier = Modifier.weight(0.1f))

        // --- 6. Playback Slider ---
        Column(modifier = Modifier.fillMaxWidth()) {
            Slider(
                value = positionMs.toFloat(),
                onValueChange = { onSeek(it.toLong()) },
                valueRange = 0f..(track.duration.toFloat()),
                colors = SliderDefaults.colors(
                    thumbColor = WalkmanPink,
                    activeTrackColor = WalkmanPink,
                    inactiveTrackColor = WalkmanMutedText.copy(alpha = 0.3f)
                ),
                modifier = Modifier.fillMaxWidth().testTag("player_seek_bar")
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(formatDuration(positionMs), color = WalkmanMutedText, fontSize = 11.sp)
                Text(formatDuration(track.duration), color = WalkmanMutedText, fontSize = 11.sp)
            }
        }

        Spacer(modifier = Modifier.weight(0.1f))

        // --- 7. Glossy Sony Player Control Buttons ---
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Shuffle
            IconButton(
                onClick = onShuffleToggle,
                modifier = Modifier.testTag("shuffle_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Shuffle,
                    contentDescription = "Aleatorio",
                    tint = if (isShuffle) WalkmanPink else Color.White
                )
            }

            // Previous
            IconButton(
                onClick = onPrevious,
                modifier = Modifier.testTag("prev_button")
            ) {
                Icon(
                    imageVector = Icons.Default.SkipPrevious,
                    contentDescription = "Anterior",
                    tint = Color.White,
                    modifier = Modifier.size(36.dp)
                )
            }

            // Main Play/Pause (pulsing outer glow)
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(72.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(if (isPlaying) 68.dp * pulsingScale else 64.dp)
                        .background(
                            brush = Brush.radialGradient(
                                colors = listOf(WalkmanPink.copy(alpha = 0.3f), Color.Transparent)
                            ),
                            shape = CircleShape
                        )
                )
                Button(
                    onClick = onPlayPauseToggle,
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = WalkmanPink),
                    contentPadding = PaddingValues(0.dp),
                    modifier = Modifier
                        .size(56.dp)
                        .shadow(6.dp, CircleShape)
                        .border(1.5.dp, Color.White.copy(alpha = 0.7f), CircleShape)
                        .testTag("play_pause_button")
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = "Reproducir / Pausa",
                        tint = Color.White,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }

            // Next
            IconButton(
                onClick = onNext,
                modifier = Modifier.testTag("next_button")
            ) {
                Icon(
                    imageVector = Icons.Default.SkipNext,
                    contentDescription = "Siguiente",
                    tint = Color.White,
                    modifier = Modifier.size(36.dp)
                )
            }

            // Favorite
            IconButton(
                onClick = onFavoriteToggle,
                modifier = Modifier.testTag("favorite_button")
            ) {
                Icon(
                    imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                    contentDescription = "Favorito",
                    tint = if (isFavorite) WalkmanPink else Color.White
                )
            }
        }

        Spacer(modifier = Modifier.weight(0.1f))

        // --- 8. Compact Volume Slider ---
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.VolumeUp, contentDescription = "Volumen", tint = WalkmanMutedText)
            Spacer(modifier = Modifier.width(10.dp))
            Slider(
                value = volume,
                onValueChange = onVolumeChange,
                valueRange = 0f..1f,
                colors = SliderDefaults.colors(
                    thumbColor = WalkmanPurple,
                    activeTrackColor = WalkmanPurple,
                    inactiveTrackColor = WalkmanMutedText.copy(alpha = 0.2f)
                ),
                modifier = Modifier.weight(1f).testTag("volume_slider")
            )
        }
    }
}
}

// --- EQUALIZER & SOUND ENHANCEMENT PANEL ---
@Composable
fun SoundEnhancementsDialog(
    viewModel: WalkmanViewModel,
    onDismiss: () -> Unit
) {
    val isClearAudioPlus by viewModel.isClearAudioPlus.collectAsStateWithLifecycle()
    val isDynamicNormalizer by viewModel.isDynamicNormalizer.collectAsStateWithLifecycle()

    val eqBass by viewModel.eqBass.collectAsStateWithLifecycle()
    val eqLowMid by viewModel.eqLowMid.collectAsStateWithLifecycle()
    val eqMid by viewModel.eqMid.collectAsStateWithLifecycle()
    val eqHighMid by viewModel.eqHighMid.collectAsStateWithLifecycle()
    val eqTreble by viewModel.eqTreble.collectAsStateWithLifecycle()
    val selectedPreset by viewModel.selectedPreset.collectAsStateWithLifecycle()

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = WalkmanDarkBg)
        ) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxWidth()
            ) {
                // Title
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        WalkmanWLogo(size = 28)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            "ECUALIZADOR PRO",
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.5.sp
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Cerrar", tint = Color.White)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Toggle ClearAudio+ (Sony original algorithm boost) & Normalizer
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = WalkmanSurface),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("ClearAudio+", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                Text("Nitidez auto", color = WalkmanMutedText, fontSize = 8.sp)
                            }
                            Switch(
                                checked = isClearAudioPlus,
                                onCheckedChange = { viewModel.setClearAudioPlus(it) },
                                modifier = Modifier.scale(0.8f),
                                colors = SwitchDefaults.colors(checkedThumbColor = WalkmanPink, checkedTrackColor = WalkmanPink.copy(alpha = 0.5f))
                            )
                        }
                    }

                    Card(
                        colors = CardDefaults.cardColors(containerColor = WalkmanSurface),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Normalizador", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                Text("Volumen estable", color = WalkmanMutedText, fontSize = 8.sp)
                            }
                            Switch(
                                checked = isDynamicNormalizer,
                                onCheckedChange = { viewModel.setDynamicNormalizer(it) },
                                modifier = Modifier.scale(0.8f),
                                colors = SwitchDefaults.colors(checkedThumbColor = WalkmanPink, checkedTrackColor = WalkmanPink.copy(alpha = 0.5f))
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // --- 1. Preset Selector Carousel ---
                Text(
                    text = "AJUSTES PREESTABLECIDOS",
                    color = WalkmanPink,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(6.dp))

                androidx.compose.foundation.lazy.LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(WalkmanViewModel.EqPreset.values()) { preset ->
                        val isSelected = selectedPreset == preset
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .background(
                                    if (isSelected) WalkmanPink else WalkmanSurface
                                )
                                .border(
                                    1.dp,
                                    if (isSelected) Color.White else WalkmanMutedText.copy(alpha = 0.15f),
                                    RoundedCornerShape(16.dp)
                                )
                                .clickable { viewModel.selectPreset(preset) }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                                .testTag("preset_${preset.name}")
                        ) {
                            Text(
                                text = preset.displayName,
                                color = if (isSelected) Color.White else WalkmanMutedText,
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // --- 2. Interactive Real-time Curve Graphic Visualizer ---
                Text(
                    text = "CURVA DE RESPUESTA DE FRECUENCIAS",
                    color = WalkmanMutedText,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(6.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(80.dp)
                        .background(WalkmanSurface.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                        .border(1.dp, WalkmanMutedText.copy(alpha = 0.12f), RoundedCornerShape(12.dp))
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val w = size.width
                        val h = size.height

                        // Draw horizontal center grid line (0 dB neutral)
                        drawLine(
                            color = WalkmanMutedText.copy(alpha = 0.15f),
                            start = Offset(0f, h / 2f),
                            end = Offset(w, h / 2f),
                            strokeWidth = 1.dp.toPx(),
                            pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(10f, 10f))
                        )

                        // 5 Points mapped coordinates
                        val points = listOf(
                            Offset(w * 0.1f, h * 0.1f + h * 0.8f * (2.0f - eqBass) / 2.0f),
                            Offset(w * 0.3f, h * 0.1f + h * 0.8f * (2.0f - eqLowMid) / 2.0f),
                            Offset(w * 0.5f, h * 0.1f + h * 0.8f * (2.0f - eqMid) / 2.0f),
                            Offset(w * 0.7f, h * 0.1f + h * 0.8f * (2.0f - eqHighMid) / 2.0f),
                            Offset(w * 0.9f, h * 0.1f + h * 0.8f * (2.0f - eqTreble) / 2.0f)
                        )

                        // Draw glowing gradient fill under curve
                        val fillPath = Path().apply {
                            moveTo(0f, h)
                            lineTo(points.first().x, h)

                            var prev = points.first()
                            lineTo(prev.x, prev.y)
                            for (i in 1 until points.size) {
                                val current = points[i]
                                val cx = (prev.x + current.x) / 2f
                                cubicTo(cx, prev.y, cx, current.y, current.x, current.y)
                                prev = current
                            }
                            lineTo(w, prev.y)
                            lineTo(w, h)
                            close()
                        }

                        drawPath(
                            path = fillPath,
                            brush = Brush.verticalGradient(
                                colors = listOf(WalkmanPink.copy(alpha = 0.3f), Color.Transparent),
                                startY = 0f,
                                endY = h
                            )
                        )

                        // Draw smooth line connecting points
                        val linePath = Path().apply {
                            var prev = points.first()
                            moveTo(0f, prev.y)
                            lineTo(prev.x, prev.y)
                            for (i in 1 until points.size) {
                                val current = points[i]
                                val cx = (prev.x + current.x) / 2f
                                cubicTo(cx, prev.y, cx, current.y, current.x, current.y)
                                prev = current
                            }
                            lineTo(w, prev.y)
                        }

                        drawPath(
                            path = linePath,
                            color = WalkmanPink,
                            style = Stroke(width = 3.dp.toPx(), cap = androidx.compose.ui.graphics.StrokeCap.Round)
                        )

                        // Draw bright glowing circles over the 5 frequencies
                        points.forEach { pt ->
                            drawCircle(
                                color = Color.White,
                                radius = 4.dp.toPx(),
                                center = pt
                            )
                            drawCircle(
                                color = WalkmanPink,
                                radius = 7.dp.toPx(),
                                center = pt,
                                style = Stroke(width = 1.5.dp.toPx())
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // --- 3. 5-Band Vertical Equalizer Faders Console ---
                Text(
                    text = "CONSOLA DE AJUSTE MANUAL",
                    color = WalkmanMutedText,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val bands = listOf(
                        Triple("60 Hz", eqBass, 0),
                        Triple("230 Hz", eqLowMid, 1),
                        Triple("910 Hz", eqMid, 2),
                        Triple("4 kHz", eqHighMid, 3),
                        Triple("14 kHz", eqTreble, 4)
                    )

                    bands.forEach { (label, value, index) ->
                        VerticalEqFader(
                            label = label,
                            value = value,
                            onValueChange = { viewModel.updateEqBand(index, it) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = WalkmanPink),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Guardar Configuración", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun VerticalEqFader(
    label: String,
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.width(54.dp)
    ) {
        // Label frequency on top
        Text(
            text = label,
            color = Color.White,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(6.dp))

        // Vertical track
        Box(
            modifier = Modifier
                .height(130.dp)
                .width(28.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(WalkmanSurface)
                .border(1.dp, WalkmanMutedText.copy(alpha = 0.1f), RoundedCornerShape(14.dp))
                .pointerInput(Unit) {
                    detectDragGestures { change, dragAmount ->
                        change.consume()
                        val pxHeight = size.height.toFloat()
                        if (pxHeight > 0) {
                            val valueDelta = -(dragAmount.y / pxHeight) * 2.0f
                            onValueChange((value + valueDelta).coerceIn(0.0f, 2.0f))
                        }
                    }
                }
                .pointerInput(Unit) {
                    detectTapGestures { offset ->
                        val pxHeight = size.height.toFloat()
                        if (pxHeight > 0) {
                            val newValue = ((pxHeight - offset.y) / pxHeight) * 2.0f
                            onValueChange(newValue.coerceIn(0.0f, 2.0f))
                        }
                    }
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height

                // Track center line
                drawLine(
                    color = WalkmanMutedText.copy(alpha = 0.2f),
                    start = Offset(w / 2f, 10.dp.toPx()),
                    end = Offset(w / 2f, h - 10.dp.toPx()),
                    strokeWidth = 3.dp.toPx(),
                    cap = androidx.compose.ui.graphics.StrokeCap.Round
                )

                // 0 dB center marker line
                drawLine(
                    color = WalkmanMutedText.copy(alpha = 0.4f),
                    start = Offset(w / 2f - 6.dp.toPx(), h / 2f),
                    end = Offset(w / 2f + 6.dp.toPx(), h / 2f),
                    strokeWidth = 1.5.dp.toPx()
                )

                val trackPadding = 12.dp.toPx()
                val trackHeight = h - 2 * trackPadding
                val thumbY = trackPadding + trackHeight * (2.0f - value) / 2.0f

                // Active track color highlight
                drawLine(
                    color = WalkmanPink,
                    start = Offset(w / 2f, h - trackPadding),
                    end = Offset(w / 2f, thumbY),
                    strokeWidth = 4.dp.toPx(),
                    cap = androidx.compose.ui.graphics.StrokeCap.Round
                )

                // Outer Glowing Ring of Thumb
                drawCircle(
                    color = WalkmanPink.copy(alpha = 0.3f),
                    radius = 11.dp.toPx(),
                    center = Offset(w / 2f, thumbY)
                )

                // Slider thumb
                drawCircle(
                    color = WalkmanPink,
                    radius = 8.dp.toPx(),
                    center = Offset(w / 2f, thumbY)
                )
                drawCircle(
                    color = Color.White,
                    radius = 3.5.dp.toPx(),
                    center = Offset(w / 2f, thumbY)
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Value label at bottom
        val dbValue = when {
            value > 1.05f -> "+${((value - 1.0f) * 10).toInt()}"
            value < 0.95f -> "-${((1.0f - value) * 10).toInt()}"
            else -> "0"
        }
        Text(
            text = "$dbValue dB",
            color = WalkmanYellowAccent,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

// Helper formatting function for song durations (mm:ss)
fun formatDuration(timeMs: Long): String {
    val totalSeconds = timeMs / 1000
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return String.format("%02d:%02d", minutes, seconds)
}

// Extended inline function helper to convert hex string colors to jetpack compose Color
fun Color.Companion.parse(hex: String): Color {
    return try {
        Color(android.graphics.Color.parseColor(hex))
    } catch (e: Exception) {
        Color.Magenta
    }
}
