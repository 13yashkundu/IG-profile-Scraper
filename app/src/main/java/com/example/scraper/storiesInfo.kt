package com.example.scraper

data class storiesInfo(
    val result: StoryItems? = null
)

data class StoryItems(
    val items: List<StoryItem>? = emptyList(),
    val owner : userInfo? = null
)

data class userInfo(
    val userId : String? = null,
    val username : String? = null,
    val avatarUrl : String? = null,
    val isPrivate : Boolean = false,
    val isVerified : Boolean = false

)
data class StoryItem(
    val id: String? = "",
    val type: String? = "",
    val url: String? = "",
    val thumbnailUrl: String? = "",
    val title : String? = null,
    val width: Int? = 0,
    val height: Int? = 0,
    val duration: Double? = 0.0,
    val hasAudio: Boolean? = false,
    val audio: audio? = null,
    val versions: List<MediaVersion>? = emptyList(),
    val takenAt: Long? = 0L,
    val isPaidPartnership: Boolean? = false,
    val music: MusicInfo? = null
)