package com.player.myapplication.utils

import android.app.Activity
import android.app.PendingIntent
import android.app.PictureInPictureParams
import android.app.RemoteAction
import android.content.Intent
import android.graphics.drawable.Icon
import android.os.Build
import android.util.Rational
import androidx.compose.runtime.State

object Utils {
    fun Activity.enterPipMode(isPlaying: State<Boolean>) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val params = updatedPipParams(isPlaying)
            params?.let {
                enterPictureInPictureMode(it)
            }
        }
    }

    fun Activity.updatedPipParams(isPlaying: State<Boolean>): PictureInPictureParams? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val playIntent = PendingIntent.getBroadcast(
                this, 0, Intent("ACTION_PLAY").setPackage(packageName), PendingIntent.FLAG_IMMUTABLE
            )

            val pauseIntent = PendingIntent.getBroadcast(
                this,
                1,
                Intent("ACTION_PAUSE").setPackage(packageName),
                PendingIntent.FLAG_IMMUTABLE
            )

            val playAction = RemoteAction(
                Icon.createWithResource(this, android.R.drawable.ic_media_play),
                "Play",
                "Play",
                playIntent
            )

            val pauseAction = RemoteAction(
                Icon.createWithResource(this, android.R.drawable.ic_media_pause),
                "Pause",
                "Pause",
                pauseIntent
            )

            PictureInPictureParams.Builder().setAspectRatio(Rational(16, 9))
                .setActions(if (isPlaying.value) listOf(pauseAction) else listOf(playAction))
                .build()
        } else {
            null
        }
    }
}