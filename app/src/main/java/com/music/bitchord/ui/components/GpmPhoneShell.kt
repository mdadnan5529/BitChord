package com.music.bitchord.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Radio
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.music.bitchord.data.model.Account
import com.music.bitchord.ui.theme.GpmTokens
import com.music.bitchord.ui.theme.stableStatusBarInsets
import kotlinx.coroutines.launch

/** Top sliding tabs for the classic Google Play Music phone shell. */
enum class GpmTopTab(val label: String) {
    HOME("HOME"),
    LIBRARY("LIBRARY"),
    PLAYLISTS("PLAYLISTS"),
    LOCAL("LOCAL"),
    DOWNLOADS("DOWNLOADS"),
}

/**
 * Classic Google Play Music (Material Design 1.0) Android phone shell:
 * - Solid `#EF6C00` Top App Bar with hamburger/back, search, and overflow actions
 * - Left-side `ModalNavigationDrawer` for secondary destinations and settings
 * - Sliding `TabRow` with uppercase labels (adapts automatically in Offline Mode Only)
 * - Zero bottom navigation bar and zero Haze/frosted-glass blur
 */
@Composable
fun GpmPhoneShell(
    title: String,
    account: Account?,
    selectedTab: GpmTopTab,
    showTabs: Boolean,
    showBack: Boolean,
    offlineOnly: Boolean,
    onToggleOfflineOnly: (Boolean) -> Unit,
    onBack: () -> Unit,
    onSelectTopTab: (GpmTopTab) -> Unit,
    onOpenSearch: () -> Unit,
    onOpenExplore: () -> Unit,
    onOpenRadio: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenDownloads: () -> Unit,
    onOpenReplay: () -> Unit,
    onOpenEqualizer: () -> Unit,
    onOpenSources: () -> Unit,
    onOpenListenTogether: () -> Unit,
    onOpenSettings: () -> Unit,
    onCreatePlaylist: () -> Unit,
    onOpenAccount: () -> Unit,
    searchAccessory: (@Composable () -> Unit)? = null,
    overflowExtra: (@Composable (dismiss: () -> Unit) -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    var overflowOpen by remember { mutableStateOf(false) }

    fun navigate(action: () -> Unit) {
        scope.launch { drawerState.close() }
        action()
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = !showBack,
        scrimColor = Color.Black.copy(alpha = 0.5f),
        drawerContent = {
            ModalDrawerSheet(
                drawerShape = RectangleShape,
                drawerContainerColor = MaterialTheme.colorScheme.background,
                drawerContentColor = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.width(292.dp),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState()),
                ) {
                    // Classic GPM orange account header.
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(GpmTokens.Orange)
                            .statusBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 20.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (!account?.thumbnailUrl.isNullOrBlank()) {
                                AsyncImage(
                                    model = account.thumbnailUrl,
                                    contentDescription = null,
                                    modifier = Modifier.fillMaxSize(),
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.LibraryMusic,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(30.dp),
                                )
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = account?.name?.takeIf(String::isNotBlank) ?: "BitChord",
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "Google Play Music Theme",
                            color = Color.White.copy(alpha = 0.85f),
                            fontSize = 13.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = "Offline Mode Only",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (offlineOnly) GpmTokens.Orange else MaterialTheme.colorScheme.onBackground,
                            )
                            Text(
                                text = "Local, Downloads & Playlists only",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        androidx.compose.material3.Switch(
                            checked = offlineOnly,
                            onCheckedChange = { enabled ->
                                onToggleOfflineOnly(enabled)
                            },
                            colors = androidx.compose.material3.SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = GpmTokens.Orange,
                            ),
                        )
                    }

                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 6.dp),
                        color = MaterialTheme.colorScheme.outline,
                    )

                    if (!offlineOnly) {
                        GpmDrawerItem(
                            icon = Icons.Rounded.Home,
                            label = "Listen Now (Home)",
                            selected = showTabs && selectedTab == GpmTopTab.HOME,
                            onClick = { navigate { onSelectTopTab(GpmTopTab.HOME) } },
                        )
                        GpmDrawerItem(
                            icon = Icons.Rounded.LibraryMusic,
                            label = "Music Library",
                            selected = showTabs && selectedTab == GpmTopTab.LIBRARY,
                            onClick = { navigate { onSelectTopTab(GpmTopTab.LIBRARY) } },
                        )
                    }
                    GpmDrawerItem(
                        icon = Icons.Rounded.PhoneAndroid,
                        label = "Local Music",
                        selected = showTabs && selectedTab == GpmTopTab.LOCAL,
                        onClick = { navigate { onSelectTopTab(GpmTopTab.LOCAL) } },
                    )
                    GpmDrawerItem(
                        icon = Icons.Rounded.Download,
                        label = "Downloads",
                        selected = showTabs && selectedTab == GpmTopTab.DOWNLOADS,
                        onClick = { navigate(onOpenDownloads) },
                    )
                    GpmDrawerItem(
                        icon = Icons.AutoMirrored.Rounded.QueueMusic,
                        label = "Playlists",
                        selected = showTabs && selectedTab == GpmTopTab.PLAYLISTS,
                        onClick = { navigate { onSelectTopTab(GpmTopTab.PLAYLISTS) } },
                    )
                    if (!offlineOnly) {
                        GpmDrawerItem(
                            icon = Icons.Rounded.History,
                            label = "Recents & History",
                            selected = false,
                            onClick = { navigate(onOpenHistory) },
                        )
                    }

                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 8.dp),
                        color = MaterialTheme.colorScheme.outline,
                    )

                    if (!offlineOnly) {
                        GpmDrawerItem(
                            icon = Icons.Rounded.Explore,
                            label = "Browse / Explore",
                            selected = false,
                            onClick = { navigate(onOpenExplore) },
                        )
                        GpmDrawerItem(
                            icon = Icons.Rounded.Radio,
                            label = "Radio & Mixes",
                            selected = false,
                            onClick = { navigate(onOpenRadio) },
                        )
                        GpmDrawerItem(
                            icon = Icons.Rounded.AutoAwesome,
                            label = "Replay",
                            selected = false,
                            onClick = { navigate(onOpenReplay) },
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 8.dp),
                            color = MaterialTheme.colorScheme.outline,
                        )
                    }

                    GpmDrawerItem(
                        icon = Icons.Rounded.Equalizer,
                        label = "Equalizer",
                        selected = false,
                        onClick = { navigate(onOpenEqualizer) },
                    )
                    if (!offlineOnly) {
                        GpmDrawerItem(
                            icon = Icons.Rounded.Cloud,
                            label = "Sources",
                            selected = false,
                            onClick = { navigate(onOpenSources) },
                        )
                        GpmDrawerItem(
                            icon = Icons.Rounded.Group,
                            label = "Listen Together",
                            selected = false,
                            onClick = { navigate(onOpenListenTogether) },
                        )
                    }
                    GpmDrawerItem(
                        icon = Icons.Rounded.Settings,
                        label = "Settings",
                        selected = false,
                        onClick = { navigate(onOpenSettings) },
                    )
                    Spacer(Modifier.height(16.dp))
                }
            }
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
        ) {
            // Classic Material 1.0 elevated orange app bar + sliding tabs.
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
                            .height(56.dp)
                            .padding(horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconButton(
                            onClick = {
                                if (showBack) onBack() else scope.launch { drawerState.open() }
                            },
                        ) {
                            Icon(
                                imageVector = if (showBack) {
                                    Icons.AutoMirrored.Rounded.ArrowBack
                                } else {
                                    Icons.Rounded.Menu
                                },
                                contentDescription = if (showBack) "Back" else "Open menu",
                                tint = Color.White,
                            )
                        }

                        if (searchAccessory != null) {
                            Box(modifier = Modifier.weight(1f).padding(end = 4.dp)) {
                                searchAccessory()
                            }
                        } else {
                            Text(
                                text = title,
                                color = Color.White,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(horizontal = 8.dp),
                            )
                        }

                        if (searchAccessory == null) {
                            IconButton(onClick = onOpenSearch) {
                                Icon(
                                    imageVector = Icons.Rounded.Search,
                                    contentDescription = "Search",
                                    tint = Color.White,
                                )
                            }
                        }

                        Box {
                            IconButton(onClick = { overflowOpen = true }) {
                                Icon(
                                    imageVector = Icons.Rounded.MoreVert,
                                    contentDescription = "More options",
                                    tint = Color.White,
                                )
                            }
                            DropdownMenu(
                                expanded = overflowOpen,
                                onDismissRequest = { overflowOpen = false },
                            ) {
                                DropdownMenuItem(
                                    text = { Text("New playlist") },
                                    leadingIcon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                                    onClick = {
                                        overflowOpen = false
                                        onCreatePlaylist()
                                    },
                                )
                                DropdownMenuItem(
                                    text = { Text("History") },
                                    leadingIcon = { Icon(Icons.Rounded.History, contentDescription = null) },
                                    onClick = {
                                        overflowOpen = false
                                        onOpenHistory()
                                    },
                                )
                                DropdownMenuItem(
                                    text = { Text("Account") },
                                    leadingIcon = { Icon(Icons.Rounded.LibraryMusic, contentDescription = null) },
                                    onClick = {
                                        overflowOpen = false
                                        onOpenAccount()
                                    },
                                )
                                overflowExtra?.invoke { overflowOpen = false }
                                DropdownMenuItem(
                                    text = { Text("Settings") },
                                    leadingIcon = { Icon(Icons.Rounded.Settings, contentDescription = null) },
                                    onClick = {
                                        overflowOpen = false
                                        onOpenSettings()
                                    },
                                )
                            }
                        }
                    }

                    if (showTabs) {
                        val tabs = if (offlineOnly) {
                            listOf(GpmTopTab.LOCAL, GpmTopTab.DOWNLOADS, GpmTopTab.PLAYLISTS)
                        } else {
                            listOf(GpmTopTab.HOME, GpmTopTab.LIBRARY, GpmTopTab.PLAYLISTS, GpmTopTab.LOCAL)
                        }
                        val activeIndex = tabs.indexOf(selectedTab).coerceAtLeast(0)
                        TabRow(
                            selectedTabIndex = activeIndex,
                            containerColor = GpmTokens.Orange,
                            contentColor = Color.White,
                            indicator = { tabPositions ->
                                if (activeIndex in tabPositions.indices) {
                                    TabRowDefaults.SecondaryIndicator(
                                        modifier = Modifier.tabIndicatorOffset(tabPositions[activeIndex]),
                                        height = 3.dp,
                                        color = Color.White,
                                    )
                                }
                            },
                            divider = {},
                        ) {
                            tabs.forEach { tab ->
                                val isSelected = tab == selectedTab
                                Tab(
                                    selected = isSelected,
                                    onClick = { onSelectTopTab(tab) },
                                    text = {
                                        Text(
                                            text = tab.label,
                                            fontSize = 12.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            letterSpacing = 0.6.sp,
                                            color = if (isSelected) Color.White else Color.White.copy(alpha = 0.72f),
                                            maxLines = 1,
                                        )
                                    },
                                )
                            }
                        }
                    }
                }
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
            ) {
                content()
            }
        }
    }
}

@Composable
private fun GpmDrawerItem(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val activeTint = GpmTokens.Orange
    NavigationDrawerItem(
        icon = {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) activeTint else MaterialTheme.colorScheme.onSurfaceVariant,
            )
        },
        label = {
            Text(
                text = label,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                color = if (selected) activeTint else MaterialTheme.colorScheme.onBackground,
            )
        },
        selected = selected,
        onClick = onClick,
        shape = RectangleShape,
        colors = NavigationDrawerItemDefaults.colors(
            selectedContainerColor = activeTint.copy(alpha = 0.12f),
            unselectedContainerColor = Color.Transparent,
        ),
        modifier = Modifier.padding(horizontal = 0.dp),
    )
}
