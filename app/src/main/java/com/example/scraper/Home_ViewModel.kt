package com.example.scraper

import android.util.Log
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
    val shouldNavigate : Boolean = false,
    val highlightList : List<highlightInfo> = emptyList()
)

class Home_ViewModel : ViewModel() {
    val _uiState = MutableStateFlow(HomeUiState())
    val uiState = _uiState.asStateFlow()

    val repository : Home_Repository = Home_Repository()

    var activeUser : String = " "
    fun selectCategory(category: CategoryType) {
        _uiState.value = _uiState.value.copy(selectedCategory = category)
    }

    fun getProfile(userName : String){

        viewModelScope.launch { _uiState.value = _uiState.value.copy(
            isSearching = true,
            errMsg = ""
        )

            val cleanUsername = userName.trim().replace("@", "")
            activeUser = cleanUsername

            if (cleanUsername.isEmpty()) {
                _uiState.value = _uiState.value.copy(
                    isSearching = false,
                    errMsg = "Please enter a valid username"
                )
                return@launch
            }
            try {

                val response = repository.getProfile(cleanUsername)

                android.util.Log.d("NAV_DEBUG", "code=${response.code()} isSuccessful=${response.isSuccessful} body=${response.body()}")

                val scrapedProfile = response.body()?.result
                if (response.isSuccessful && scrapedProfile != null) {

                        _uiState.value = _uiState.value.copy(
                            isSearching = false,
                            profileInfo = scrapedProfile,
                            shouldNavigate = true
                        )
                }else {
                    val errorMsg = when {
                        response.code() == 404 -> "Username @$cleanUsername not found"
                        response.isSuccessful -> "Could not load profile data"
                        else -> "API Error ${response.code()}: ${response.message()}"
                    }
                    _uiState.value = _uiState.value.copy(
                        isSearching = false,
                        shouldNavigate = false,
                        errMsg = errorMsg
                    )
                }
            }catch (ex : Exception){
                _uiState.value = _uiState.value.copy(
                    isSearching = false,
                    errMsg = "Network Error: ${ex.localizedMessage}"
                )
            }
        }
    }

    fun onNavigated(){
        _uiState.value = _uiState.value.copy(shouldNavigate = false)
    }

    fun getPosts(){
        viewModelScope.launch {
            repository.getPosts(activeUser)
        }
    }

    fun getStories(){
        viewModelScope.launch {
            repository.getStories(activeUser)
        }
    }


}