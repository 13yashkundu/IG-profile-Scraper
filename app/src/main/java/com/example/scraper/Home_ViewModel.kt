package com.example.scraper

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
enum class CategoryType {
    PROFILE, STORIES, POSTS, REELS, HIGHLIGHTS
}

data class HomeUiState(
    val profileInfo : profileInfo? = null,
    val isSearching : Boolean = false,
    val errMsg : String = "",
    val selectedCategory: CategoryType = CategoryType.PROFILE,
    val postList : List<items> = emptyList(),
    val storiesData : StoryItems? = null,
    val shouldNavigate : Boolean = false,
    val selectedHighlightData: StoryItems? = null,
    val highlightData : highlightInfo? = null,
    val hasFetchedPosts: Boolean = false,
    val hasFetchedStories: Boolean = false,
    val hasFetchedHighlights: Boolean = false
)



private fun parseNetworkException(ex: Throwable): String {
    return when (ex) {
        is UnknownHostException -> "No internet connection. Please check your network."
        is SocketTimeoutException -> "Request timed out. Server took too long to respond."
        is IOException -> "Network error occurred. Please try again."
        else -> ex.localizedMessage ?: "An unexpected error occurred"
    }
}

private fun parseHttpError(statusCode: Int, rawErrorBody: String?): String {
    val errorText = rawErrorBody?.lowercase() ?: ""
    return when {
        statusCode == 403 || statusCode == 401 || errorText.contains("private") -> {
            "This account is private. Cannot scrape details."
        }
        statusCode == 404 || errorText.contains("not found") -> {
            "User profile not found."
        }
        statusCode == 429 -> {
            "Rate limit exceeded. Please wait a moment and try again."
        }
        statusCode >= 500 -> {
            "Server error ($statusCode). Please try again later."
        }
        else -> "API Error $statusCode: ${rawErrorBody ?: "Unknown error"}"
    }
}
class Home_ViewModel(application: Application) : AndroidViewModel(application) {
    val _uiState = MutableStateFlow(HomeUiState())
    val uiState = _uiState.asStateFlow()

    val repository : Home_Repository = Home_Repository()

    private val historyDao = AppDatabase.getDatabase(application).historyDao()

    val searchHistory: StateFlow<List<HistoryEntity>> = historyDao.getHistory()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    var activeUser : String = " "

    var highlightCache = mutableMapOf<String, StoryItems>()
    fun selectCategory(category: CategoryType) {
        _uiState.value = _uiState.value.copy(selectedCategory = category)
    }

    fun getProfile(userName : String){

        viewModelScope.launch { 
            _uiState.value = _uiState.value.copy(
                isSearching = true,
                errMsg = "",
                profileInfo = null,
                postList = emptyList(),
                storiesData = null,
                highlightData = null,
                selectedHighlightData = null,
                selectedCategory = CategoryType.PROFILE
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
                    historyDao.insertHistory(
                        HistoryEntity(
                            username = (scrapedProfile.username ?: cleanUsername).lowercase(),
                            fullName = scrapedProfile.fullName,
                            profilePicture = scrapedProfile.avatarUrl,
                            takenAt = System.currentTimeMillis()
                        )
                    )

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

    fun onHighlightOpened() {
        _uiState.value = _uiState.value.copy(selectedHighlightData = null)
    }

    fun onErrorShown() {
        _uiState.value = _uiState.value.copy(errMsg = "")
    }

    fun getPosts(){
        if (_uiState.value.hasFetchedPosts) return

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isSearching = true,
                errMsg = ""
            )


            try {
            val response = repository.getPosts(activeUser)
            if (response.isSuccessful) {
                val postList = response.body()?.result?.items ?: emptyList()
                _uiState.value = _uiState.value.copy(
                    isSearching = false,
                    postList = postList,
                    hasFetchedPosts = true
                )
            } else {
                val rawError = response.errorBody()?.string()
                val httpMessage = parseHttpError(response.code(), rawError)
                _uiState.value = _uiState.value.copy(
                    isSearching = false,
                    errMsg = httpMessage
                )
            }

        } catch (ex: UnknownHostException) {
                _uiState.value = _uiState.value.copy(
                    isSearching = false,
                    errMsg = "No Internet conection"
                )
            }catch (ex: SocketTimeoutException) {
                _uiState.value = _uiState.value.copy(
                    isSearching = false,
                    errMsg = "Conection timeout, Server is busy"
                )
            }catch (ex : ConnectException){
                _uiState.value = _uiState.value.copy(
                    isSearching = false,
                    errMsg = "Couldn't connect to server, please try agaian later"
                )
            }catch (ex : Exception){
                _uiState.value = _uiState.value.copy(
                    isSearching = false,
                    errMsg = "Something went wrong, please try again later"
                )
            }
        }
    }

    fun getStories() {

        if (_uiState.value.hasFetchedStories) return

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isSearching = true,
                errMsg = ""
            )

            try {
                val response = repository.getStories(activeUser)
                if (response.isSuccessful) {
                    val storyItemsObj = response.body()?.result
                    _uiState.value = _uiState.value.copy(
                        isSearching = false,
                        storiesData = storyItemsObj,
                        hasFetchedStories = true
                    )
                } else {
                    val rawError = response.errorBody()?.string()
                    _uiState.value = _uiState.value.copy(
                        isSearching = false,
                        errMsg = parseHttpError(response.code(), rawError)
                    )
                }
            } catch (ex: UnknownHostException) {
                _uiState.value = _uiState.value.copy(
                    isSearching = false,
                    errMsg = "No Internet conection"
                )
            }catch (ex: SocketTimeoutException) {
                _uiState.value = _uiState.value.copy(
                    isSearching = false,
                    errMsg = "Conection timeout, Server is busy"
                )
            }catch (ex : ConnectException){
                _uiState.value = _uiState.value.copy(
                    isSearching = false,
                    errMsg = "Couldn't connect to server, please try agaian later"
                )
            }catch (ex : Exception){
                _uiState.value = _uiState.value.copy(
                    isSearching = false,
                    errMsg = "Something went wrong, please try again later"
                )
            }


        }
    }

    fun getHighlightList() {

        if (_uiState.value.hasFetchedHighlights) return

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isSearching = true,
                errMsg = "",
                highlightData = null
            )
            try {
                val response = repository.getHighlightList(activeUser)
                if (response.isSuccessful) {
                    val highlights = response.body()
                    _uiState.value = _uiState.value.copy(
                        isSearching = false,
                        highlightData = highlights,
                        hasFetchedHighlights = true
                    )
                } else {
                    val rawError = response.errorBody()?.string()
                    _uiState.value = _uiState.value.copy(
                        isSearching = false,
                        errMsg = parseHttpError(response.code(), rawError)
                    )
                }
            }  catch (ex: UnknownHostException) {
                _uiState.value = _uiState.value.copy(
                    isSearching = false,
                    errMsg = "No Internet conection"
                )
            }catch (ex: SocketTimeoutException) {
                _uiState.value = _uiState.value.copy(
                    isSearching = false,
                    errMsg = "Conection timeout, Server is busy"
                )
            }catch (ex : ConnectException){
                _uiState.value = _uiState.value.copy(
                    isSearching = false,
                    errMsg = "Couldn't connect to server, please try agaian later"
                )
            }catch (ex : Exception){
                _uiState.value = _uiState.value.copy(
                    isSearching = false,
                    errMsg = "Something went wrong, please try again later"
                )
            }
        }
    }

    fun getSpecificHighlight(highlightId: String) {
        val cachedHighlight = highlightCache[highlightId]
        if (cachedHighlight != null){
            _uiState.value= _uiState.value.copy(
                isSearching = false,
                errMsg = "",
                selectedHighlightData = cachedHighlight
            )
            return
        }
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isSearching = true,
                errMsg = "",
                selectedHighlightData = null
            )
            try {
                val response = repository.getSpecificHighlight(highlightId)
                if (response.isSuccessful) {
                    val highlightStoryItems = response.body()?.result?.items
                    if (highlightStoryItems.isNullOrEmpty()) {
                        _uiState.value = _uiState.value.copy(
                            isSearching = false,
                            errMsg = "No stories found in this highlight"
                        )
                        return@launch
                    }

                    // Construct owner from current profileInfo
                    val currentProfile = _uiState.value.profileInfo
                    val ownerInfo = userInfo(
                        username = currentProfile?.username,
                        avatarUrl = currentProfile?.avatarUrl
                    )

                    val highlightStoryList = StoryItems(
                        items = highlightStoryItems,
                        owner = ownerInfo
                    )

                    highlightCache[highlightId] = highlightStoryList

                    _uiState.value = _uiState.value.copy(
                        isSearching = false,
                        selectedHighlightData = highlightStoryList
                    )
                } else {
                    val rawError = response.errorBody()?.string()
                    _uiState.value = _uiState.value.copy(
                        isSearching = false,
                        errMsg = parseHttpError(response.code(), rawError)
                    )
                }
            }  catch (ex: UnknownHostException) {
                _uiState.value = _uiState.value.copy(
                    isSearching = false,
                    errMsg = "No Internet conection"
                )
            }catch (ex: SocketTimeoutException) {
                _uiState.value = _uiState.value.copy(
                    isSearching = false,
                    errMsg = "Conection timeout, Server is busy"
                )
            }catch (ex : ConnectException){
                _uiState.value = _uiState.value.copy(
                    isSearching = false,
                    errMsg = "Couldn't connect to server, please try agaian later"
                )
            }catch (ex : Exception){
                _uiState.value = _uiState.value.copy(
                    isSearching = false,
                    errMsg = "Something went wrong, please try again later"
                )
            }
        }
    }

    fun deleteHistory(username: String) {
        viewModelScope.launch {
            historyDao.deleteByUsername(username)
        }
    }

    fun clearAllHistory() {
        viewModelScope.launch {
            historyDao.clearAll()
        }
    }

    fun clearProfileData(){
        highlightCache.clear()

        _uiState.value = _uiState.value.copy(
            profileInfo = null,
            storiesData = null,
            postList = emptyList(),
            highlightData = null,
            selectedHighlightData = null,
            errMsg = "",
            hasFetchedPosts= false,
            hasFetchedStories = false,
            hasFetchedHighlights = false,

        )
    }

}