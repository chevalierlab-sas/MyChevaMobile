package org.chevalierlab.my.forum.main.presentation

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedContentScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import mychevamobile.composeapp.generated.resources.Res
import mychevamobile.composeapp.generated.resources.not_found
import org.chevalierlab.my.core.navigation.PostScreen
import org.chevalierlab.my.core.navigation.RepliesScreen
import org.chevalierlab.my.core.ui.components.CardSkeleton
import org.chevalierlab.my.core.ui.components.CenteredAppBar
import org.chevalierlab.my.core.ui.components.ChevaPullToRefreshBox
import org.chevalierlab.my.core.ui.components.ChevaSecondaryButton
import org.chevalierlab.my.core.ui.components.CustomTextField
import org.chevalierlab.my.core.ui.components.TextFieldType
import org.chevalierlab.my.core.ui.layout.NotificationBox
import org.chevalierlab.my.core.ui.theme.ChevaShapes
import org.chevalierlab.my.core.ui.theme.ChevaSpacing
import org.chevalierlab.my.core.ui.theme.MyChevaTheme
import org.chevalierlab.my.core.ui.theme.Primary50
import org.chevalierlab.my.core.ui.theme.Primary500
import org.chevalierlab.my.forum.core.domain.Forum
import org.chevalierlab.my.forum.main.domain.models.UserDataOnly
import org.chevalierlab.my.forum.main.domain.models.UserOnly
import org.chevalierlab.my.forum.main.presentation.component.ForumPostCard
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.ui.tooling.preview.Preview
import kotlin.time.Duration.Companion.seconds

@OptIn(ExperimentalMaterial3Api::class, ExperimentalSharedTransitionApi::class)
@Composable
fun SharedTransitionScope.ForumScreen(
    state: ForumState,
    onEvent: (ForumEvent) -> Unit,
    onNavigate: (destination: Any?) -> Unit,
    animatedContentScope: AnimatedContentScope,
) {
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()

    LaunchedEffect(key1 = state.token) {
        if (state.token.isNotBlank()) {
            delay(0.3.seconds)
            onEvent(ForumEvent.OnLoadForums(state.token))
        }
    }

    LaunchedEffect(key1 = state.notificationMessage) {
        if (state.notificationMessage.asString().isNotBlank()) {
            delay(2.seconds)
            onEvent(ForumEvent.OnClearNotification)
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
                    sharedContentState = rememberSharedContentState(key = "forum"),
                    animatedVisibilityScope = animatedContentScope
                ),
            topBar = {
                CenteredAppBar(
                    scrollBehavior = scrollBehavior,
                    title = "Forum",
                    onNavigateBack = { onNavigate(null) },
                )
            },
            floatingActionButton = {
                ExtendedFloatingActionButton(
                    onClick = { onNavigate(PostScreen("")) },
                    containerColor = Primary500,
                    contentColor = Primary50,
                    shape = CircleShape,
                ) {
                    Icon(imageVector = Icons.Rounded.EditNote, contentDescription = "Buat Postingan")
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = "Buat Postingan")
                }
            },
            content = { paddingValues ->
                val fabClearance = paddingValues.calculateBottomPadding() +
                    (FloatingActionButtonDefaults.LargeIconSize.value * 3).toInt().dp

                ChevaPullToRefreshBox(
                    isRefreshing = state.isRefreshing,
                    onRefresh = { onEvent(ForumEvent.OnRefresh) },
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = paddingValues.calculateTopPadding()),
                ) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        CustomTextField(
                            value = state.searchText,
                            onValueChange = { onEvent(ForumEvent.OnSearchTextChange(it)) },
                            onClearClick = { onEvent(ForumEvent.OnClearFilter) },
                            type = TextFieldType.White,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 8.dp),
                            label = "Cari..",
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Search,
                                    contentDescription = "cari"
                                )
                            }
                        )

                        AnimatedContent(
                            targetState = !state.isLoading && state.forums.isEmpty(),
                            transitionSpec = { fadeIn().togetherWith(fadeOut()) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            label = "ForumContentState",
                        ) { isEmpty ->
                            if (isEmpty) {
                                ForumEmptyState(
                                    isSearching = state.searchText.isNotBlank(),
                                    onActionClick = {
                                        if (state.searchText.isNotBlank()) {
                                            onEvent(ForumEvent.OnClearFilter)
                                        } else {
                                            onEvent(ForumEvent.OnRefresh)
                                        }
                                    },
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .verticalScroll(rememberScrollState())
                                        .padding(bottom = fabClearance),
                                )
                            } else {
                                LazyColumn(
                                    contentPadding = PaddingValues(
                                        top = 8.dp,
                                        bottom = fabClearance,
                                    ),
                                    verticalArrangement = Arrangement.spacedBy(16.dp),
                                    modifier = Modifier
                                        .nestedScroll(scrollBehavior.nestedScrollConnection)
                                        .fillMaxSize(),
                                ) {
                                    if (state.isLoading && state.forums.isEmpty()) {
                                        items(4) {
                                            CardSkeleton(
                                                shape = ChevaShapes.Lg,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 16.dp)
                                                    .height(148.dp),
                                            )
                                        }
                                    } else {
                                        items(
                                            items = state.forums,
                                            key = { it.id },
                                        ) { post ->
                                            ForumPostCard(
                                                forum = ForumUi.fromDomain(post),
                                                modifier = Modifier.padding(horizontal = 16.dp),
                                                onNavigate = {
                                                    onNavigate(RepliesScreen(forumId = it))
                                                }
                                            )
                                        }
                                    }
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
private fun ForumEmptyState(
    isSearching: Boolean,
    onActionClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = ChevaSpacing.pageMargin),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(ChevaSpacing.gutterSm),
        ) {
            Image(
                modifier = Modifier.size(200.dp),
                painter = painterResource(Res.drawable.not_found),
                contentDescription = "Konten tidak ditemukan.",
            )
            Text(
                text = if (isSearching) {
                    "Postingan tidak ditemukan"
                } else {
                    "Belum ada diskusi di forum"
                },
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
            )
            Text(
                text = if (isSearching) {
                    "Coba kata kunci lain atau hapus pencarian untuk melihat semua diskusi."
                } else {
                    "Mulai percakapan baru atau tarik ke bawah untuk memuat ulang."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(ChevaSpacing.gutterXs))
            ChevaSecondaryButton(
                text = if (isSearching) "Hapus pencarian" else "Muat ulang",
                onClick = onActionClick,
            )
        }
    }
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Preview
@Composable
private fun ForumScreenPrev() {
    val sampleUser = UserOnly(
        id = 1,
        name = "raka.pratama",
        profileUrl = "",
        data = UserDataOnly(
            fullName = "Raka Pratama",
            nim = "1301223045",
            email = "raka.pratama@student.telkomuniversity.ac.id",
            major = "S1 Teknik Informatika",
            faculty = "Informatika",
            division = 1,
            divisionName = "Mobile Development",
        ),
    )
    MyChevaTheme {
        SharedTransitionLayout {
            AnimatedContent(targetState = Unit, label = "ForumPreview") {
                ForumScreen(
                    state = ForumState(
                        isLoading = false,
                        forums = listOf(
                            Forum(
                                id = "1",
                                profileUrl = "",
                                user = sampleUser,
                                time = "2026-12-04T10:00:00Z",
                                content = "Ada yang sudah mencoba Compose Multiplatform terbaru untuk proyek study group?",
                                comment = "3",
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

@OptIn(ExperimentalSharedTransitionApi::class)
@Preview
@Composable
private fun ForumScreenLoadingPrev() {
    MyChevaTheme {
        SharedTransitionLayout {
            AnimatedContent(targetState = Unit, label = "ForumLoadingPreview") {
                ForumScreen(
                    state = ForumState(
                        isLoading = true,
                        forums = emptyList(),
                    ),
                    onEvent = {},
                    onNavigate = {},
                    animatedContentScope = this,
                )
            }
        }
    }
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Preview
@Composable
private fun ForumScreenEmptyPrev() {
    MyChevaTheme {
        SharedTransitionLayout {
            AnimatedContent(targetState = Unit, label = "ForumEmptyPreview") {
                ForumScreen(
                    state = ForumState(
                        isLoading = false,
                        forums = emptyList(),
                    ),
                    onEvent = {},
                    onNavigate = {},
                    animatedContentScope = this,
                )
            }
        }
    }
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Preview
@Composable
private fun ForumScreenEmptySearchPrev() {
    MyChevaTheme {
        SharedTransitionLayout {
            AnimatedContent(targetState = Unit, label = "ForumEmptySearchPreview") {
                ForumScreen(
                    state = ForumState(
                        isLoading = false,
                        forums = emptyList(),
                        searchText = "figma",
                    ),
                    onEvent = {},
                    onNavigate = {},
                    animatedContentScope = this,
                )
            }
        }
    }
}
