package com.player.myapplication

import com.player.myapplication.model.VideoItem

data class UiState(
    val isLoading: Boolean = false,
    val itemList: List<VideoItem> = emptyList()
)
