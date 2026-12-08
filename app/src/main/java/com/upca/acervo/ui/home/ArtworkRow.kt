package com.upca.acervo.ui.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.upca.acervo.models.Artwork
import com.upca.acervo.ui.theme.AcervoTheme

@Composable
fun ArtworkRow(
    modifier: Modifier = Modifier,
    artwork: Artwork,
    onClick: (Artwork) -> Unit = {}
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick(artwork) }
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AsyncImage(
            model = artwork.imageUrl,
            contentDescription = artwork.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.size(72.dp)
        )

        Column(modifier = Modifier.padding(start = 12.dp)) {
            Text(
                text = artwork.title,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = artwork.artist,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 360)
@Composable
fun ArtworkRowPreview() {
    AcervoTheme {
        ArtworkRow(
            artwork = Artwork(
                id = 14556,
                title = "Auvers, Panoramic View",
                imageUrl = null,
                artist = "Paul Cezanne",
                date = "1873–75"
            )
        )
    }
}
