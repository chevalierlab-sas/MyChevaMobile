package org.chevalierlab.my.announcement.main.presentation

import org.chevalierlab.my.core.ui.utils.UiText

enum class AnnouncementFilter(val label: String) {
    ALL("Semua"),
    SAVED("Tersimpan"),
}

data class AnnouncementState(
    val announcements: List<AnnouncementUi> = emptyList(),
    val selectedFilter: AnnouncementFilter = AnnouncementFilter.ALL,
    val isLoading: Boolean = true,
    val notificationMessage: UiText = UiText.DynamicString(""),
    val isRequestError: Boolean = false,
    val token: String = "",
    val isRefreshing: Boolean = false,
) {
    val filteredAnnouncements: List<AnnouncementUi>
        get() = when (selectedFilter) {
            AnnouncementFilter.ALL -> announcements
            AnnouncementFilter.SAVED -> announcements.filter { it.isBookmarked }
        }
}
