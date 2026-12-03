package com.santimattius.basic.skeleton

import com.santimattius.basic.skeleton.core.data.DragonBallCharacter
import com.santimattius.basic.skeleton.core.data.DragonBallCharacterResponse
import com.santimattius.basic.skeleton.core.data.DragonBallCharacterService
import com.santimattius.basic.skeleton.tools.helpers.JsonLoader
import kotlinx.serialization.json.Json

class MockDragonBallCharacterService : DragonBallCharacterService {
    private val jsonLoader = JsonLoader()
    private val json = Json { ignoreUnknownKeys = true }

    override suspend fun getCharacters(): DragonBallCharacterResponse {
        val text = jsonLoader.load("dragon-ball-response.json")
        return json.decodeFromString<DragonBallCharacterResponse>(text)
    }

    override suspend fun findCharacterById(id: Long): DragonBallCharacter {
        return getCharacters().items.first { it.id == id }
    }
}