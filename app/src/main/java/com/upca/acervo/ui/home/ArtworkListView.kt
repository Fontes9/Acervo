package com.upca.acervo.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.upca.acervo.models.Artwork
import com.upca.acervo.ui.theme.AcervoTheme

@Composable
fun ArtworkListView(
    modifier: Modifier = Modifier,
    viewModel: ArtworkViewModel = viewModel(),
    onArtworkClick: (Artwork) -> Unit = {}
) {
    val state by viewModel.uiState.collectAsState()

    ArtworkListViewContent(
        modifier = modifier,
        state = state,
        onArtworkClick = onArtworkClick,
        onRetry = viewModel::fetchArtworks
    )
}

@Composable
fun ArtworkListViewContent(
    modifier: Modifier = Modifier,
    state: ArtworkViewState = ArtworkViewState(),
    onArtworkClick: (Artwork) -> Unit = {},
    onRetry: () -> Unit = {}
) {
    val error = state.error

    Box(modifier = modifier.fillMaxSize()) {
        when {
            state.isLoading -> {
                CircularProgressIndicator(Modifier.align(Alignment.Center))
            }

            error != null -> {
                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(error)
                    Button(onClick = onRetry) {
                        Text("Tentar de novo")
                    }
                }
            }

            state.artworks.isEmpty() -> {
                Text(
                    text = "Sem obras para mostrar.",
                    modifier = Modifier.align(Alignment.Center)
                )
            }

            else -> {
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(state.artworks, key = { it.id }) { artwork ->
                        ArtworkRow(
                            artwork = artwork,
                            onClick = onArtworkClick
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 360)
@Composable
fun ArtworkListViewContentPreview() {
    AcervoTheme {
        ArtworkListViewContent(
            state = ArtworkViewState(
                artworks = listOf(
                    Artwork(
                        id = 14556,
                        title = "Auvers, Panoramic View",
                        imageUrl = null,
                        artist = "Paul Cezanne",
                        date = "1873–75"
                    ),
                    Artwork(
                        id = 2848,
                        title = "Scene from Bohemian Life",
                        imageUrl = null,
                        artist = "James McNeill Whistler",
                        date = "1855/57"
                    )
                )
            )
        )
    }
}
