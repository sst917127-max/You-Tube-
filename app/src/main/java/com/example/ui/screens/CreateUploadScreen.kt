package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.YouTubeViewModel
import com.example.ui.theme.YouTubeRed

@Composable
fun CreateUploadScreen(viewModel: YouTubeViewModel, onUploaded: () -> Unit) {
  val context = LocalContext.current
  var title by remember { mutableStateOf("") }
  var description by remember { mutableStateOf("") }
  var category by remember { mutableStateOf("Technology") }
  var visibility by remember { mutableStateOf("Public") }
  var videoUrl by remember { mutableStateOf("") }
  var thumbnailUrl by remember { mutableStateOf("") }
  var isUploading by remember { mutableStateOf(false) }

  val scrollState = rememberScrollState()

  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background)
      .verticalScroll(scrollState)
      .padding(16.dp),
    horizontalAlignment = Alignment.CenterHorizontally
  ) {
    Text(
      text = "Upload Video to YouTube",
      color = MaterialTheme.colorScheme.onBackground,
      fontSize = 20.sp,
      fontWeight = FontWeight.Bold
    )

    Spacer(modifier = Modifier.height(24.dp))

    OutlinedTextField(
      value = title,
      onValueChange = { title = it },
      label = { Text("Video Title") },
      modifier = Modifier.fillMaxWidth(),
      shape = RoundedCornerShape(8.dp)
    )

    Spacer(modifier = Modifier.height(16.dp))

    OutlinedTextField(
      value = description,
      onValueChange = { description = it },
      label = { Text("Description") },
      modifier = Modifier
        .fillMaxWidth()
        .height(120.dp),
      shape = RoundedCornerShape(8.dp)
    )

    Spacer(modifier = Modifier.height(16.dp))

    OutlinedTextField(
      value = videoUrl,
      onValueChange = { videoUrl = it },
      label = { Text("Video URL (optional, MP4)") },
      modifier = Modifier.fillMaxWidth(),
      shape = RoundedCornerShape(8.dp)
    )

    Spacer(modifier = Modifier.height(16.dp))

    OutlinedTextField(
      value = thumbnailUrl,
      onValueChange = { thumbnailUrl = it },
      label = { Text("Thumbnail Image URL (optional)") },
      modifier = Modifier.fillMaxWidth(),
      shape = RoundedCornerShape(8.dp)
    )

    Spacer(modifier = Modifier.height(24.dp))

    if (isUploading) {
      LinearProgressIndicator(modifier = Modifier.fillMaxWidth(), color = YouTubeRed)
      Spacer(modifier = Modifier.height(16.dp))
      Text("Uploading video and processing...", color = MaterialTheme.colorScheme.onBackground)
    } else {
      Button(
        onClick = {
          if (title.isBlank()) {
            Toast.makeText(context, "Please enter a video title", Toast.LENGTH_SHORT).show()
          } else {
            isUploading = true
            viewModel.uploadVideo(title, description, category, visibility, videoUrl, thumbnailUrl)
            Toast.makeText(context, "Video uploaded successfully!", Toast.LENGTH_LONG).show()
            isUploading = false
            title = ""
            description = ""
            onUploaded()
          }
        },
        colors = ButtonDefaults.buttonColors(containerColor = YouTubeRed),
        modifier = Modifier
          .fillMaxWidth()
          .height(50.dp),
        shape = RoundedCornerShape(8.dp)
      ) {
        Text("Publish Video", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = androidx.compose.ui.graphics.Color.White)
      }
    }
  }
}
