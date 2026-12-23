package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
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
fun AdminDashboardScreen(viewModel: YouTubeViewModel, onBack: () -> Unit) {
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
      Text("Admin Dashboard", color = MaterialTheme.colorScheme.onBackground, fontSize = 20.sp, fontWeight = FontWeight.Bold)
    }

    Spacer(modifier = Modifier.height(16.dp))

    LazyColumn(modifier = Modifier.fillMaxSize()) {
      item {
        Text("Platform Statistics", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        Spacer(modifier = Modifier.height(12.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
          StatCard(title = "Total Users", value = "48,250", modifier = Modifier.weight(1f))
          StatCard(title = "Active Videos", value = "1,420", modifier = Modifier.weight(1f))
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
          StatCard(title = "Daily Streams", value = "18.4K", modifier = Modifier.weight(1f))
          StatCard(title = "Reports Reviewed", value = "100%", modifier = Modifier.weight(1f))
        }

        Spacer(modifier = Modifier.height(24.dp))
        Text("Content Moderation & Management", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        Spacer(modifier = Modifier.height(12.dp))

        AdminActionRow(title = "Manage Users & Accounts", subtitle = "View accounts, revoke access or ban violators")
        AdminActionRow(title = "Review Reported Content", subtitle = "0 reported videos pending review")
        AdminActionRow(title = "Manage Categories", subtitle = "Add or edit homepage category filters")
        AdminActionRow(title = "Platform Announcements", subtitle = "Broadcast messages to all connected clients")
      }
    }
  }
}

@Composable
fun StatCard(title: String, value: String, modifier: Modifier = Modifier) {
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(12.dp),
    color = MaterialTheme.colorScheme.surfaceVariant
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Text(title, color = Color.Gray, fontSize = 12.sp)
      Spacer(modifier = Modifier.height(8.dp))
      Text(value, color = MaterialTheme.colorScheme.onSurface, fontSize = 20.sp, fontWeight = FontWeight.Bold)
    }
  }
}

@Composable
fun AdminActionRow(title: String, subtitle: String) {
  Surface(
    modifier = Modifier
      .fillMaxWidth()
      .padding(vertical = 6.dp),
    shape = RoundedCornerShape(8.dp),
    color = MaterialTheme.colorScheme.surfaceVariant
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Text(title, color = MaterialTheme.colorScheme.onSurface, fontSize = 15.sp, fontWeight = FontWeight.Bold)
      Spacer(modifier = Modifier.height(4.dp))
      Text(subtitle, color = Color.Gray, fontSize = 12.sp)
    }
  }
}
