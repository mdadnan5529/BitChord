package com.music.bitchord.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.music.bitchord.data.LocalMediaRepository
import com.music.bitchord.data.model.CARD_ART_PX
import com.music.bitchord.data.model.ROW_ART_PX
import com.music.bitchord.data.model.Song
import com.music.bitchord.data.model.artworkAt
import com.music.bitchord.ui.theme.GpmTokens

private enum class GpmLocalView(val label: String) {
    SONGS("SONGS"),
    ALBUMS("ALBUMS"),
    ARTISTS("ARTISTS"),
}

private data class LocalAlbumGroup(
    val title: String,
    val artist: String,
    val thumbnailUrl: String?,
    val songs: List<Song>,
)

private data class LocalArtistGroup(
    val name: String,
    val albumCount: Int,
    val thumbnailUrl: String?,
    val songs: List<Song>,
)

/**
 * Aesthetic classic Google Play Music **LOCAL** music tab.
 *
 * Displays on-device tracks with album art, album/artist groupings, quick
 * search filtering, live library summary stats, quality badges, and
 * Shuffle / Play All controls — styled strictly in Material Design 1.0 cards.
 */
@Composable
fun GpmLocalMusicTab(
    currentSongId: String?,
    isPlaying: Boolean,
    contentPadding: PaddingValues,
    onPlaySongs: (songs: List<Song>, startIndex: Int) -> Unit,
    onShuffleSongs: (songs: List<Song>) -> Unit,
    onSongMore: (Song) -> Unit,
    onRequestPermission: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var hasPermission by remember { mutableStateOf(LocalMediaRepository.hasStoragePermission(context)) }
    var loading by remember { mutableStateOf(true) }
    var songs by remember { mutableStateOf<List<Song>>(emptyList()) }
    var viewMode by rememberSaveable { mutableStateOf(GpmLocalView.SONGS) }
    var filterQuery by rememberSaveable { mutableStateOf("") }
    var selectedAlbum by rememberSaveable { mutableStateOf<String?>(null) }

    LaunchedEffect(hasPermission) {
        hasPermission = LocalMediaRepository.hasStoragePermission(context)
        loading = true
        songs = runCatching { LocalMediaRepository.getLocalMusic(context) }.getOrDefault(emptyList())
        loading = false
    }

    val albums = remember(songs) {
        songs
            .groupBy { it.albumName?.takeIf(String::isNotBlank) ?: "Unknown Album" }
            .entries
            .sortedBy { it.key.lowercase() }
            .map { (albumTitle, tracks) ->
                LocalAlbumGroup(
                    title = albumTitle,
                    artist = tracks.firstOrNull()?.artist?.ifBlank { "Unknown Artist" } ?: "Unknown Artist",
                    thumbnailUrl = tracks.firstNotNullOfOrNull { it.thumbnailUrl },
                    songs = tracks,
                )
            }
    }

    val artists = remember(songs) {
        songs
            .groupBy { it.artist.takeIf(String::isNotBlank) ?: "Unknown Artist" }
            .entries
            .sortedBy { it.key.lowercase() }
            .map { (artistName, tracks) ->
                val albumCount = tracks.mapNotNull { it.albumName?.takeIf(String::isNotBlank) }.distinct().size
                LocalArtistGroup(
                    name = artistName,
                    albumCount = albumCount.coerceAtLeast(1),
                    thumbnailUrl = tracks.firstNotNullOfOrNull { it.thumbnailUrl },
                    songs = tracks,
                )
            }
    }

    val losslessCount = remember(songs) {
        songs.count { s ->
            val q = s.sourceQuality?.uppercase().orEmpty()
            q.contains("FLAC") || q.contains("ALAC") || q.contains("WAV") || q.contains("LOSSLESS") || q.contains("HI-RES")
        }
    }

    val filteredSongs = remember(songs, filterQuery, selectedAlbum) {
        val q = filterQuery.trim().lowercase()
        songs.filter { s ->
            val albumOk = selectedAlbum == null ||
                (s.albumName?.takeIf(String::isNotBlank) ?: "Unknown Album") == selectedAlbum
            val queryOk = q.isEmpty() ||
                s.title.lowercase().contains(q) ||
                s.artist.lowercase().contains(q) ||
                (s.albumName?.lowercase()?.contains(q) == true)
            albumOk && queryOk
        }
    }

    val filteredAlbums = remember(albums, filterQuery) {
        val q = filterQuery.trim().lowercase()
        if (q.isEmpty()) albums
        else albums.filter { it.title.lowercase().contains(q) || it.artist.lowercase().contains(q) }
    }

    val filteredArtists = remember(artists, filterQuery) {
        val q = filterQuery.trim().lowercase()
        if (q.isEmpty()) artists
        else artists.filter { it.name.lowercase().contains(q) }
    }

    if (loading) {
        Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = GpmTokens.Orange)
        }
        return
    }

    if (!hasPermission && songs.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(3.dp, GpmTokens.CardShape, clip = false)
                    .clip(GpmTokens.CardShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Icon(
                    imageVector = Icons.Rounded.FolderOpen,
                    contentDescription = null,
                    tint = GpmTokens.Orange,
                    modifier = Modifier.size(48.dp),
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "Local Music Access",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Allow audio storage access to browse and play tracks stored on your device.",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(16.dp))
                Surface(
                    color = GpmTokens.Orange,
                    shape = GpmTokens.CardShape,
                    shadowElevation = 2.dp,
                    modifier = Modifier.clickable {
                        onRequestPermission()
                    },
                ) {
                    Text(
                        text = "GRANT ACCESS",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.6.sp,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 10.dp),
                    )
                }
            }
        }
        return
    }

    if (songs.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = Icons.Rounded.MusicNote,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(48.dp),
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "No local audio files found",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Add music files to your device to see them here.",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
        }
        return
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(
            start = 10.dp,
            end = 10.dp,
            top = contentPadding.calculateTopPadding() + 4.dp,
            bottom = contentPadding.calculateBottomPadding() + 12.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        // Aesthetic Hero Stats Card with GPM orange header accent strip.
        item(key = "local-hero") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(3.dp, GpmTokens.CardShape, clip = false)
                    .clip(GpmTokens.CardShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant),
            ) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .background(GpmTokens.Orange),
                )
                Column(Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(GpmTokens.CardShape)
                                .background(GpmTokens.Orange),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MusicNote,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(28.dp),
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = "On Device Music",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = buildString {
                                    append("${songs.size} tracks")
                                    append(" · ${albums.size} albums")
                                    append(" · ${artists.size} artists")
                                    if (losslessCount > 0) append(" · $losslessCount lossless")
                                },
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Surface(
                            color = GpmTokens.Orange,
                            shape = GpmTokens.CardShape,
                            shadowElevation = 2.dp,
                            modifier = Modifier
                                .weight(1f)
                                .clickable { onShuffleSongs(filteredSongs.ifEmpty { songs }) },
                        ) {
                            Row(
                                modifier = Modifier.padding(vertical = 10.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(Icons.Rounded.Shuffle, null, tint = Color.White, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "SHUFFLE ALL",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.6.sp,
                                    color = Color.White,
                                )
                            }
                        }
                        Surface(
                            color = MaterialTheme.colorScheme.background,
                            shape = GpmTokens.CardShape,
                            modifier = Modifier
                                .weight(1f)
                                .border(1.dp, GpmTokens.Orange, GpmTokens.CardShape)
                                .clickable { onPlaySongs(filteredSongs.ifEmpty { songs }, 0) },
                        ) {
                            Row(
                                modifier = Modifier.padding(vertical = 10.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(Icons.Rounded.PlayArrow, null, tint = GpmTokens.Orange, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "PLAY ALL",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.6.sp,
                                    color = GpmTokens.Orange,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Inline search bar + Songs / Albums / Artists segmented filter chips.
        item(key = "local-controls") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(1.dp, GpmTokens.CardShape, clip = false)
                        .clip(GpmTokens.CardShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Box(Modifier.weight(1f)) {
                        if (filterQuery.isEmpty()) {
                            Text(
                                text = "Filter local tracks, albums, or artists...",
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        BasicTextField(
                            value = filterQuery,
                            onValueChange = { filterQuery = it },
                            singleLine = true,
                            textStyle = TextStyle(
                                color = MaterialTheme.colorScheme.onSurface,
                                fontSize = 13.sp,
                            ),
                            cursorBrush = SolidColor(GpmTokens.Orange),
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    if (filterQuery.isNotEmpty()) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Clear filter",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .size(18.dp)
                                .clickable { filterQuery = "" },
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    GpmLocalView.entries.forEach { mode ->
                        val active = viewMode == mode && selectedAlbum == null
                        Surface(
                            color = if (active) GpmTokens.Orange else MaterialTheme.colorScheme.surfaceVariant,
                            shape = GpmTokens.CardShape,
                            shadowElevation = if (active) 2.dp else 1.dp,
                            modifier = Modifier
                                .weight(1f)
                                .clickable {
                                    selectedAlbum = null
                                    viewMode = mode
                                },
                        ) {
                            Text(
                                text = mode.label,
                                fontSize = 12.sp,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                letterSpacing = 0.6.sp,
                                color = if (active) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(vertical = 8.dp),
                            )
                        }
                    }
                }

                if (selectedAlbum != null) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(GpmTokens.CardShape)
                            .background(GpmTokens.Orange.copy(alpha = 0.12f))
                            .clickable { selectedAlbum = null }
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Rounded.Album, null, tint = GpmTokens.Orange, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Album: $selectedAlbum (tap to clear)",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = GpmTokens.Orange,
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Icon(Icons.Rounded.Close, null, tint = GpmTokens.Orange, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }

        when {
            selectedAlbum != null || viewMode == GpmLocalView.SONGS -> {
                itemsIndexed(
                    items = filteredSongs,
                    key = { idx, s -> "local-song-${s.videoId}-$idx" },
                ) { index, song ->
                    val isCurrent = song.videoId == currentSongId
                    GpmLocalTrackCard(
                        song = song,
                        isCurrent = isCurrent,
                        isPlaying = isCurrent && isPlaying,
                        onClick = { onPlaySongs(filteredSongs, index) },
                        onMore = { onSongMore(song) },
                    )
                }
            }
            viewMode == GpmLocalView.ALBUMS -> {
                val rows = filteredAlbums.chunked(2)
                itemsIndexed(
                    items = rows,
                    key = { idx, _ -> "local-album-row-$idx" },
                ) { _, pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        pair.forEach { album ->
                            GpmLocalAlbumCard(
                                album = album,
                                onClick = {
                                    selectedAlbum = album.title
                                    viewMode = GpmLocalView.SONGS
                                },
                                onPlay = { onPlaySongs(album.songs, 0) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }
            viewMode == GpmLocalView.ARTISTS -> {
                itemsIndexed(
                    items = filteredArtists,
                    key = { idx, a -> "local-artist-${a.name}-$idx" },
                ) { _, artist ->
                    GpmLocalArtistCard(
                        artist = artist,
                        onClick = { onPlaySongs(artist.songs, 0) },
                    )
                }
            }
        }
    }
}

@Composable
private fun GpmLocalTrackCard(
    song: Song,
    isCurrent: Boolean,
    isPlaying: Boolean,
    onClick: () -> Unit,
    onMore: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(2.dp, GpmTokens.CardShape, clip = false)
            .clip(GpmTokens.CardShape)
            .background(
                if (isCurrent) GpmTokens.Orange.copy(alpha = 0.12f)
                else MaterialTheme.colorScheme.surfaceVariant,
            )
            .clickable(onClick = onClick)
            .padding(start = 8.dp, top = 8.dp, bottom = 8.dp, end = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(52.dp)
                .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
            contentAlignment = Alignment.Center,
        ) {
            if (!song.thumbnailUrl.isNullOrBlank()) {
                AsyncImage(
                    model = song.thumbnailUrl?.artworkAt(ROW_ART_PX),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                Icon(
                    imageVector = Icons.Rounded.MusicNote,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(24.dp),
                )
            }
            if (isCurrent && isPlaying) {
                Box(
                    Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.45f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.GraphicEq,
                        contentDescription = "Playing",
                        tint = GpmTokens.Orange,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = song.title,
                fontSize = 14.sp,
                fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                color = if (isCurrent) GpmTokens.Orange else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = buildString {
                    append(song.artist.ifBlank { "Unknown Artist" })
                    song.albumName?.takeIf(String::isNotBlank)?.let {
                        append(" · ")
                        append(it)
                    }
                },
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Row(
                modifier = Modifier.padding(top = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                song.durationText?.takeIf(String::isNotBlank)?.let { dur ->
                    Text(
                        text = dur,
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                song.sourceQuality?.takeIf(String::isNotBlank)?.let { q ->
                    Text(
                        text = q.uppercase(),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = GpmTokens.Orange,
                        modifier = Modifier
                            .border(0.5.dp, GpmTokens.Orange, GpmTokens.CardShape)
                            .padding(horizontal = 4.dp, vertical = 1.dp),
                    )
                }
            }
        }
        IconButton(onClick = onMore) {
            Icon(
                imageVector = Icons.Rounded.MoreVert,
                contentDescription = "Track options",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun GpmLocalAlbumCard(
    album: LocalAlbumGroup,
    onClick: () -> Unit,
    onPlay: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .shadow(3.dp, GpmTokens.CardShape, clip = false)
            .clip(GpmTokens.CardShape)
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .clickable(onClick = onClick),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
            contentAlignment = Alignment.Center,
        ) {
            if (!album.thumbnailUrl.isNullOrBlank()) {
                AsyncImage(
                    model = album.thumbnailUrl.artworkAt(CARD_ART_PX),
                    contentDescription = album.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                Icon(
                    imageVector = Icons.Rounded.Album,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(40.dp),
                )
            }
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(8.dp)
                    .size(34.dp)
                    .shadow(2.dp, CircleShape)
                    .clip(CircleShape)
                    .background(GpmTokens.Orange)
                    .clickable(onClick = onPlay),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = "Play album",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
        Column(Modifier.padding(10.dp)) {
            Text(
                text = album.title,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = "${album.artist} · ${album.songs.size} tracks",
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun GpmLocalArtistCard(
    artist: LocalArtistGroup,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(2.dp, GpmTokens.CardShape, clip = false)
            .clip(GpmTokens.CardShape)
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(GpmTokens.Orange.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center,
        ) {
            if (!artist.thumbnailUrl.isNullOrBlank()) {
                AsyncImage(
                    model = artist.thumbnailUrl.artworkAt(ROW_ART_PX),
                    contentDescription = artist.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                Icon(
                    imageVector = Icons.Rounded.Person,
                    contentDescription = null,
                    tint = GpmTokens.Orange,
                    modifier = Modifier.size(26.dp),
                )
            }
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = artist.name,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = "${artist.songs.size} tracks · ${artist.albumCount} albums",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        IconButton(onClick = onClick) {
            Icon(
                imageVector = Icons.Rounded.PlayArrow,
                contentDescription = "Play artist",
                tint = GpmTokens.Orange,
            )
        }
    }
}
