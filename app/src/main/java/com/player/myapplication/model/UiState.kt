package com.player.myapplication.model

data class UiState(
    val isLoading: Boolean = false,
    val itemList: List<VideoItem> = emptyList()
)