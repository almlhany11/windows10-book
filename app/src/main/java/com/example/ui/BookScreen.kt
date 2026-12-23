package com.example.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.BookData
import com.example.ui.components.BookPageView
import com.example.ui.components.ChapterSideTabs
import com.example.ui.components.ChapterTopTabs
import com.example.ui.components.FavoritesBottomSheet
import com.example.ui.components.SearchResultsOverlay
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.LocalNotebookPalette
import kotlinx.coroutines.launch
import kotlin.math.abs

@Composable
fun BookScreen(viewModel: BookViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val palette = LocalNotebookPalette.current
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val scope = rememberCoroutineScope()

    val msgCopied = stringResource(R.string.msg_copied)
    val msgAddedFav = stringResource(R.string.msg_added_favorite)
    val msgRemovedFav = stringResource(R.string.msg_removed_favorite)

    val onCopyCommand: (String) -> Unit = { cmd ->
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("CMD Command", cmd))
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(msgCopied)
        }
    }

    val onToggleFavoriteWithToast: (Int) -> Unit = { pageNumber ->
        val added = viewModel.toggleFavorite(pageNumber)
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(if (added) msgAddedFav else msgRemovedFav)
        }
    }

    // Handle system Back button gracefully when search or sheets are active
    BackHandler(enabled = state.searchQuery.isNotEmpty() || state.showFavoritesSheet) {
        when {
            state.showFavoritesSheet -> viewModel.setFavoritesSheetVisible(false)
            state.searchQuery.isNotEmpty() -> {
                viewModel.clearSearch()
                focusManager.clearFocus()
            }
        }
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.deskBackground),
        containerColor = palette.deskBackground,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            palette.deskBackground,
                            if (palette.isDark) Color(0xFF070C12) else Color(0xFFD8CCB4)
                        )
                    )
                )
                .padding(innerPadding)
        ) {
            when (val load = state.loadState) {
                BookLoadState.Loading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = palette.accent)
                    }
                }
                is BookLoadState.Error -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = load.message,
                            style = MaterialTheme.typography.bodyLarge,
                            color = palette.inkPrimary
                        )
                    }
                }
                is BookLoadState.Ready -> {
                    LoadedBookContent(
                        book = load.book,
                        state = state,
                        onSearchChange = viewModel::onSearchQueryChange,
                        onClearSearch = {
                            viewModel.clearSearch()
                            focusManager.clearFocus()
                        },
                        onToggleDark = viewModel::toggleDarkPaper,
                        onOpenFavorites = { viewModel.setFavoritesSheetVisible(true) },
                        onDismissFavorites = { viewModel.setFavoritesSheetVisible(false) },
                        onToggleFavorite = onToggleFavoriteWithToast,
                        onCopyCommand = onCopyCommand
                    )
                }
            }
        }
    }
}

@Composable
private fun LoadedBookContent(
    book: BookData,
    state: BookUiState,
    onSearchChange: (String) -> Unit,
    onClearSearch: () -> Unit,
    onToggleDark: () -> Unit,
    onOpenFavorites: () -> Unit,
    onDismissFavorites: () -> Unit,
    onToggleFavorite: (Int) -> Unit,
    onCopyCommand: (String) -> Unit
) {
    val palette = LocalNotebookPalette.current
    val scope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { book.pages.size })

    val currentPageIndex = pagerState.currentPage.coerceIn(0, book.pages.lastIndex)
    val currentPage = book.pages[currentPageIndex]
    val activeChapter = book.chapters.firstOrNull { it.id == currentPage.chapterId }
        ?: book.chapters.first()

    val navigateToPageNumber: (Int) -> Unit = { pageNum ->
        val targetIdx = (pageNum - 1).coerceIn(0, book.pages.lastIndex)
        focusManager.clearFocus()
        onClearSearch()
        scope.launch {
            pagerState.animateScrollToPage(
                page = targetIdx,
                animationSpec = spring(dampingRatio = 0.85f, stiffness = 280f)
            )
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Top Header + Actions
        TopBookToolbar(
            bookTitle = book.bookTitle,
            isDark = state.isDarkPaper,
            favoritesCount = state.favorites.size,
            onToggleDark = onToggleDark,
            onOpenFavorites = onOpenFavorites,
            onOpenToc = { navigateToPageNumber(2) }
        )

        // Instant Search Bar
        BookSearchBar(
            query = state.searchQuery,
            onQueryChange = onSearchChange,
            onClear = onClearSearch,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)
        )

        Spacer(modifier = Modifier.height(6.dp))

        // Main Interactive Book Region + Search Dropdown Overlay
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val isWideSpread = maxWidth >= 720.dp

                if (isWideSpread) {
                    // Expanded Tablet / Foldable: Two-page open book layout with center Spine + Side Tabs
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val rightPage = currentPage
                        val leftPage = book.pages.getOrNull(currentPageIndex + 1)

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .widthIn(max = 980.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .shadow(14.dp, RoundedCornerShape(18.dp))
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(palette.pageBackground)
                            ) {
                                // Right (First in RTL) Page
                                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                                    val ch = book.chapters.firstOrNull { it.id == rightPage.chapterId }
                                        ?: activeChapter
                                    BookPageView(
                                        book = book,
                                        page = rightPage,
                                        chapter = ch,
                                        isFavorite = state.favorites.contains(rightPage.number),
                                        favorites = state.favorites,
                                        onToggleFavorite = onToggleFavorite,
                                        onNavigateToPage = navigateToPageNumber,
                                        onCopyCommand = onCopyCommand,
                                        spineOnRight = false,
                                        showBindingRings = true
                                    )
                                }
                                // Center Book Spine Crease
                                Box(
                                    modifier = Modifier
                                        .width(10.dp)
                                        .fillMaxHeight()
                                        .background(
                                            Brush.horizontalGradient(
                                                colors = listOf(
                                                    palette.spineShadow.copy(alpha = 0.25f),
                                                    palette.spineShadow,
                                                    palette.spineShadow.copy(alpha = 0.25f)
                                                )
                                            )
                                        )
                                )
                                // Left (Next in RTL) Page
                                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                                    if (leftPage != null) {
                                        val ch = book.chapters.firstOrNull { it.id == leftPage.chapterId }
                                            ?: activeChapter
                                        BookPageView(
                                            book = book,
                                            page = leftPage,
                                            chapter = ch,
                                            isFavorite = state.favorites.contains(leftPage.number),
                                            favorites = state.favorites,
                                            onToggleFavorite = onToggleFavorite,
                                            onNavigateToPage = navigateToPageNumber,
                                            onCopyCommand = onCopyCommand,
                                            spineOnRight = true,
                                            showBindingRings = false
                                        )
                                    } else {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .background(palette.pageSurface),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "نهاية الموسوعة — يمكنك إضافة المزيد من الصفحات من ملف pages.json",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = palette.inkSecondary,
                                                modifier = Modifier.padding(32.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Protruding Colored Side Chapter Tabs
                        ChapterSideTabs(
                            chapters = book.chapters,
                            activeChapterId = activeChapter.id,
                            onSelectChapter = { navigateToPageNumber(it.startPage) }
                        )
                    }
                } else {
                    // Compact Phone: Protruding Top Tabs + Stacked Paper Edge + 3D Page-Flip HorizontalPager
                    Column(modifier = Modifier.fillMaxSize()) {
                        ChapterTopTabs(
                            chapters = book.chapters,
                            activeChapterId = activeChapter.id,
                            onSelectChapter = { navigateToPageNumber(it.startPage) }
                        )

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .padding(start = 10.dp, end = 10.dp, bottom = 6.dp)
                        ) {
                            // Subtle stacked sheet layers behind active page for physical book thickness
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .offset(x = (-4).dp, y = 4.dp)
                                    .clip(RoundedCornerShape(topStart = 16.dp, bottomStart = 16.dp, topEnd = 4.dp, bottomEnd = 4.dp))
                                    .background(if (palette.isDark) Color(0xFF0E151E) else Color(0xFFDED3BE))
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .offset(x = (-2).dp, y = 2.dp)
                                    .clip(RoundedCornerShape(topStart = 16.dp, bottomStart = 16.dp, topEnd = 4.dp, bottomEnd = 4.dp))
                                    .background(if (palette.isDark) Color(0xFF121A24) else Color(0xFFEBE2D1))
                            )

                            // Interactive Swipeable Page-Turn Pager
                            HorizontalPager(
                                state = pagerState,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .testTag("book_pager")
                            ) { pageIndex ->
                                val page = book.pages[pageIndex]
                                val chapter = book.chapters.firstOrNull { it.id == page.chapterId }
                                    ?: activeChapter

                                // Smooth 3D book page-turn effect driven by pager offset
                                val pageOffset = (
                                    (pagerState.currentPage - pageIndex) +
                                        pagerState.currentPageOffsetFraction
                                    ).coerceIn(-1f, 1f)

                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .graphicsLayer {
                                            val absOffset = abs(pageOffset)
                                            cameraDistance = 16f * density
                                            rotationY = pageOffset * 22f
                                            transformOrigin = TransformOrigin(
                                                pivotFractionX = if (pageOffset >= 0f) 1f else 0f,
                                                pivotFractionY = 0.5f
                                            )
                                            val scale = 1f - (absOffset * 0.06f)
                                            scaleX = scale
                                            scaleY = scale
                                            alpha = 1f - (absOffset * 0.22f)
                                        }
                                ) {
                                    BookPageView(
                                        book = book,
                                        page = page,
                                        chapter = chapter,
                                        isFavorite = state.favorites.contains(page.number),
                                        favorites = state.favorites,
                                        onToggleFavorite = onToggleFavorite,
                                        onNavigateToPage = navigateToPageNumber,
                                        onCopyCommand = onCopyCommand,
                                        spineOnRight = true,
                                        showBindingRings = true
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Instant Search Results Dropdown
            androidx.compose.animation.AnimatedVisibility(
                visible = state.searchQuery.isNotBlank(),
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 4.dp)
            ) {
                SearchResultsOverlay(
                    book = book,
                    query = state.searchQuery,
                    results = state.searchResults,
                    onSelectPage = navigateToPageNumber
                )
            }
        }

        // Bottom Page Flip Navigation & Progress Bar
        BookBottomBar(
            currentPage = currentPage.number,
            totalPages = book.pages.size,
            accentColor = activeChapter.color,
            canGoPrevious = currentPageIndex > 0,
            canGoNext = currentPageIndex < book.pages.lastIndex,
            onPrevious = { navigateToPageNumber(currentPage.number - 1) },
            onNext = { navigateToPageNumber(currentPage.number + 1) }
        )
    }

    if (state.showFavoritesSheet) {
        FavoritesBottomSheet(
            book = book,
            favorites = state.favorites,
            onSelectPage = navigateToPageNumber,
            onRemoveFavorite = onToggleFavorite,
            onDismiss = onDismissFavorites
        )
    }
}

@Composable
private fun TopBookToolbar(
    bookTitle: String,
    isDark: Boolean,
    favoritesCount: Int,
    onToggleDark: () -> Unit,
    onOpenFavorites: () -> Unit,
    onOpenToc: () -> Unit
) {
    val palette = LocalNotebookPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 14.dp, end = 6.dp, top = 6.dp, bottom = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = bookTitle,
            fontFamily = AmiriFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 21.sp,
            color = palette.inkPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )

        IconButton(
            onClick = onOpenToc,
            modifier = Modifier.testTag("open_toc_button")
        ) {
            Icon(
                imageVector = Icons.Outlined.MenuBook,
                contentDescription = stringResource(R.string.cd_show_toc),
                tint = palette.inkPrimary,
                modifier = Modifier.size(22.dp)
            )
        }

        IconButton(
            onClick = onOpenFavorites,
            modifier = Modifier.testTag("open_favorites_button")
        ) {
            BadgedBox(
                badge = {
                    if (favoritesCount > 0) {
                        Badge(
                            containerColor = palette.bookmarkGold,
                            contentColor = Color.White
                        ) {
                            Text(text = "$favoritesCount", fontSize = 10.sp)
                        }
                    }
                }
            ) {
                Icon(
                    imageVector = Icons.Rounded.Star,
                    contentDescription = stringResource(R.string.cd_show_favorites),
                    tint = if (favoritesCount > 0) palette.bookmarkGold else palette.inkPrimary,
                    modifier = Modifier.size(23.dp)
                )
            }
        }

        IconButton(
            onClick = onToggleDark,
            modifier = Modifier.testTag("toggle_dark_paper_button")
        ) {
            Icon(
                imageVector = if (isDark) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                contentDescription = stringResource(R.string.cd_toggle_theme),
                tint = palette.inkPrimary,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@Composable
private fun BookSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalNotebookPalette.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(
                if (palette.isDark) palette.pageSurface else Color.White.copy(alpha = 0.85f)
            )
            .border(
                width = 1.dp,
                color = if (query.isNotBlank()) palette.accent else palette.ruledLine,
                shape = RoundedCornerShape(14.dp)
            )
            .padding(start = 12.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.Search,
            contentDescription = null,
            tint = if (query.isNotBlank()) palette.accent else palette.inkSecondary,
            modifier = Modifier.size(20.dp)
        )
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.CenterStart
        ) {
            if (query.isEmpty()) {
                Text(
                    text = stringResource(R.string.search_placeholder),
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.inkSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyMedium.copy(color = palette.inkPrimary),
                cursorBrush = SolidColor(palette.accent),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("search_input")
            )
        }
        AnimatedVisibility(visible = query.isNotEmpty()) {
            IconButton(
                onClick = onClear,
                modifier = Modifier.testTag("clear_search_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = stringResource(R.string.search_clear),
                    tint = palette.inkSecondary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun BookBottomBar(
    currentPage: Int,
    totalPages: Int,
    accentColor: Color,
    canGoPrevious: Boolean,
    canGoNext: Boolean,
    onPrevious: () -> Unit,
    onNext: () -> Unit
) {
    val palette = LocalNotebookPalette.current
    val progress by animateFloatAsState(
        targetValue = currentPage.toFloat() / totalPages.coerceAtLeast(1).toFloat(),
        label = "page_progress"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                if (palette.isDark) Color(0xFF0E151E) else Color(0xFFEDE4D2)
            )
            .navigationBarsPadding()
    ) {
        LinearProgressIndicator(
            progress = { progress },
            color = accentColor,
            trackColor = palette.ruledLine.copy(alpha = 0.45f),
            modifier = Modifier
                .fillMaxWidth()
                .height(3.dp)
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            TextButton(
                onClick = onPrevious,
                enabled = canGoPrevious,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("prev_page_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = stringResource(R.string.btn_prev_page),
                    style = MaterialTheme.typography.labelLarge
                )
            }

            Row(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(palette.pageBackground)
                    .border(1.dp, accentColor.copy(alpha = 0.35f), CircleShape)
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(accentColor)
                )
                Text(
                    text = "صفحة $currentPage من $totalPages",
                    style = MaterialTheme.typography.labelLarge,
                    color = palette.inkPrimary,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.testTag("page_indicator_text")
                )
            }

            Button(
                onClick = onNext,
                enabled = canGoNext,
                colors = ButtonDefaults.buttonColors(
                    containerColor = accentColor,
                    contentColor = Color.White,
                    disabledContainerColor = palette.ruledLine,
                    disabledContentColor = palette.inkSecondary
                ),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("next_page_button")
            ) {
                Text(
                    text = stringResource(R.string.btn_next_page),
                    style = MaterialTheme.typography.labelLarge
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
