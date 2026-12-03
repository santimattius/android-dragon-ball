package com.santimattius.basic.skeleton.core.network

import retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.create

class RetrofitServiceCreator(val baseUrl: String) {

    private val client = OkHttpClient().newBuilder()
        .addInterceptor(ExampleInterceptor())
        .build()

    private val json = Json { ignoreUnknownKeys = true }

    val retrofit = Retrofit.Builder()
        .baseUrl(baseUrl)
        .client(client)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()

    inline fun <reified T : Any> create() = retrofit.create<T>()
}