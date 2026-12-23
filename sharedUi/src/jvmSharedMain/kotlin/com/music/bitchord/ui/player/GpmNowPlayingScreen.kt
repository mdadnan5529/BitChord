package com.music.bitchord.ui.player

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.zIndex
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DragHandle
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.HighQuality
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Subtitles
import androidx.compose.material.icons.rounded.ThumbDown
import androidx.compose.material.icons.rounded.ThumbDownOffAlt
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material.icons.rounded.ThumbUpOffAlt
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.music.bitchord.data.NerdStats
import com.music.bitchord.data.lyrics.LyricLine
import com.music.bitchord.data.lyrics.LyricsSource
import com.music.bitchord.data.model.LikeStatus
import com.music.bitchord.data.model.PLAYER_ART_PX
import com.music.bitchord.data.model.ROW_ART_PX
import com.music.bitchord.data.model.Song
import com.music.bitchord.data.model.artworkAt
import com.music.bitchord.playback.PlaybackPosition
import com.music.bitchord.ui.theme.GpmTokens
import com.music.bitchord.ui.theme.StatusBarIcons
import com.music.bitchord.ui.theme.stableStatusBarInsets
import kotlinx.coroutines.launch

private enum class GpmPlayerTab(val label: String) {
    PLAYER("PLAYER"),
    QUEUE("QUEUE"),
    INFO("INFO"),
}

/**
 * Classic Google Play Music (Material Design 1.0) Now Playing screen for
 * compact Android phones (`LocalGpmPhoneTheme`).
 *
 * Consumes BitChord's exact existing state models (`Song`, `PlaybackPosition`,
 * `LyricLine`, `NerdStats.current`, `LikeStatus`, queue callbacks) with zero
 * audio/business logic changes.
 */
@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
internal fun GpmNowPlayingScreen(
    song: Song,
    remoteArtUrl: String?,
    isPlaying: Boolean,
    isLoading: Boolean,
    position: PlaybackPosition,
    durationMs: Long,
    queue: List<Song>,
    queueIndex: Int,
    hasPrevious: Boolean,
    hasNext: Boolean,
    repeatMode: Int,
    shuffleEnabled: Boolean,
    likeStatus: LikeStatus,
    lyrics: List<LyricLine>?,
    lyricsSource: LyricsSource?,
    lyricsUnavailable: Boolean,
    onToggleLike: () -> Unit,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onSeek: (Long) -> Unit,
    onSeekFraction: (Float) -> Unit,
    onToggleShuffle: () -> Unit,
    onCycleRepeat: () -> Unit,
    onJumpTo: (Int) -> Unit,
    onRemoveFromQueue: (Int) -> Unit,
    onMoveInQueue: (Int, Int) -> Unit = { _, _ -> },
    onQueueDragActiveChange: (Boolean) -> Unit = {},
    onQueueAddAllToPlaylist: (List<Song>) -> Unit = {},
    onOpenMenu: () -> Unit,
    onOpenAlbum: (String) -> Unit,
    onOpenArtist: (browseId: String?, name: String) -> Unit,
    onCollapse: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    StatusBarIcons(dark = false)

    val nerdStats by NerdStats.current.collectAsStateWithLifecycle()
    val lyricsOffsetMs by PlayerSettings.lyricsOffsetMs.collectAsStateWithLifecycle()
    val playhead = rememberLyricPlayhead(position)
    val seekToLyric: (Long) -> Unit = { lineTimeMs ->
        onSeek(adjustedLyricsSeekTarget(lineTimeMs, lyricsOffsetMs))
    }

    val scope = rememberCoroutineScope()
    var activeTab by remember { mutableIntStateOf(GpmPlayerTab.PLAYER.ordinal) }
    var showPipelineDialog by remember { mutableStateOf(false) }
    val pipelineHaze = remember { dev.chrisbanes.haze.HazeState() }
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { 2 })

    Box(modifier = modifier.fillMaxSize()) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        // Solid #EF6C00 header bar with collapse, title, overflow, and ART/LYRICS/QUEUE/INFO tabs.
        Surface(
            color = GpmTokens.Orange,
            shadowElevation = 4.dp,
            shape = RectangleShape,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(GpmTokens.OrangeDark)
                        .windowInsetsPadding(stableStatusBarInsets()),
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .padding(horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = { onCollapse?.invoke() }) {
                        Icon(
                            imageVector = Icons.Rounded.KeyboardArrowDown,
                            contentDescription = "Collapse player",
                            tint = Color.White,
                        )
                    }
                    val showNowPlayingLabel = activeTab == GpmPlayerTab.PLAYER.ordinal && pagerState.currentPage == 0
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 4.dp),
                    ) {
                        if (showNowPlayingLabel) {
                            Text(
                                text = "Now Playing",
                                color = Color.White,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        } else {
                            Text(
                                text = song.title,
                                color = Color.White,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = song.artist,
                                color = Color.White.copy(alpha = 0.85f),
                                fontSize = 13.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.clickable { onOpenArtist(song.artistId, song.artist) },
                            )
                        }
                    }
                    IconButton(onClick = onOpenMenu) {
                        Icon(
                            imageVector = Icons.Rounded.MoreVert,
                            contentDescription = "Track options",
                            tint = Color.White,
                        )
                    }
                }

                TabRow(
                    selectedTabIndex = activeTab,
                    containerColor = GpmTokens.Orange,
                    contentColor = Color.White,
                    indicator = { positions ->
                        if (activeTab in positions.indices) {
                            TabRowDefaults.SecondaryIndicator(
                                modifier = Modifier.tabIndicatorOffset(positions[activeTab]),
                                height = 3.dp,
                                color = Color.White,
                            )
                        }
                    },
                    divider = {},
                ) {
                    GpmPlayerTab.entries.forEach { tab ->
                        val selected = tab.ordinal == activeTab
                        Tab(
                            selected = selected,
                            onClick = {
                                activeTab = tab.ordinal
                                if (tab == GpmPlayerTab.PLAYER) {
                                    scope.launch { pagerState.animateScrollToPage(0) }
                                }
                            },
                            text = {
                                Text(
                                    text = tab.label,
                                    fontSize = 12.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    letterSpacing = 0.6.sp,
                                    color = if (selected) Color.White else Color.White.copy(alpha = 0.72f),
                                )
                            },
                        )
                    }
                }
            }
        }

        // Main stage: swipeable Art/Lyrics pager inside PLAYER, or Queue, or Track Info/Telemetry.
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.background),
        ) {
            when (GpmPlayerTab.entries[activeTab]) {
                GpmPlayerTab.PLAYER -> {
                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier.fillMaxSize(),
                    ) { page ->
                        if (page == 0) {
                            GpmCoverPage(
                                song = song,
                                remoteArtUrl = remoteArtUrl,
                                nerdStats = nerdStats,
                                onOpenAlbum = onOpenAlbum,
                                onOpenArtist = onOpenArtist,
                                onSwipeHintClick = { scope.launch { pagerState.animateScrollToPage(1) } },
                            )
                        } else {
                            GpmLyricsPage(
                                song = song,
                                remoteArtUrl = remoteArtUrl,
                                nerdStats = nerdStats,
                                lyrics = lyrics,
                                lyricsSource = lyricsSource,
                                lyricsUnavailable = lyricsUnavailable,
                                playhead = playhead,
                                isPlaying = isPlaying,
                                onSeekToLine = seekToLyric,
                                onBackToCover = { scope.launch { pagerState.animateScrollToPage(0) } },
                            )
                        }
                    }
                }
                GpmPlayerTab.QUEUE -> {
                    GpmQueuePage(
                        queue = queue,
                        queueIndex = queueIndex,
                        onJumpTo = onJumpTo,
                        onRemoveFromQueue = onRemoveFromQueue,
                        onMoveInQueue = onMoveInQueue,
                        onQueueDragActiveChange = onQueueDragActiveChange,
                        onSaveQueueAsPlaylist = onQueueAddAllToPlaylist,
                    )
                }
                GpmPlayerTab.INFO -> {
                    GpmTrackInfoPage(
                        song = song,
                        nerdStats = nerdStats,
                        lyricsSource = lyricsSource,
                        onOpenAlbum = onOpenAlbum,
                        onOpenArtist = onOpenArtist,
                        onOpenPipeline = { showPipelineDialog = true },
                    )
                }
            }
        }

        // Flat solid neutral transport control deck with persistent #EF6C00 slider and play/pause FAB.
        Surface(
            color = MaterialTheme.colorScheme.surfaceVariant,
            shadowElevation = 6.dp,
            shape = RectangleShape,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 18.dp),
            ) {
                // Live source audio quality readout with extra vertical breathing room.
                GpmQualityBadgeRow(
                    song = song,
                    nerdStats = nerdStats,
                    modifier = Modifier.padding(bottom = 8.dp),
                )

                // Persistent #EF6C00 progress slider + timestamps.
                val livePositionMs = position.positionMs
                val safeDuration = durationMs.coerceAtLeast(1L)
                var isDragging by remember { mutableStateOf(false) }
                var dragFraction by remember { mutableFloatStateOf(0f) }
                val progress = if (isDragging) {
                    dragFraction
                } else {
                    (livePositionMs.toFloat() / safeDuration.toFloat()).coerceIn(0f, 1f)
                }

                Slider(
                    value = progress,
                    onValueChange = {
                        isDragging = true
                        dragFraction = it
                    },
                    onValueChangeFinished = {
                        isDragging = false
                        onSeekFraction(dragFraction)
                    },
                    thumb = {
                        Box(
                            modifier = Modifier
                                .size(14.dp)
                                .shadow(2.dp, CircleShape, clip = false)
                                .clip(CircleShape)
                                .background(GpmTokens.Orange),
                        )
                    },
                    track = { sliderState ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(3.dp)
                                .background(MaterialTheme.colorScheme.outline),
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(sliderState.value.coerceIn(0f, 1f))
                                    .height(3.dp)
                                    .background(GpmTokens.Orange),
                            )
                        }
                    },
                    colors = SliderDefaults.colors(
                        thumbColor = GpmTokens.Orange,
                        activeTrackColor = GpmTokens.Orange,
                        inactiveTrackColor = MaterialTheme.colorScheme.outline,
                    ),
                    modifier = Modifier.fillMaxWidth().height(28.dp),
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = formatGpmTime(if (isDragging) (dragFraction * safeDuration).toLong() else livePositionMs),
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = formatGpmTime(durationMs),
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                Spacer(Modifier.height(6.dp))

                // Secondary row: Shuffle, Thumbs Down, Thumbs Up, Repeat.
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = onToggleShuffle) {
                        Icon(
                            imageVector = Icons.Rounded.Shuffle,
                            contentDescription = "Shuffle",
                            tint = if (shuffleEnabled) GpmTokens.Orange else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    IconButton(onClick = onToggleLike) {
                        Icon(
                            imageVector = if (likeStatus == LikeStatus.DISLIKE) {
                                Icons.Rounded.ThumbDown
                            } else {
                                Icons.Rounded.ThumbDownOffAlt
                            },
                            contentDescription = "Dislike",
                            tint = if (likeStatus == LikeStatus.DISLIKE) {
                                GpmTokens.Orange
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                        )
                    }
                    IconButton(onClick = onToggleLike) {
                        Icon(
                            imageVector = if (likeStatus == LikeStatus.LIKE) {
                                Icons.Rounded.ThumbUp
                            } else {
                                Icons.Rounded.ThumbUpOffAlt
                            },
                            contentDescription = "Like",
                            tint = if (likeStatus == LikeStatus.LIKE) {
                                GpmTokens.Orange
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                        )
                    }
                    IconButton(onClick = onCycleRepeat) {
                        Icon(
                            imageVector = if (repeatMode == RepeatModes.ONE) {
                                Icons.Rounded.RepeatOne
                            } else {
                                Icons.Rounded.Repeat
                            },
                            contentDescription = "Repeat",
                            tint = if (repeatMode != RepeatModes.OFF) {
                                GpmTokens.Orange
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                        )
                    }
                }

                Spacer(Modifier.height(4.dp))

                // Primary transport row: Previous, circular #EF6C00 Play/Pause FAB, Next.
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(
                        onClick = onPrevious,
                        enabled = hasPrevious || livePositionMs > 0L,
                        modifier = Modifier.size(52.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SkipPrevious,
                            contentDescription = "Previous",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(34.dp),
                        )
                    }

                    FloatingActionButton(
                        onClick = onPlayPause,
                        shape = CircleShape,
                        containerColor = GpmTokens.Orange,
                        contentColor = Color.White,
                        elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 4.dp),
                        modifier = Modifier.size(64.dp),
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                color = Color.White,
                                strokeWidth = 3.dp,
                                modifier = Modifier.size(28.dp),
                            )
                        } else {
                            Icon(
                                imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = if (isPlaying) "Pause" else "Play",
                                tint = Color.White,
                                modifier = Modifier.size(36.dp),
                            )
                        }
                    }

                    IconButton(
                        onClick = onNext,
                        enabled = hasNext,
                        modifier = Modifier.size(52.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SkipNext,
                            contentDescription = "Next",
                            tint = MaterialTheme.colorScheme.onSurface.copy(alpha = if (hasNext) 1f else 0.38f),
                            modifier = Modifier.size(34.dp),
                        )
                    }
                }
            }
        }
    }
    if (showPipelineDialog) {
        AudioPipelineDialog(
            hazeState = pipelineHaze,
            isPlaying = isPlaying,
            onDismiss = { showPipelineDialog = false },
        )
    }
    }
}

@Composable
private fun GpmCoverPage(
    song: Song,
    remoteArtUrl: String?,
    nerdStats: NerdStats.Snapshot?,
    onOpenAlbum: (String) -> Unit,
    onOpenArtist: (browseId: String?, name: String) -> Unit,
    onSwipeHintClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        // Elevated geometric square album art card balanced for tall modern screens.
        Box(
            modifier = Modifier
                .fillMaxWidth(0.86f)
                .weight(1f, fill = false)
                .aspectRatio(1f)
                .shadow(elevation = 4.dp, shape = GpmTokens.CardShape, clip = false)
                .clip(GpmTokens.CardShape)
                .background(MaterialTheme.colorScheme.surfaceVariant),
        ) {
            AsyncImage(
                model = remoteArtUrl?.artworkAt(PLAYER_ART_PX) ?: song.thumbnailUrl?.artworkAt(PLAYER_ART_PX),
                contentDescription = song.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }

        Spacer(Modifier.height(14.dp))

        Text(
            text = song.title,
            fontSize = 20.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = buildString {
                append(song.artist)
                if (!song.albumName.isNullOrBlank()) {
                    append(" — ")
                    append(song.albumName)
                }
            },
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.clickable {
                val albumId = song.albumId
                if (!albumId.isNullOrBlank()) {
                    onOpenAlbum(albumId)
                } else {
                    onOpenArtist(song.artistId, song.artist)
                }
            },
        )

        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier
                .clip(GpmTokens.CardShape)
                .clickable(onClick = onSwipeHintClick)
                .padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Rounded.Subtitles,
                contentDescription = null,
                tint = GpmTokens.Orange,
                modifier = Modifier.size(16.dp),
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = "Swipe left for lyrics",
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = GpmTokens.Orange,
            )
        }

        // Compact page dots matching horizontal pager.
        Spacer(Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Box(Modifier.size(6.dp).clip(CircleShape).background(GpmTokens.Orange))
            Box(Modifier.size(6.dp).clip(CircleShape).background(MaterialTheme.colorScheme.outline))
        }

        // Surface live telemetry line silently if user wants quick glance below cover.
        val quickCodec = formatQualitySummary(nerdStats)
        if (quickCodec != null) {
            Spacer(Modifier.height(6.dp))
            Text(
                text = quickCodec,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun GpmLyricsPage(
    song: Song,
    remoteArtUrl: String?,
    nerdStats: NerdStats.Snapshot?,
    lyrics: List<LyricLine>?,
    lyricsSource: LyricsSource?,
    lyricsUnavailable: Boolean,
    playhead: LyricPlayhead,
    isPlaying: Boolean,
    onSeekToLine: (Long) -> Unit,
    onBackToCover: () -> Unit,
) {
    val qualityBadge = formatQualitySummary(nerdStats)
        ?: song.sourceQuality?.takeIf(String::isNotBlank)?.uppercase()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF212121)),
    ) {
        // Pinned Compact Mini-Header — tap to smoothly return to the full album cover.
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF262626))
                .clickable(onClick = onBackToCover)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AsyncImage(
                model = remoteArtUrl?.artworkAt(ROW_ART_PX) ?: song.thumbnailUrl?.artworkAt(ROW_ART_PX),
                contentDescription = song.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(48.dp)
                    .clip(GpmTokens.CardShape)
                    .background(Color(0xFF333333)),
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = song.title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(2.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = song.artist,
                        fontSize = 13.sp,
                        color = Color(0xFFB0B0B0),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    if (!qualityBadge.isNullOrBlank()) {
                        Text(
                            text = qualityBadge.uppercase(),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFFB0B0B0),
                            maxLines = 1,
                            modifier = Modifier
                                .clip(GpmTokens.CardShape)
                                .border(1.dp, Color(0xFF555555), GpmTokens.CardShape)
                                .padding(horizontal = 4.dp, vertical = 1.dp),
                        )
                    }
                }
            }
        }
        HorizontalDivider(thickness = 1.dp, color = Color(0xFF333333))

        // Scrollable Synced Lyrics Stream occupying the remaining height.
        if (!lyrics.isNullOrEmpty()) {
            LyricsPanel(
                lines = lyrics,
                trackKey = song.videoId,
                playhead = playhead,
                looking = false,
                isPlaying = isPlaying,
                onSeekToLine = onSeekToLine,
                controlsOpen = true,
                onRevealControls = {},
                onHideControls = {},
                centerFocus = true,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .background(Color(0xFF212121)),
            )
            if (lyricsSource != null) {
                Text(
                    text = "Lyrics: ${lyricsSource.label}",
                    fontSize = 11.sp,
                    color = Color(0xFF888888),
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 6.dp),
                )
            }
        } else {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = if (lyricsUnavailable) "No lyrics available for this track" else "Loading lyrics...",
                    color = Color(0xFF888888),
                    fontSize = 14.sp,
                )
            }
        }
    }
}

@Composable
private fun GpmQueuePage(
    queue: List<Song>,
    queueIndex: Int,
    onJumpTo: (Int) -> Unit,
    onRemoveFromQueue: (Int) -> Unit,
    onMoveInQueue: (Int, Int) -> Unit,
    onQueueDragActiveChange: (Boolean) -> Unit,
    onSaveQueueAsPlaylist: (List<Song>) -> Unit,
) {
    if (queue.isEmpty()) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(
                text = "Queue is empty",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 14.sp,
            )
        }
        return
    }

    val density = LocalDensity.current
    val rowHeightPx = with(density) { 58.dp.toPx() }
    var draggingIndex by remember { mutableStateOf<Int?>(null) }
    var dragOffsetY by remember { mutableFloatStateOf(0f) }

    Column(modifier = Modifier.fillMaxSize()) {
        // Compact queue action strip with Save Queue as Playlist button.
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF262626))
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "${queue.size} tracks in queue",
                fontSize = 12.sp,
                color = Color(0xFFB0B0B0),
            )
            Surface(
                color = GpmTokens.Orange,
                shape = GpmTokens.CardShape,
                modifier = Modifier.clickable { onSaveQueueAsPlaylist(queue) },
            ) {
                Text(
                    text = "SAVE AS PLAYLIST",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                )
            }
        }
        HorizontalDivider(thickness = 1.dp, color = Color(0xFF333333))

        LazyColumn(
            contentPadding = PaddingValues(top = 4.dp, bottom = 12.dp),
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
        ) {
            itemsIndexed(queue, key = { idx, s -> "${s.videoId}-${s.queueEntryId ?: idx}" }) { index, item ->
                val current = index == queueIndex
                val isDragging = draggingIndex == index
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .zIndex(if (isDragging) 1f else 0f)
                        .graphicsLayer {
                            translationY = if (isDragging) dragOffsetY else 0f
                        }
                        .background(
                            when {
                                isDragging -> Color(0xFF3A3A3A)
                                current -> GpmTokens.Orange.copy(alpha = 0.14f)
                                else -> MaterialTheme.colorScheme.surfaceVariant
                            },
                        )
                        .clickable { onJumpTo(index) }
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .pointerInput(index, queue.size) {
                                detectVerticalDragGestures(
                                    onDragStart = {
                                        draggingIndex = index
                                        dragOffsetY = 0f
                                        onQueueDragActiveChange(true)
                                    },
                                    onDragEnd = {
                                        draggingIndex = null
                                        dragOffsetY = 0f
                                        onQueueDragActiveChange(false)
                                    },
                                    onDragCancel = {
                                        draggingIndex = null
                                        dragOffsetY = 0f
                                        onQueueDragActiveChange(false)
                                    },
                                    onVerticalDrag = { change, dragAmount ->
                                        change.consume()
                                        val active = draggingIndex ?: return@detectVerticalDragGestures
                                        dragOffsetY += dragAmount
                                        val steps = (dragOffsetY / rowHeightPx).toInt()
                                        if (steps != 0) {
                                            val target = (active + steps).coerceIn(0, queue.lastIndex)
                                            if (target != active) {
                                                onMoveInQueue(active, target)
                                                draggingIndex = target
                                                dragOffsetY -= (target - active) * rowHeightPx
                                            }
                                        }
                                    },
                                )
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DragHandle,
                            contentDescription = "Reorder track",
                            tint = if (isDragging) GpmTokens.Orange else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    Spacer(Modifier.width(6.dp))
                    if (current) {
                        Icon(
                            imageVector = Icons.Rounded.GraphicEq,
                            contentDescription = "Playing",
                            tint = GpmTokens.Orange,
                            modifier = Modifier.size(20.dp),
                        )
                    } else {
                        AsyncImage(
                            model = item.thumbnailUrl?.artworkAt(ROW_ART_PX),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(40.dp)
                                .background(MaterialTheme.colorScheme.outline),
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = item.title,
                            fontSize = 14.sp,
                            fontWeight = if (current) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (current) GpmTokens.Orange else MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = item.artist,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    if (!current) {
                        IconButton(onClick = { onRemoveFromQueue(index) }) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Remove from queue",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
                HorizontalDivider(thickness = 1.dp, color = Color(0xFF333333))
            }
        }
    }
}

@Composable
private fun GpmTrackInfoPage(
    song: Song,
    nerdStats: NerdStats.Snapshot?,
    lyricsSource: LyricsSource?,
    onOpenAlbum: (String) -> Unit,
    onOpenArtist: (browseId: String?, name: String) -> Unit,
    onOpenPipeline: () -> Unit,
) {
    val outputFormat by PlayerPlatform.host.outputFormat.collectAsStateWithLifecycle()
    val outputs = rememberAudioOutputs()
    val activeOutput = outputs.firstOrNull { it.isActive }
    val outputKindLabel = when (activeOutput?.kind) {
        AudioOutputKind.USB -> "USB DAC (Direct/Digital)"
        AudioOutputKind.WIRED -> "Wired Headphones / Line Out"
        AudioOutputKind.BLUETOOTH -> when (activeOutput.form) {
            BluetoothForm.BUDS -> "Bluetooth Earbuds (A2DP)"
            BluetoothForm.HEADPHONES -> "Bluetooth Headphones (A2DP)"
            BluetoothForm.SPEAKER -> "Bluetooth Speaker (A2DP)"
            BluetoothForm.CAR -> "Bluetooth Car Audio (A2DP)"
            BluetoothForm.UNKNOWN -> "Bluetooth Audio (A2DP)"
        }
        AudioOutputKind.HDMI -> "HDMI Digital Audio"
        AudioOutputKind.PHONE -> "Phone Speaker"
        AudioOutputKind.OTHER -> "External Audio Output"
        null -> "Default System Output"
    }
    val routingMode = when {
        outputFormat.bitPerfect -> "Bit-Perfect Exclusive"
        outputFormat.dacLimited -> "Exclusive (DAC-Limited Conversion)"
        activeOutput?.kind == AudioOutputKind.USB -> "Android Shared Mixer → USB DAC"
        activeOutput?.kind == AudioOutputKind.BLUETOOTH -> "Encoded Bluetooth Transport"
        else -> "Android Shared Audio Mixer"
    }
    val routingExplanation = when {
        outputFormat.bitPerfect ->
            "Audio samples bypass the Android system mixer and are sent bit-for-bit directly to your DAC at the track's native format."
        outputFormat.dacLimited ->
            "Audio bypasses the Android mixer directly to your USB DAC, converted to the highest format the DAC hardware accepts."
        activeOutput?.kind == AudioOutputKind.USB ->
            "Audio passes through the Android system mixer before being sent over USB to the connected DAC."
        activeOutput?.kind == AudioOutputKind.BLUETOOTH ->
            "Decoded PCM audio is re-encoded by Android's Bluetooth stack and transmitted wirelessly to the active sink."
        else ->
            "Decoded PCM audio is routed through Android's standard AudioFlinger mixer to the active output hardware."
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        GpmInfoCard(title = "Track Metadata") {
            GpmInfoRow("Title", song.title)
            GpmInfoRow("Artist", song.artist) { onOpenArtist(song.artistId, song.artist) }
            song.albumName?.takeIf(String::isNotBlank)?.let { album ->
                GpmInfoRow("Album", album) { song.albumId?.let(onOpenAlbum) }
            }
            if (lyricsSource != null) {
                GpmInfoRow("Lyrics Provider", lyricsSource.label)
            }
            song.sourceQuality?.takeIf(String::isNotBlank)?.let { q ->
                GpmInfoRow("Offered Quality", q)
            }
        }

        GpmInfoCard(title = "Audio Stream Telemetry (Stats for Nerds)") {
            if (nerdStats == null) {
                Text(
                    text = "Measuring active audio stream...",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                val tier = when {
                    nerdStats.isDolbyAtmos -> "Dolby Atmos"
                    nerdStats.isHiRes -> "Hi-Res Lossless"
                    nerdStats.isLossless -> "Lossless"
                    nerdStats.isHiQuality -> "High Quality"
                    nerdStats.isMediumQuality -> "Standard"
                    nerdStats.isLowQuality -> "Low Bitrate"
                    else -> "Measured"
                }
                GpmInfoRow("Quality Tier", tier)
                NerdStats.codecLabel(nerdStats.mimeType)?.let { GpmInfoRow("Codec", it) }
                nerdStats.container?.let { GpmInfoRow("Container", it) }
                nerdStats.bitDepth?.let { GpmInfoRow("Bit Depth", "$it-bit") }
                nerdStats.sampleRateHz?.let { hz ->
                    val label = NerdStats.megahertzLabel(hz) ?: "${hz / 1000.0} kHz"
                    GpmInfoRow("Sample Rate", label)
                }
                nerdStats.channels?.let { GpmInfoRow("Channels", "$it ch") }
                nerdStats.bitrateKbps?.let { GpmInfoRow("Encoded Bitrate", "$it kbps") }
                nerdStats.pcmDataRateKbps?.let { GpmInfoRow("PCM Throughput", "$it kbps") }
                nerdStats.sourceName?.let { GpmInfoRow("Source", it) }
                if (nerdStats.downgraded) {
                    Text(
                        text = "Warning: Stream arrived below claimed source spec.",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = GpmTokens.Orange,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                }
            }
        }

        GpmInfoCard(title = "Sound Output & DAC Routing") {
            GpmInfoRow(
                "Output Device",
                activeOutput?.name?.takeIf(String::isNotBlank) ?: outputKindLabel,
            )
            GpmInfoRow("Device Type", outputKindLabel)
            GpmInfoRow("Routing Path", routingMode)
            if (outputFormat.summary.isNotBlank()) {
                GpmInfoRow("Output Format", outputFormat.summary)
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = routingExplanation,
                fontSize = 12.sp,
                lineHeight = 17.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(10.dp))
            Surface(
                color = GpmTokens.Orange,
                shape = GpmTokens.CardShape,
                shadowElevation = 2.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onOpenPipeline),
            ) {
                Text(
                    text = "VIEW FULL AUDIO SIGNAL PIPELINE",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.6.sp,
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(vertical = 10.dp),
                )
            }
        }
    }
}

@Composable
private fun GpmInfoCard(
    title: String,
    content: @Composable () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(elevation = 2.dp, shape = GpmTokens.CardShape, clip = false)
            .clip(GpmTokens.CardShape)
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(14.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Rounded.Info,
                contentDescription = null,
                tint = GpmTokens.Orange,
                modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = title,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = GpmTokens.Orange,
            )
        }
        HorizontalDivider(
            modifier = Modifier.padding(vertical = 8.dp),
            color = MaterialTheme.colorScheme.outline,
        )
        content()
    }
}

@Composable
private fun GpmInfoRow(
    label: String,
    value: String,
    onClick: (() -> Unit)? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.width(12.dp))
        Text(
            text = value,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = if (onClick != null) GpmTokens.Orange else MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun GpmQualityBadgeRow(
    song: Song,
    nerdStats: NerdStats.Snapshot?,
    modifier: Modifier = Modifier,
) {
    val label = formatQualitySummary(nerdStats)
        ?: song.sourceQuality?.takeIf(String::isNotBlank)?.uppercase()
        ?: return
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Icons.Rounded.HighQuality,
            contentDescription = null,
            tint = if (nerdStats?.isLossless == true || nerdStats?.isHiRes == true) {
                GpmTokens.Orange
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
            modifier = Modifier.size(15.dp),
        )
        Spacer(Modifier.width(4.dp))
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.5.sp,
            color = if (nerdStats?.isLossless == true || nerdStats?.isHiRes == true) {
                GpmTokens.Orange
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

private fun formatQualitySummary(stats: NerdStats.Snapshot?): String? {
    if (stats == null) return null
    val parts = mutableListOf<String>()
    when {
        stats.isDolbyAtmos -> parts += "DOLBY ATMOS"
        stats.isHiRes -> parts += "HI-RES LOSSLESS"
        stats.isLossless -> parts += "LOSSLESS"
        stats.isHiQuality -> parts += "HIGH QUALITY"
    }
    NerdStats.codecLabel(stats.mimeType)?.let { parts += it }
    val bitDepth = stats.bitDepth
    val sampleRateHz = stats.sampleRateHz
    if (bitDepth != null && sampleRateHz != null) {
        val khz = NerdStats.megahertzLabel(sampleRateHz) ?: "${sampleRateHz / 1000.0} kHz"
        parts += "$bitDepth-bit/$khz"
    } else if (stats.bitrateKbps != null) {
        parts += "${stats.bitrateKbps} kbps"
    }
    return parts.takeIf { it.isNotEmpty() }?.joinToString(" · ")
}

private fun formatGpmTime(ms: Long): String {
    val totalSeconds = (ms.coerceAtLeast(0L) / 1000L)
    val minutes = totalSeconds / 60L
    val seconds = totalSeconds % 60L
    return "$minutes:${seconds.toString().padStart(2, '0')}"
}
