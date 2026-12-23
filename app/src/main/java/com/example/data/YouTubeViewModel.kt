package com.example.data

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class YouTubeViewModel(application: Application) : AndroidViewModel(application) {

  private val auth = FirebaseAuth.getInstance()
  private val db = try {
    FirebaseFirestore.getInstance()
  } catch (e: Exception) {
    null
  }

  // Auth State
  private val _currentUser = MutableStateFlow(auth.currentUser)
  val currentUser: StateFlow<com.google.firebase.auth.FirebaseUser?> = _currentUser.asStateFlow()

  private val _isGuest = MutableStateFlow(false)
  val isGuest: StateFlow<Boolean> = _isGuest.asStateFlow()

  // Selected Category
  private val _selectedCategory = MutableStateFlow("All")
  val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

  // Videos
  private val _videos = MutableStateFlow(sampleVideos)
  val videos: StateFlow<List<VideoItem>> = _videos.asStateFlow()

  // Shorts
  private val _shorts = MutableStateFlow(sampleShorts)
  val shorts: StateFlow<List<ShortItem>> = _shorts.asStateFlow()

  // Comments
  private val _comments = MutableStateFlow(sampleComments)
  val comments: StateFlow<List<CommentItem>> = _comments.asStateFlow()

  // Subscriptions
  private val _subscriptions = MutableStateFlow(sampleChannels)
  val subscriptions: StateFlow<List<ChannelItem>> = _subscriptions.asStateFlow()

  // Library / History / Watch Later / Liked / Playlists
  private val _watchHistory = MutableStateFlow<List<VideoItem>>(emptyList())
  val watchHistory: StateFlow<List<VideoItem>> = _watchHistory.asStateFlow()

  private val _likedVideos = MutableStateFlow<List<VideoItem>>(emptyList())
  val likedVideos: StateFlow<List<VideoItem>> = _likedVideos.asStateFlow()

  private val _watchLater = MutableStateFlow<List<VideoItem>>(emptyList())
  val watchLater: StateFlow<List<VideoItem>> = _watchLater.asStateFlow()

  private val _playlists = MutableStateFlow(samplePlaylists)
  val playlists: StateFlow<List<Playlist>> = _playlists.asStateFlow()

  // Notifications
  private val _notifications = MutableStateFlow(sampleNotifications)
  val notifications: StateFlow<List<NotificationItem>> = _notifications.asStateFlow()

  // Search
  private val _searchQuery = MutableStateFlow("")
  val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

  private val _recentSearches = MutableStateFlow<List<String>>(listOf("Android Jetpack Compose", "Kotlin Coroutines", "Firebase Firestore tutorial", "Lofi Beats 24/7", "Gaming Highlights"))
  val recentSearches: StateFlow<List<String>> = _recentSearches.asStateFlow()

  // User uploaded videos
  private val _myVideos = MutableStateFlow<List<VideoItem>>(emptyList())
  val myVideos: StateFlow<List<VideoItem>> = _myVideos.asStateFlow()

  init {
    auth.addAuthStateListener { firebaseAuth ->
      _currentUser.value = firebaseAuth.currentUser
    }
  }

  fun setGuestMode(guest: Boolean) {
    _isGuest.value = guest
  }

  fun signOut() {
    auth.signOut()
    _isGuest.value = false
  }

  fun selectCategory(category: String) {
    _selectedCategory.value = category
  }

  fun updateSearchQuery(query: String) {
    _searchQuery.value = query
  }

  fun addRecentSearch(query: String) {
    if (query.isNotBlank() && !_recentSearches.value.contains(query)) {
      val updated = listOf(query) + _recentSearches.value
      _recentSearches.value = updated
    }
  }

  fun clearRecentSearches() {
    _recentSearches.value = emptyList()
  }

  fun toggleLike(videoId: String) {
    _videos.value = _videos.value.map { video ->
      if (video.id == videoId) {
        val newLiked = !video.isLiked
        val newLikesCount = if (newLiked) video.likesCount + 1 else video.likesCount - 1
        val updatedVideo = video.copy(isLiked = newLiked, likesCount = newLikesCount)
        if (newLiked && !_likedVideos.value.any { it.id == videoId }) {
          _likedVideos.value = listOf(updatedVideo) + _likedVideos.value
        } else if (!newLiked) {
          _likedVideos.value = _likedVideos.value.filter { it.id != videoId }
        }
        updatedVideo
      } else video
    }
  }

  fun toggleWatchLater(video: VideoItem) {
    val exists = _watchLater.value.any { it.id == video.id }
    if (exists) {
      _watchLater.value = _watchLater.value.filter { it.id != video.id }
    } else {
      _watchLater.value = listOf(video) + _watchLater.value
    }
  }

  fun addToHistory(video: VideoItem) {
    if (!_watchHistory.value.any { it.id == video.id }) {
      _watchHistory.value = listOf(video) + _watchHistory.value
    }
  }

  fun clearHistory() {
    _watchHistory.value = emptyList()
  }

  fun toggleSubscribe(channelId: String) {
    _subscriptions.value = _subscriptions.value.map { channel ->
      if (channel.id == channelId) {
        channel.copy(isSubscribed = !channel.isSubscribed)
      } else channel
    }
  }

  fun addComment(videoId: String, text: String) {
    if (text.isNotBlank()) {
      val user = auth.currentUser
      val newComment = CommentItem(
        id = System.currentTimeMillis().toString(),
        videoId = videoId,
        authorName = user?.displayName ?: "Guest User",
        authorAvatar = user?.photoUrl?.toString() ?: "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=100",
        text = text,
        timestamp = "Just now",
        likes = 0
      )
      _comments.value = listOf(newComment) + _comments.value
    }
  }

  fun uploadVideo(title: String, description: String, category: String, visibility: String, videoUrl: String, thumbnailUrl: String) {
    val newVideo = VideoItem(
      id = "my_" + System.currentTimeMillis(),
      title = title,
      description = description,
      videoUrl = if (videoUrl.isNotBlank()) videoUrl else "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/TearsOfSteel.mp4",
      thumbnailUrl = if (thumbnailUrl.isNotBlank()) thumbnailUrl else "https://images.unsplash.com/photo-1618005182384-a83a8bd57fbe?w=600",
      channelId = "my_channel",
      channelName = auth.currentUser?.displayName ?: "My Creator Channel",
      channelAvatar = auth.currentUser?.photoUrl?.toString() ?: "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=100",
      views = "1 view",
      uploadedAt = "Just now",
      duration = "4:20",
      category = category,
      visibility = visibility
    )
    _myVideos.value = listOf(newVideo) + _myVideos.value
    _videos.value = listOf(newVideo) + _videos.value
  }

  fun deleteMyVideo(videoId: String) {
    _myVideos.value = _myVideos.value.filter { it.id != videoId }
    _videos.value = _videos.value.filter { it.id != videoId }
  }

  fun markNotificationsRead() {
    _notifications.value = _notifications.value.map { it.copy(read = true) }
  }
}

val sampleVideos = listOf(
  VideoItem(
    id = "v1",
    title = "Building a Next-Gen Android App with Jetpack Compose & Kotlin",
    description = "Learn how to build production-grade Android applications using Jetpack Compose, Material 3, Coroutines, and modern architecture patterns.",
    videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4",
    thumbnailUrl = "https://images.unsplash.com/photo-1618005182384-a83a8bd57fbe?w=600",
    channelId = "c1",
    channelName = "Android Developers",
    channelAvatar = "https://images.unsplash.com/photo-1570295999919-56ceb5ecca61?w=100",
    views = "452K views",
    uploadedAt = "3 days ago",
    duration = "14:20",
    category = "Technology",
    likesCount = 28000,
    tags = listOf("Android", "Compose", "Kotlin")
  ),
  VideoItem(
    id = "v2",
    title = "Epic Open World Gameplay Walkthrough - 4K 60FPS",
    description = "Experience the breathtaking graphics and immersive gameplay of the year's biggest RPG release.",
    videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ElephantsDream.mp4",
    thumbnailUrl = "https://images.unsplash.com/photo-1542751371-adc38448a05e?w=600",
    channelId = "c2",
    channelName = "Gaming Central",
    channelAvatar = "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=100",
    views = "1.2M views",
    uploadedAt = "1 day ago",
    duration = "22:15",
    category = "Gaming",
    likesCount = 95000,
    tags = listOf("Gaming", "RPG", "4K")
  ),
  VideoItem(
    id = "v3",
    title = "Lo-Fi Beats to Relax / Study to - 24/7 Chill Radio",
    description = "Relaxing lofi hip hop beats for studying, working, relaxing, and gaming.",
    videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4",
    thumbnailUrl = "https://images.unsplash.com/photo-1511671782779-c97d3d27a1d4?w=600",
    channelId = "c3",
    channelName = "Lofi Girl",
    channelAvatar = "https://images.unsplash.com/photo-1494790108377-be9c29b29330?w=100",
    views = "15M views",
    uploadedAt = "Streaming live",
    duration = "LIVE",
    category = "Music",
    likesCount = 890000,
    tags = listOf("Lofi", "Music", "Chill")
  ),
  VideoItem(
    id = "v4",
    title = "Mastering Artificial Intelligence & Large Language Models in 2026",
    description = "An in-depth guide to modern AI architecture, prompt engineering, and building agentic applications.",
    videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/TearsOfSteel.mp4",
    thumbnailUrl = "https://images.unsplash.com/photo-1677442136019-21780efad99a?w=600",
    channelId = "c4",
    channelName = "AI Engineering Hub",
    channelAvatar = "https://images.unsplash.com/photo-1628157582853-a796fa650a6a?w=100",
    views = "89K views",
    uploadedAt = "5 hours ago",
    duration = "18:40",
    category = "Technology",
    likesCount = 7400,
    tags = listOf("AI", "Gemini", "Coding")
  ),
  VideoItem(
    id = "v5",
    title = "Cinematic Travel Vlog: Exploring the Hidden Fjords of Norway",
    description = "Join us on an unforgettable journey through the majestic landscapes of Norway.",
    videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/Sintel.mp4",
    thumbnailUrl = "https://images.unsplash.com/photo-1506744038136-46273834b3fb?w=600",
    channelId = "c5",
    channelName = "Wanderlust Explorer",
    channelAvatar = "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=100",
    views = "320K views",
    uploadedAt = "4 days ago",
    duration = "12:05",
    category = "Movies",
    likesCount = 42000,
    tags = listOf("Travel", "Norway", "Cinematic")
  )
)

val sampleShorts = listOf(
  ShortItem(
    id = "s1",
    title = "Quick Kotlin Tip: Scope Functions Explained in 60 Seconds! ⚡",
    videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4",
    channelName = "Kotlin Expert",
    channelAvatar = "https://images.unsplash.com/photo-1570295999919-56ceb5ecca61?w=100",
    likesCount = 124000,
    commentsCount = 450,
    soundTitle = "Original Sound - Kotlin Expert"
  ),
  ShortItem(
    id = "s2",
    title = "Insane 1v4 Clutch in Championship Match! 🎮🔥",
    videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerEscapes.mp4",
    channelName = "Pro Gamer X",
    channelAvatar = "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=100",
    likesCount = 542000,
    commentsCount = 2100,
    soundTitle = "Epic Gaming Battle Theme"
  ),
  ShortItem(
    id = "s3",
    title = "Satisfying Kinetic Sand Art Creation 🎨✨",
    videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerFun.mp4",
    channelName = "Artistic Soul",
    channelAvatar = "https://images.unsplash.com/photo-1494790108377-be9c29b29330?w=100",
    likesCount = 89000,
    commentsCount = 180,
    soundTitle = "Relaxing ASMR Beats"
  )
)

val sampleComments = listOf(
  CommentItem(id = "cm1", videoId = "v1", authorName = "Alex Developer", authorAvatar = "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=100", text = "This tutorial is absolute gold! Cleared up all my questions on state hoisting.", timestamp = "2 hours ago", likes = 45),
  CommentItem(id = "cm2", videoId = "v1", authorName = "Sarah Code", authorAvatar = "https://images.unsplash.com/photo-1494790108377-be9c29b29330?w=100", text = "Thank you for making such detailed explanations. More Compose UI videos please!", timestamp = "5 hours ago", likes = 18),
  CommentItem(id = "cm3", videoId = "v1", authorName = "David Tech", authorAvatar = "https://images.unsplash.com/photo-1570295999919-56ceb5ecca61?w=100", text = "Subscribed instantly. Amazing presentation quality.", timestamp = "1 day ago", likes = 9)
)

val sampleChannels = listOf(
  ChannelItem(id = "c1", name = "Android Developers", handle = "@androiddevelopers", avatarUrl = "https://images.unsplash.com/photo-1570295999919-56ceb5ecca61?w=100", subscribersCount = "3.4M", isSubscribed = true),
  ChannelItem(id = "c2", name = "Gaming Central", handle = "@gamingcentral", avatarUrl = "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=100", subscribersCount = "12.8M", isSubscribed = true),
  ChannelItem(id = "c3", name = "Lofi Girl", handle = "@lofigirl", avatarUrl = "https://images.unsplash.com/photo-1494790108377-be9c29b29330?w=100", subscribersCount = "14.1M", isSubscribed = false)
)

val sampleNotifications = listOf(
  NotificationItem(id = "n1", title = "Android Developers uploaded a new video", message = "Building a Next-Gen Android App with Jetpack Compose", timestamp = "2 hours ago", type = "video"),
  NotificationItem(id = "n2", title = "New subscriber!", message = "Sarah Code subscribed to your channel", timestamp = "5 hours ago", type = "subscriber"),
  NotificationItem(id = "n3", title = "New comment on your video", message = "Alex Developer: 'This tutorial is absolute gold!'", timestamp = "1 day ago", type = "comment")
)

val samplePlaylists = listOf(
  Playlist(id = "p1", title = "Liked Videos", videoCount = 24, thumbnail = "https://images.unsplash.com/photo-1618005182384-a83a8bd57fbe?w=600"),
  Playlist(id = "p2", title = "Watch Later", videoCount = 8, thumbnail = "https://images.unsplash.com/photo-1542751371-adc38448a05e?w=600"),
  Playlist(id = "p3", title = "Jetpack Compose Masterclass", videoCount = 12, thumbnail = "https://images.unsplash.com/photo-1677442136019-21780efad99a?w=600")
)
