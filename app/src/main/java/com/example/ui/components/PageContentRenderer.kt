package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.BookChapter
import com.example.data.BookData
import com.example.data.BookPage
import com.example.data.PageBlock
import com.example.data.PageType
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.LocalNotebookPalette

@Composable
fun BookPageView(
    book: BookData,
    page: BookPage,
    chapter: BookChapter,
    isFavorite: Boolean,
    favorites: Set<Int>,
    onToggleFavorite: (Int) -> Unit,
    onNavigateToPage: (Int) -> Unit,
    onCopyCommand: (String) -> Unit,
    spineOnRight: Boolean = true,
    showBindingRings: Boolean = true,
    modifier: Modifier = Modifier
) {
    NotebookPagePaper(
        modifier = modifier,
        showRuledLines = page.type != PageType.COVER,
        showBindingRings = showBindingRings,
        spineOnRight = spineOnRight
    ) {
        when (page.type) {
            PageType.COVER -> CoverPageContent(
                book = book,
                page = page,
                accentColor = chapter.color,
                onStartReading = { onNavigateToPage(2) }
            )
            PageType.TOC -> TocPageContent(
                book = book,
                page = page,
                accentColor = chapter.color,
                isFavorite = isFavorite,
                favorites = favorites,
                onToggleFavorite = { onToggleFavorite(page.number) },
                onNavigateToPage = onNavigateToPage
            )
            PageType.CONTENT -> StandardPageContent(
                page = page,
                chapter = chapter,
                isFavorite = isFavorite,
                onToggleFavorite = { onToggleFavorite(page.number) },
                onCopyCommand = onCopyCommand
            )
        }
    }
}

@Composable
private fun CoverPageContent(
    book: BookData,
    page: BookPage,
    accentColor: Color,
    onStartReading: () -> Unit
) {
    val palette = LocalNotebookPalette.current
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 22.dp, end = 34.dp, top = 22.dp, bottom = 26.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(accentColor.copy(alpha = if (palette.isDark) 0.45f else 0.12f))
                    .border(1.dp, palette.bookmarkGold.copy(alpha = 0.55f), RoundedCornerShape(20.dp))
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Bookmark,
                    contentDescription = null,
                    tint = palette.bookmarkGold,
                    modifier = Modifier.size(15.dp)
                )
                Text(
                    text = book.edition,
                    style = MaterialTheme.typography.labelLarge,
                    color = palette.inkPrimary
                )
            }
        }

        item {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = page.title,
                    fontFamily = AmiriFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 31.sp,
                    lineHeight = 42.sp,
                    color = palette.inkPrimary,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = page.subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.inkSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )
            }
        }

        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .border(2.dp, palette.bookmarkGold.copy(alpha = 0.55f), RoundedCornerShape(16.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_win10_cover),
                    contentDescription = stringResource(R.string.cd_cover_illustration),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(4f / 3f)
                )
            }
        }

        items(page.blocks) { block ->
            when (block) {
                is PageBlock.Stats -> StatsStrip(block = block, accentColor = accentColor)
                is PageBlock.Tip -> TipCallout(block = block)
                else -> Unit
            }
        }

        item {
            Button(
                onClick = onStartReading,
                colors = ButtonDefaults.buttonColors(
                    containerColor = accentColor,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(14.dp),
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("start_reading_button")
            ) {
                Text(
                    text = "ابدأ التصفّح • الفهرس",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun TocPageContent(
    book: BookData,
    page: BookPage,
    accentColor: Color,
    isFavorite: Boolean,
    favorites: Set<Int>,
    onToggleFavorite: () -> Unit,
    onNavigateToPage: (Int) -> Unit
) {
    val palette = LocalNotebookPalette.current
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, end = 40.dp, top = 16.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            PageHeader(
                chapterTitle = "دليل المحتويات",
                chapterColor = accentColor,
                pageNumber = page.number,
                title = page.title,
                subtitle = page.subtitle,
                isFavorite = isFavorite,
                onToggleFavorite = onToggleFavorite
            )
        }

        items(page.blocks) { block ->
            if (block is PageBlock.Intro) {
                Text(
                    text = block.text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.inkSecondary
                )
            }
        }

        items(book.chapters, key = { it.id }) { chapter ->
            val chapterPages = book.pages.filter { it.chapterId == chapter.id }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        if (palette.isDark) palette.pageSurface.copy(alpha = 0.72f)
                        else Color.White.copy(alpha = 0.65f)
                    )
                    .border(1.dp, chapter.color.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(bottom = 4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(chapter.color)
                    )
                    Text(
                        text = chapter.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = chapter.color,
                        fontWeight = FontWeight.Bold
                    )
                }
                chapterPages.forEach { entry ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onNavigateToPage(entry.number) }
                            .testTag("toc_page_${entry.number}")
                            .padding(horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = entry.title,
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.inkPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        if (favorites.contains(entry.number)) {
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = null,
                                tint = palette.bookmarkGold,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(chapter.color.copy(alpha = 0.14f))
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = "ص ${entry.number}",
                                style = MaterialTheme.typography.labelSmall,
                                color = chapter.color,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StandardPageContent(
    page: BookPage,
    chapter: BookChapter,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onCopyCommand: (String) -> Unit
) {
    val palette = LocalNotebookPalette.current
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, end = 40.dp, top = 16.dp, bottom = 26.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            PageHeader(
                chapterTitle = chapter.title,
                chapterColor = chapter.color,
                pageNumber = page.number,
                title = page.title,
                subtitle = page.subtitle,
                isFavorite = isFavorite,
                onToggleFavorite = onToggleFavorite
            )
        }

        items(page.blocks) { block ->
            when (block) {
                is PageBlock.Intro -> Text(
                    text = block.text,
                    style = MaterialTheme.typography.bodyLarge,
                    color = palette.inkPrimary
                )
                is PageBlock.Section -> SectionBlock(block = block, accentColor = chapter.color)
                is PageBlock.Shortcut -> ShortcutCard(block = block, accentColor = chapter.color)
                is PageBlock.Command -> CommandBlockCard(
                    block = block,
                    accentColor = chapter.color,
                    onCopy = onCopyCommand
                )
                is PageBlock.Tip -> TipCallout(block = block)
                is PageBlock.Stats -> StatsStrip(block = block, accentColor = chapter.color)
            }
        }
    }
}

@Composable
private fun PageHeader(
    chapterTitle: String,
    chapterColor: Color,
    pageNumber: Int,
    title: String,
    subtitle: String,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit
) {
    val palette = LocalNotebookPalette.current
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(chapterColor.copy(alpha = if (palette.isDark) 0.30f else 0.13f))
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(chapterColor)
                )
                Text(
                    text = chapterTitle,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (palette.isDark) palette.inkPrimary else chapterColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            IconButton(
                onClick = onToggleFavorite,
                modifier = Modifier.testTag("bookmark_star_page_$pageNumber")
            ) {
                Icon(
                    imageVector = if (isFavorite) Icons.Rounded.Star else Icons.Outlined.StarOutline,
                    contentDescription = stringResource(
                        if (isFavorite) R.string.action_bookmark_remove else R.string.action_bookmark_add
                    ),
                    tint = if (isFavorite) palette.bookmarkGold else palette.inkSecondary,
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            color = palette.inkPrimary
        )
        if (subtitle.isNotBlank()) {
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = palette.inkSecondary
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        HorizontalDivider(
            thickness = 1.5.dp,
            color = chapterColor.copy(alpha = 0.35f)
        )
    }
}

@Composable
private fun SectionBlock(block: PageBlock.Section, accentColor: Color) {
    val palette = LocalNotebookPalette.current
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = block.title,
            style = MaterialTheme.typography.titleMedium,
            color = accentColor,
            fontWeight = FontWeight.Bold
        )
        block.bullets.forEach { line ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier
                        .padding(top = 10.dp)
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(accentColor)
                )
                Text(
                    text = line,
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.inkPrimary,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun TipCallout(block: PageBlock.Tip) {
    val palette = LocalNotebookPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(palette.tipBackground)
            .border(1.dp, palette.tipBorder.copy(alpha = 0.65f), RoundedCornerShape(12.dp))
            .padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Top
    ) {
        Icon(
            imageVector = Icons.Outlined.Lightbulb,
            contentDescription = null,
            tint = palette.tipBorder,
            modifier = Modifier
                .padding(top = 2.dp)
                .size(20.dp)
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = block.title,
                style = MaterialTheme.typography.titleSmall,
                color = palette.inkPrimary,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = block.text,
                style = MaterialTheme.typography.bodyMedium,
                color = palette.inkPrimary.copy(alpha = 0.90f)
            )
        }
    }
}

@Composable
private fun StatsStrip(block: PageBlock.Stats, accentColor: Color) {
    val palette = LocalNotebookPalette.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        block.items.forEach { stat ->
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        if (palette.isDark) palette.pageSurface
                        else Color.White.copy(alpha = 0.78f)
                    )
                    .border(1.dp, accentColor.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
                    .padding(vertical = 10.dp, horizontal = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = stat.value,
                    style = MaterialTheme.typography.headlineSmall,
                    color = accentColor,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = stat.label,
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.inkSecondary,
                    textAlign = TextAlign.Center,
                    maxLines = 2
                )
            }
        }
    }
}
