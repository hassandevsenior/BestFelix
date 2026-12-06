package com.felix.bestfelix.ui.boost

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.felix.bestfelix.domain.model.BoostVideo
import com.felix.bestfelix.domain.repository.BoostVideoRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class BoostUiState(
    val videos: List<BoostVideo> = emptyList(),
    /** Nombre de vidéos en cours de copie dans le stockage de l'appli. */
    val importing: Int = 0,
    val loading: Boolean = true,
)

sealed interface BoostEvent {
    data class Imported(val added: Int, val failed: Int) : BoostEvent
}

@HiltViewModel
class BoostViewModel @Inject constructor(
    private val repository: BoostVideoRepository,
    /** La copie d'une grosse vidéo doit aller au bout même si on quitte l'écran. */
    private val applicationScope: CoroutineScope,
) : ViewModel() {

    private val importing = MutableStateFlow(0)

    private val _events = MutableSharedFlow<BoostEvent>(
        extraBufferCapacity = 4,
        onBufferOverflow = BufferOverflow.DROP_OLDEST,
    )
    val events = _events.asSharedFlow()

    val uiState: StateFlow<BoostUiState> =
        combine(repository.observeVideos(), importing) { videos, pending ->
            BoostUiState(videos = videos, importing = pending, loading = false)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = BoostUiState(),
        )

    fun import(uris: List<String>) {
        if (uris.isEmpty()) return
        importing.update { it + uris.size }
        applicationScope.launch {
            try {
                val result = repository.importVideos(uris)
                _events.tryEmit(BoostEvent.Imported(result.added, result.failed))
            } finally {
                importing.update { it - uris.size }
            }
        }
    }

    fun update(video: BoostVideo) {
        if (video.title.isBlank()) return
        viewModelScope.launch { repository.update(video) }
    }

    fun delete(video: BoostVideo) {
        applicationScope.launch { repository.delete(video) }
    }
}
