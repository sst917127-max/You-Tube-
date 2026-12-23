package com.example.data

data class VideoItem(
  val id: String = "",
  val title: String = "",
  val description: String = "",
  val videoUrl: String = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4",
  val thumbnailUrl: String = "https://images.unsplash.com/photo-1618005182384-a83a8bd57fbe?w=600",
  val channelId: String = "",
  val channelName: String = "",
  val channelAvatar: String = "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=100",
  val views: String = "125K views",
  val uploadedAt: String = "2 hours ago",
  val duration: String = "10:45",
  val category: String = "All",
  val likesCount: Int = 1200,
  val dislikesCount: Int = 45,
  val isLiked: Boolean = false,
  val isDisliked: Boolean = false,
  val isSavedToPlaylist: Boolean = false,
  val isWatchLater: Boolean = false,
  val tags: List<String> = emptyList(),
  val visibility: String = "Public"
)

data class ShortItem(
  val id: String = "",
  val title: String = "",
  val videoUrl: String = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4",
  val channelName: String = "",
  val channelAvatar: String = "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=100",
  val likesCount: Int = 45000,
  val commentsCount: Int = 320,
  val soundTitle: String = "Original Sound - Creator",
  val isSubscribed: Boolean = false
)

data class CommentItem(
  val id: String = "",
  val videoId: String = "",
  val authorName: String = "",
  val authorAvatar: String = "",
  val text: String = "",
  val timestamp: String = "1 hour ago",
  val likes: Int = 12
)

data class ChannelItem(
  val id: String = "",
  val name: String = "",
  val handle: String = "",
  val avatarUrl: String = "",
  val bannerUrl: String = "",
  val description: String = "",
  val subscribersCount: String = "1.2M",
  val isSubscribed: Boolean = false
)

data class NotificationItem(
  val id: String = "",
  val title: String = "",
  val message: String = "",
  val timestamp: String = "",
  val type: String = "video", // video, subscriber, comment, like
  val read: Boolean = false
)

data class Playlist(
  val id: String = "",
  val title: String = "",
  val videoCount: Int = 0,
  val thumbnail: String = ""
)
