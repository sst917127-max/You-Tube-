package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.VideoItem
import com.example.data.YouTubeViewModel

@Composable
fun SearchScreen(
  viewModel: YouTubeViewModel,
  onBack: () -> Unit,
  onVideoClick: (VideoItem) -> Unit
) {
  var query by remember { mutableStateOf("") }
  val recentSearches by viewModel.recentSearches.collectAsState()
  val videos by viewModel.videos.collectAsState()

  val searchResults = remember(query, videos) {
    if (query.isBlank()) emptyList()
    else videos.filter { it.title.contains(query, ignoreCase = true) || it.category.contains(query, ignoreCase = true) }
  }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background)
      .padding(16.dp)
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically
    ) {
      IconButton(onClick = onBack) {
        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = MaterialTheme.colorScheme.onBackground)
      }
      OutlinedTextField(
        value = query,
        onValueChange = { query = it },
        placeholder = { Text("Search YouTube") },
        modifier = Modifier
          .weight(1f)
          .height(50.dp),
        shape = RoundedCornerShape(24.dp),
        singleLine = true,
        trailingIcon = {
          if (query.isNotEmpty()) {
            IconButton(onClick = { query = "" }) {
              Icon(Icons.Default.Close, contentDescription = "Clear")
            }
          }
        },
        colors = OutlinedTextFieldDefaults.colors(
          focusedBorderColor = MaterialTheme.colorScheme.onBackground,
          unfocusedBorderColor = Color.Gray
        )
      )
      IconButton(
        onClick = {
          if (query.isNotBlank()) {
            viewModel.addRecentSearch(query)
          }
        }
      ) {
        Icon(Icons.Default.Search, contentDescription = "Search", tint = MaterialTheme.colorScheme.onBackground)
      }
    }

    Spacer(modifier = Modifier.height(16.dp))

    if (query.isBlank()) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text("Recent searches", color = MaterialTheme.colorScheme.onBackground, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
        TextButton(onClick = { viewModel.clearRecentSearches() }) {
          Text("Clear all", color = MaterialTheme.colorScheme.primary)
        }
      }

      LazyColumn {
        items(recentSearches) { recent ->
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .clickable { query = recent }
              .padding(vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Icon(Icons.Default.History, contentDescription = null, tint = Color.Gray)
            Spacer(modifier = Modifier.width(16.dp))
            Text(recent, color = MaterialTheme.colorScheme.onBackground, fontSize = 15.sp)
          }
        }
      }
    } else {
      LazyColumn(modifier = Modifier.fillMaxSize()) {
        items(searchResults) { video ->
          VideoCard(video = video, onClick = {
            viewModel.addRecentSearch(query)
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
}
