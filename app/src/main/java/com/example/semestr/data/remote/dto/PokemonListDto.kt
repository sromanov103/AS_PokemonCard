package com.example.semestr.data.remote.dto

data class PokemonListResponse(
    val count: Int,
    val results: List<PokemonListItemDto>
)

data class PokemonListItemDto(
    val name: String,
    val url: String
)
