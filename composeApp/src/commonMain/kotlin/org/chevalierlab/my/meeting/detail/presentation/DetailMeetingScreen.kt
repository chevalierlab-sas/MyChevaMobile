package org.chevalierlab.my.meeting.detail.presentation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.chevalierlab.my.core.ui.components.CenteredAppBar
import org.chevalierlab.my.core.ui.components.ChevaChipVariant
import org.chevalierlab.my.core.ui.components.ChevaPullToRefreshBox
import org.chevalierlab.my.core.ui.components.ChevaStatusChip
import org.chevalierlab.my.core.ui.layout.NotificationBox
import org.chevalierlab.my.core.ui.theme.ChevaSpacing
import org.chevalierlab.my.core.ui.theme.MyChevaTheme
import org.chevalierlab.my.meeting.detail.presentation.component.MeetingInfoCard
import org.chevalierlab.my.meeting.detail.presentation.components.DescriptionSection
import org.chevalierlab.my.meeting.main.presentation.MeetingUi
import org.jetbrains.compose.ui.tooling.preview.Preview

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailMeetingScreen(
    state: DetailMeetingState,
    meetingId: String,
    onEvent: (DetailMeetingEvent) -> Unit,
    onNavigateBack: () -> Unit,
) {
    LaunchedEffect(key1 = meetingId, key2 = state.token) {
        if (meetingId.isNotBlank() && state.token.isNotBlank()) {
            onEvent(DetailMeetingEvent.OnLoadSchedule(state.token, meetingId))
        }
    }

    NotificationBox(
        message = state.notificationMessage.asComposableString(),
        isLoading = state.isLoading,
        isErrorNotification = state.isRequestFailed,
    ) {
        Scaffold(
            topBar = {
                CenteredAppBar(
                    title = "Detail Pertemuan",
                    onNavigateBack = onNavigateBack,
                )
            },
            content = { paddingValues ->
                val padding = PaddingValues(
                    top = 16.dp,
                    bottom = paddingValues.calculateBottomPadding() + 16.dp,
                    end = ChevaSpacing.pageMargin,
                    start = ChevaSpacing.pageMargin,
                )
                ChevaPullToRefreshBox(
                    isRefreshing = state.isRefreshing,
                    onRefresh = { onEvent(DetailMeetingEvent.OnRefresh(meetingId)) },
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = paddingValues.calculateTopPadding()),
                ) {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = padding,
                        verticalArrangement = Arrangement.spacedBy(ChevaSpacing.gutterLg),
                    ) {
                        item {
                            AnimatedVisibility(
                                visible = state.meeting != null,
                                enter = fadeIn(),
                                exit = fadeOut(),
                            ) {
                                val meeting = state.meeting!!
                                val isOnline = meeting.type.equals("online", ignoreCase = true)
                                val chipLabel = when {
                                    isOnline -> "Online"
                                    meeting.type.equals("onsite", ignoreCase = true) -> "Offline"
                                    else -> meeting.type.lowercase().replaceFirstChar { it.uppercase() }
                                }
                                ChevaStatusChip(
                                    label = chipLabel,
                                    variant = if (isOnline) {
                                        ChevaChipVariant.Info
                                    } else {
                                        ChevaChipVariant.Secondary
                                    },
                                )
                            }
                        }
                        item {
                            AnimatedVisibility(
                                visible = state.meeting != null,
                                enter = fadeIn(),
                                exit = fadeOut(),
                            ) {
                                Text(
                                    text = state.meeting?.name ?: "",
                                    style = MaterialTheme.typography.headlineLarge
                                )
                            }
                        }
                        item {
                            AnimatedVisibility(
                                visible = state.meeting != null,
                                enter = fadeIn(),
                                exit = fadeOut(),
                            ) {
                                val meeting = state.meeting!!
                                val isOnline = meeting.type.equals("online", ignoreCase = true)
                                MeetingInfoCard(
                                    date = meeting.date,
                                    time = meeting.time,
                                    place = meeting.place,
                                    isOnline = isOnline,
                                )
                            }
                        }
                        item {
                            AnimatedVisibility(
                                visible = state.meeting != null,
                                enter = fadeIn(),
                                exit = fadeOut(),
                            ) {
                                DescriptionSection(
                                    description = state.meeting!!.description,
                                )
                            }
                        }
                    }
                }
            },
        )
    }
}

@Preview
@Composable
private fun DetailScheduleScreenPrev() {
    MyChevaTheme {
        DetailMeetingScreen(
            state = DetailMeetingState(
                meeting = MeetingUi(
                    id = "1",
                    name = "First Meet Study Group",
                    date = "2026-12-01",
                    time = "18:30 – 20:30 WIB",
                    type = "onsite",
                    place = "Lab Chevalier, Gedung TULT Lt. 6\nRuang 06.12",
                    description = "Pengenalan kurikulum study group, pembagian kelompok, dan persiapan proyek semester ini.",
                ),
            ),
            meetingId = "1",
            onEvent = {},
            onNavigateBack = {},
        )
    }
}

@Preview
@Composable
private fun DetailScheduleOnlineScreenPrev() {
    MyChevaTheme {
        DetailMeetingScreen(
            state = DetailMeetingState(
                meeting = MeetingUi(
                    id = "2",
                    name = "Weekly Sync & Code Review",
                    date = "2026-12-22",
                    time = "20:00",
                    type = "online",
                    place = "https://meet.google.com/abc-defg-hij",
                    description = "Diskusi progres tugas mingguan dan sesi tanya jawab bersama mentor.",
                ),
            ),
            meetingId = "2",
            onEvent = {},
            onNavigateBack = {},
        )
    }
}
