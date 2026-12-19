package com.felix.bestfelix.ui.feed

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.felix.bestfelix.domain.model.FeedVideo
import com.felix.bestfelix.domain.repository.FeedRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.random.Random

data class FeedUiState(
    /** Les vidéos dans l'ordre où le fil les fait défiler, filtre et aléatoire appliqués. */
    val videos: List<FeedVideo> = emptyList(),
    val total: Int = 0,
    val favorites: Int = 0,
    val favoritesOnly: Boolean = false,
    val shuffled: Boolean = false,
    val muted: Boolean = false,
    val importing: Boolean = false,
    val loading: Boolean = true,
) {
    val isEmpty: Boolean get() = !loading && total == 0
}

/** Options de lecture : elles ne survivent pas à la fermeture de l'appli, c'est voulu. */
private data class FeedOptions(
    val favoritesOnly: Boolean = false,
    val shuffleSeed: Int? = null,
    val muted: Boolean = false,
)

@HiltViewModel
class FeedViewModel @Inject constructor(
    private val repository: FeedRepository,
) : ViewModel() {

    private val options = MutableStateFlow(FeedOptions())
    private val importing = MutableStateFlow(false)

    private val _messages = MutableStateFlow<String?>(null)

    /** Message passager affiché en bas du fil (bilan d'import, retrait d'une vidéo). */
    val message: StateFlow<String?> = _messages

    val uiState: StateFlow<FeedUiState> =
        combine(repository.observeVideos(), options, importing) { videos, opts, busy ->
            val filtered = if (opts.favoritesOnly) videos.filter { it.favorite } else videos
            FeedUiState(
                videos = opts.shuffleSeed
                    ?.let { seed -> filtered.shuffled(Random(seed)) }
                    ?: filtered,
                total = videos.size,
                favorites = videos.count { it.favorite },
                favoritesOnly = opts.favoritesOnly,
                shuffled = opts.shuffleSeed != null,
                muted = opts.muted,
                importing = busy,
                loading = false,
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = FeedUiState(),
        )

    fun import(uris: List<String>) {
        if (uris.isEmpty()) return
        viewModelScope.launch {
            importing.value = true
            val result = try {
                repository.import(uris)
            } finally {
                importing.value = false
            }
            _messages.value = buildList {
                when (result.added) {
                    0 -> Unit
                    1 -> add("1 vidéo ajoutée")
                    else -> add("${result.added} vidéos ajoutées")
                }
                if (result.duplicates > 0) add("${result.duplicates} déjà dans le fil")
                if (result.failed > 0) add("${result.failed} illisible(s)")
            }.joinToString(" · ").ifEmpty { "Rien à importer" }
        }
    }

    fun toggleFavorite(video: FeedVideo) {
        viewModelScope.launch { repository.setFavorite(video.id, !video.favorite) }
    }

    fun remove(video: FeedVideo) {
        viewModelScope.launch {
            repository.remove(video)
            _messages.value = "« ${video.title} » retirée du fil"
        }
    }

    fun rename(video: FeedVideo, title: String) {
        viewModelScope.launch { repository.rename(video.id, title) }
    }

    fun markPlayed(video: FeedVideo) {
        viewModelScope.launch { repository.markPlayed(video.id) }
    }

    fun toggleFavoritesOnly() {
        options.update { it.copy(favoritesOnly = !it.favoritesOnly) }
    }

    /** Relancer l'aléatoire tire une nouvelle graine : l'ordre change à chaque activation. */
    fun toggleShuffle() {
        options.update { current ->
            current.copy(shuffleSeed = if (current.shuffleSeed == null) Random.nextInt() else null)
        }
    }

    fun toggleMute() {
        options.update { it.copy(muted = !it.muted) }
    }

    fun consumeMessage() {
        _messages.value = null
    }
}
