package com.example.futabaviewer.ui

import android.app.Application
import android.widget.Toast
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.futabaviewer.FutabaApp
import com.example.futabaviewer.data.*
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

sealed interface Screen {
    data object Catalog : Screen
    data class ThreadView(val board: Board, val id: String) : Screen
    data object Grid : Screen
    data class Viewer(val start: Int) : Screen
}

sealed interface Load<out T> {
    data object Loading : Load<Nothing>
    data class Failed(val message: String) : Load<Nothing>
    data class Ok<T>(val data: T) : Load<T>
}

private fun Throwable.friendly(): String = when {
    this is HttpException && code == 404 -> "スレッドは消えました (404)"
    this is HttpException -> "サーバーエラー ($code)"
    else -> "通信に失敗しました: ${message ?: javaClass.simpleName}"
}

class AppViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = (app as FutabaApp).repository

    val stack = mutableStateListOf<Screen>(Screen.Catalog)
    val screen: Screen get() = stack.last()

    var board by mutableStateOf(Boards.first()); private set
    var sort by mutableStateOf(Sort.HOT); private set
    var catalog by mutableStateOf<Load<List<CatalogItem>>>(Load.Loading); private set
    var thread by mutableStateOf<Load<Thread>>(Load.Loading); private set
    var refreshing by mutableStateOf(false); private set

    private var catalogJob: Job? = null
    private var threadJob: Job? = null

    init { loadCatalog() }

    fun selectBoard(b: Board) { if (b != board) { board = b; loadCatalog() } }
    fun selectSort(s: Sort) { if (s != sort) { sort = s; loadCatalog() } }

    fun loadCatalog(pull: Boolean = false) {
        catalogJob?.cancel()
        if (!pull || catalog !is Load.Ok) catalog = Load.Loading
        refreshing = pull
        catalogJob = viewModelScope.launch {
            try {
                catalog = Load.Ok(repo.catalog(board, sort))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (!pull || catalog !is Load.Ok) catalog = Load.Failed(e.friendly())
                else toast(e.friendly())
            } finally { refreshing = false }
        }
    }

    fun openThread(id: String) {
        stack.add(Screen.ThreadView(board, id))
        thread = Load.Loading
        loadThread(board, id, pull = false)
    }

    fun reloadThread() {
        (screen as? Screen.ThreadView)?.let { loadThread(it.board, it.id, pull = true) }
    }

    private fun loadThread(b: Board, id: String, pull: Boolean) {
        threadJob?.cancel()
        refreshing = pull
        threadJob = viewModelScope.launch {
            try {
                thread = Load.Ok(repo.thread(b, id))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (!pull || thread !is Load.Ok) thread = Load.Failed(e.friendly()) else toast(e.friendly())
            } finally { refreshing = false }
        }
    }

    fun push(s: Screen) { stack.add(s) }

    fun back() {
        if (stack.size > 1) stack.removeAt(stack.lastIndex)
        if (stack.last() is Screen.Catalog) threadJob?.cancel()
    }

    fun save(media: List<Media>) {
        if (media.isEmpty()) return
        viewModelScope.launch {
            var ok = 0
            var err: String? = null
            media.forEach {
                try { repo.download(it); ok++ } catch (e: Exception) { err = e.friendly() }
            }
            toast(
                if (err == null) "${ok}件を保存しました (Pictures/Futaba, Movies/Futaba)"
                else "${ok}/${media.size}件を保存。失敗: $err"
            )
        }
    }

    private fun toast(msg: String) =
        Toast.makeText(getApplication(), msg, Toast.LENGTH_LONG).show()
}
