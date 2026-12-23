package com.example.data

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

@Immutable
data class BookData(
    val bookTitle: String,
    val edition: String,
    val chapters: List<BookChapter>,
    val pages: List<BookPage>
)

@Immutable
data class BookChapter(
    val id: String,
    val title: String,
    val shortTitle: String,
    val color: Color,
    val startPage: Int
)

@Immutable
data class BookPage(
    val number: Int,
    val chapterId: String,
    val type: PageType,
    val title: String,
    val subtitle: String,
    val summary: String,
    val blocks: List<PageBlock>
) {
    /** Builds searchable text combining title, subtitle, summary, and all inner blocks. */
    val searchIndex: String by lazy {
        buildString {
            append(title).append(' ')
            append(subtitle).append(' ')
            append(summary).append(' ')
            blocks.forEach { block ->
                when (block) {
                    is PageBlock.Intro -> append(block.text)
                    is PageBlock.Section -> {
                        append(block.title).append(' ')
                        block.bullets.forEach { append(it).append(' ') }
                    }
                    is PageBlock.Shortcut -> {
                        append(block.title).append(' ')
                        append(block.description).append(' ')
                        append(block.keys.joinToString(" + ")).append(' ')
                        append(block.keys.joinToString("+"))
                    }
                    is PageBlock.Command -> {
                        append(block.cmd).append(' ')
                        append(block.description)
                    }
                    is PageBlock.Tip -> {
                        append(block.title).append(' ')
                        append(block.text)
                    }
                    is PageBlock.Stats -> {
                        block.items.forEach { append(it.label).append(' ').append(it.value).append(' ') }
                    }
                }
                append(' ')
            }
        }.lowercase()
    }
}

enum class PageType {
    COVER, TOC, CONTENT
}

@Immutable
sealed interface PageBlock {
    data class Intro(val text: String) : PageBlock
    data class Section(val title: String, val bullets: List<String>) : PageBlock
    data class Shortcut(
        val title: String,
        val description: String,
        val keys: List<String>
    ) : PageBlock
    data class Command(
        val cmd: String,
        val description: String,
        val requiresAdmin: Boolean
    ) : PageBlock
    data class Tip(val title: String, val text: String) : PageBlock
    data class Stats(val items: List<StatItem>) : PageBlock
}

@Immutable
data class StatItem(val label: String, val value: String)
