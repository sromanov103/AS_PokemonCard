package com.example.semestr.data.repository

import com.example.semestr.data.local.AppDatabase
import com.example.semestr.data.local.PokemonDetailEntity
import com.example.semestr.data.local.PokemonListEntity
import com.example.semestr.data.remote.PokeApiService
import com.example.semestr.model.Pokemon
import com.example.semestr.model.PokemonDetail
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

// Единственный источник правды: сначала кэш, потом сеть
class PokemonRepository(
    private val api: PokeApiService,
    private val db: AppDatabase
) {
    private val dao = db.pokemonDao()
    private val gson = Gson()

    // 1 час: после этого кэш деталей считается устаревшим
    private val cacheDuration = 60 * 60 * 1000L

    suspend fun getPokemonList(): Result<List<Pokemon>> {
        // Сначала проверяем кэш
        val cached = dao.getAllPokemon()
        if (cached.isNotEmpty()) {
            return Result.success(cached.map { it.toDomain() })
        }
        // Если кэш пустой — идём в сеть
        return try {
            val response = api.getPokemonList(limit = 150)
            val entities = response.results.mapNotNull { item ->
                val id = item.url.trimEnd('/').split('/').lastOrNull()?.toIntOrNull()
                    ?: return@mapNotNull null
                PokemonListEntity(id = id, name = item.name)
            }.sortedBy { it.id }
            dao.insertAllPokemon(entities)
            Result.success(entities.map { it.toDomain() })
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun refreshPokemonList(): Result<List<Pokemon>> {
        return try {
            val response = api.getPokemonList(limit = 150)
            val entities = response.results.mapNotNull { item ->
                val id = item.url.trimEnd('/').split('/').lastOrNull()?.toIntOrNull()
                    ?: return@mapNotNull null
                PokemonListEntity(id = id, name = item.name)
            }.sortedBy { it.id }
            dao.clearPokemonList()
            dao.insertAllPokemon(entities)
            Result.success(entities.map { it.toDomain() })
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getPokemonDetail(id: Int): Result<PokemonDetail> {
        // Проверяем кэш: если свежий — возвращаем без запроса в сеть
        val cached = dao.getPokemonDetail(id)
        if (cached != null && System.currentTimeMillis() - cached.cachedAt < cacheDuration) {
            return Result.success(cached.toDomain())
        }
        // Идём в сеть
        return try {
            val dto = api.getPokemonDetail(id)
            val imageUrl = dto.sprites.other?.officialArtwork?.front_default
                ?: dto.sprites.front_default
                ?: spriteUrl(id)
            val detail = PokemonDetail(
                id = dto.id,
                name = dto.name,
                height = dto.height,
                weight = dto.weight,
                imageUrl = imageUrl,
                types = dto.types.sortedBy { it.slot }.map { it.type.name },
                stats = dto.stats.associate { it.stat.name to it.base_stat }
            )
            dao.insertPokemonDetail(detail.toEntity())
            Result.success(detail)
        } catch (e: Exception) {
            // Если нет сети, отдаём устаревший кэш
            if (cached != null) Result.success(cached.toDomain())
            else Result.failure(e)
        }
    }

    private fun spriteUrl(id: Int) =
        "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/$id.png"

    private fun PokemonListEntity.toDomain() = Pokemon(
        id = id,
        name = name,
        imageUrl = spriteUrl(id)
    )

    private fun PokemonDetailEntity.toDomain() = PokemonDetail(
        id = id,
        name = name,
        height = height,
        weight = weight,
        imageUrl = imageUrl,
        types = gson.fromJson(typesJson, Array<String>::class.java).toList(),
        stats = gson.fromJson(statsJson, object : TypeToken<Map<String, Int>>() {}.type)
    )

    private fun PokemonDetail.toEntity() = PokemonDetailEntity(
        id = id,
        name = name,
        height = height,
        weight = weight,
        imageUrl = imageUrl,
        typesJson = gson.toJson(types),
        statsJson = gson.toJson(stats),
        cachedAt = System.currentTimeMillis()
    )
}
