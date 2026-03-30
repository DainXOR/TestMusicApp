package net.dainxor.testaimusicapp

import android.Manifest
import android.content.ComponentName
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import coil.compose.AsyncImage
import com.google.common.util.concurrent.ListenableFuture
import com.google.common.util.concurrent.MoreExecutors
import net.dainxor.testaimusicapp.ui.*
import net.dainxor.testaimusicapp.ui.theme.TestAIMusicAppTheme

class MainActivity : ComponentActivity() {
    private var controllerFuture: ListenableFuture<MediaController>? = null
    private var mediaController by mutableStateOf<MediaController?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        val sessionToken = SessionToken(this, ComponentName(this, MediaPlaybackService::class.java))
        controllerFuture = MediaController.Builder(this, sessionToken).buildAsync()
        controllerFuture?.addListener({
            mediaController = controllerFuture?.get()
        }, MoreExecutors.directExecutor())

        setContent {
            TestAIMusicAppTheme {
                MainScreen(mediaController)
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        controllerFuture?.let {
            MediaController.releaseFuture(it)
        }
    }
}

@Composable
fun MainScreen(
    controller: MediaController?,
    viewModel: MainViewModel = viewModel()
) {
    val context = LocalContext.current
    val songs by viewModel.songs.collectAsState()
    val backgroundImageUri by viewModel.backgroundImageUri.collectAsState()
    val musicFolders by viewModel.musicFolders.collectAsState()
    
    var selectedTabIndex by remember { mutableIntStateOf(0) }
    var isNowPlayingVisible by remember { mutableStateOf(false) }
    
    // Playback state
    var isPlaying by remember { mutableStateOf(false) }
    var currentMediaItem by remember { mutableStateOf<MediaItem?>(null) }

    DisposableEffect(controller) {
        val listener = object : Player.Listener {
            override fun onIsPlayingChanged(playing: Boolean) {
                isPlaying = playing
            }
            override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                currentMediaItem = mediaItem
            }
        }
        controller?.addListener(listener)
        isPlaying = controller?.isPlaying == true
        currentMediaItem = controller?.currentMediaItem
        
        onDispose {
            controller?.removeListener(listener)
        }
    }
    
    var hasPermission by remember {
        mutableStateOf(
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                ContextCompat.checkSelfPermission(context, Manifest.permission.READ_MEDIA_AUDIO) == PackageManager.PERMISSION_GRANTED
            } else {
                ContextCompat.checkSelfPermission(context, Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED
            }
        )
    }

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasPermission = isGranted
    }

    LaunchedEffect(Unit) {
        if (!hasPermission) {
            val permission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                Manifest.permission.READ_MEDIA_AUDIO
            } else {
                Manifest.permission.READ_EXTERNAL_STORAGE
            }
            launcher.launch(permission)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Background Image
        if (backgroundImageUri != null) {
            AsyncImage(
                model = backgroundImageUri,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Box(modifier = Modifier.fillMaxSize().background(Color.Black))
        }

        // Overlay for readability
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.5f),
                            Color.Black.copy(alpha = 0.7f)
                        )
                    )
                )
        )

        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                Column(modifier = Modifier.statusBarsPadding()) {
                    MusicTabs(
                        selectedIndex = selectedTabIndex,
                        onTabSelected = { selectedTabIndex = it }
                    )
                }
            },
            bottomBar = {
                MiniPlayer(
                    controller = controller,
                    isPlaying = isPlaying,
                    currentMediaItem = currentMediaItem,
                    playlistSize = songs.size,
                    onClick = { isNowPlayingVisible = true }
                )
            }
        ) { innerPadding ->
            Box(modifier = Modifier.padding(innerPadding)) {
                if (hasPermission) {
                    when (selectedTabIndex) {
                        0 -> LibraryScreen(
                            songs = songs,
                            onSongClick = { song ->
                                controller?.run {
                                    setMediaItems(songs.map { s ->
                                        MediaItem.Builder()
                                            .setMediaId(s.id.toString())
                                            .setUri(s.uri)
                                            .setMediaMetadata(
                                                androidx.media3.common.MediaMetadata.Builder()
                                                    .setTitle(s.title)
                                                    .setArtist(s.artist)
                                                    .setArtworkUri(s.albumArtUri)
                                                    .build()
                                            )
                                            .build()
                                    })
                                    val index = songs.indexOf(song)
                                    seekTo(index, 0)
                                    prepare()
                                    play()
                                }
                            },
                            onRefresh = { viewModel.refreshMediaStore() }
                        )
                        1 -> PlaylistScreen(
                            controller = controller
                        )
                        2 -> FolderScreen(
                            songs = songs,
                            onSongClick = { song ->
                                controller?.run {
                                    setMediaItems(songs.map { s ->
                                        MediaItem.Builder()
                                            .setMediaId(s.id.toString())
                                            .setUri(s.uri)
                                            .setMediaMetadata(
                                                androidx.media3.common.MediaMetadata.Builder()
                                                    .setTitle(s.title)
                                                    .setArtist(s.artist)
                                                    .setArtworkUri(s.albumArtUri)
                                                    .build()
                                            )
                                            .build()
                                    })
                                    val index = songs.indexOf(song)
                                    seekTo(index, 0)
                                    prepare()
                                    play()
                                }
                            }
                        )
                        3 -> SettingsScreen(
                            musicFolders = musicFolders,
                            onAddFolder = { viewModel.addMusicFolder(it) },
                            onRemoveFolder = { viewModel.removeMusicFolder(it) },
                            onSelectBackground = { viewModel.updateBackgroundImage(it) }
                        )
                    }
                } else {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Button(onClick = {
                            val permission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                Manifest.permission.READ_MEDIA_AUDIO
                            } else {
                                Manifest.permission.READ_EXTERNAL_STORAGE
                            }
                            launcher.launch(permission)
                        }) {
                            Text("Grant Storage Permission")
                        }
                    }
                }
            }
        }

        // Now Playing Overlay
        if (isNowPlayingVisible) {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = Color.Black.copy(alpha = 0.95f)
            ) {
                // Reuse the same background image for consistency
                if (backgroundImageUri != null) {
                    AsyncImage(
                        model = backgroundImageUri,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize().alpha(0.3f)
                    )
                }
                NowPlayingScreen(
                    controller = controller,
                    onClose = { isNowPlayingVisible = false }
                )
            }
        }
    }
}

@Composable
fun MusicTabs(selectedIndex: Int, onTabSelected: (Int) -> Unit) {
    val tabs = listOf("CANCIONES", "LISTA DE REPRODUCCIÓN", "CARPETAS", "CONFIG")

    ScrollableTabRow(
        selectedTabIndex = selectedIndex,
        containerColor = Color.Transparent,
        contentColor = Color.White,
        edgePadding = 16.dp,
        divider = {},
        indicator = { tabPositions ->
            TabRowDefaults.SecondaryIndicator(
                Modifier.tabIndicatorOffset(tabPositions[selectedIndex]),
                color = Color.Yellow
            )
        }
    ) {
        tabs.forEachIndexed { index, title ->
            Tab(
                selected = selectedIndex == index,
                onClick = { onTabSelected(index) },
                text = {
                    Text(
                        text = title,
                        fontSize = 11.sp,
                        fontWeight = if (selectedIndex == index) FontWeight.Bold else FontWeight.Normal,
                        maxLines = 1
                    )
                }
            )
        }
    }
}

@Composable
fun MiniPlayer(
    controller: MediaController?,
    isPlaying: Boolean,
    currentMediaItem: MediaItem?,
    playlistSize: Int,
    onClick: () -> Unit
) {
    if (currentMediaItem == null) return

    Surface(
        color = Color.Black.copy(alpha = 0.9f),
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .height(72.dp)
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = 8.dp)
                .fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Album Art
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(Color.DarkGray)
            ) {
                AsyncImage(
                    model = currentMediaItem.mediaMetadata.artworkUri,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    currentMediaItem.mediaMetadata.title?.toString() ?: "Unknown",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    maxLines = 1
                )
                Text(
                    currentMediaItem.mediaMetadata.artist?.toString() ?: "Unknown",
                    color = Color.White.copy(alpha = 0.7f),
                    fontSize = 12.sp,
                    maxLines = 1
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { controller?.seekToPrevious() }) {
                    Icon(Icons.Default.SkipPrevious, contentDescription = null, tint = Color.White)
                }
                IconButton(onClick = { 
                    if (isPlaying) controller?.pause() else controller?.play()
                }) {
                    Icon(
                        if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = null,
                        tint = Color.Yellow,
                        modifier = Modifier.size(32.dp)
                    )
                }
                IconButton(onClick = { controller?.seekToNext() }) {
                    Icon(Icons.Default.SkipNext, contentDescription = null, tint = Color.White)
                }
                
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(start = 4.dp)
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.QueueMusic,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.7f),
                        modifier = Modifier.size(20.dp)
                    )
                    val currentIndex = (controller?.currentMediaItemIndex ?: 0) + 1
                    Text(
                        "#$currentIndex/$playlistSize",
                        color = Color.White.copy(alpha = 0.7f),
                        fontSize = 8.sp
                    )
                }
            }
        }
    }
}
