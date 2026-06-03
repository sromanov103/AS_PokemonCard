package com.example.semestr.data.remote.dto

import com.google.gson.annotations.SerializedName

data class PokemonDetailDto(
    val id: Int,
    val name: String,
    val height: Int,
    val weight: Int,
    val sprites: SpritesDto,
    val types: List<TypeSlotDto>,
    val stats: List<StatSlotDto>
)

data class SpritesDto(
    val front_default: String?,
    val other: OtherSpritesDto?
)

data class OtherSpritesDto(
    @SerializedName("official-artwork")
    val officialArtwork: OfficialArtworkDto?
)

data class OfficialArtworkDto(
    val front_default: String?
)

data class TypeSlotDto(
    val slot: Int,
    val type: NamedResourceDto
)

data class StatSlotDto(
    val base_stat: Int,
    val stat: NamedResourceDto
)

data class NamedResourceDto(
    val name: String,
    val url: String
)
