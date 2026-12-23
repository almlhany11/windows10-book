package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.BookData
import com.example.data.BookPage
import com.example.data.BookRepository
import com.example.data.PreferencesStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

sealed interface BookLoadState {
    data object Loading : BookLoadState
    data class Ready(val book: BookData) : BookLoadState
    data class Error(val message: String) : BookLoadState
}

data class BookUiState(
    val loadState: BookLoadState = BookLoadState.Loading,
    val favorites: Set<Int> = emptySet(),
    val isDarkPaper: Boolean = false,
    val searchQuery: String = "",
    val searchResults: List<BookPage> = emptyList(),
    val showFavoritesSheet: Boolean = false,
    val showTocSheet: Boolean = false
)

class BookViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = BookRepository(application.applicationContext)
    private val prefs = PreferencesStore(application.applicationContext)

    private val _uiState = MutableStateFlow(
        BookUiState(
            favorites = prefs.loadFavorites(),
            isDarkPaper = prefs.loadDarkMode()
        )
    )
    val uiState: StateFlow<BookUiState> = _uiState.asStateFlow()

    init {
        loadBookData()
    }

    private fun loadBookData() {
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching { repository.loadBook() }
            }
            result.onSuccess { book ->
                _uiState.update { it.copy(loadState = BookLoadState.Ready(book)) }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        loadState = BookLoadState.Error(
                            err.localizedMessage ?: "تعذّر تحميل محتوى الموسوعة"
                        )
                    )
                }
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { state ->
            val book = (state.loadState as? BookLoadState.Ready)?.book
            val trimmed = query.trim().lowercase()
            val results = if (trimmed.isEmpty() || book == null) {
                emptyList()
            } else {
                book.pages.filter { page ->
                    page.searchIndex.contains(trimmed)
                }
            }
            state.copy(searchQuery = query, searchResults = results)
        }
    }

    fun clearSearch() {
        _uiState.update { it.copy(searchQuery = "", searchResults = emptyList()) }
    }

    fun toggleFavorite(pageNumber: Int): Boolean {
        var added = false
        _uiState.update { state ->
            val mutable = state.favorites.toMutableSet()
            added = if (mutable.contains(pageNumber)) {
                mutable.remove(pageNumber)
                false
            } else {
                mutable.add(pageNumber)
                true
            }
            val updated = mutable.toSet()
            prefs.saveFavorites(updated)
            state.copy(favorites = updated)
        }
        return added
    }

    fun toggleDarkPaper() {
        _uiState.update { state ->
            val next = !state.isDarkPaper
            prefs.saveDarkMode(next)
            state.copy(isDarkPaper = next)
        }
    }

    fun setFavoritesSheetVisible(visible: Boolean) {
        _uiState.update { it.copy(showFavoritesSheet = visible) }
    }

    fun setTocSheetVisible(visible: Boolean) {
        _uiState.update { it.copy(showTocSheet = visible) }
    }
}
