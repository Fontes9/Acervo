package com.upca.acervo.ui.components

import androidx.compose.foundation.layout.RowScope
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import com.upca.acervo.models.Artwork

@Composable
fun RowScope.ArtworkActions(
    artwork: Artwork?,
    isFavorite: Boolean,
    onShare: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    if (artwork == null) return

    IconButton(onClick = onShare) {
        Icon(
            imageVector = Icons.Filled.Share,
            contentDescription = "Partilhar"
        )
    }

    IconButton(onClick = onToggleFavorite) {
        Icon(
            imageVector = if (isFavorite) {
                Icons.Filled.Favorite
            } else {
                Icons.Filled.FavoriteBorder
            },
            contentDescription = if (isFavorite) {
                "Remover dos favoritos"
            } else {
                "Guardar nos favoritos"
            }
        )
    }
}
