package com.example.futabaviewer.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.example.futabaviewer.data.MediaType
import com.example.futabaviewer.data.Post

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ThreadScreen(vm: AppViewModel, s: Screen.ThreadView) {
    val t = (vm.thread as? Load.Ok)?.data
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("${s.board.label} No.${s.id}", maxLines = 1) },
                navigationIcon = {
                    IconButton(onClick = vm::back) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "戻る") }
                },
                actions = {
                    if (t != null && t.media.isNotEmpty()) {
                        TextButton(onClick = { vm.push(Screen.Grid) }) { Text("画像のみ(${t.media.size})") }
                        TextButton(onClick = { vm.save(t.media) }) { Text("全保存") }
                    }
                },
            )
        },
    ) { pad ->
        Box(Modifier.padding(pad).fillMaxSize()) {
            when (val state = vm.thread) {
                is Load.Ok -> PullToRefreshBox(isRefreshing = vm.refreshing, onRefresh = vm::reloadThread) {
                    LazyColumn(
                        Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        itemsIndexed(state.data.posts, key = { _, p -> p.no.ifEmpty { p.index.toString() } }) { _, p ->
                            PostCard(p) { p.media?.let { vm.push(Screen.Viewer(p.mediaIndex)) } }
                        }
                    }
                }
                else -> LoadingOrError(state) { vm.reloadThread() }
            }
        }
    }
}

@Composable
private fun PostCard(p: Post, onMediaClick: () -> Unit) {
    val nameColor = PostColors.name
    val subjectColor = PostColors.subject
    val quoteColor = PostColors.quote
    Column(
        Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(4.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(8.dp),
    ) {
        Text(
            buildAnnotatedString {
                if (p.index > 0) append("${p.index} ")
                if (p.subject.isNotEmpty()) withStyle(SpanStyle(color = subjectColor, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)) { append(p.subject + " ") }
                withStyle(SpanStyle(color = nameColor, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)) { append(p.name) }
                append("  ${p.date}  No.${p.no}")
            },
            fontSize = 12.sp,
        )
        p.media?.let { m ->
            Spacer(Modifier.height(6.dp))
            Box(Modifier.clickable(onClick = onMediaClick)) {
                AsyncImage(
                    model = m.thumbUrl,
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.heightIn(max = 160.dp).widthIn(max = 200.dp),
                )
                if (m.type == MediaType.VIDEO) {
                    Icon(
                        Icons.Default.PlayArrow, null, tint = Color.White,
                        modifier = Modifier.align(Alignment.Center).background(Color(0x88000000), RoundedCornerShape(50)).size(36.dp),
                    )
                }
            }
        }
        if (p.body.isNotEmpty()) {
            Spacer(Modifier.height(6.dp))
            SelectionContainer { Text(quoted(p.body, quoteColor), fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface) }
        }
    }
}

private fun quoted(body: String, quoteColor: Color): AnnotatedString = buildAnnotatedString {
    body.lines().forEachIndexed { i, line ->
        if (i > 0) append('\n')
        if (line.startsWith(">") || line.startsWith("＞")) withStyle(SpanStyle(color = quoteColor)) { append(line) }
        else append(line)
    }
}
