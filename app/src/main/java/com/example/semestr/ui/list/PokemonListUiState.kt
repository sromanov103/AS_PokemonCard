package com.example.semestr.ui.list

import com.example.semestr.model.Pokemon

data class PokemonListUiState(
    val pokemons: List<Pokemon> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val searchQuery: String = ""
) {
    // Вычисляемое поле: фильтрует список по поисковому запросу
    val filteredPokemons: List<Pokemon>
        get() = if (searchQuery.isBlank()) pokemons
                else pokemons.filter { it.name.contains(searchQuery, ignoreCase = true) }
}
