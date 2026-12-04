package org.chevalierlab.my.forum.main.presentation

import androidx.compose.animation.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import mychevamobile.composeapp.generated.resources.Res
import mychevamobile.composeapp.generated.resources.not_found
import org.chevalierlab.my.core.navigation.RepliesScreen
import org.chevalierlab.my.core.navigation.PostScreen
import org.chevalierlab.my.core.ui.components.CardSkeleton
import org.chevalierlab.my.core.ui.components.CenteredAppBar
import org.chevalierlab.my.core.ui.components.ChevaPullToRefreshBox
import org.chevalierlab.my.core.ui.components.CustomTextField
import org.chevalierlab.my.core.ui.components.TextFieldType
import org.chevalierlab.my.core.ui.layout.NotificationBox
import org.chevalierlab.my.core.ui.theme.MyChevaTheme
import org.chevalierlab.my.core.ui.theme.PoppinsFamily
import org.chevalierlab.my.core.ui.theme.Primary50
import org.chevalierlab.my.core.ui.theme.Primary500
import org.chevalierlab.my.forum.core.domain.Forum
import org.chevalierlab.my.forum.main.domain.models.UserDataOnly
import org.chevalierlab.my.forum.main.domain.models.UserOnly
import org.chevalierlab.my.forum.main.presentation.component.ForumPostCard
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.ui.tooling.preview.Preview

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
            delay(300)
            onEvent(ForumEvent.OnLoadForums(state.token))
        }
    }

    LaunchedEffect(key1 = state.notificationMessage) {
        if (state.notificationMessage.asString().isNotBlank()) {
            delay(2000)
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
                FloatingActionButton(
                    onClick = { onNavigate(PostScreen("")) },
                    containerColor = Primary500,
                    contentColor = Primary50,
                    shape = CircleShape
                ) {
                    Icon(imageVector = Icons.Rounded.Add, contentDescription = "add post")
                }
            },
            content = { paddingValues ->
                val padding = PaddingValues(
                    top = 8.dp,
                    bottom = paddingValues.calculateBottomPadding() +
                        (FloatingActionButtonDefaults.LargeIconSize.value * 3).toInt().dp
                )
                ChevaPullToRefreshBox(
                    isRefreshing = state.isRefreshing,
                    onRefresh = { onEvent(ForumEvent.OnRefresh) },
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = paddingValues.calculateTopPadding()),
                ) {
                    LazyColumn(
                        contentPadding = padding,
                        modifier = Modifier
                            .nestedScroll(scrollBehavior.nestedScrollConnection)
                            .fillMaxSize()
                    ) {
                    item {
                        CustomTextField(
                            value = state.searchText,
                            onValueChange = { onEvent(ForumEvent.OnSearchTextChange(it)) },
                            onClearClick = { onEvent(ForumEvent.OnClearFilter) },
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
                        AnimatedVisibility(!state.isLoading && state.forums.isEmpty()) {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Image(
                                    modifier = Modifier.size(256.dp),
                                    painter = painterResource(Res.drawable.not_found),
                                    contentDescription = "Konten tidak ditemukan."
                                )
                            }
                        }
                    }
                    item {
                        (1..5).forEach { _ ->
                            AnimatedVisibility(
                                visible = state.isLoading && state.forums.isEmpty(),
                                enter = expandVertically(),
                                exit = shrinkVertically()
                            ) {
                                CardSkeleton(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }
                    items(state.forums) { post ->
                        if (state.forums.first() != post) {
                            HorizontalDivider(modifier = Modifier.fillMaxWidth())
                        }
                        ForumPostCard(
                            forum = ForumUi.fromDomain(post),
                            modifier = Modifier.padding(bottom = 16.dp),
                            onNavigate = {
                                onNavigate(RepliesScreen(forumId = it))
                            }
                        )
                    }
                }
                }
            }
        )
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
