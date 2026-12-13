package com.santimattius.basic.skeleton.di

import android.content.Context
import com.santimattius.basic.skeleton.core.data.CharacterRepository
import com.santimattius.basic.skeleton.core.data.DragonBallCharacterService
import com.santimattius.basic.skeleton.core.data.createCharacterService
import com.santimattius.basic.skeleton.core.network.RetrofitServiceCreator
import org.koin.core.annotation.ComponentScan
import org.koin.core.annotation.Module
import org.koin.core.annotation.Single

@Module
@ComponentScan("com.santimattius.basic.skeleton.ui")
class DiModule {

    @Single(createdAtStart = true)
    fun provideRetrofitCreator(): RetrofitServiceCreator {
        return RetrofitServiceCreator(baseUrl = "https://dragonball-api.com")
    }

    @Single(createdAtStart = true)
    fun provideCharacterServices(
        context: Context,
        serviceCreator: RetrofitServiceCreator,
    ): DragonBallCharacterService {
        // Remote API in debug/release; local fixture in the `benchmark` build type.
        return createCharacterService(context, serviceCreator)
    }

    @Single
    fun provideCharacterRepository(service: DragonBallCharacterService): CharacterRepository {
        return CharacterRepository(service)
    }
}
