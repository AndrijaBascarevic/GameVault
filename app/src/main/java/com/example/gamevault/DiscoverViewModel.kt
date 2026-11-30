package com.example.gamevault

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

sealed class DiscoverState {
    object Loading : DiscoverState()
    data class Success(
        val topRated: List<Game>,
        val worthYourTime: List<Game>
    ) : DiscoverState()
    data class Error(val message: String) : DiscoverState()
}

class DiscoverViewModel(
    private val repository: GameRepository = GameRepository()
) : ViewModel() {

    private val _state = MutableLiveData<DiscoverState>()
    val state: LiveData<DiscoverState> = _state

    init {
        load()
    }

    fun load() {
        _state.value = DiscoverState.Loading
        viewModelScope.launch {
            try {
                val top = repository.getTopRated()
                val worth = repository.getWorthYourTime()
                _state.value = DiscoverState.Success(top, worth)
            } catch (e: Exception) {
                _state.value = DiscoverState.Error("Couldn't load games. Tap to retry.")
            }
        }
    }
}