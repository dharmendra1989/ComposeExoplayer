package com.player.myapplication

import android.app.Activity
import android.content.IntentFilter
import android.graphics.Bitmap
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.RequiresApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.ContextCompat.registerReceiver
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.common.Player
import androidx.media3.ui.compose.PlayerSurface
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.player.myapplication.ui.theme.MyApplicationTheme
import com.player.myapplication.utils.ClickListener
import com.player.myapplication.utils.PipActionReceiver
import com.player.myapplication.utils.Screen
import com.player.myapplication.utils.Utils.enterPipMode
import com.player.myapplication.utils.Utils.updatedPipParams
import com.player.myapplication.viewmodel.VideoDetailViewModel
import com.player.myapplication.viewmodel.VideoListViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private var isPipPlaying = mutableStateOf(false)

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                AppNavHost({
                    isPipPlaying.value = it
                })
            }
        }
    }

    override fun onUserLeaveHint() {
        super.onUserLeaveHint()
        enterPipMode(isPipPlaying)
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun AppNavHost(onPlayPause: (isPipPlaying: Boolean) -> Unit,navController: NavHostController = rememberNavController()) {
    val lifecycleOwner = LocalLifecycleOwner.current
    val context = LocalContext.current
    val activity = LocalActivity.current

    val viewModel: VideoDetailViewModel = hiltViewModel()
    val isPlaying by viewModel.isPlaying.collectAsStateWithLifecycle()
    val playerState by viewModel.playerState.collectAsStateWithLifecycle()
    val receiver = remember { PipActionReceiver(isPlaying)}
    val playbackState by viewModel.playbackState.collectAsStateWithLifecycle()

    LaunchedEffect(isPlaying) {
        onPlayPause(isPlaying)

        activity?.updatedPipParams(derivedStateOf { isPlaying })?.let {
            activity.setPictureInPictureParams(it)
        }
    }

    DisposableEffect(lifecycleOwner) {
        receiver.clickListener = object : ClickListener {
            override fun sendPlayBackStatus(isPlaying: Boolean) {
                if (playbackState == Player.STATE_ENDED) {
                    playerState?.seekTo(0)
                    playerState?.play()
                } else {
                    if (isPlaying) {
                        playerState?.pause()
                    } else {
                        playerState?.play()
                    }
                }
            }
        }

        val filter = IntentFilter().apply {
            addAction("ACTION_PLAY")
            addAction("ACTION_PAUSE")
        }
        registerReceiver(
            context,
            receiver,
            filter,
            ContextCompat.RECEIVER_NOT_EXPORTED
        )

        onDispose {
            context.unregisterReceiver(receiver)
        }
    }


    NavHost(navController, startDestination = Screen.VideoList.route) {
        composable(Screen.VideoList.route) {
            VideoListScreen(onVideoClick = { url ->
                navController.navigate(Screen.VideoDetail.createRoute(Uri.encode(url)))
            })
        }
        composable(
            route = Screen.VideoDetail.route,
            arguments = listOf(navArgument("videoUrl") { type = NavType.StringType })
        ) { backStackEntry ->
            val encoded = backStackEntry.arguments?.getString("videoUrl") ?: ""
            val videoUrl = Uri.decode(encoded)
            VideoDetailScreen(videoUrl = videoUrl,viewModel)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VideoListScreen(
    onVideoClick: (String) -> Unit,
    viewModel: VideoListViewModel = hiltViewModel()) {

    val videoList by viewModel.videos.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Video Listing") }
            )
        },
        content = { innerPadding ->
            when {
                videoList.isLoading -> {
                    Log.e("VideoListScreen", "Loading videos...")
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            color = Color.LightGray,
                            strokeWidth = 3.dp,
                            modifier = Modifier.size(50.dp)
                        )
                    }
                }

                videoList.itemList.isNotEmpty() -> {
                    LazyColumn(contentPadding = innerPadding) {
                        items(videoList.itemList) { videoItem ->
                            var bmFrame by remember { mutableStateOf<Bitmap?>(null) }

                            LaunchedEffect(videoItem.url) {
                                withContext(Dispatchers.IO) {
                                    val retriever = MediaMetadataRetriever()
                                    retriever.setDataSource(videoItem.url, HashMap())
                                    bmFrame = retriever.getFrameAtTime(1_000_000) // 1 sec
                                    retriever.release()
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 8.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable {
                                        onVideoClick(videoItem.url)
                                    }, contentAlignment = Alignment.Center
                            ) {
                                bmFrame?.let {
                                    Image(
                                        bitmap = it.asImageBitmap(),
                                        contentDescription = "Video frame",
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(220.dp),
                                        contentScale = ContentScale.Crop
                                    )

                                    Image(
                                        painter = painterResource(R.drawable.play_icon),
                                        "",
                                        modifier = Modifier.size(40.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))
                        }
                    }
                }
                else -> {
                    Text("No data available")
                }
            }
        })
}

@Composable
fun VideoDetailScreen(
    videoUrl: String, viewModel: VideoDetailViewModel = hiltViewModel()
) {
    val context = LocalContext.current

    LaunchedEffect(videoUrl) {
        viewModel.initPlayer(context, videoUrl)
    }

    val playerState by viewModel.playerState.collectAsStateWithLifecycle()
    val isPlaying by viewModel.isPlaying.collectAsStateWithLifecycle()
    val playbackState by viewModel.playbackState.collectAsStateWithLifecycle()

    val lifecycleOwner = LocalLifecycleOwner.current
    val activity = context as? Activity

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE -> {
                    if ((activity?.isInPictureInPictureMode ?: false)) {
                        playerState?.play()
                    } else {
                        playerState?.pause()
                    }
                }

                Lifecycle.Event.ON_RESUME -> playerState?.play()
                Lifecycle.Event.ON_STOP -> playerState?.pause()

                else -> Unit
            }
        }

        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }


    Box(modifier = Modifier.fillMaxSize()) {
        PlayerSurface(
            player = playerState,
            modifier = Modifier.fillMaxSize()
        )

        if (activity?.isInPictureInPictureMode == false) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.Center)
                    .padding(12.dp),
                horizontalArrangement = Arrangement.Center
            ) {
                IconButton(onClick = {
                    if (playbackState == Player.STATE_ENDED) {
                        playerState?.seekTo(0)
                        playerState?.play()
                    } else {
                        if (isPlaying) {
                            playerState?.pause()
                        } else {
                            playerState?.play()
                        }
                    }
                }) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(48.dp)
                    )
                }
            }
        }
    }

}




