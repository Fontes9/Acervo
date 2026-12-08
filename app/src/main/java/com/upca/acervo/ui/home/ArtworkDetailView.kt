package com.upca.acervo.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.upca.acervo.models.Artwork
import com.upca.acervo.ui.theme.AcervoTheme

@Composable
fun ArtworkDetailView(
    modifier: Modifier = Modifier,
    artworkId: Int,
    viewModel: ArtworkViewModel
) {
    LaunchedEffect(artworkId) {
        viewModel.fetchArtwork(artworkId)
    }

    val state by viewModel.uiState.collectAsState()

    ArtworkDetailViewContent(
        modifier = modifier,
        state = state,
        onRetry = { viewModel.fetchArtwork(artworkId) }
    )
}

@Composable
fun ArtworkDetailViewContent(
    modifier: Modifier = Modifier,
    state: ArtworkViewState = ArtworkViewState(),
    onRetry: () -> Unit = {}
) {
    val artwork = state.selected
    val detailError = state.detailError

    Box(modifier = modifier.fillMaxSize()) {
        when {
            state.isLoadingDetail -> {
                CircularProgressIndicator(Modifier.align(Alignment.Center))
            }

            detailError != null -> {
                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(detailError)
                    Button(onClick = onRetry) {
                        Text("Tentar de novo")
                    }
                }
            }

            artwork != null -> {
                ArtworkDetailContent(artwork = artwork)
            }
        }
    }
}

@Composable
private fun ArtworkDetailContent(artwork: Artwork) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (artwork.imageUrl != null) {
            AsyncImage(
                model = artwork.imageUrl,
                contentDescription = artwork.title,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(280.dp)
            )
        }

        Text(
            text = artwork.title,
            style = MaterialTheme.typography.headlineSmall
        )

        Text(
            text = "${artwork.artist} · ${artwork.date}",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        DetailLine("Técnica", artwork.medium)
        DetailLine("Origem", artwork.origin)
        DetailLine("Dimensões", artwork.dimensions)
        DetailLine("Crédito", artwork.creditLine)
    }
}

@Composable
private fun DetailLine(label: String, value: String) {
    if (value.isNotBlank()) {
        Text(
            text = "$label: $value",
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Preview(showBackground = true, widthDp = 360)
@Composable
fun ArtworkDetailViewContentPreview() {
    AcervoTheme {
        ArtworkDetailViewContent(
            state = ArtworkViewState(
                selected = Artwork(
                    id = 14556,
                    title = "Auvers, Panoramic View",
                    imageUrl = null,
                    artist = "Paul Cezanne",
                    date = "1873–75",
                    medium = "Oil on canvas",
                    origin = "France",
                    dimensions = "65.2 × 81.3 cm",
                    creditLine = "Mr. and Mrs. Lewis Larned Coburn Memorial Collection"
                )
            )
        )
    }
}
