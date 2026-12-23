package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.VideoItem
import com.example.data.YouTubeViewModel
import com.example.ui.theme.YouTubeRed

val categories = listOf("All", "Music", "Gaming", "Movies", "Live", "Education", "Comedy", "Technology")

@Composable
fun HomeScreen(
  viewModel: YouTubeViewModel,
  onVideoClick: (VideoItem) -> Unit,
  onSearchClick: () -> Unit,
  onNotificationClick: () -> Unit,
  onProfileClick: () -> Unit
) {
  val selectedCategory by viewModel.selectedCategory.collectAsState()
  val videos by viewModel.videos.collectAsState()

  val filteredVideos = if (selectedCategory == "All") {
    videos
  } else {
    videos.filter { it.category.equals(selectedCategory, ignoreCase = true) }
  }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background)
  ) {
    // Top App Bar
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 12.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
          modifier = Modifier
            .size(32.dp)
            .background(YouTubeRed, RoundedCornerShape(6.dp)),
          contentAlignment = Alignment.Center
        ) {
          Icon(Icons.Default.PlayArrow, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
        }
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = "YouTube",
          color = MaterialTheme.colorScheme.onBackground,
          fontSize = 20.sp,
          fontWeight = FontWeight.Bold
        )
      }

      Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onSearchClick) {
          Icon(Icons.Default.Search, contentDescription = "Search", tint = MaterialTheme.colorScheme.onBackground)
        }
        IconButton(onClick = onNotificationClick) {
          Icon(Icons.Outlined.Notifications, contentDescription = "Notifications", tint = MaterialTheme.colorScheme.onBackground)
        }
        IconButton(onClick = onProfileClick) {
          Box(
            modifier = Modifier
              .size(30.dp)
              .background(YouTubeRed, CircleShape),
            contentAlignment = Alignment.Center
          ) {
            Icon(Icons.Default.Person, contentDescription = "Profile", tint = Color.White, modifier = Modifier.size(18.dp))
          }
        }
      }
    }

    // Category Filter Chips
    LazyRow(
      modifier = Modifier.fillMaxWidth(),
      contentPadding = PaddingValues(horizontal = 16.dp),
      horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      items(categories) { category ->
        val isSelected = selectedCategory == category
        FilterChip(
          selected = isSelected,
          onClick = { viewModel.selectCategory(category) },
          label = { Text(category) },
          colors = FilterChipDefaults.filterChipColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            selectedContainerColor = MaterialTheme.colorScheme.onBackground,
            labelColor = MaterialTheme.colorScheme.onBackground,
            selectedLabelColor = MaterialTheme.colorScheme.background
          )
        )
      }
    }

    Spacer(modifier = Modifier.height(8.dp))

    // Video Feed
    LazyColumn(
      modifier = Modifier.fillMaxSize(),
      contentPadding = PaddingValues(bottom = 80.dp)
    ) {
      items(filteredVideos) { video ->
        VideoCard(video = video, onClick = {
          viewModel.addToHistory(video)
          onVideoClick(video)
        }, onLike = {
          viewModel.toggleLike(video.id)
        }, onWatchLater = {
          viewModel.toggleWatchLater(video)
        })
      }
    }
  }
}

@Composable
fun VideoCard(
  video: VideoItem,
  onClick: () -> Unit,
  onLike: () -> Unit,
  onWatchLater: () -> Unit
) {
  var showMenu by remember { mutableStateOf(false) }

  Column(
    modifier = Modifier
      .fillMaxWidth()
      .clickable { onClick() }
      .padding(bottom = 16.dp)
  ) {
    // Thumbnail with duration
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .height(210.dp)
        .background(Color.DarkGray)
    ) {
      AsyncImage(
        model = video.thumbnailUrl,
        contentDescription = video.title,
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize()
      )

      Box(
        modifier = Modifier
          .align(Alignment.BottomEnd)
          .padding(8.dp)
          .background(Color.Black.copy(alpha = 0.8f), RoundedCornerShape(4.dp))
          .padding(horizontal = 6.dp, vertical = 2.dp)
      ) {
        Text(
          text = video.duration,
          color = Color.White,
          fontSize = 12.sp,
          fontWeight = FontWeight.Bold
        )
      }
    }

    // Video Details row
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 12.dp, vertical = 12.dp),
      horizontalArrangement = Arrangement.SpaceBetween
    ) {
      Row(modifier = Modifier.weight(1f)) {
        AsyncImage(
          model = video.channelAvatar,
          contentDescription = video.channelName,
          contentScale = ContentScale.Crop,
          modifier = Modifier
            .size(38.dp)
            .clip(CircleShape)
        )

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = video.title,
            color = MaterialTheme.colorScheme.onBackground,
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 2
          )
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = "${video.channelName} • ${video.views} • ${video.uploadedAt}",
            color = Color(0xFFAAAAAA),
            fontSize = 13.sp
          )
        }
      }

      Box {
        IconButton(onClick = { showMenu = true }) {
          Icon(Icons.Default.MoreVert, contentDescription = "More options", tint = MaterialTheme.colorScheme.onBackground)
        }

        DropdownMenu(
          expanded = showMenu,
          onDismissRequest = { showMenu = false }
        ) {
          DropdownMenuItem(
            text = { Text("Save to Watch later") },
            onClick = {
              onWatchLater()
              showMenu = false
            },
            leadingIcon = { Icon(Icons.Outlined.WatchLater, contentDescription = null) }
          )
          DropdownMenuItem(
            text = { Text(if (video.isLiked) "Unlike video" else "Like video") },
            onClick = {
              onLike()
              showMenu = false
            },
            leadingIcon = { Icon(Icons.Outlined.ThumbUp, contentDescription = null) }
          )
          DropdownMenuItem(
            text = { Text("Share") },
            onClick = { showMenu = false },
            leadingIcon = { Icon(Icons.Outlined.Share, contentDescription = null) }
          )
        }
      }
    }
  }
}
