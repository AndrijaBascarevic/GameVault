package com.example.gamevault

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

sealed class DetailsState {
    object Loading : DetailsState()
    data class Success(val details: GameDetailsDto, val screenshots: List<String>) : DetailsState()
    data class Error(val message: String) : DetailsState()
}

class GameDetailsViewModel(
    private val repository: GameRepository = GameRepository()
) : ViewModel() {

    private val _state = MutableLiveData<DetailsState>()
    val state: LiveData<DetailsState> = _state

    fun load(id: Int) {
        _state.value = DetailsState.Loading
        viewModelScope.launch {
            try {
                val details = repository.getGameDetails(id)
                // Screenshots are optional: a failure here must not break the screen.
                val shots = try { repository.getScreenshots(id) } catch (e: Exception) { emptyList() }
                _state.value = DetailsState.Success(details, shots)
            } catch (e: Exception) {
                _state.value = DetailsState.Error("Couldn't load game. Tap to retry.")
            }
        }
    }
}
