package com.upca.acervo.models

import com.upca.acervo.artworkImageUrl
import org.json.JSONObject

data class Artwork(
    val id: Int,
    val title: String,
    val imageUrl: String?,
    val artist: String,
    val date: String,
    val medium: String = "",
    val origin: String = "",
    val dimensions: String = "",
    val creditLine: String = ""
) {
    companion object {
        fun fromListJson(json: JSONObject): Artwork {
            val imageId = if (json.isNull("image_id")) null else json.optString("image_id")

            return Artwork(
                id = json.getInt("id"),
                title = json.text("title").ifBlank { "Sem título" },
                imageUrl = artworkImageUrl(imageId),
                artist = json.text("artist_title").ifBlank { "Artista desconhecido" },
                date = json.text("date_display")
            )
        }

        fun fromDetailJson(json: JSONObject): Artwork {
            return fromListJson(json).copy(
                medium = json.text("medium_display"),
                origin = json.text("place_of_origin"),
                dimensions = json.text("dimensions"),
                creditLine = json.text("credit_line")
            )
        }
    }
}

private fun JSONObject.text(key: String): String =
    if (isNull(key)) "" else optString(key)