package com.player.myapplication.viewmodel

import androidx.lifecycle.ViewModel
import com.player.myapplication.model.VideoItem
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

@HiltViewModel
class VideoListViewModel @Inject constructor() : ViewModel() {
    private val _videos = MutableStateFlow(
        listOf(
            VideoItem(
                "Big Buck Bunny",
                "https://www.exit109.com/~dnn/clips/RW20seconds_1.mp4"
            ),
            VideoItem("Elephant's Dream", "https://www.exit109.com/~dnn/clips/RW20seconds_2.mp4")
        )
    )
    val videos: StateFlow<List<VideoItem>> = _videos
}