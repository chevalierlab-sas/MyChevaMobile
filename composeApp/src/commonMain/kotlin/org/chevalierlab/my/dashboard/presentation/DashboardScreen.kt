package org.chevalierlab.my.dashboard.presentation

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedContentScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.Route
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import org.chevalierlab.my.core.navigation.AnnouncementScreen
import org.chevalierlab.my.core.navigation.AttendanceScreen
import org.chevalierlab.my.core.navigation.DetailSchedule
import org.chevalierlab.my.core.navigation.ForumScreen
import org.chevalierlab.my.core.navigation.ProfileScreen
import org.chevalierlab.my.core.navigation.RoadmapScreen
import org.chevalierlab.my.core.navigation.ScheduleScreen
import org.chevalierlab.my.core.ui.components.CardSkeleton
import org.chevalierlab.my.core.ui.components.ChevaPullToRefreshBox
import org.chevalierlab.my.core.ui.layout.NotificationBox
import org.chevalierlab.my.core.ui.theme.ChevaMotion
import org.chevalierlab.my.core.ui.theme.ChevaShapes
import org.chevalierlab.my.core.ui.theme.ChevaSpacing
import org.chevalierlab.my.core.ui.theme.ChevaTheme
import org.chevalierlab.my.core.ui.theme.MyChevaTheme
import org.chevalierlab.my.dashboard.presentation.components.DashboardHeader
import org.chevalierlab.my.dashboard.presentation.components.EmptyMeetingCard
import org.chevalierlab.my.dashboard.presentation.components.MenuCard
import org.chevalierlab.my.dashboard.presentation.components.WeeklyEventCard
import org.chevalierlab.my.meeting.main.presentation.MeetingUi
import org.jetbrains.compose.ui.tooling.preview.Preview
import kotlin.time.Clock
import kotlin.time.Duration.Companion.seconds
import kotlin.time.ExperimentalTime

@OptIn(ExperimentalSharedTransitionApi::class, ExperimentalTime::class)
@Composable
fun SharedTransitionScope.DashboardScreen(
    state: DashboardState,
    onEvent: (DashboardEvent) -> Unit,
    onNavigate: (route: Any) -> Unit,
    animatedContentScope: AnimatedContentScope,
) {
    val currentInstant = Clock.System.now()
    val currentLocalDateTime = currentInstant.toLocalDateTime(TimeZone.currentSystemDefault())
    val currentHour = currentLocalDateTime.hour

    val greeting: String = when (currentHour) {
        in 0..11 -> "Selamat pagi,"
        in 12..17 -> "Selamat siang,"
        else -> "Selamat malam,"
    }

    LaunchedEffect(key1 = state.userId) {
        if (state.userId.isNotBlank()) {
            delay(300)
            onEvent(DashboardEvent.GetUserData(state.token, state.userId))
        }
    }

    LaunchedEffect(key1 = state.divisionId) {
        if (state.divisionId.isNotBlank()) {
            onEvent(DashboardEvent.GetEventData(state.token))
        }
    }

    LaunchedEffect(key1 = state.notificationMessage) {
        if (state.notificationMessage.asString().isNotBlank()) {
            delay(2.seconds)
            onEvent(DashboardEvent.OnClearState)
        }
    }

    val extendedColors = ChevaTheme.colors

    NotificationBox(
        message = state.notificationMessage.asComposableString(),
        isErrorNotification = state.isRequestFailed,
    ) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            modifier = Modifier.fillMaxSize(),
        ) { scaffoldPadding ->
            ChevaPullToRefreshBox(
                isRefreshing = state.isRefreshing,
                onRefresh = { onEvent(DashboardEvent.OnRefresh) },
                modifier = Modifier
                    .fillMaxSize()
                    .padding(scaffoldPadding),
            ) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(vertical = ChevaSpacing.gutterLg),
                    verticalArrangement = Arrangement.spacedBy(ChevaSpacing.gutterXl),
                ) {
                item {
                    DashboardHeader(
                        greeting = greeting,
                        name = state.name,
                        profileUrl = state.profileUrl,
                        isLoading = state.isLoading,
                        onProfileClick = { onNavigate(ProfileScreen) },
                        onNotificationClick = { onNavigate(AnnouncementScreen) },
                    )
                }

                item {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(ChevaSpacing.gutterMd),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = ChevaSpacing.pageMargin),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Acara minggu ini",
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "Lihat semua",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier
                                    .clip(ChevaShapes.Sm)
                                    .clickable { onNavigate(ScheduleScreen) }
                                    .padding(
                                        horizontal = ChevaSpacing.gutterSm,
                                        vertical = ChevaSpacing.gutterXs,
                                    ),
                            )
                        }

                        AnimatedContent(
                            targetState = state.isLoading,
                            label = "WeeklyEventsContent",
                            transitionSpec = {
                                fadeIn(ChevaMotion.surfaceEnterSpec())
                                    .togetherWith(fadeOut(ChevaMotion.surfaceExitSpec()))
                            },
                        ) { isLoading ->
                            val events = state.weeklyEvents.ifEmpty {
                                listOfNotNull(state.latestEvent)
                            }
                            when {
                                isLoading -> {
                                    LazyRow(
                                        contentPadding = PaddingValues(horizontal = ChevaSpacing.pageMargin),
                                        horizontalArrangement = Arrangement.spacedBy(ChevaSpacing.gutterMd),
                                    ) {
                                        items(2) {
                                            CardSkeleton(
                                                modifier = Modifier
                                                    .width(280.dp)
                                                    .height(118.dp),
                                            )
                                        }
                                    }
                                }

                                events.isNotEmpty() -> {
                                    LazyRow(
                                        contentPadding = PaddingValues(horizontal = ChevaSpacing.pageMargin),
                                        horizontalArrangement = Arrangement.spacedBy(ChevaSpacing.gutterMd),
                                    ) {
                                        items(
                                            items = events,
                                            key = { it.id },
                                        ) { meeting ->
                                            WeeklyEventCard(
                                                meeting = meeting,
                                                onClick = { eventId ->
                                                    onNavigate(DetailSchedule(eventId))
                                                },
                                            )
                                        }
                                    }
                                }

                                else -> {
                                    EmptyMeetingCard(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = ChevaSpacing.pageMargin),
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = ChevaSpacing.pageMargin),
                        verticalArrangement = Arrangement.spacedBy(ChevaSpacing.gutterMd),
                    ) {
                        Text(
                            text = "Menu cepat",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(ChevaSpacing.gutterMd),
                        ) {
                            MenuCard(
                                modifier = Modifier
                                    .weight(1f)
                                    .sharedBounds(
                                        sharedContentState = rememberSharedContentState(key = "presensi"),
                                        animatedVisibilityScope = animatedContentScope,
                                    ),
                                icon = Icons.Rounded.QrCodeScanner,
                                label = "Absensi QR",
                                subtitle = "Pindai kehadiran",
                                iconContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                                iconTint = MaterialTheme.colorScheme.onSecondaryContainer,
                                enabled = !state.isLoading,
                                onClick = { onNavigate(AttendanceScreen) },
                            )
                            MenuCard(
                                modifier = Modifier
                                    .weight(1f)
                                    .sharedBounds(
                                        sharedContentState = rememberSharedContentState(key = "roadmap"),
                                        animatedVisibilityScope = animatedContentScope,
                                    ),
                                icon = Icons.Rounded.Route,
                                label = "Roadmap",
                                subtitle = "Alur belajar divisi",
                                iconContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                                iconTint = MaterialTheme.colorScheme.onSecondaryContainer,
                                enabled = !state.isLoading,
                                onClick = { onNavigate(RoadmapScreen(state.divisionId)) },
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(ChevaSpacing.gutterMd),
                        ) {
                            MenuCard(
                                modifier = Modifier
                                    .weight(1f)
                                    .sharedBounds(
                                        sharedContentState = rememberSharedContentState(key = "schedule"),
                                        animatedVisibilityScope = animatedContentScope,
                                    ),
                                icon = Icons.Outlined.CalendarToday,
                                label = "Jadwal",
                                subtitle = "Pertemuan & kelas",
                                iconContainerColor = extendedColors.infoContainer,
                                iconTint = extendedColors.onInfoContainer,
                                enabled = !state.isLoading,
                                onClick = { onNavigate(ScheduleScreen) },
                            )
                            MenuCard(
                                modifier = Modifier
                                    .weight(1f)
                                    .sharedBounds(
                                        sharedContentState = rememberSharedContentState(key = "forum"),
                                        animatedVisibilityScope = animatedContentScope,
                                    ),
                                icon = Icons.Outlined.Forum,
                                label = "Forum",
                                subtitle = "Diskusi anggota",
                                iconContainerColor = extendedColors.successContainer,
                                iconTint = extendedColors.onSuccessContainer,
                                enabled = !state.isLoading,
                                onClick = { onNavigate(ForumScreen) },
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(ChevaSpacing.gutterMd),
                        ) {
                            MenuCard(
                                modifier = Modifier
                                    .weight(1f)
                                    .sharedBounds(
                                        sharedContentState = rememberSharedContentState(key = "announcement"),
                                        animatedVisibilityScope = animatedContentScope,
                                    ),
                                icon = Icons.Outlined.Campaign,
                                label = "Pengumuman",
                                subtitle = "Info terbaru",
                                iconContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                                iconTint = MaterialTheme.colorScheme.onSecondaryContainer,
                                enabled = !state.isLoading,
                                onClick = { onNavigate(AnnouncementScreen) },
                            )
                            MenuCard(
                                modifier = Modifier.weight(1f),
                                icon = Icons.Outlined.Badge,
                                label = "Profil",
                                subtitle = "Kartu anggota",
                                iconContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                                iconTint = MaterialTheme.colorScheme.onSecondaryContainer,
                                enabled = !state.isLoading,
                                onClick = { onNavigate(ProfileScreen) },
                            )
                        }
                    }
                }
                }
            }
        }
    }
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Preview
@Composable
private fun DashboardScreenPrev() {
    MyChevaTheme {
        SharedTransitionLayout {
            AnimatedContent(targetState = Unit, label = "Preview") {
                DashboardScreen(
                    state = DashboardState(
                        name = "Raka",
                        isLoading = false,
                        weeklyEvents = listOf(
                            MeetingUi(
                                id = "1",
                                name = "Workshop Flutter Riverpod",
                                date = "2026-12-01",
                                time = "18:30:00",
                                type = "OFFLINE",
                                place = "Lab Chevalier TULT Lt. 6",
                                description = "",
                            ),
                            MeetingUi(
                                id = "2",
                                name = "Study Group",
                                date = "2026-12-03",
                                time = "19:00:00",
                                type = "ONLINE",
                                place = "Google Meet",
                                description = "",
                            ),
                        ),
                    ),
                    onEvent = {},
                    onNavigate = {},
                    animatedContentScope = this,
                )
            }
        }
    }
}
