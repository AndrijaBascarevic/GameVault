package com.example.gamevault

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

data class ListState(
    val games: List<Game> = emptyList(),
    val loading: Boolean = false,
    val error: String? = null,
    val endReached: Boolean = false
)

/** Endless list behind the "View all" / "Explore" links on Discover. */
class GameListViewModel(
    private val repository: GameRepository = GameRepository()
) : ViewModel() {

    private val _state = MutableLiveData(ListState())
    val state: LiveData<ListState> = _state

    private var started = false
    private var page = 1
    private var ordering: String? = null
    private var genre: String? = null
    private var search: String? = null
    private var releasedOnly = false

    fun start(ordering: String?, genre: String?, search: String?, releasedOnly: Boolean) {
        if (started) return
        started = true
        this.ordering = ordering
        this.genre = genre
        this.search = search
        this.releasedOnly = releasedOnly
        loadMore()
    }

    fun loadMore() {
        val current = _state.value ?: return
        if (current.loading || current.endReached) return
        _state.value = current.copy(loading = true, error = null)

        viewModelScope.launch {
            try {
                var all = current.games
                var hasNext: Boolean
                var tries = 0
                // Filtering can empty a page, so keep going until there is something to show.
                do {
                    val result = repository.getGames(ordering, genre, search, page, 40, releasedOnly)
                    page++
                    all = (all + result.games).distinctBy { it.id }
                    hasNext = result.hasNext
                    tries++
                } while (hasNext && all.size - current.games.size < 10 && tries < 3)
                _state.value = ListState(all, loading = false, error = null, endReached = !hasNext)
            } catch (e: Exception) {
                _state.value = current.copy(loading = false, error = "Couldn't load games. Tap to retry.")
            }
        }
    }
}
