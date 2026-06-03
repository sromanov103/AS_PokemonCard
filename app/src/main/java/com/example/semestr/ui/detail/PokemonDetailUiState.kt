package com.example.semestr.ui.detail

import com.example.semestr.model.PokemonDetail

data class PokemonDetailUiState(
    val pokemon: PokemonDetail? = null,
    val isLoading: Boolean = true,
    val error: String? = null
)
