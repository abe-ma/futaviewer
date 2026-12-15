package com.example.futabaviewer.data

import org.jsoup.Jsoup
import org.jsoup.nodes.Element
import org.jsoup.nodes.TextNode

object FutabaParser {
    private val threadIdRe = Regex("""res/(\d+)\.htm""")

    fun catalog(html: String, board: Board): List<CatalogItem> {
        val doc = Jsoup.parse(html, board.base + "/")
        return doc.select("table#cattable td").mapNotNull { td ->
            val a = td.selectFirst("a[href*=res/]") ?: return@mapNotNull null
            val id = threadIdRe.find(a.attr("href"))?.groupValues?.get(1) ?: return@mapNotNull null
            CatalogItem(
                id = id,
                thumbUrl = a.selectFirst("img")?.absUrl("src").orEmpty(),
                title = td.selectFirst("small")?.text().orEmpty(),
                replies = td.selectFirst("font")?.text()?.trim()?.toIntOrNull() ?: 0,
            )
        }
    }

    fun thread(html: String, board: Board, id: String): Thread {
        val doc = Jsoup.parse(html, board.base + "/")
        val containers = buildList {
            doc.selectFirst("div.thre")?.let { add(it) }
            addAll(doc.select("td.rtd"))
        }
        var mediaCount = 0
        val posts = containers.mapIndexed { i, e ->
            val media = parseMedia(e)
            Post(
                no = e.selectFirst("span.cno")?.text()?.removePrefix("No.").orEmpty(),
                index = i,
                subject = e.selectFirst("span.csb")?.text().orEmpty(),
                name = e.selectFirst("span.cnm")?.text().orEmpty(),
                date = e.selectFirst("span.cnw")?.text().orEmpty(),
                body = e.children().firstOrNull { it.tagName() == "blockquote" }?.plainText().orEmpty(),
                media = media,
                mediaIndex = if (media != null) mediaCount++ else -1,
            )
        }
        return Thread(board, id, posts)
    }

    /** 投稿直下の <a href=".../src/xxx.ext"><img></a> を拾う（OPのコンテナには返信tableも含まれるので直下のみ見る）。 */
    private fun parseMedia(container: Element): Media? {
        val a = container.children().firstOrNull {
            it.tagName() == "a" && it.attr("href").contains("/src/") && it.selectFirst("img") != null
        } ?: return null
        val url = a.absUrl("href")
        val type = when (url.substringAfterLast('.').substringBefore('?').lowercase()) {
            "jpg", "jpeg", "png", "gif", "webp" -> MediaType.IMAGE
            "webm", "mp4" -> MediaType.VIDEO
            else -> return null
        }
        return Media(url, a.selectFirst("img")!!.absUrl("src"), type)
    }

    private fun Element.plainText(): String {
        val c = clone()
        c.select("br").forEach { it.replaceWith(TextNode("\n")) }
        return c.wholeText().trim()
    }
}
