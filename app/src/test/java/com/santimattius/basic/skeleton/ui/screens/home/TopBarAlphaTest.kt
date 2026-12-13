package com.santimattius.basic.skeleton.ui.screens.home

import org.junit.Assert.assertEquals
import org.junit.Test

class TopBarAlphaTest {

    @Test
    fun `offset zero gives minimum alpha`() {
        assertEquals(0.6f, topBarAlpha(0), 0.0001f)
    }

    @Test
    fun `mid offset interpolates`() {
        assertEquals(0.8f, topBarAlpha(150), 0.0001f)
    }

    @Test
    fun `offset at threshold gives full alpha`() {
        assertEquals(1f, topBarAlpha(300), 0.0001f)
    }

    @Test
    fun `offset above threshold is clamped to one`() {
        assertEquals(1f, topBarAlpha(1000), 0.0001f)
    }

    @Test
    fun `negative offset is clamped to minimum`() {
        assertEquals(0.6f, topBarAlpha(-50), 0.0001f)
    }
}
