package com.example.scraper

import com.google.gson.JsonObject
import retrofit2.Response

class Home_Repository {
    suspend fun getProfile(username : String) : Response<JsonObject>{
        return ClientAPI.instagramAPI.getProfile(
            userRequest(username))
    }

    suspend fun getStories(username: String) : Response<JsonObject>{
        return ClientAPI.instagramAPI.getStories(
            userRequest(username))
    }

    suspend fun getPosts(username: String): Response<JsonObject>{
        return ClientAPI.instagramAPI.getPosts(
            userRequest(username))
    }
}