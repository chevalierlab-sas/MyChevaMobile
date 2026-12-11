package org.chevalierlab.my.announcement.main.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import org.chevalierlab.my.announcement.core.domain.AnnouncementRepository

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.chevalierlab.my.announcement.core.domain.models.Announcement
import org.chevalierlab.my.core.network.utils.onError
import org.chevalierlab.my.core.network.utils.onSuccess
import org.chevalierlab.my.core.ui.utils.UiText
import org.chevalierlab.my.core.ui.utils.asUiText

class AnnouncementViewModel(
    private val repository: AnnouncementRepository,
) : ViewModel() {

    private val _token = repository.getToken()
    private val _bookmarks = repository.loadAnnouncements()
    private val _state = MutableStateFlow(AnnouncementState())
    val state = combine(_token, _bookmarks, _state) { token, bookmarks, state ->
        val bookmarkedIds = bookmarks.map { it.id.toString() }.toSet()
        val syncedAnnouncements = state.announcements.map { announcement ->
            announcement.copy(isBookmarked = announcement.id in bookmarkedIds)
        }
        state.copy(
            token = token,
            announcements = syncedAnnouncements,
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        AnnouncementState()
    )

    fun onEvent(event: AnnouncementEvent) {
        when (event) {
            AnnouncementEvent.OnClearState -> clearState()

            is AnnouncementEvent.OnAddBookmark -> toggleBookmark(event.announcement)

            is AnnouncementEvent.OnLoadAnnouncements -> loadAnnouncements(event.token)

            is AnnouncementEvent.OnFilterSelected -> selectFilter(event.filter)

            AnnouncementEvent.OnRefresh -> refresh()
        }
    }

    private fun selectFilter(filter: AnnouncementFilter) {
        _state.update { it.copy(selectedFilter = filter) }
    }

    private fun refresh() {
        val token = state.value.token
        if (token.isBlank()) return
        _state.update { it.copy(isRefreshing = true) }
        viewModelScope.launch(Dispatchers.IO) {
            repository.fetchAnnouncements(token)
                .onSuccess { result ->
                    _state.update { state ->
                        state.copy(
                            announcements = result.map { AnnouncementUi.fromDomain(it) },
                            isRefreshing = false
                        )
                    }
                }
                .onError { error ->
                    _state.update {
                        it.copy(
                            notificationMessage = error.asUiText(),
                            isRequestError = true,
                            isRefreshing = false
                        )
                    }
                }
        }
    }

    private fun toggleBookmark(announcement: Announcement) {
        viewModelScope.launch(Dispatchers.IO) {
            val success = if (announcement.isBookmarked) {
                repository.removeBookmark(announcement)
            } else {
                repository.addBookmark(announcement)
            }
            if (success) {
                val message = if (announcement.isBookmarked) {
                    "Dihapus dari tersimpan."
                } else {
                    "Berhasil disimpan ke tersimpan."
                }
                _state.update {
                    it.copy(notificationMessage = UiText.DynamicString(message))
                }
            } else {
                _state.update {
                    it.copy(
                        notificationMessage = UiText.DynamicString("Gagal memperbarui tersimpan."),
                        isRequestError = true
                    )
                }
            }
        }
    }

    private fun clearState() {
        _state.update {
            it.copy(
                isLoading = false,
                isRefreshing = false,
                notificationMessage = UiText.DynamicString(""),
                isRequestError = false,
            )
        }
    }

    private fun loadAnnouncements(token: String) {
        _state.update { it.copy(isLoading = true) }
        viewModelScope.launch(Dispatchers.IO) {
            repository.fetchAnnouncements(token)
                .onSuccess { result ->
                    _state.update { state ->
                        state.copy(
                            announcements = result.map { AnnouncementUi.fromDomain(it) },
                            isLoading = false
                        )
                    }
                }
                .onError { error ->
                    _state.update {
                        it.copy(
                            notificationMessage = error.asUiText(),
                            isRequestError = true,
                            isLoading = false
                        )
                    }
                }
        }
    }

}