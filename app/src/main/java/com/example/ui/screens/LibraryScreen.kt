package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.VideoItem
import com.example.data.YouTubeViewModel
import com.example.ui.theme.YouTubeRed

@Composable
fun LibraryScreen(
  viewModel: YouTubeViewModel,
  onVideoClick: (VideoItem) -> Unit,
  onSettingsClick: () -> Unit,
  onAdminClick: () -> Unit
) {
  val currentUser by viewModel.currentUser.collectAsState()
  val isGuest by viewModel.isGuest.collectAsState()
  val watchHistory by viewModel.watchHistory.collectAsState()
  val likedVideos by viewModel.likedVideos.collectAsState()
  val watchLater by viewModel.watchLater.collectAsState()
  val myVideos by viewModel.myVideos.collectAsState()

  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background)
      .padding(16.dp)
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
          modifier = Modifier
            .size(50.dp)
            .background(YouTubeRed, CircleShape),
          contentAlignment = Alignment.Center
        ) {
          Icon(Icons.Default.Person, contentDescription = null, tint = Color.White, modifier = Modifier.size(24.dp))
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column {
          Text(
            text = currentUser?.displayName ?: if (isGuest) "Guest User" else "YouTube Creator",
            color = MaterialTheme.colorScheme.onBackground,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
          )
          Text(
            text = currentUser?.email ?: "@youtube_creator",
            color = Color.Gray,
            fontSize = 13.sp
          )
        }
      }

      Row {
        IconButton(onClick = onAdminClick) {
          Icon(Icons.Default.AdminPanelSettings, contentDescription = "Admin Dashboard", tint = MaterialTheme.colorScheme.onBackground)
        }
        IconButton(onClick = onSettingsClick) {
          Icon(Icons.Default.Settings, contentDescription = "Settings", tint = MaterialTheme.colorScheme.onBackground)
        }
      }
    }

    Spacer(modifier = Modifier.height(24.dp))

    LazyColumn(
      modifier = Modifier
        .fillMaxWidth()
        .weight(1f),
      contentPadding = PaddingValues(bottom = 80.dp)
    ) {
      item {
        Text("History", color = MaterialTheme.colorScheme.onBackground, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(8.dp))
      }

      if (watchHistory.isEmpty()) {
        item {
          Text("No recent watch history", color = Color.Gray, fontSize = 14.sp)
        }
      } else {
        items(watchHistory) { video ->
          LibraryVideoRow(video = video, onClick = { onVideoClick(video) })
        }
      }

      item {
        Spacer(modifier = Modifier.height(20.dp))
        Text("Playlists & Saved", color = MaterialTheme.colorScheme.onBackground, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(12.dp))
      }

      item {
        LibrarySectionItem(icon = Icons.Outlined.ThumbUp, title = "Liked Videos", count = "${likedVideos.size} videos")
        LibrarySectionItem(icon = Icons.Outlined.WatchLater, title = "Watch Later", count = "${watchLater.size} videos")
        LibrarySectionItem(icon = Icons.Outlined.VideoLibrary, title = "Your Videos", count = "${myVideos.size} uploaded")
        LibrarySectionItem(icon = Icons.Outlined.Download, title = "Downloads", count = "0 available offline")
      }
    }
  }
}

@Composable
fun LibrarySectionItem(icon: ImageVector, title: String, count: String) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .padding(vertical = 12.dp),
    verticalAlignment = Alignment.CenterVertically
  ) {
    Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onBackground, modifier = Modifier.size(28.dp))
    Spacer(modifier = Modifier.width(16.dp))
    Column(modifier = Modifier.weight(1f)) {
      Text(title, color = MaterialTheme.colorScheme.onBackground, fontSize = 15.sp, fontWeight = FontWeight.Medium)
      Text(count, color = Color.Gray, fontSize = 12.sp)
    }
    Icon(Icons.Default.KeyboardArrowRight, contentDescription = null, tint = Color.Gray)
  }
}

@Composable
fun LibraryVideoRow(video: VideoItem, onClick: () -> Unit) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .clickable { onClick() }
      .padding(vertical = 8.dp)
  ) {
    coil.compose.AsyncImage(
      model = video.thumbnailUrl,
      contentDescription = video.title,
      modifier = Modifier
        .width(120.dp)
        .height(70.dp)
        .clip(RoundedCornerShape(8.dp)),
      contentScale = androidx.compose.ui.layout.ContentScale.Crop
    )
    Spacer(modifier = Modifier.width(12.dp))
    Column(modifier = Modifier.weight(1f)) {
      Text(video.title, color = MaterialTheme.colorScheme.onBackground, fontSize = 14.sp, fontWeight = FontWeight.Medium, maxLines = 2)
      Spacer(modifier = Modifier.height(4.dp))
      Text("${video.channelName} • ${video.views}", color = Color.Gray, fontSize = 12.sp)
    }
  }
}
