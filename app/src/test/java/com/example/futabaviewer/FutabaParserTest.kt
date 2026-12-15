package com.example.futabaviewer

import com.example.futabaviewer.data.*
import org.junit.Assert.*
import org.junit.Test

class FutabaParserTest {
    private val may = Boards[0]
    private fun res(name: String) = javaClass.classLoader!!.getResource(name)!!.readText()

    @Test fun catalog() {
        val items = FutabaParser.catalog(res("catalog.html"), may)
        println("catalog items=${items.size} first=${items.first()}")
        assertTrue(items.size > 50)
        assertTrue(items.all { it.id.all(Char::isDigit) && it.thumbUrl.startsWith("https://may.2chan.net/b/cat/") })
    }

    @Test fun threadWithImage() {
        val t = FutabaParser.thread(res("thread_img.html"), may, "1453494602")
        println(t.posts.map { "${it.index}:${it.no}:${it.media?.fileName}:${it.body.take(10)}" })
        assertEquals(4, t.posts.size)
        assertEquals("1453494602", t.posts[0].no)
        assertEquals(MediaType.IMAGE, t.posts[0].media?.type)
        assertEquals("https://may.2chan.net/b/src/1797309075224.jpg", t.posts[0].media?.url)
        assertEquals("https://may.2chan.net/b/thumb/1797309075224s.jpg", t.posts[0].media?.thumbUrl)
        assertEquals("淫夢アンチスレ", t.posts[0].body)
        assertNull(t.posts[1].media)
        assertEquals(1, t.media.size)
    }

    @Test fun threadWithVideo() {
        val t = FutabaParser.thread(res("thread_mp4.html"), may, "1453493158")
        assertEquals(MediaType.VIDEO, t.posts[0].media?.type)
        assertTrue(t.posts[0].media!!.url.endsWith(".mp4"))
    }

    @Test fun threadMultiMedia() {
        val t = FutabaParser.thread(res("thread_multi.html"), may, "x")
        println(t.posts.size.toString() + " posts, media=" + t.media.map { it.fileName })
        assertTrue(t.media.size >= 3)
        // 各メディアは自分の投稿にだけ紐づく（OPに返信の画像が混ざらない）
        assertEquals(t.media.size, t.posts.count { it.media != null })
        t.posts.filter { it.media != null }.forEachIndexed { i, p -> assertEquals(i, p.mediaIndex) }
        assertEquals(t.media.map { it.url }.toSet().size, t.media.size)
    }
}
