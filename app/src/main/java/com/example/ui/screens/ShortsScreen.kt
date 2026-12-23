package com.example.ui.screens

import android.net.Uri
import androidx.annotation.OptIn
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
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
import com.example.data.ShortItem
import com.example.data.YouTubeViewModel
import com.example.ui.theme.YouTubeRed

@OptIn(UnstableApi::class)
@Composable
fun ShortsScreen(viewModel: YouTubeViewModel) {
  val shorts by viewModel.shorts.collectAsState()
  val pagerState = rememberPagerState(pageCount = { shorts.size })
  val context = LocalContext.current

  VerticalPager(
    state = pagerState,
    modifier = Modifier
      .fillMaxSize()
      .background(Color.Black)
  ) { page ->
    val shortItem = shorts[page]
    var isLiked by remember { mutableStateOf(false) }
    var likesCount by remember { mutableStateOf(shortItem.likesCount) }
    var isSubscribed by remember { mutableStateOf(shortItem.isSubscribed) }

    val exoPlayer = remember(shortItem.videoUrl) {
      ExoPlayer.Builder(context).build().apply {
        setMediaItem(MediaItem.fromUri(Uri.parse(shortItem.videoUrl)))
        repeatMode = ExoPlayer.REPEAT_MODE_ONE
        prepare()
        playWhenReady = true
      }
    }

    DisposableEffect(exoPlayer) {
      onDispose {
        exoPlayer.release()
      }
    }

    Box(
      modifier = Modifier.fillMaxSize()
    ) {
      AndroidView(
        factory = {
          PlayerView(it).apply {
            player = exoPlayer
            useController = false
          }
        },
        modifier = Modifier.fillMaxSize()
      )

      // Right-side Action Buttons
      Column(
        modifier = Modifier
          .align(Alignment.BottomEnd)
          .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
      ) {
        // Like Button
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          IconButton(
            onClick = {
              isLiked = !isLiked
              likesCount = if (isLiked) likesCount + 1 else likesCount - 1
            },
            modifier = Modifier
              .size(48.dp)
              .background(Color.Black.copy(alpha = 0.5f), CircleShape)
          ) {
            Icon(
              imageVector = if (isLiked) Icons.Default.ThumbUp else Icons.Outlined.ThumbUp,
              contentDescription = "Like",
              tint = if (isLiked) YouTubeRed else Color.White
            )
          }
          Spacer(modifier = Modifier.height(4.dp))
          Text(text = "$likesCount", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }

        // Comments Button
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          IconButton(
            onClick = {},
            modifier = Modifier
              .size(48.dp)
              .background(Color.Black.copy(alpha = 0.5f), CircleShape)
          ) {
            Icon(Icons.Outlined.Comment, contentDescription = "Comment", tint = Color.White)
          }
          Spacer(modifier = Modifier.height(4.dp))
          Text(text = "${shortItem.commentsCount}", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }

        // Share Button
        IconButton(
          onClick = {},
          modifier = Modifier
            .size(48.dp)
            .background(Color.Black.copy(alpha = 0.5f), CircleShape)
        ) {
          Icon(Icons.Outlined.Share, contentDescription = "Share", tint = Color.White)
        }
      }

      // Bottom Metadata and Subscribe
      Column(
        modifier = Modifier
          .align(Alignment.BottomStart)
          .padding(16.dp)
          .fillMaxWidth(0.75f)
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
          AsyncImage(
            model = shortItem.channelAvatar,
            contentDescription = shortItem.channelName,
            modifier = Modifier
              .size(40.dp)
              .clip(CircleShape),
            contentScale = ContentScale.Crop
          )
          Text(
            text = shortItem.channelName,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp
          )
          Button(
            onClick = { isSubscribed = !isSubscribed },
            colors = ButtonDefaults.buttonColors(
              containerColor = if (isSubscribed) Color.DarkGray else YouTubeRed
            ),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
            modifier = Modifier.height(32.dp)
          ) {
            Text(text = if (isSubscribed) "Subscribed" else "Subscribe", fontSize = 12.sp, color = Color.White)
          }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
          text = shortItem.title,
          color = Color.White,
          fontSize = 14.sp,
          maxLines = 2
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(Icons.Default.MusicNote, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
          Spacer(modifier = Modifier.width(4.dp))
          Text(text = shortItem.soundTitle, color = Color.White, fontSize = 12.sp)
        }
      }
    }
  }
}
