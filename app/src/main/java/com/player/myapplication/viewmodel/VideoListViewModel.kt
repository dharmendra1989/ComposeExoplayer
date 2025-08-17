package com.player.myapplication.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.player.myapplication.model.UiState
import com.player.myapplication.model.VideoItem
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

@HiltViewModel
class VideoListViewModel @Inject constructor() : ViewModel() {
    private val _uiState = MutableStateFlow(UiState())
    val videos: StateFlow<UiState> = _uiState

    private val _videos = MutableStateFlow(
        listOf(
            VideoItem(
                "Big Buck Bunny",
                "https://www.exit109.com/~dnn/clips/RW20seconds_1.mp4"
            ),
            VideoItem("Elephant's Dream", "https://www.exit109.com/~dnn/clips/RW20seconds_2.mp4")
        )
    )

    init {
        loadData()
    }

    fun loadData() {
        viewModelScope.launch {
            _uiState.value = UiState(isLoading = true)
            delay(3000)
            _uiState.value = UiState(
                isLoading = false,
                itemList = _videos.value
            )
        }
    }
}