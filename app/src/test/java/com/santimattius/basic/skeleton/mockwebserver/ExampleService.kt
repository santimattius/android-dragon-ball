package com.santimattius.basic.skeleton.mockwebserver

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import retrofit2.http.GET

interface ExampleService {

    @GET("/platform")
    suspend fun platform(): Platform
}

@Serializable
data class Platform(
    @SerialName("platform") val platform: String
)