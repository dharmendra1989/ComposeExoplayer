package com.player.myapplication.utils

sealed class Screen(val route: String) {
    object VideoList : Screen("video_list")
    object VideoDetail : Screen("video_detail/{videoUrl}") {
        fun createRoute(videoUrl: String) = "video_detail/$videoUrl"
    }
}