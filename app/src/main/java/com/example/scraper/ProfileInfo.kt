package com.example.scraper

data class ProfileResponse(
    val result: profileInfo? = null
)

data class profileInfo(
    val userId: String? = null,
    val username: String? = null,
    val fullName: String? = null,
    val avatarUrl: String? = null,
    val biography: String? = null,
    val postsCount: Int? = 0,
    val followersCount: Int? = 0,
    val followingCount: Int? = 0,
    val externalUrl: String? = null,
    val isPrivate: Boolean? = false,
    val isVerified: Boolean? = false
)