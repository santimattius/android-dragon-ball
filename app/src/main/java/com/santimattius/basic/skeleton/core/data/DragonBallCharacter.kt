package com.santimattius.basic.skeleton.core.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class DragonBallCharacter(
    @SerialName("id") override val id: Long,
    @SerialName("name") override val name: String,
    @SerialName("description") override val description: String,
    @SerialName("image") override val imageUrl: String,
) : Character

@Serializable
data class DragonBallCharacterResponse(
    @SerialName("items") val items: List<DragonBallCharacter>
)