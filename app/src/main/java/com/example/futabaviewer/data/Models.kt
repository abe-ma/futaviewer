package com.example.futabaviewer.data

enum class MediaType { IMAGE, VIDEO }

data class Board(val id: String, val label: String, val host: String, val dir: String) {
    val base: String get() = "https://$host/$dir"
    fun threadUrl(id: String) = "$base/res/$id.htm"
}

val Boards = listOf(
    Board("may", "may", "may.2chan.net", "b"),
    Board("img", "img", "img.2chan.net", "b"),
)

/** futaba.php?mode=cat&sort=N : 6=勢順(ホット) / 1=新順(作成順) */
enum class Sort(val label: String, val param: Int) {
    HOT("ホット順", 6),
    NEW("作成順", 1),
}

data class CatalogItem(val id: String, val thumbUrl: String, val title: String, val replies: Int)

data class Media(val url: String, val thumbUrl: String, val type: MediaType) {
    val fileName: String get() = url.substringAfterLast('/')
}

data class Post(
    val no: String,
    val index: Int,          // 0 = スレ主
    val subject: String,
    val name: String,
    val date: String,
    val body: String,
    val media: Media?,
    val mediaIndex: Int,     // Thread.media 内の位置。画像なしは -1
)

data class Thread(val board: Board, val id: String, val posts: List<Post>) {
    val media: List<Media> = posts.mapNotNull { it.media }
}

class HttpException(val code: Int) : Exception("HTTP $code")
