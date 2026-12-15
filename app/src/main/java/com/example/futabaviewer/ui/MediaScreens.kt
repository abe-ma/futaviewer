package com.example.futabaviewer.ui

import android.view.ViewGroup
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.size.Size
import com.example.futabaviewer.data.Media
import com.example.futabaviewer.data.MediaType
import com.example.futabaviewer.data.Thread

/** スレ内の画像・動画だけをサムネイル一覧で見るモード。 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GridScreen(vm: AppViewModel, t: Thread) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("画像のみ (${t.media.size})") },
                navigationIcon = {
                    IconButton(onClick = vm::back) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "戻る") }
                },
                actions = { TextButton(onClick = { vm.save(t.media) }) { Text("全保存") } },
            )
        },
    ) { pad ->
        LazyVerticalGrid(
            columns = GridCells.Adaptive(110.dp),
            contentPadding = PaddingValues(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.padding(pad).fillMaxSize(),
        ) {
            itemsIndexed(t.media) { i, m ->
                Box(Modifier.aspectRatio(1f).clickable { vm.push(Screen.Viewer(i)) }) {
                    AsyncImage(m.thumbUrl, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                    if (m.type == MediaType.VIDEO) {
                        Icon(
                            Icons.Default.PlayArrow, null, tint = Color.White,
                            modifier = Modifier.align(Alignment.Center).background(Color(0x88000000), androidx.compose.foundation.shape.CircleShape).size(32.dp),
                        )
                    }
                }
            }
        }
    }
}

/** フォトビューア。左右スワイプで前後、ピンチ/ダブルタップで拡大、タップで操作バー表示切替。 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ViewerScreen(vm: AppViewModel, t: Thread, start: Int) {
    val pager = rememberPagerState(initialPage = start.coerceIn(0, (t.media.size - 1).coerceAtLeast(0))) { t.media.size }
    var chrome by remember { mutableStateOf(true) }
    Box(Modifier.fillMaxSize().background(Color.Black)) {
        HorizontalPager(pager, Modifier.fillMaxSize(), key = { t.media[it].url }) { page ->
            val m = t.media[page]
            when (m.type) {
                MediaType.IMAGE -> ZoomableImage(m.url) { chrome = !chrome }
                MediaType.VIDEO -> VideoPage(m.url, active = pager.currentPage == page)
            }
        }
        if (chrome) {
            TopAppBar(
                modifier = Modifier.align(Alignment.TopCenter),
                title = { Text("${pager.currentPage + 1} / ${t.media.size}") },
                navigationIcon = {
                    IconButton(onClick = vm::back) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "戻る") }
                },
                actions = {
                    TextButton(
                        onClick = { vm.save(listOf(t.media[pager.currentPage])) },
                        colors = ButtonDefaults.textButtonColors(contentColor = Color.White),
                    ) { Text("保存") }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0x99000000),
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White,
                    actionIconContentColor = Color.White,
                ),
            )
        }
    }
}

@Composable
private fun ZoomableImage(url: String, onTap: () -> Unit) {
    var scale by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }
    var box by remember { mutableStateOf(IntSize.Zero) }

    fun clamp(o: Offset, s: Float): Offset {
        val mx = box.width * (s - 1f) / 2f
        val my = box.height * (s - 1f) / 2f
        return Offset(o.x.coerceIn(-mx, mx), o.y.coerceIn(-my, my))
    }

    val ctx = LocalContext.current
    AsyncImage(
        model = ImageRequest.Builder(ctx).data(url).size(Size(2400, 2400)).build(),
        contentDescription = null,
        contentScale = ContentScale.Fit,
        modifier = Modifier
            .fillMaxSize()
            .clipToBounds()
            .onSizeChanged { box = it }
            .pointerInput(Unit) {
                detectTapGestures(
                    onTap = { onTap() },
                    onDoubleTap = {
                        if (scale > 1f) { scale = 1f; offset = Offset.Zero } else scale = 2.5f
                    },
                )
            }
            .pointerInput(Unit) {
                // 2本指、または拡大中のときだけジェスチャを消費し、等倍の片指スワイプはPagerに渡す
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    do {
                        val event = awaitPointerEvent()
                        val multi = event.changes.count { it.pressed } >= 2
                        if (multi || scale > 1f) {
                            val z = event.calculateZoom()
                            val pan = event.calculatePan()
                            scale = (scale * z).coerceIn(1f, 6f)
                            offset = if (scale == 1f) Offset.Zero else clamp(offset + pan * scale, scale)
                            event.changes.forEach { if (it.positionChanged()) it.consume() }
                        }
                    } while (event.changes.any { it.pressed })
                }
            }
            .graphicsLayer {
                scaleX = scale; scaleY = scale
                translationX = offset.x; translationY = offset.y
            },
    )
}

@Composable
private fun VideoPage(url: String, active: Boolean) {
    val ctx = LocalContext.current
    val player = remember(url) {
        ExoPlayer.Builder(ctx).build().apply {
            setMediaItem(MediaItem.fromUri(url))
            repeatMode = Player.REPEAT_MODE_ONE
            prepare()
        }
    }
    DisposableEffect(player) { onDispose { player.release() } }
    LaunchedEffect(active, player) { player.playWhenReady = active }
    AndroidView(
        modifier = Modifier.fillMaxSize(),
        factory = { c ->
            PlayerView(c).apply {
                layoutParams = ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
                this.player = player
            }
        },
        update = { it.player = player },
    )
}
