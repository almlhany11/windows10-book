package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.BookChapter

/**
 * Horizontal protruding stationery tabs attached flush to the top edge of the open notebook
 * on compact handheld screens.
 */
@Composable
fun ChapterTopTabs(
    chapters: List<BookChapter>,
    activeChapterId: String,
    onSelectChapter: (BookChapter) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        chapters.forEach { chapter ->
            val isActive = chapter.id == activeChapterId
            val visualHeight by animateDpAsState(
                targetValue = if (isActive) 38.dp else 30.dp,
                animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                label = "tab_height"
            )
            val tabColor by animateColorAsState(
                targetValue = if (isActive) chapter.color else chapter.color.copy(alpha = 0.72f),
                label = "tab_color"
            )
            val shape = RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp)

            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .height(48.dp)
                    .clickable { onSelectChapter(chapter) }
                    .testTag("chapter_tab_${chapter.id}"),
                contentAlignment = Alignment.BottomCenter
            ) {
                Box(
                    modifier = Modifier
                        .height(visualHeight)
                        .shadow(
                            elevation = if (isActive) 4.dp else 1.dp,
                            shape = shape
                        )
                        .clip(shape)
                        .background(tabColor)
                        .padding(horizontal = 13.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = chapter.shortTitle,
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White,
                        fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

/**
 * Vertical protruding stationery index tabs anchored along the outer side edge of the book
 * on medium/expanded tablet & foldable layouts.
 */
@Composable
fun ChapterSideTabs(
    chapters: List<BookChapter>,
    activeChapterId: String,
    onSelectChapter: (BookChapter) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalAlignment = Alignment.Start
    ) {
        chapters.forEach { chapter ->
            val isActive = chapter.id == activeChapterId
            val visualWidth by animateDpAsState(
                targetValue = if (isActive) 104.dp else 82.dp,
                animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                label = "side_tab_width"
            )
            val shape = RoundedCornerShape(topStart = 12.dp, bottomStart = 12.dp)

            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .heightIn(min = 48.dp)
                    .widthIn(min = 82.dp)
                    .width(visualWidth)
                    .shadow(if (isActive) 5.dp else 2.dp, shape)
                    .clip(shape)
                    .background(if (isActive) chapter.color else chapter.color.copy(alpha = 0.78f))
                    .clickable { onSelectChapter(chapter) }
                    .testTag("chapter_side_tab_${chapter.id}")
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Text(
                    text = chapter.shortTitle,
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White,
                    fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
