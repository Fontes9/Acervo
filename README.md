Acervo — Art Institute of Chicago Gallery Android App
=====================================================

Summary
-------

This repository contains **Acervo**, a native Android application written in **Kotlin** with **Jetpack Compose**, **Navigation Compose**, **OkHttp**, and **Coil 3**. It lets users browse artworks from the **Art Institute of Chicago** public REST API, inspect detailed metadata and high-resolution IIIF images, share artwork links via Android's native share sheet, and curate an in-session favorites list.

Introduction
------------

**Acervo** turns the Art Institute of Chicago's open collection into a clean two-tab mobile gallery:

1. **Gallery (`ArtworkListView`)**: On launch, the app fetches the first 30 artworks (`page=1&limit=30`) from the museum's REST API, displaying each piece with a cropped thumbnail, title, and artist name. Loading, empty, and retryable error states are handled explicitly.
2. **Artwork Detail (`ArtworkDetailView`)**: Selecting an artwork navigates to `artwork/{artworkId}` and requests the full detail fields (`medium_display`, `place_of_origin`, `dimensions`, `credit_line`) along with its IIIF image. The top app bar dynamically exposes **Share** (launching an `Intent.ACTION_SEND` chooser with `https://www.artic.edu/artworks/{id}`) and **Favorite** toggle actions.
3. **Favorites (`FavoritesView`)**: Accessible from the bottom navigation bar, this tab lists all artworks bookmarked during the session using the same `ArtworkRow` component, or presents an empty-state call to action that returns to the gallery.

#### Art Institute of Chicago API & IIIF Image API

Acervo consumes two public, unauthenticated endpoints from the Art Institute of Chicago:

- **Collection list**:
  ```text
  GET https://api.artic.edu/api/v1/artworks?page=1&limit=30&fields=id,title,image_id,artist_title,date_display
  ```
- **Artwork detail**:
  ```text
  GET https://api.artic.edu/api/v1/artworks/{id}?fields=id,title,image_id,artist_title,date_display,medium_display,place_of_origin,dimensions,credit_line
  ```
- **IIIF Image URL** (constructed in `Helpers.kt` whenever `image_id` is non-null):
  ```text
  https://www.artic.edu/iiif/2/{imageId}/full/843,/0/default.jpg
  ```

Android Architecture
--------------------

Acervo implements a streamlined **Single-Activity MVVM** architecture using Jetpack Compose, Navigation Compose, a shared `ArtworkViewModel` exposing a `StateFlow<ArtworkViewState>`, asynchronous **OkHttp** networking, and **Coil 3** (`coil-compose` + `coil-network-okhttp`) for image loading.

From the bottom up, we now describe the implementation of each of the represented components:

### Data Model & JSON Parsing (`Artwork` & `Helpers.kt`)

`Artwork` in `com.upca.acervo.models` models both list summaries and full artwork details, with companion factory methods (`fromListJson`, `fromDetailJson`) that parse `org.json.JSONObject` responses and supply Portuguese fallbacks (`"Sem título"`, `"Artista desconhecido"`):

| `Artwork` | |
|---|---|
| `id` | `Int` |
| `title` | `String` |
| `imageUrl` | `String?` |
| `artist` | `String` |
| `date` | `String` |
| `medium` | `String` |
| `origin` | `String` |
| `dimensions` | `String` |
| `creditLine` | `String` |

```kotlin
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
```

`Helpers.kt` provides `artworkImageUrl(imageId)` to assemble IIIF URLs and `shareArtwork(context, id)` to invoke Android's `Intent.createChooser` for sharing artwork links.

### ViewModel & Networking (`ArtworkViewModel`)

`ArtworkViewModel` owns an `OkHttpClient` instance and a single `MutableStateFlow<ArtworkViewState>` exposed as `uiState: StateFlow<ArtworkViewState>`. On `init`, it triggers `fetchArtworks()`. Both `fetchArtworks()` and `fetchArtwork(id)` execute asynchronously via `client.newCall(request).enqueue(object : Callback { ... })` and update `_uiState` thread-safely via `_uiState.update { ... }`:

```kotlin
data class ArtworkViewState(
    val artworks: List<Artwork> = emptyList(),
    val favorites: List<Artwork> = emptyList(),
    val selected: Artwork? = null,
    val isLoading: Boolean = false,
    val isLoadingDetail: Boolean = false,
    val error: String? = null,
    val detailError: String? = null
)

class ArtworkViewModel : ViewModel() {
    private val client = OkHttpClient()
    private val baseUrl = "https://api.artic.edu/api/v1/artworks"
    [...]
    fun fetchArtwork(id: Int) {
        _uiState.update {
            it.copy(isLoadingDetail = true, detailError = null, selected = null)
        }

        val request = Request.Builder()
            .url("$baseUrl/$id?fields=$detailFields")
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                _uiState.update {
                    it.copy(isLoadingDetail = false, detailError = "Sem ligação à internet.")
                }
            }
            [...]
        })
    }

    fun toggleFavorite(artwork: Artwork) {
        _uiState.update { state ->
            val exists = state.favorites.any { it.id == artwork.id }
            state.copy(
                favorites = if (exists) state.favorites.filterNot { it.id == artwork.id }
                            else state.favorites + artwork
            )
        }
    }
}
```

### UI — Jetpack Compose, Navigation & Shared Chrome

`MainActivity` enables edge-to-edge layout and mounts `AcervoApp()`, which coordinates a `NavHost` across the sealed `Screen` routes (`Gallery`, `Favorites`, `ArtworkDetail("artwork/{artworkId}")`) using a shared `ArtworkViewModel`:

- **`MyTopBar` & `ArtworkActions`**: Dynamically displays either the section title or the selected artwork's title, shows a back arrow on detail screens, and renders Share and Favorite icon buttons when an artwork is selected.
- **`MyBottomBar`**: Displays the `Obras` and `Favoritos` tabs on top-level screens, preserving tab state via `saveState = true` and `restoreState = true`.
- **`ArtworkListView`, `ArtworkDetailView`, `ArtworkRow`, `FavoritesView`**: Separate ViewModel-bound containers from stateless `*Content` composables (with `@Preview` support) and render remote IIIF images with Coil 3's `AsyncImage`.

Discussion
----------

Acervo demonstrates a clean, dependency-light approach to consuming a public REST + IIIF image API in Jetpack Compose. Sharing a single `ArtworkViewModel` across the gallery, detail, and favorites routes keeps favorite toggles immediately reflected across screens, while stateless `*Content` composables allow rich Compose previews without network calls.

Several architectural trade-offs highlight natural next steps for scaling the app:

- **Persisting favorites locally**: Favorites currently live in memory inside `ArtworkViewState.favorites`, so they are lost when the app process terminates. Introducing a local **Room** database (or DataStore) behind a dedicated `ArtworkRepository` would persist bookmarks across restarts and enable offline viewing of saved artworks.
- **Repository abstraction & pagination**: Moving OkHttp calls out of `ArtworkViewModel` into a repository using coroutine-based requests (and cancelling in-flight calls in `onCleared`) would improve testability and make it straightforward to add infinite scroll pagination (`page=2`, `page=3`, …) and search queries against `/api/v1/artworks/search`.
- **Type-safe serialization**: Manual `org.json.JSONObject` parsing keeps dependencies minimal, though adopting `kotlinx.serialization` or Moshi would reduce boilerplate as more Art Institute fields are displayed.

License & copyright
-------------------

Copyright 2026 Tiago Fontes

Licensed under [MIT License](LICENSE)
