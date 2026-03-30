package net.dainxor.testaimusicapp.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.media3.common.MediaItem
import androidx.media3.session.MediaController
import coil.compose.AsyncImage

@Composable
fun PlaylistScreen(
    controller: MediaController?,
    modifier: Modifier = Modifier
) {
    if (controller == null) return

    // Observe the current queue from the controller
    var mediaItems by remember { mutableStateOf(emptyList<MediaItem>()) }
    var currentItemIndex by remember { mutableIntStateOf(-1) }

    // Update state when controller state changes
    val listener = remember {
        object : androidx.media3.common.Player.Listener {
            override fun onTimelineChanged(timeline: androidx.media3.common.Timeline, reason: Int) {
                updateMediaItems(controller) { items -> mediaItems = items }
            }

            override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                currentItemIndex = controller.currentMediaItemIndex
            }
        }
    }

    DisposableEffect(controller) {
        controller.addListener(listener)
        updateMediaItems(controller) { items -> mediaItems = items }
        currentItemIndex = controller.currentMediaItemIndex
        onDispose {
            controller.removeListener(listener)
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        if (mediaItems.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No songs in current queue", color = Color.White.copy(alpha = 0.5f))
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Current Queue (${mediaItems.size})",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White
                )
                TextButton(onClick = { controller.clearMediaItems() }) {
                    Icon(Icons.Default.Clear, contentDescription = null, tint = Color.Red)
                    Spacer(Modifier.width(4.dp))
                    Text("Clear All", color = Color.Red)
                }
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = 80.dp)
            ) {
                itemsIndexed(mediaItems) { index, item ->
                    PlaylistItem(
                        item = item,
                        isPlaying = index == currentItemIndex,
                        onClick = {
                            controller.seekTo(index, 0)
                            controller.play()
                        },
                        onRemove = {
                            controller.removeMediaItem(index)
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun PlaylistItem(
    item: MediaItem,
    isPlaying: Boolean,
    onClick: () -> Unit,
    onRemove: () -> Unit
) {
    Surface(
        onClick = onClick,
        color = if (isPlaying) Color.Yellow.copy(alpha = 0.1f) else Color.Transparent,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Album Art
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(Color.Gray.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = item.mediaMetadata.artworkUri,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                if (item.mediaMetadata.artworkUri == null) {
                    Icon(
                        Icons.Default.MusicNote,
                        contentDescription = null,
                        tint = Color.White
                    )
                }
                if (isPlaying) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.4f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null, tint = Color.Yellow)
                    }
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.mediaMetadata.title?.toString() ?: "Unknown",
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontWeight = if (isPlaying) FontWeight.Bold else FontWeight.Normal,
                        color = if (isPlaying) Color.Yellow else Color.White
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = item.mediaMetadata.artist?.toString() ?: "Unknown",
                    style = MaterialTheme.typography.bodySmall.copy(color = Color.White.copy(alpha = 0.7f)),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            IconButton(onClick = onRemove) {
                Icon(
                    Icons.Default.Clear,
                    contentDescription = "Remove from queue",
                    tint = Color.White.copy(alpha = 0.5f),
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

private fun updateMediaItems(controller: MediaController, onUpdate: (List<MediaItem>) -> Unit) {
    val items = mutableListOf<MediaItem>()
    for (i in 0 until controller.mediaItemCount) {
        items.add(controller.getMediaItemAt(i))
    }
    onUpdate(items)
}
