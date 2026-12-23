package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.VideoItem
import com.example.data.YouTubeViewModel

@Composable
fun SubscriptionsScreen(
  viewModel: YouTubeViewModel,
  onVideoClick: (VideoItem) -> Unit,
  onChannelClick: (String) -> Unit
) {
  val channels by viewModel.subscriptions.collectAsState()
  val videos by viewModel.videos.collectAsState()

  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background)
  ) {
    Text(
      text = "Subscriptions",
      color = MaterialTheme.colorScheme.onBackground,
      fontSize = 22.sp,
      fontWeight = FontWeight.Bold,
      modifier = Modifier.padding(16.dp)
    )

    // Subscribed Channels Avatar Row
    LazyRow(
      contentPadding = PaddingValues(horizontal = 16.dp),
      horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
      items(channels) { channel ->
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          modifier = Modifier.clickable { onChannelClick(channel.id) }
        ) {
          AsyncImage(
            model = channel.avatarUrl,
            contentDescription = channel.name,
            modifier = Modifier
              .size(60.dp)
              .clip(CircleShape),
            contentScale = ContentScale.Crop
          )
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = channel.name,
            color = MaterialTheme.colorScheme.onBackground,
            fontSize = 12.sp,
            maxLines = 1
          )
        }
      }
    }

    Spacer(modifier = Modifier.height(12.dp))

    // Feed from subscribed channels
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .weight(1f),
      contentPadding = PaddingValues(bottom = 80.dp)
    ) {
      items(videos) { video ->
        VideoCard(
          video = video,
          onClick = { onVideoClick(video) },
          onLike = { viewModel.toggleLike(video.id) },
          onWatchLater = { viewModel.toggleWatchLater(video) }
        )
      }
    }
  }
}
