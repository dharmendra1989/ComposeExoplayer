package com.player.myapplication.utils

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class PipActionReceiver(private val isPlaying: Boolean) : BroadcastReceiver() {
    var clickListener: ClickListener? = null

    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            "ACTION_PLAY" -> {
                // update player state
                clickListener?.sendPlayBackStatus(false)
            }

            "ACTION_PAUSE" -> {
                // update player state
                if (isPlaying) {
                    clickListener?.sendPlayBackStatus(false)
                } else {
                    clickListener?.sendPlayBackStatus(true)
                }
            }
        }
    }
}