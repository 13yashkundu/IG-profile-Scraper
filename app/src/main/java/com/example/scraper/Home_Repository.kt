package com.example.scraper

import com.google.gson.JsonObject
import retrofit2.Response

class Home_Repository {
    suspend fun getProfile(username : String) : Response<ProfileResponse>{
        return ClientAPI.instagramAPI.getProfile(
            userRequest(username))
    }

    suspend fun getStories(username: String) : Response<storiesInfo>{
        return ClientAPI.instagramAPI.getStories(
            userRequest(username))
    }

    suspend fun getPosts(username: String): Response<postInfo>{
        return ClientAPI.instagramAPI.getPosts(
            userRequest(username))
    }

    suspend fun getHighlightList(username: String) : Response<highlightInfo>{
        return ClientAPI.instagramAPI.getHighlights(userRequest(username))
    }

    suspend fun getSpecificHighlight(highlightId: String): Response<specificHighlightInfo> {
        return ClientAPI.instagramAPI.getSpecificHighlight(
            highlightStoriesRequest(highlightId)
        )
    }
}