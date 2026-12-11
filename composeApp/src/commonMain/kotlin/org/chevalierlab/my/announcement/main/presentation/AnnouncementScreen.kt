package org.chevalierlab.my.announcement.main.presentation

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import mychevamobile.composeapp.generated.resources.Res
import mychevamobile.composeapp.generated.resources.not_found
import org.chevalierlab.my.announcement.main.presentation.component.AnnouncementCard
import org.chevalierlab.my.core.navigation.BookmarkScreen
import org.chevalierlab.my.core.ui.components.CardSkeleton
import org.chevalierlab.my.core.ui.components.CenteredAppBar
import org.chevalierlab.my.core.ui.components.ChevaPullToRefreshBox
import org.chevalierlab.my.core.ui.components.CustomTextField
import org.chevalierlab.my.core.ui.components.TextFieldType
import org.chevalierlab.my.core.ui.layout.NotificationBox
import org.chevalierlab.my.core.ui.theme.ChevaMotion
import org.chevalierlab.my.core.ui.theme.ChevaShapes
import org.chevalierlab.my.core.ui.theme.ChevaSpacing
import org.chevalierlab.my.core.ui.theme.MyChevaTheme
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.ui.tooling.preview.Preview
import kotlin.time.Duration.Companion.seconds

@OptIn(ExperimentalMaterial3Api::class, ExperimentalSharedTransitionApi::class)
@Composable
fun SharedTransitionScope.AnnouncementScreen(
    state: AnnouncementState,
    onEvent: (AnnouncementEvent) -> Unit,
    onNavigate: (destination: Any?) -> Unit,
    animatedContentScope: AnimatedContentScope
) {
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()
    val displayedAnnouncements = state.filteredAnnouncements

    LaunchedEffect(key1 = state.token) {
        if (state.token.isNotBlank()) {
            delay(0.3.seconds)
            onEvent(AnnouncementEvent.OnLoadAnnouncements(state.token))
        }
    }

    LaunchedEffect(key1 = state.notificationMessage) {
        if (state.notificationMessage.asString().isNotBlank()) {
            delay(2.seconds)
            onEvent(AnnouncementEvent.OnClearState)
        }
    }


    NotificationBox(
        message = state.notificationMessage.asComposableString(),
        isLoading = false,
        isErrorNotification = state.isRequestError
    ) {
        Scaffold(
            modifier = Modifier
                .sharedBounds(
                    sharedContentState = rememberSharedContentState(key = "announcement"),
                    animatedVisibilityScope = animatedContentScope
                ),
            topBar = {
                CenteredAppBar(
                    title = "Announcements",
                    onNavigateBack = { onNavigate(null) },
                    scrollBehavior = scrollBehavior
                )
            },
            content = { paddingValues ->
                ChevaPullToRefreshBox(
                    isRefreshing = state.isRefreshing,
                    onRefresh = { onEvent(AnnouncementEvent.OnRefresh) },
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = paddingValues.calculateTopPadding()),
                ) {
                    LazyColumn(
                        contentPadding = PaddingValues(
                            top = 8.dp,
                            bottom = paddingValues.calculateBottomPadding() + 16.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxSize()
                            .nestedScroll(scrollBehavior.nestedScrollConnection)
                    ) {
                        item {
                            CustomTextField(
                                value = "",
                                onValueChange = { },
                                onClearClick = { },
                                type = TextFieldType.White,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp),
                                label = "Cari..",
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Rounded.Search,
                                        contentDescription = "cari"
                                    )
                                }
                            )
                        }
                        item {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(ChevaSpacing.gutterSm),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                AnnouncementFilter.entries.forEach { filter ->
                                    AnnouncementFilterChip(
                                        label = filter.label,
                                        selected = state.selectedFilter == filter,
                                        onClick = {
                                            onEvent(AnnouncementEvent.OnFilterSelected(filter))
                                        },
                                    )
                                }
                            }
                        }
                        item {
                            AnimatedVisibility(!state.isLoading && displayedAnnouncements.isEmpty()) {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Image(
                                        modifier = Modifier.size(256.dp),
                                        painter = painterResource(resource = Res.drawable.not_found),
                                        contentDescription = "Konten tidak ditemukan."
                                    )
                                }
                            }
                        }
                        items(displayedAnnouncements, key = { it.id }) { announcement ->
                            AnnouncementCard(
                                announcement = announcement,
                                onAddBookMark = {
                                    onEvent(
                                        AnnouncementEvent.OnAddBookmark(
                                            announcement.toDomain()
                                        )
                                    )
                                },
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }
                        item {
                            (1..5).forEach { _ ->
                                AnimatedVisibility(
                                    visible = state.isLoading && state.announcements.isEmpty(),
                                    enter = expandVertically(),
                                    exit = shrinkVertically()
                                ) {
                                    CardSkeleton(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(start = 16.dp, end = 16.dp, bottom = 16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        )
    }
}

@Composable
private fun AnnouncementFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val containerColor by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow
        },
        animationSpec = ChevaMotion.stateChangeSpec(),
        label = "AnnouncementFilterChipContainer",
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.onPrimary
        } else {
            MaterialTheme.colorScheme.onSurface
        },
        animationSpec = ChevaMotion.stateChangeSpec(),
        label = "AnnouncementFilterChipContent",
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.outlineVariant
        },
        animationSpec = ChevaMotion.stateChangeSpec(),
        label = "AnnouncementFilterChipBorder",
    )

    Surface(
        onClick = onClick,
        shape = ChevaShapes.Full,
        color = containerColor,
        contentColor = contentColor,
        border = BorderStroke(1.dp, borderColor),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .heightIn(min = 36.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(
                horizontal = ChevaSpacing.pageMargin,
                vertical = ChevaSpacing.gutterSm,
            ),
        )
    }
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Preview
@Composable
private fun AnnouncementScreenPrev() {
    MyChevaTheme {
        SharedTransitionLayout {
            AnimatedContent(targetState = Unit, label = "AnnouncementPreview") {
                AnnouncementScreen(
                    state = AnnouncementState(
                        isLoading = false,
                        announcements = listOf(
                            AnnouncementUi(
                                id = "1",
                                profileUrl = "",
                                username = "chevalierlab",
                                time = "2026-12-04T10:00:00Z",
                                title = "Jadwal Study Group Minggu Ini",
                                content = "Jangan lupa hadir di pertemuan minggu ini di Lab Chevalier TULT Lt. 6.",
                                isBookmarked = true,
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