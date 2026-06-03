package com.example.semestr.ui.detail

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.example.semestr.data.local.AppDatabase
import com.example.semestr.data.remote.PokeApiService
import com.example.semestr.data.repository.PokemonRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class PokemonDetailViewModel(
    application: Application,
    savedStateHandle: SavedStateHandle
) : AndroidViewModel(application) {

    // ID покемона передаётся через Navigation arguments
    private val pokemonId: Int = checkNotNull(savedStateHandle["pokemonId"])

    private val repository = PokemonRepository(
        api = PokeApiService.create(),
        db = AppDatabase.getDatabase(application)
    )

    private val _uiState = MutableStateFlow(PokemonDetailUiState())
    val uiState: StateFlow<PokemonDetailUiState> = _uiState.asStateFlow()

    init {
        loadDetail()
    }

    fun loadDetail() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            repository.getPokemonDetail(pokemonId).fold(
                onSuccess = { detail ->
                    _uiState.update { it.copy(pokemon = detail, isLoading = false) }
                },
                onFailure = { e ->
                    _uiState.update {
                        it.copy(isLoading = false, error = e.message ?: "Ошибка загрузки")
                    }
                }
            )
        }
    }
}
