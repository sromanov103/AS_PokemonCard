package com.example.semestr.ui.list

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.semestr.data.local.AppDatabase
import com.example.semestr.data.remote.PokeApiService
import com.example.semestr.data.repository.PokemonRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class PokemonListViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = PokemonRepository(
        api = PokeApiService.create(),
        db = AppDatabase.getDatabase(application)
    )

    // Приватное изменяемое состояние
    private val _uiState = MutableStateFlow(PokemonListUiState())

    // Публичное состояние только для чтения
    val uiState: StateFlow<PokemonListUiState> = _uiState.asStateFlow()

    init {
        loadPokemons()
    }

    fun loadPokemons() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            repository.getPokemonList().fold(
                onSuccess = { list ->
                    _uiState.update { it.copy(pokemons = list, isLoading = false) }
                },
                onFailure = { e ->
                    _uiState.update {
                        it.copy(isLoading = false, error = e.message ?: "Ошибка загрузки")
                    }
                }
            )
        }
    }

    // Принудительное обновление (UI событие: pull-to-refresh)
    fun refresh() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            repository.refreshPokemonList().fold(
                onSuccess = { list ->
                    _uiState.update { it.copy(pokemons = list, isLoading = false) }
                },
                onFailure = { e ->
                    _uiState.update {
                        it.copy(isLoading = false, error = e.message ?: "Ошибка обновления")
                    }
                }
            )
        }
    }

    // UI событие: изменение поискового запроса
    fun onSearchQueryChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }
}
