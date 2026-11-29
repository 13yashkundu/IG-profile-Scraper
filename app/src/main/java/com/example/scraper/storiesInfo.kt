package com.example.scraper

data class storiesInfo(
    val result: StoryResultData? = null
)

data class StoryResultData(
    val items: List<StoryItem>? = emptyList()
)
data class StoryItem(
    val id: String? = "",
    val type: String? = "",
    val url: String? = "",
    val thumbnailUrl: String? = "",
    val width: Int? = 0,
    val height: Int? = 0,
    val duration: Double? = 0.0,
    val hasAudio: Boolean? = false,
    val audio: audio? = null,
    val takenAt: Long? = 0L,
    val isPaidPartnership: Boolean? = false
)