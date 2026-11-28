package com.example.scraper

import kotlin.time.Duration

data class postInfo(
    val results : List<items>
)

data class items(
    val type : String,
    val media : List<media>
)

data class media(
    val url : String,
    val duration: Double,
    val hasAudio : Boolean,
    val audio: audio
)

data class audio(
    val url: String,
    val bitrate: Int
)