package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.YouTubeRed
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(onTimeout: () -> Unit) {
  var startAnimation by remember { mutableStateOf(false) }
  val scale = animateFloatAsState(
    targetValue = if (startAnimation) 1.0f else 0.5f,
    animationSpec = tween(durationMillis = 800),
    label = "splash_scale"
  )

  LaunchedEffect(key1 = true) {
    startAnimation = true
    delay(1600)
    onTimeout()
  }

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(Color(0xFF0F0F0F)),
    contentAlignment = Alignment.Center
  ) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      modifier = Modifier.scale(scale.value)
    ) {
      Box(
        modifier = Modifier
          .size(110.dp)
          .background(YouTubeRed, shape = androidx.compose.foundation.shape.RoundedCornerShape(24.dp)),
        contentAlignment = Alignment.Center
      ) {
        // Fallback or icon
        Text(
          text = "▶",
          color = Color.White,
          fontSize = 54.sp,
          fontWeight = FontWeight.Bold
        )
      }
      Spacer(modifier = Modifier.height(24.dp))
      Text(
        text = "YouTube",
        color = Color.White,
        fontSize = 32.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.5.sp
      )
      Spacer(modifier = Modifier.height(8.dp))
      Text(
        text = "Stream the World",
        color = Color(0xFFAAAAAA),
        fontSize = 14.sp
      )
    }
  }
}
