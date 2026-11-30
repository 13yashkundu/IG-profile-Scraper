package com.example.scraper

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
enum class CategoryType {
    PROFILE, STORIES, POSTS, REELS, HIGHLIGHTS
}

data class HomeUiState(
    val profileInfo : profileInfo? = null,
    val isSearching : Boolean = false,
    val errMsg : String = "",
    val selectedCategory: CategoryType = CategoryType.PROFILE,
    val postList : List<items> = emptyList(),
    val stroyList : List<StoryItem> = emptyList(),
    val highlightList : List<highlightInfo> = emptyList()
)

class Home_ViewModel : ViewModel() {
    val _uiState = MutableStateFlow(HomeUiState())
    val uiState = _uiState.asStateFlow()

    val repository : Home_Repository = Home_Repository()

    fun getProfile(apiKey : String , userName : String){

        viewModelScope.launch {
            val cleanUsername = userName.trim().replace("@", "")

            if (cleanUsername.isEmpty()) {
                _uiState.value = _uiState.value.copy(errMsg = "Please enter a valid username")
                return@launch
            }
            repository.getProfile(userName)
        }
    }

}