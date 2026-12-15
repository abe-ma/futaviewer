package com.example.futabaviewer.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.example.futabaviewer.data.Boards
import com.example.futabaviewer.data.CatalogItem
import com.example.futabaviewer.data.Sort

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CatalogScreen(vm: AppViewModel) {
    Scaffold(
        topBar = {
            Column {
                TopAppBar(
                    title = { Text("ふたばビューア") },
                    actions = { TextButton(onClick = { vm.loadCatalog() }) { Text("更新") } },
                )
                SecondaryTabRow(selectedTabIndex = Boards.indexOf(vm.board)) {
                    Boards.forEach { b ->
                        Tab(selected = b == vm.board, onClick = { vm.selectBoard(b) }, text = { Text(b.label) })
                    }
                }
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Sort.entries.forEach { s ->
                        FilterChip(selected = vm.sort == s, onClick = { vm.selectSort(s) }, label = { Text(s.label) })
                    }
                }
            }
        },
    ) { pad ->
        Box(Modifier.padding(pad).fillMaxSize()) {
            when (val c = vm.catalog) {
                is Load.Ok -> PullToRefreshBox(isRefreshing = vm.refreshing, onRefresh = { vm.loadCatalog(pull = true) }) {
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(88.dp),
                        contentPadding = PaddingValues(8.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        items(c.data, key = { it.id }) { CatalogCell(it) { vm.openThread(it.id) } }
                    }
                }
                else -> LoadingOrError(c) { vm.loadCatalog() }
            }
        }
    }
}

@Composable
private fun CatalogCell(item: CatalogItem, onClick: () -> Unit) {
    Column(
        Modifier.clip(RoundedCornerShape(4.dp)).clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        AsyncImage(
            model = item.thumbUrl,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.size(84.dp).clip(RoundedCornerShape(4.dp)),
        )
        Text(item.title, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Clip)
        Text("${item.replies}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
