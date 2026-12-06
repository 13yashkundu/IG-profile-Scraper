package com.example.scraper

data class highlightInfo(
    val result: HighlightListResult? = null
)

data class HighlightListResult(
    val items: List<HighlightListItem>? = emptyList(),
    val pageInfo: PageInfo? = null
)

data class PageInfo(
    val hasNextPage: Boolean? = false
)

data class HighlightListItem(
    val id: String? = "",
    val title: String? = "",
    val coverImageUrl: String? = "",
    val owner: HighlightOwner? = null
)

data class HighlightOwner(
    val userId: String? = "",
    val username: String? = ""
)