package com.example.futabaviewer.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.futabaviewer.data.Thread

@Composable
fun AppRoot(vm: AppViewModel) {
    BackHandler(enabled = vm.stack.size > 1) { vm.back() }
    when (val s = vm.screen) {
        Screen.Catalog -> CatalogScreen(vm)
        is Screen.ThreadView -> ThreadScreen(vm, s)
        Screen.Grid -> WithThread(vm) { GridScreen(vm, it) }
        is Screen.Viewer -> WithThread(vm) { ViewerScreen(vm, it, s.start) }
    }
}

@Composable
private fun WithThread(vm: AppViewModel, content: @Composable (Thread) -> Unit) {
    when (val t = vm.thread) {
        is Load.Ok -> content(t.data)
        else -> Box(Modifier.fillMaxSize(), Alignment.Center) { CircularProgressIndicator() }
    }
}

@Composable
fun LoadingOrError(state: Load<*>, onRetry: () -> Unit) {
    Box(Modifier.fillMaxSize().padding(24.dp), Alignment.Center) {
        when (state) {
            is Load.Failed -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(state.message)
                Spacer(Modifier.height(12.dp))
                Button(onClick = onRetry) { Text("再読み込み") }
            }
            else -> CircularProgressIndicator()
        }
    }
}
