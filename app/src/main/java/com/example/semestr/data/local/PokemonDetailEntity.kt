package com.example.semestr.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "pokemon_detail")
data class PokemonDetailEntity(
    @PrimaryKey val id: Int,
    val name: String,
    val height: Int,
    val weight: Int,
    val imageUrl: String,
    val typesJson: String,
    val statsJson: String,
    val cachedAt: Long
)
