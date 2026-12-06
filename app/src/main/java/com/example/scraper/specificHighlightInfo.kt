package com.example.scraper

data class specificHighlightInfo(
    val result: SpecificHighlightResult? = null
)

data class SpecificHighlightResult(
    val items: List<StoryItem>? = emptyList()
)

data class MediaVersion(
    val url: String? = ""
)

data class MusicInfo(
    val title: String? = "",
    val artist: String? = ""
)