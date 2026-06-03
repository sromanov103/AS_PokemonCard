package com.example.semestr.model

data class Pokemon(
    val id: Int,
    val name: String,
    val imageUrl: String
)

data class PokemonDetail(
    val id: Int,
    val name: String,
    val height: Int,
    val weight: Int,
    val imageUrl: String,
    val types: List<String>,
    val stats: Map<String, Int>
)
