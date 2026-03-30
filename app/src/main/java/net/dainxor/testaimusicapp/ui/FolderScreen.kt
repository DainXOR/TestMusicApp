package net.dainxor.testaimusicapp.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import net.dainxor.testaimusicapp.data.Song
import java.io.File

@Composable
fun FolderScreen(
    songs: List<Song>,
    onSongClick: (Song) -> Unit,
    modifier: Modifier = Modifier
) {
    // Group songs by their parent folder path
    val folderMap = remember(songs) {
        songs.groupBy { song ->
            val path = song.uri.path ?: ""
            // Attempt to extract a readable folder name from the path
            // Note: MediaStore URI paths can be complex, this is a simplified view
            val file = File(path)
            file.parentFile?.name ?: "Root"
        }
    }

    var selectedFolder by remember { mutableStateOf<String?>(null) }

    if (selectedFolder == null) {
        // Show list of folders
        LazyColumn(modifier = modifier.fillMaxSize()) {
            items(folderMap.keys.toList()) { folderName ->
                FolderItem(
                    name = folderName,
                    songCount = folderMap[folderName]?.size ?: 0,
                    onClick = { selectedFolder = folderName }
                )
            }
        }
    } else {
        // Show songs within the selected folder
        Column(modifier = modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = { selectedFolder = null }) {
                    Text("< Back", color = Color.Yellow)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = selectedFolder!!,
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White
                )
            }
            
            LazyColumn(modifier = Modifier.weight(1f)) {
                items(folderMap[selectedFolder] ?: emptyList()) { song ->
                    SongItem(song = song, onClick = { onSongClick(song) })
                }
            }
        }
    }
}

@Composable
fun FolderItem(
    name: String,
    songCount: Int,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        color = Color.Transparent,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Default.Folder,
                contentDescription = null,
                tint = Color.Yellow,
                modifier = Modifier.size(40.dp)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(
                    text = name,
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.White
                )
                Text(
                    text = "$songCount songs",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.7f)
                )
            }
        }
    }
}
