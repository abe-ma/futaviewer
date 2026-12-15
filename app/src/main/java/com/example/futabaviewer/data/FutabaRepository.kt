package com.example.futabaviewer.data

import android.content.ContentValues
import android.content.Context
import android.os.Environment
import android.provider.MediaStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.nio.charset.Charset

class FutabaRepository(private val client: OkHttpClient, private val appContext: Context) {
    private val sjis: Charset = runCatching { Charset.forName("windows-31j") }
        .getOrElse { Charset.forName("Shift_JIS") }

    private suspend fun getHtml(url: String): String = withContext(Dispatchers.IO) {
        client.newCall(Request.Builder().url(url).build()).execute().use { r ->
            if (!r.isSuccessful) throw HttpException(r.code)
            String(r.body.bytes(), sjis)
        }
    }

    suspend fun catalog(board: Board, sort: Sort): List<CatalogItem> =
        FutabaParser.catalog(getHtml("${board.base}/futaba.php?mode=cat&sort=${sort.param}"), board)

    suspend fun thread(board: Board, id: String): Thread =
        FutabaParser.thread(getHtml(board.threadUrl(id)), board, id)

    /** 端末のギャラリー（Pictures/Futaba, Movies/Futaba）に保存する。権限不要(API29+)。 */
    suspend fun download(media: Media) = withContext(Dispatchers.IO) {
        val ext = media.fileName.substringAfterLast('.').lowercase()
        val mime = when (ext) {
            "jpg", "jpeg" -> "image/jpeg"
            "png" -> "image/png"
            "gif" -> "image/gif"
            "webp" -> "image/webp"
            "webm" -> "video/webm"
            "mp4" -> "video/mp4"
            else -> "application/octet-stream"
        }
        val isVideo = media.type == MediaType.VIDEO
        val collection = if (isVideo) MediaStore.Video.Media.EXTERNAL_CONTENT_URI
        else MediaStore.Images.Media.EXTERNAL_CONTENT_URI
        val dir = (if (isVideo) Environment.DIRECTORY_MOVIES else Environment.DIRECTORY_PICTURES) + "/Futaba"
        val resolver = appContext.contentResolver
        val values = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, media.fileName)
            put(MediaStore.MediaColumns.MIME_TYPE, mime)
            put(MediaStore.MediaColumns.RELATIVE_PATH, dir)
            put(MediaStore.MediaColumns.IS_PENDING, 1)
        }
        val uri = resolver.insert(collection, values) ?: error("保存先を作成できません")
        try {
            client.newCall(Request.Builder().url(media.url).build()).execute().use { r ->
                if (!r.isSuccessful) throw HttpException(r.code)
                resolver.openOutputStream(uri)!!.use { out -> r.body.byteStream().copyTo(out) }
            }
            resolver.update(uri, ContentValues().apply { put(MediaStore.MediaColumns.IS_PENDING, 0) }, null, null)
        } catch (e: Exception) {
            resolver.delete(uri, null, null)
            throw e
        }
    }
}
