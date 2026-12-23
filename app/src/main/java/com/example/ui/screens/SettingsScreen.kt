package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.YouTubeViewModel

@Composable
fun SettingsScreen(viewModel: YouTubeViewModel, onBack: () -> Unit) {
  var darkMode by remember { mutableStateOf(true) }
  var autoplay by remember { mutableStateOf(true) }
  var notificationsEnabled by remember { mutableStateOf(true) }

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
      Spacer(modifier = Modifier.width(8.dp))
      Text("Settings", color = MaterialTheme.colorScheme.onBackground, fontSize = 20.sp, fontWeight = FontWeight.Bold)
    }

    Spacer(modifier = Modifier.height(16.dp))

    LazyColumn(modifier = Modifier.fillMaxSize()) {
      item {
        SettingToggleRow(title = "Dark Theme", subtitle = "Use dark appearance across YouTube", checked = darkMode, onCheckedChange = { darkMode = it })
        SettingToggleRow(title = "Autoplay next video", subtitle = "Automatically play next video when current finishes", checked = autoplay, onCheckedChange = { autoplay = it })
        SettingToggleRow(title = "Push Notifications", subtitle = "Receive alerts for new uploads and subscriptions", checked = notificationsEnabled, onCheckedChange = { notificationsEnabled = it })
        
        Spacer(modifier = Modifier.height(24.dp))
        Text("Data & Privacy", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        Spacer(modifier = Modifier.height(12.dp))

        TextButton(onClick = { viewModel.clearHistory() }) {
          Text("Clear watch history", color = MaterialTheme.colorScheme.onBackground)
        }
        TextButton(onClick = { viewModel.clearRecentSearches() }) {
          Text("Clear search history", color = MaterialTheme.colorScheme.onBackground)
        }

        Spacer(modifier = Modifier.height(24.dp))
        Text("About YouTube", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        Spacer(modifier = Modifier.height(8.dp))
        Text("Version 1.0.0 (Production Build)", color = Color.Gray, fontSize = 13.sp)
      }
    }
  }
}

@Composable
fun SettingToggleRow(title: String, subtitle: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .padding(vertical = 12.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically
  ) {
    Column(modifier = Modifier.weight(1f)) {
      Text(title, color = MaterialTheme.colorScheme.onBackground, fontSize = 15.sp, fontWeight = FontWeight.Medium)
      Spacer(modifier = Modifier.height(2.dp))
      Text(subtitle, color = Color.Gray, fontSize = 12.sp)
    }
    Switch(checked = checked, onCheckedChange = onCheckedChange, colors = SwitchDefaults.colors(checkedThumbColor = MaterialTheme.colorScheme.primary))
  }
}
