package com.santimattius.basic.skeleton.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.util.lerp
import kotlinx.coroutines.launch
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.annotation.ExperimentalCoilApi
import coil3.asImage
import coil3.compose.AsyncImagePreviewHandler
import coil3.compose.LocalAsyncImagePreviewHandler
import com.santimattius.basic.skeleton.R
import com.santimattius.basic.skeleton.core.data.Character
import com.santimattius.basic.skeleton.core.data.DragonBallCharacter
import com.santimattius.basic.skeleton.ui.component.AppBar
import com.santimattius.basic.skeleton.ui.component.BasicSkeletonContainer
import com.santimattius.basic.skeleton.ui.component.NetworkImage
import org.koin.compose.viewmodel.koinViewModel


@Composable
fun HomeScreenRoute(
    viewModel: HomeViewModel = koinViewModel<HomeViewModel>(),
    onClick: (Character) -> Unit = {},
    onOpenRepository: () -> Unit = {},
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    HomeScreen(
        state = state,
        onClick = onClick,
        onOpenRepository = onOpenRepository,
    )
}

internal const val CHARACTER_GRID_TAG = "character_grid"
internal const val SCROLL_TO_TOP_TAG = "scroll_to_top"
internal const val MIN_TOP_BAR_ALPHA = 0.6f
internal const val TOP_BAR_FULL_ALPHA_OFFSET_PX = 300

/**
 * Maps the offset *within the first visible item* to the top bar alpha.
 *
 * `firstVisibleItemScrollOffset` resets to 0 whenever a new row becomes the first visible
 * item, so the alpha intentionally restarts at [MIN_TOP_BAR_ALPHA] on every row boundary.
 * This is the experiment's chosen semantics, not a collapsing-toolbar pattern.
 */
internal fun topBarAlpha(firstVisibleItemScrollOffset: Int): Float {
    val fraction = (firstVisibleItemScrollOffset.toFloat() / TOP_BAR_FULL_ALPHA_OFFSET_PX)
        .coerceIn(0f, 1f)
    return lerp(MIN_TOP_BAR_ALPHA, 1f, fraction)
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun HomeScreen(
    state: HomeUiState,
    onClick: (Character) -> Unit = {},
    onOpenRepository: () -> Unit = {},
) {
    val gridState = rememberLazyGridState()
    val scope = rememberCoroutineScope()
    // Intentional performance baseline (Compose performance series, part 1): scroll state is
    // read directly in composition, so HomeScreen recomposes on every scroll frame. Do not
    // "fix" this here; the series measures it first and optimizes it in a later part.
    val alpha = topBarAlpha(gridState.firstVisibleItemScrollOffset)
    val showScrollToTop = gridState.firstVisibleItemIndex > 0
    Scaffold(
        modifier = Modifier.semantics { testTagsAsResourceId = true },
        floatingActionButton = {
            if (showScrollToTop) {
                FloatingActionButton(
                    onClick = { scope.launch { gridState.animateScrollToItem(0) } },
                    modifier = Modifier.testTag(SCROLL_TO_TOP_TAG),
                ) {
                    Icon(
                        imageVector = Icons.Filled.KeyboardArrowUp,
                        contentDescription = stringResource(R.string.scroll_to_top),
                    )
                }
            }
        },
        topBar = {
            AppBar(
                modifier = Modifier.alpha(alpha),
                title = stringResource(id = R.string.app_name),
                actions = {
                    IconButton(onClick = onOpenRepository) {
                        Icon(
                            imageVector = Icons.Filled.Code,
                            contentDescription = stringResource(R.string.open_repository),
                        )
                    }
                },
            )
        },
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(it),
            contentAlignment = Alignment.Center
        ) {
            when {
                state.isLoading -> {
                    CircularProgressIndicator()
                }

                state.hasError -> {
                    Text(text = stringResource(R.string.error))
                }

                state.characters.isEmpty() -> {
                    Text(text = stringResource(R.string.empty))
                }

                else -> {
                    GridOfCharacters(
                        characters = state.characters,
                        gridState = gridState,
                        onClick = onClick
                    )
                }
            }
        }
    }
}

@Composable
private fun GridOfCharacters(
    modifier: Modifier = Modifier,
    characters: List<Character>,
    gridState: LazyGridState,
    onClick: (Character) -> Unit = {},
) {

    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 160.dp),
        contentPadding = PaddingValues(4.dp),
        state = gridState,
        modifier = modifier.testTag(CHARACTER_GRID_TAG)
    ) {

        items(characters, key = { it.id }) { character ->
            CharacterItem(
                character = character,
                onClick = onClick,
            )
        }
    }
}

@Composable
fun CharacterItem(
    character: Character,
    modifier: Modifier = Modifier,
    onClick: (Character) -> Unit = {},
) {
    Card(
        modifier = modifier
            .padding(4.dp)
            .clickable { onClick(character) },
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        NetworkImage(
            imageUrl = character.imageUrl,
            contentDescription = character.name,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .aspectRatio(ratio = 0.67f),
        )
    }
}

@OptIn(ExperimentalCoilApi::class)
@Preview(showBackground = true)
@Composable
fun DefaultPreview() {
    val context = LocalContext.current

    val previewHandler = AsyncImagePreviewHandler {
        ContextCompat.getDrawable(
            context,
            R.drawable.goku_normal
        )?.asImage()!!
    }

    CompositionLocalProvider(
        LocalAsyncImagePreviewHandler provides previewHandler
    ) {
        BasicSkeletonContainer {
            HomeScreen(
                state = HomeUiState(
                    isLoading = false,
                    characters = fakeCharacters
                ),
            )
        }
    }
}

private val fakeCharacters = (1..10).map {
    DragonBallCharacter(
        id = it.toLong(),
        name = "Goku $1",
        imageUrl = "https://dragonball-api.com/characters/goku_normal.webp",
        description = "Goku description"
    )
}