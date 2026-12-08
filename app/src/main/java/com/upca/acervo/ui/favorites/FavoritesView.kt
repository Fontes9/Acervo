package com.upca.acervo.ui.favorites

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.upca.acervo.models.Artwork
import com.upca.acervo.ui.home.ArtworkRow
import com.upca.acervo.ui.home.ArtworkViewModel

@Composable
fun FavoritesView(
    modifier: Modifier = Modifier,
    viewModel: ArtworkViewModel,
    onArtworkClick: (Artwork) -> Unit = {},
    onExplore: () -> Unit = {}
) {
    val state by viewModel.uiState.collectAsState()

    Box(modifier = modifier.fillMaxSize()) {
        if (state.favorites.isEmpty()) {
            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Ainda não tens obras favoritas.")
                Button(onClick = onExplore) {
                    Text("Explorar Acervo")
                }
            }
        } else {
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(state.favorites, key = { it.id }) { artwork ->
                    ArtworkRow(
                        artwork = artwork,
                        onClick = onArtworkClick
                    )
                }
            }
        }
    }
}
