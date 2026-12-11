package org.chevalierlab.my.forum.main.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import org.chevalierlab.my.core.network.utils.onError
import org.chevalierlab.my.core.network.utils.onSuccess
import org.chevalierlab.my.core.ui.utils.UiText
import org.chevalierlab.my.core.ui.utils.asUiText
import org.chevalierlab.my.forum.core.domain.Forum
import org.chevalierlab.my.forum.main.domain.ForumRepository

class ForumViewModel(
    private val repository: ForumRepository,
) : ViewModel() {

    private var allForums: List<Forum> = emptyList()
    private val _token = repository.getToken()
    private val _state = MutableStateFlow(ForumState())
    val state = combine(_token, _state) { token, state ->
        state.copy(token = token)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ForumState())

    fun onEvent(event: ForumEvent) {
        when (event) {
            ForumEvent.OnClearNotification -> clearNotification()
            is ForumEvent.OnLoadForums -> loadForums(event.token)
            ForumEvent.OnClearFilter -> clearFilter()
            is ForumEvent.OnSearchTextChange -> searchForums(event.value)
            ForumEvent.OnRefresh -> refresh()
        }
    }

    private fun refresh() = viewModelScope.launch {
        val token = state.value.token
        if (token.isBlank()) return@launch
        _state.update { it.copy(isRefreshing = true) }
        repository.getForums(token)
            .onSuccess { result ->
                allForums = result.reversed()
                _state.update {
                    it.copy(
                        isRefreshing = false,
                        forums = allForums,
                        searchText = ""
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

    private fun clearFilter() {
        if (allForums.isEmpty() && state.value.token.isNotBlank()) {
            loadForums(state.value.token)
        }
        _state.update {
            it.copy(
                searchText = "",
                forums = allForums,
            )
        }
    }

    private fun clearNotification() {
        _state.update {
            it.copy(
                isLoading = false,
                isRefreshing = false,
                isRequestError = false,
                notificationMessage = UiText.DynamicString("")
            )
        }
    }

    private fun searchForums(value: String) {
        _state.update {
            it.copy(
                searchText = value,
                forums = filterForums(allForums, value),
            )
        }
    }

    private fun filterForums(forums: List<Forum>, query: String): List<Forum> {
        val trimmedQuery = query.trim()
        if (trimmedQuery.isEmpty()) return forums
        return forums.filter { forum ->
            forum.user.name.contains(trimmedQuery, ignoreCase = true) ||
                forum.user.data.fullName.contains(trimmedQuery, ignoreCase = true) ||
                forum.user.data.divisionName.contains(trimmedQuery, ignoreCase = true) ||
                forum.content.contains(trimmedQuery, ignoreCase = true)
        }
    }

    private fun loadForums(token: String) = viewModelScope.launch {
        _state.update { it.copy(isLoading = true) }
        repository.getForums(token)
            .onSuccess { result ->
                allForums = result.reversed()
                _state.update { current ->
                    current.copy(
                        isLoading = false,
                        forums = filterForums(allForums, current.searchText),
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
