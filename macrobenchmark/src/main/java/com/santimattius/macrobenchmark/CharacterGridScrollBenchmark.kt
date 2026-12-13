package com.santimattius.macrobenchmark

import androidx.benchmark.macro.CompilationMode
import androidx.benchmark.macro.FrameTimingMetric
import androidx.benchmark.macro.junit4.MacrobenchmarkRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.LargeTest
import androidx.test.uiautomator.Direction
import androidx.test.uiautomator.uiAutomator
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

private const val PACKAGE_NAME = "com.santimattius.koin.skeleton"
private const val GRID = "character_grid"

@LargeTest
@RunWith(AndroidJUnit4::class)
class CharacterGridScrollBenchmark {

    @get:Rule
    val benchmarkRule = MacrobenchmarkRule()

    @Test
    fun scrollCharacterGrid() = benchmarkRule.measureRepeated(
        packageName = PACKAGE_NAME,
        metrics = listOf(FrameTimingMetric()),
        compilationMode = CompilationMode.Full(),
        iterations = 10,
        setupBlock = {
            // Outside the measurement: fresh process and grid at its initial position.
            killProcess()
            startActivityAndWait()
            uiAutomator { onElement(10_000) { viewIdResourceName == GRID } }
        },
    ) {
        uiAutomator {
            val grid = onElement { viewIdResourceName == GRID }
            // Keeps the gesture from starting over the system navigation.
            grid.setGestureMargin(device.displayWidth / 5)
            repeat(3) { grid.scroll(Direction.DOWN, 0.8f) }
        }
    }
}
