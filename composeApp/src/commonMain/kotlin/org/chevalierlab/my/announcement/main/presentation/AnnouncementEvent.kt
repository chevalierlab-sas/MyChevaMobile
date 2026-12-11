package org.chevalierlab.my.announcement.main.presentation

import org.chevalierlab.my.announcement.core.domain.models.Announcement

sealed class AnnouncementEvent {
    data class OnAddBookmark(val announcement: Announcement): AnnouncementEvent()
    data class OnLoadAnnouncements(val token: String): AnnouncementEvent()
    data class OnFilterSelected(val filter: AnnouncementFilter): AnnouncementEvent()
    data object OnClearState: AnnouncementEvent()
    data object OnRefresh: AnnouncementEvent()
}