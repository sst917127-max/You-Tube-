package com.example.ui.screens

import android.net.Uri
import androidx.annotation.OptIn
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import coil.compose.AsyncImage
import com.example.data.CommentItem
import com.example.data.VideoItem
import com.example.data.YouTubeViewModel
import com.example.ui.theme.YouTubeRed

@Suppress("OptInUsageError")
@androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)
@Composable
fun VideoPlayerScreen(
  video: VideoItem,
  viewModel: YouTubeViewModel,
  onBack: () -> Unit,
  onChannelClick: (String) -> Unit
) {
  val context = LocalContext.current
  val comments by viewModel.comments.collectAsState()
  val videos by viewModel.videos.collectAsState()

  var isSubscribed by remember { mutableStateOf(false) }
  var newCommentText by remember { mutableStateOf("") }
  var showCommentsSheet by remember { mutableStateOf(false) }
  var playbackSpeed by remember { mutableStateOf(1.0f) }
  var showSpeedDialog by remember { mutableStateOf(false) }

  val exoPlayer = remember {
    ExoPlayer.Builder(context).build().apply {
      setMediaItem(MediaItem.fromUri(Uri.parse(video.videoUrl)))
      prepare()
      playWhenReady = true
    }
  }

  DisposableEffect(Unit) {
    onDispose {
      exoPlayer.release()
    }
  }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background)
  ) {
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .height(230.dp)
        .background(Color.Black)
    ) {
      AndroidView(
        factory = {
          PlayerView(it).apply {
            player = exoPlayer
            useController = true
          }
        },
        modifier = Modifier.fillMaxSize()
      )

      IconButton(
        onClick = { onBack() },
        modifier = Modifier
          .padding(8.dp)
          .align(Alignment.TopStart)
          .background(Color.Black.copy(alpha = 0.6f), CircleShape)
      ) {
        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
      }
    }

    LazyColumn(
      modifier = Modifier
        .fillMaxWidth()
        .weight(1f)
    ) {
      item {
        Column(modifier = Modifier.padding(16.dp)) {
          Text(
            text = video.title,
            color = MaterialTheme.colorScheme.onBackground,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
          )

          Spacer(modifier = Modifier.height(4.dp))

          Text(
            text = "${video.views}  •  ${video.uploadedAt}",
            color = Color(0xFFAAAAAA),
            fontSize = 13.sp
          )

          Spacer(modifier = Modifier.height(12.dp))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier.clickable { onChannelClick(video.channelId) }
            ) {
              AsyncImage(
                model = video.channelAvatar,
                contentDescription = video.channelName,
                modifier = Modifier
                  .size(40.dp)
                  .clip(CircleShape),
                contentScale = ContentScale.Crop
              )
              Spacer(modifier = Modifier.width(12.dp))
              Column {
                Text(
                  text = video.channelName,
                  color = MaterialTheme.colorScheme.onBackground,
                  fontSize = 15.sp,
                  fontWeight = FontWeight.Bold
                )
                Text(
                  text = "1.2M subscribers",
                  color = Color(0xFFAAAAAA),
                  fontSize = 12.sp
                )
              }
            }

            Button(
              onClick = { isSubscribed = !isSubscribed },
              colors = ButtonDefaults.buttonColors(
                containerColor = if (isSubscribed) MaterialTheme.colorScheme.surfaceVariant else YouTubeRed
              ),
              shape = RoundedCornerShape(20.dp)
            ) {
              Text(
                text = if (isSubscribed) "Subscribed" else "Subscribe",
                color = if (isSubscribed) MaterialTheme.colorScheme.onSurface else Color.White,
                fontWeight = FontWeight.Bold
              )
            }
          }

          Spacer(modifier = Modifier.height(16.dp))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround
          ) {
            ActionChip(
              icon = if (video.isLiked) Icons.Default.ThumbUp else Icons.Outlined.ThumbUp,
              label = "${video.likesCount}",
              onClick = { viewModel.toggleLike(video.id) }
            )
            ActionChip(
              icon = Icons.Outlined.ThumbDown,
              label = "Dislike",
              onClick = {}
            )
            ActionChip(
              icon = Icons.Outlined.Share,
              label = "Share",
              onClick = {}
            )
            ActionChip(
              icon = Icons.Outlined.Download,
              label = "Download",
              onClick = {}
            )
            ActionChip(
              icon = Icons.Outlined.PlaylistAdd,
              label = "Save",
              onClick = { viewModel.toggleWatchLater(video) }
            )
          }

          Spacer(modifier = Modifier.height(16.dp))

          OutlinedButton(
            onClick = { showSpeedDialog = true },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(8.dp)
          ) {
            Text(text = "Playback Speed: ${playbackSpeed}x")
          }

          Spacer(modifier = Modifier.height(16.dp))

          Surface(
            modifier = Modifier
              .fillMaxWidth()
              .clickable { showCommentsSheet = true },
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surfaceVariant
          ) {
            Column(modifier = Modifier.padding(12.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
              ) {
                Text(
                  text = "Comments (${comments.size})",
                  color = MaterialTheme.colorScheme.onSurface,
                  fontWeight = FontWeight.Bold,
                  fontSize = 14.sp
                )
                Icon(Icons.Default.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface)
              }
              Spacer(modifier = Modifier.height(8.dp))
              if (comments.isNotEmpty()) {
                Text(
                  text = "${comments[0].authorName}: ${comments[0].text}",
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  fontSize = 13.sp,
                  maxLines = 1
                )
              }
            }
          }

          Spacer(modifier = Modifier.height(20.dp))
          Text(
            text = "Related Videos",
            color = MaterialTheme.colorScheme.onBackground,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp
          )
        }
      }

      items(videos.filter { it.id != video.id }) { related ->
        RelatedVideoRow(video = related, onClick = {
          exoPlayer.setMediaItem(MediaItem.fromUri(Uri.parse(related.videoUrl)))
          exoPlayer.prepare()
          exoPlayer.play()
        })
      }
    }
  }

  if (showCommentsSheet) {
    AlertDialog(
      onDismissRequest = { showCommentsSheet = false },
      title = { Text("Comments (${comments.size})") },
      text = {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .height(350.dp)
        ) {
          LazyColumn(
            modifier = Modifier
              .weight(1f)
              .fillMaxWidth()
          ) {
            items(comments) { comment ->
              CommentRow(comment = comment)
            }
          }

          Spacer(modifier = Modifier.height(8.dp))

          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
          ) {
            OutlinedTextField(
              value = newCommentText,
              onValueChange = { newCommentText = it },
              placeholder = { Text("Add comment...") },
              modifier = Modifier.weight(1f),
              shape = RoundedCornerShape(24.dp)
            )
            IconButton(
              onClick = {
                if (newCommentText.isNotBlank()) {
                  viewModel.addComment(video.id, newCommentText)
                  newCommentText = ""
                }
              }
            ) {
              Icon(Icons.Default.Send, contentDescription = "Send", tint = YouTubeRed)
            }
          }
        }
      },
      confirmButton = {
        TextButton(onClick = { showCommentsSheet = false }) { Text("Close") }
      }
    )
  }

  if (showSpeedDialog) {
    AlertDialog(
      onDismissRequest = { showSpeedDialog = false },
      title = { Text("Select Playback Speed") },
      text = {
        Column {
          listOf(0.5f, 1.0f, 1.25f, 1.5f, 2.0f).forEach { speed ->
            TextButton(
              onClick = {
                playbackSpeed = speed
                exoPlayer.setPlaybackSpeed(speed)
                showSpeedDialog = false
              },
              modifier = Modifier.fillMaxWidth()
            ) {
              Text("${speed}x", fontSize = 16.sp)
            }
          }
        }
      },
      confirmButton = {
        TextButton(onClick = { showSpeedDialog = false }) { Text("Close") }
      }
    )
  }
}

@Composable
fun ActionChip(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, onClick: () -> Unit) {
  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(20.dp),
    color = MaterialTheme.colorScheme.surfaceVariant
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.onSurface)
      Spacer(modifier = Modifier.width(6.dp))
      Text(label, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurface)
    }
  }
}

@Composable
fun RelatedVideoRow(video: VideoItem, onClick: () -> Unit) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .clickable { onClick() }
      .padding(horizontal = 16.dp, vertical = 8.dp)
  ) {
    AsyncImage(
      model = video.thumbnailUrl,
      contentDescription = video.title,
      contentScale = ContentScale.Crop,
      modifier = Modifier
        .width(130.dp)
        .height(75.dp)
        .clip(RoundedCornerShape(8.dp))
    )
    Spacer(modifier = Modifier.width(12.dp))
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = video.title,
        color = MaterialTheme.colorScheme.onBackground,
        fontSize = 14.sp,
        fontWeight = FontWeight.Medium,
        maxLines = 2
      )
      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = "${video.channelName} • ${video.views}",
        color = Color(0xFFAAAAAA),
        fontSize = 12.sp
      )
    }
  }
}

@Composable
fun CommentRow(comment: CommentItem) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .padding(vertical = 8.dp)
  ) {
    AsyncImage(
      model = comment.authorAvatar,
      contentDescription = comment.authorName,
      modifier = Modifier
        .size(32.dp)
        .clip(CircleShape),
      contentScale = ContentScale.Crop
    )
    Spacer(modifier = Modifier.width(12.dp))
    Column {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Text(comment.authorName, color = MaterialTheme.colorScheme.onBackground, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.width(8.dp))
        Text(comment.timestamp, color = Color.Gray, fontSize = 11.sp)
      }
      Spacer(modifier = Modifier.height(2.dp))
      Text(comment.text, color = MaterialTheme.colorScheme.onBackground, fontSize = 14.sp)
    }
  }
}
