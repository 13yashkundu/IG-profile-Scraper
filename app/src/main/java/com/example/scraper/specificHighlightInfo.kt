package com.example.scraper

data class specificHighlightInfo(
    val result: SpecificHighlightResult? = null
)

data class SpecificHighlightResult(
    val items: List<StoryItem>? = emptyList()  // 🌟 Reuses StoryItem from storiesInfo.kt!
)

// 3. Optional Music Info in Highlight
data class MusicInfo(
    val title: String? = "",
    val artist: String? = ""
)