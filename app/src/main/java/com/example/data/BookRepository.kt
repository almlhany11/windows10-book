package com.example.data

import android.content.Context
import androidx.compose.ui.graphics.Color
import org.json.JSONArray
import org.json.JSONObject

class BookRepository(private val context: Context) {

    fun loadBook(): BookData {
        val rawJson = context.assets.open("pages.json").bufferedReader(Charsets.UTF_8).use {
            it.readText()
        }
        val root = JSONObject(rawJson)
        val bookTitle = root.getString("bookTitle")
        val edition = root.optString("edition", "")

        val chaptersJson = root.getJSONArray("chapters")
        val chapters = buildList {
            for (i in 0 until chaptersJson.length()) {
                val obj = chaptersJson.getJSONObject(i)
                add(
                    BookChapter(
                        id = obj.getString("id"),
                        title = obj.getString("title"),
                        shortTitle = obj.getString("shortTitle"),
                        color = parseHexColor(obj.getString("colorHex")),
                        startPage = obj.getInt("startPage")
                    )
                )
            }
        }

        val pagesJson = root.getJSONArray("pages")
        val pages = buildList {
            for (i in 0 until pagesJson.length()) {
                val obj = pagesJson.getJSONObject(i)
                add(
                    BookPage(
                        number = obj.getInt("number"),
                        chapterId = obj.getString("chapterId"),
                        type = parsePageType(obj.optString("type", "content")),
                        title = obj.getString("title"),
                        subtitle = obj.optString("subtitle", ""),
                        summary = obj.optString("summary", ""),
                        blocks = parseBlocks(obj.optJSONArray("blocks") ?: JSONArray())
                    )
                )
            }
        }

        return BookData(
            bookTitle = bookTitle,
            edition = edition,
            chapters = chapters,
            pages = pages
        )
    }

    private fun parsePageType(raw: String): PageType = when (raw.lowercase()) {
        "cover" -> PageType.COVER
        "toc" -> PageType.TOC
        else -> PageType.CONTENT
    }

    private fun parseBlocks(array: JSONArray): List<PageBlock> = buildList {
        for (i in 0 until array.length()) {
            val obj = array.getJSONObject(i)
            when (obj.getString("type").lowercase()) {
                "intro" -> add(PageBlock.Intro(obj.getString("text")))
                "section" -> {
                    val bulletsArr = obj.optJSONArray("bullets") ?: JSONArray()
                    val bullets = List(bulletsArr.length()) { idx -> bulletsArr.getString(idx) }
                    add(PageBlock.Section(obj.getString("title"), bullets))
                }
                "shortcut" -> {
                    val keysArr = obj.getJSONArray("keys")
                    val keys = List(keysArr.length()) { idx -> keysArr.getString(idx) }
                    add(
                        PageBlock.Shortcut(
                            title = obj.getString("title"),
                            description = obj.optString("description", ""),
                            keys = keys
                        )
                    )
                }
                "command" -> add(
                    PageBlock.Command(
                        cmd = obj.getString("cmd"),
                        description = obj.optString("description", ""),
                        requiresAdmin = obj.optBoolean("requiresAdmin", false)
                    )
                )
                "tip" -> add(
                    PageBlock.Tip(
                        title = obj.optString("title", "ملاحظة"),
                        text = obj.getString("text")
                    )
                )
                "stats" -> {
                    val itemsArr = obj.getJSONArray("items")
                    val items = List(itemsArr.length()) { idx ->
                        val item = itemsArr.getJSONObject(idx)
                        StatItem(item.getString("label"), item.getString("value"))
                    }
                    add(PageBlock.Stats(items))
                }
            }
        }
    }

    private fun parseHexColor(hex: String): Color {
        return try {
            Color(android.graphics.Color.parseColor(hex))
        } catch (_: IllegalArgumentException) {
            Color(0xFF0078D4)
        }
    }
}
