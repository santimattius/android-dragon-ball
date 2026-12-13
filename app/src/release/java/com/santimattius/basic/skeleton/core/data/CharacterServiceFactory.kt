package com.santimattius.basic.skeleton.core.data

import android.content.Context
import com.santimattius.basic.skeleton.core.network.RetrofitServiceCreator

/**
 * Production data source: the remote Dragon Ball API.
 *
 * The `benchmark` build type provides its own implementation of this function
 * (see `app/src/benchmark`) that serves a local, deterministic data set.
 */
@Suppress("UnusedParameter") // Same signature as the benchmark source set.
internal fun createCharacterService(
    context: Context,
    serviceCreator: RetrofitServiceCreator,
): DragonBallCharacterService = serviceCreator.create()
