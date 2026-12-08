package com.upca.acervo.ui.home

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import okhttp3.Call
import okhttp3.Callback
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import org.json.JSONObject
import java.io.IOException
import com.upca.acervo.models.Artwork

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

    private val listFields = "id,title,image_id,artist_title,date_display"

    private val detailFields = "$listFields,medium_display,place_of_origin,dimensions,credit_line"

    private val _uiState = MutableStateFlow(ArtworkViewState())
    val uiState: StateFlow<ArtworkViewState> = _uiState.asStateFlow()

    init {
        fetchArtworks()
    }

    fun fetchArtworks() {
        _uiState.update { it.copy(isLoading = true, error = null) }

        val request = Request.Builder()
            .url("$baseUrl?page=1&limit=30&fields=$listFields")
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                _uiState.update {
                    it.copy(isLoading = false, error = "Sem ligação à internet.")
                }
            }

            override fun onResponse(call: Call, response: Response) {
                response.use { res ->
                    if (!res.isSuccessful) {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                error = "Erro ${res.code} ao carregar as obras."
                            )
                        }
                        return
                    }

                    val body = res.body?.string().orEmpty()

                    val artworks = try {
                        val data = JSONObject(body).getJSONArray("data")
                        (0 until data.length()).map { index ->
                            Artwork.fromListJson(data.getJSONObject(index))
                        }
                    } catch (e: Exception) {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                error = "Resposta inválida do servidor."
                            )
                        }
                        return
                    }

                    _uiState.update {
                        it.copy(artworks = artworks, isLoading = false, error = null)
                    }
                }
            }
        })
    }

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
                    it.copy(
                        isLoadingDetail = false,
                        detailError = "Sem ligação à internet."
                    )
                }
            }

            override fun onResponse(call: Call, response: Response) {
                response.use { res ->
                    if (!res.isSuccessful) {
                        val message = if (res.code == 404) {
                            "Obra não encontrada."
                        } else {
                            "Erro ${res.code} ao carregar a obra."
                        }
                        _uiState.update {
                            it.copy(isLoadingDetail = false, detailError = message)
                        }
                        return
                    }

                    val body = res.body?.string().orEmpty()

                    val artwork = try {
                        val data = JSONObject(body).getJSONObject("data")
                        Artwork.fromDetailJson(data)
                    } catch (e: Exception) {
                        _uiState.update {
                            it.copy(
                                isLoadingDetail = false,
                                detailError = "Resposta inválida do servidor."
                            )
                        }
                        return
                    }

                    _uiState.update {
                        it.copy(
                            selected = artwork,
                            isLoadingDetail = false,
                            detailError = null
                        )
                    }
                }
            }
        })
    }

    fun toggleFavorite(artwork: Artwork) {
        _uiState.update { state ->
            val exists = state.favorites.any { it.id == artwork.id }
            state.copy(
                favorites = if (exists) {
                    state.favorites.filterNot { it.id == artwork.id }
                } else {
                    state.favorites + artwork
                }
            )
        }
    }
}
