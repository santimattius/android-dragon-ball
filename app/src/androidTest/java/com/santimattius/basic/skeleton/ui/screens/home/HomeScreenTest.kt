package com.santimattius.basic.skeleton.ui.screens.home

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToIndex
import com.santimattius.basic.skeleton.core.data.DragonBallCharacter
import com.santimattius.basic.skeleton.ui.component.BasicSkeletonContainer
import org.junit.Rule
import org.junit.Test

class HomeScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val characters = (1..200).map {
        DragonBallCharacter(
            id = it.toLong(),
            name = "Character $it",
            imageUrl = "https://dragonball-api.com/characters/goku_normal.webp",
            description = "Description $it",
        )
    }

    private fun setContent() {
        composeRule.setContent {
            BasicSkeletonContainer {
                HomeScreen(state = HomeUiState(isLoading = false, characters = characters))
            }
        }
    }

    @Test
    fun gridIsShownAndScrollToTopIsHiddenInitially() {
        setContent()
        composeRule.onNodeWithTag(CHARACTER_GRID_TAG).assertIsDisplayed()
        composeRule.onNodeWithTag(SCROLL_TO_TOP_TAG).assertDoesNotExist()
    }

    @Test
    fun scrollToTopAppearsAfterScrolling() {
        setContent()
        composeRule.onNodeWithTag(CHARACTER_GRID_TAG).performScrollToIndex(20)
        composeRule.waitForIdle()
        composeRule.onNodeWithTag(SCROLL_TO_TOP_TAG).assertIsDisplayed()
    }

    @Test
    fun clickingScrollToTopReturnsToTop() {
        setContent()
        composeRule.onNodeWithTag(CHARACTER_GRID_TAG).performScrollToIndex(20)
        composeRule.waitForIdle()
        composeRule.onNodeWithTag(SCROLL_TO_TOP_TAG).performClick()
        composeRule.waitUntil(5_000) {
            composeRule.onAllNodesWithTag(SCROLL_TO_TOP_TAG).fetchSemanticsNodes().isEmpty()
        }
        composeRule.onNodeWithTag(SCROLL_TO_TOP_TAG).assertDoesNotExist()
    }
}
