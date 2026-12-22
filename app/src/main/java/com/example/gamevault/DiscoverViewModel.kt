package com.example.gamevault

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

enum class SortOption(val label: String, val ordering: String, val releasedOnly: Boolean = false) {
    METACRITIC("Metacritic score", "-metacritic"),
    RATING("Highest rated", "-rating"),
    POPULAR("Most popular", "-added"),
    NEWEST("Newest releases", "-released", true)
}

sealed class DiscoverState {
    object Loading : DiscoverState()
    data class Success(
        val topRated: List<Game>,
        val worthYourTime: List<Game>,
        val isSearch: Boolean = false,
        val query: String = ""
    ) : DiscoverState()
    data class Error(val message: String) : DiscoverState()
}

class DiscoverViewModel(
    private val repository: GameRepository = GameRepository()
) : ViewModel() {

    private val _state = MutableLiveData<DiscoverState>()
    val state: LiveData<DiscoverState> = _state

    var query: String = ""
        private set
    var genre: String? = null
        private set
    var sort: SortOption = SortOption.METACRITIC
        private set

    private var loadJob: Job? = null

    init {
        load()
    }

    fun setQuery(newQuery: String) {
        val trimmed = newQuery.trim()
        if (trimmed == query) return
        query = trimmed
        load(debounce = true)
    }

    fun setGenre(slug: String?) {
        if (slug == genre) return
        genre = slug
        load()
    }

    fun setSort(option: SortOption) {
        if (option == sort) return
        sort = option
        load()
    }

    fun load(debounce: Boolean = false) {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            if (debounce) delay(400)
            _state.value = DiscoverState.Loading
            try {
                _state.value = if (query.isEmpty()) {
                    val top = repository.getGames(ordering = "-rating", genre = genre).games.take(10)
                    val worth = repository.getGames(
                        ordering = sort.ordering,
                        genre = genre,
                        releasedOnly = sort.releasedOnly
                    ).games.take(20)
                    DiscoverState.Success(top, worth)
                } else {
                    // Without an explicit sort, let RAWG rank search results by relevance.
                    val ordering = if (sort == SortOption.METACRITIC) null else sort.ordering
                    val results = repository.getGames(
                        ordering = ordering,
                        genre = genre,
                        search = query,
                        releasedOnly = sort.releasedOnly
                    ).games
                    DiscoverState.Success(emptyList(), results, isSearch = true, query = query)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.value = DiscoverState.Error("Couldn't load games. Tap to retry.")
            }
        }
    }
}
