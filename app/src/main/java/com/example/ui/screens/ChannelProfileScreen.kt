package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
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
import com.example.data.ChannelItem
import com.example.data.VideoItem
import com.example.data.YouTubeViewModel
import com.example.ui.theme.YouTubeRed

@Composable
fun ChannelProfileScreen(
  channelId: String,
  viewModel: YouTubeViewModel,
  onBack: () -> Unit,
  onVideoClick: (VideoItem) -> Unit
) {
  val channels by viewModel.subscriptions.collectAsState()
  val channel = channels.find { it.id == channelId } ?: ChannelItem(
    id = channelId,
    name = "Creator Channel",
    handle = "@creator",
    avatarUrl = "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=100",
    subscribersCount = "1.2M",
    description = "Official YouTube Creator Channel providing amazing video content and daily updates."
  )

  val videos by viewModel.videos.collectAsState()
  val channelVideos = videos.filter { it.channelId == channelId || it.channelName == channel.name }

  var isSubscribed by remember { mutableStateOf(channel.isSubscribed) }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background)
  ) {
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .height(130.dp)
        .background(Color.DarkGray)
    ) {
      IconButton(
        onClick = onBack,
        modifier = Modifier
          .padding(8.dp)
          .background(Color.Black.copy(alpha = 0.5f), CircleShape)
      ) {
        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
      }
    }

    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .weight(1f)
        .padding(16.dp)
    ) {
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically
        ) {
          AsyncImage(
            model = channel.avatarUrl,
            contentDescription = channel.name,
            modifier = Modifier
              .size(72.dp)
              .clip(CircleShape),
            contentScale = ContentScale.Crop
          )
          Spacer(modifier = Modifier.width(16.dp))
          Column(modifier = Modifier.weight(1f)) {
            Text(channel.name, color = MaterialTheme.colorScheme.onBackground, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Text("${channel.handle} • ${channel.subscribersCount} subscribers", color = Color.Gray, fontSize = 13.sp)
          }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
          onClick = { isSubscribed = !isSubscribed },
          colors = ButtonDefaults.buttonColors(
            containerColor = if (isSubscribed) MaterialTheme.colorScheme.surfaceVariant else YouTubeRed
          ),
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(20.dp)
        ) {
          Text(text = if (isSubscribed) "Subscribed" else "Subscribe", color = if (isSubscribed) MaterialTheme.colorScheme.onSurface else Color.White, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(20.dp))
        Text("Uploaded Videos", color = MaterialTheme.colorScheme.onBackground, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(12.dp))
      }

      if (channelVideos.isEmpty()) {
        item {
          Text("No uploaded videos for this channel yet.", color = Color.Gray, fontSize = 14.sp)
        }
      } else {
        items(channelVideos) { video ->
          VideoCard(video = video, onClick = { onVideoClick(video) }, onLike = { viewModel.toggleLike(video.id) }, onWatchLater = { viewModel.toggleWatchLater(video) })
        }
      }
    }
  }
}
