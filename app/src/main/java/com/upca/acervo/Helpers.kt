package com.upca.acervo

import android.content.Context
import android.content.Intent

fun artworkImageUrl(imageId: String?): String? {
    if (imageId == null || imageId.isBlank() || imageId == "null") return null
    return "https://www.artic.edu/iiif/2/$imageId/full/843,/0/default.jpg"
}

fun shareArtwork(context: Context, id: Int) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, "https://www.artic.edu/artworks/$id")
    }
    context.startActivity(Intent.createChooser(intent, "Partilhar obra"))
}