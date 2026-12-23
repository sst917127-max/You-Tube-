package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.VideoItem
import com.example.data.YouTubeViewModel
import com.example.ui.screens.*
import com.example.ui.theme.YouTubeTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      YouTubeTheme(darkTheme = true) {
        val viewModel: YouTubeViewModel = viewModel()
        YouTubeAppRoot(viewModel)
      }
    }
  }
}

sealed class Screen(val route: String) {
  object Splash : Screen("splash")
  object Auth : Screen("auth")
  object Home : Screen("home")
  object Shorts : Screen("shorts")
  object Create : Screen("create")
  object Subscriptions : Screen("subscriptions")
  object Library : Screen("library")
  object VideoPlayer : Screen("video_player")
  object Search : Screen("search")
  object ChannelProfile : Screen("channel_profile")
  object Notifications : Screen("notifications")
  object Settings : Screen("settings")
  object AdminDashboard : Screen("admin_dashboard")
}

@Composable
fun YouTubeAppRoot(viewModel: YouTubeViewModel) {
  var currentScreen by remember { mutableStateOf<String>(Screen.Splash.route) }
  var selectedVideo by remember { mutableStateOf<VideoItem?>(null) }
  var selectedChannelId by remember { mutableStateOf<String>("c1") }
  val currentUser by viewModel.currentUser.collectAsState()
  val isGuest by viewModel.isGuest.collectAsState()

  Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
    when (currentScreen) {
      Screen.Splash.route -> {
        SplashScreen(onTimeout = {
          if (currentUser != null || isGuest) {
            currentScreen = Screen.Home.route
          } else {
            currentScreen = Screen.Auth.route
          }
        })
      }
      Screen.Auth.route -> {
        AuthScreen(viewModel = viewModel, onLoggedIn = {
          currentScreen = Screen.Home.route
        })
      }
      Screen.VideoPlayer.route -> {
        selectedVideo?.let { video ->
          VideoPlayerScreen(
            video = video,
            viewModel = viewModel,
            onBack = { currentScreen = Screen.Home.route },
            onChannelClick = { channelId ->
              selectedChannelId = channelId
              currentScreen = Screen.ChannelProfile.route
            }
          )
        } ?: run { currentScreen = Screen.Home.route }
      }
      Screen.Search.route -> {
        SearchScreen(
          viewModel = viewModel,
          onBack = { currentScreen = Screen.Home.route },
          onVideoClick = { video ->
            selectedVideo = video
            currentScreen = Screen.VideoPlayer.route
          }
        )
      }
      Screen.ChannelProfile.route -> {
        ChannelProfileScreen(
          channelId = selectedChannelId,
          viewModel = viewModel,
          onBack = { currentScreen = Screen.Home.route },
          onVideoClick = { video ->
            selectedVideo = video
            currentScreen = Screen.VideoPlayer.route
          }
        )
      }
      Screen.Notifications.route -> {
        NotificationsScreen(
          viewModel = viewModel,
          onBack = { currentScreen = Screen.Home.route }
        )
      }
      Screen.Settings.route -> {
        SettingsScreen(
          viewModel = viewModel,
          onBack = { currentScreen = Screen.Library.route }
        )
      }
      Screen.AdminDashboard.route -> {
        AdminDashboardScreen(
          viewModel = viewModel,
          onBack = { currentScreen = Screen.Library.route }
        )
      }
      else -> {
        // Main bottom navigation container
        Scaffold(
          bottomBar = {
            NavigationBar(
              containerColor = MaterialTheme.colorScheme.surface,
              contentColor = MaterialTheme.colorScheme.onSurface
            ) {
              NavigationBarItem(
                selected = currentScreen == Screen.Home.route,
                onClick = { currentScreen = Screen.Home.route },
                icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                label = { Text("Home") }
              )
              NavigationBarItem(
                selected = currentScreen == Screen.Shorts.route,
                onClick = { currentScreen = Screen.Shorts.route },
                icon = { Icon(Icons.Default.PlayCircle, contentDescription = "Shorts") },
                label = { Text("Shorts") }
              )
              NavigationBarItem(
                selected = currentScreen == Screen.Create.route,
                onClick = { currentScreen = Screen.Create.route },
                icon = { Icon(Icons.Default.AddCircle, contentDescription = "Create") },
                label = { Text("Create") }
              )
              NavigationBarItem(
                selected = currentScreen == Screen.Subscriptions.route,
                onClick = { currentScreen = Screen.Subscriptions.route },
                icon = { Icon(Icons.Default.Subscriptions, contentDescription = "Subscriptions") },
                label = { Text("Subscriptions") }
              )
              NavigationBarItem(
                selected = currentScreen == Screen.Library.route,
                onClick = { currentScreen = Screen.Library.route },
                icon = { Icon(Icons.Default.VideoLibrary, contentDescription = "You") },
                label = { Text("You") }
              )
            }
          }
        ) { innerPadding ->
          Box(modifier = Modifier.padding(innerPadding)) {
            when (currentScreen) {
              Screen.Home.route -> HomeScreen(
                viewModel = viewModel,
                onVideoClick = { video ->
                  selectedVideo = video
                  currentScreen = Screen.VideoPlayer.route
                },
                onSearchClick = { currentScreen = Screen.Search.route },
                onNotificationClick = { currentScreen = Screen.Notifications.route },
                onProfileClick = { currentScreen = Screen.Library.route }
              )
              Screen.Shorts.route -> ShortsScreen(viewModel = viewModel)
              Screen.Create.route -> CreateUploadScreen(
                viewModel = viewModel,
                onUploaded = { currentScreen = Screen.Home.route }
              )
              Screen.Subscriptions.route -> SubscriptionsScreen(
                viewModel = viewModel,
                onVideoClick = { video ->
                  selectedVideo = video
                  currentScreen = Screen.VideoPlayer.route
                },
                onChannelClick = { channelId ->
                  selectedChannelId = channelId
                  currentScreen = Screen.ChannelProfile.route
                }
              )
              Screen.Library.route -> LibraryScreen(
                viewModel = viewModel,
                onVideoClick = { video ->
                  selectedVideo = video
                  currentScreen = Screen.VideoPlayer.route
                },
                onSettingsClick = { currentScreen = Screen.Settings.route },
                onAdminClick = { currentScreen = Screen.AdminDashboard.route }
              )
            }
          }
        }
      }
    }
  }
}
