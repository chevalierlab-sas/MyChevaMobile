package org.chevalierlab.my.forum.replies.presentation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.filled.Textsms
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import org.chevalierlab.my.core.ui.components.CenteredAppBar
import org.chevalierlab.my.core.ui.components.ChevaPullToRefreshBox
import org.chevalierlab.my.core.ui.components.CustomTextField
import org.chevalierlab.my.core.ui.components.PoppinsText
import org.chevalierlab.my.core.ui.components.TextFieldType
import org.chevalierlab.my.core.ui.layout.NotificationBox
import org.chevalierlab.my.core.ui.theme.MyChevaTheme
import org.chevalierlab.my.forum.core.domain.Forum
import org.chevalierlab.my.forum.main.domain.models.UserDataOnly
import org.chevalierlab.my.forum.main.domain.models.UserOnly
import org.chevalierlab.my.forum.main.presentation.ForumUi
import org.chevalierlab.my.forum.replies.domain.Replies
import org.chevalierlab.my.forum.replies.presentation.component.PostCard
import org.chevalierlab.my.forum.replies.presentation.component.RepliesCard
import org.jetbrains.compose.ui.tooling.preview.Preview

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RepliesScreen(
    state: RepliesState,
    onEvent: (RepliesEvent) -> Unit,
    onNavigateBack: () -> Unit,
    forumId: String
) {
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()

    LaunchedEffect(key1 = state.token) {
        if (state.token.isNotBlank()) {
            onEvent(RepliesEvent.OnLoadData(state.token, forumId))
        }
    }

    LaunchedEffect(key1 = state.isReplyPosted) {
        if (state.isReplyPosted) {
            onEvent(RepliesEvent.OnLoadData(state.token, forumId))
        }
    }

    LaunchedEffect(key1 = state.notificationMessage) {
        if (state.notificationMessage.asString().isNotBlank()) {
            delay(2000)
            onEvent(RepliesEvent.OnClearState)
        }
    }

    NotificationBox(
        message = state.notificationMessage.asComposableString(),
        isLoading = state.isLoading,
        isErrorNotification = state.isError
    ) {
        Scaffold(
            topBar = {
                CenteredAppBar(
                    scrollBehavior = scrollBehavior,
                    title = "Forum",
                    onNavigateBack = { onNavigateBack() },
                )
            },
            content = { paddingValues ->
                ChevaPullToRefreshBox(
                    isRefreshing = state.isRefreshing,
                    onRefresh = { onEvent(RepliesEvent.OnRefresh(forumId)) },
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = paddingValues.calculateTopPadding()),
                ) {
                    LazyColumn(
                        contentPadding = PaddingValues(bottom = paddingValues.calculateBottomPadding() + 16.dp),
                        modifier = Modifier
                            .nestedScroll(scrollBehavior.nestedScrollConnection)
                            .fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item {
                            AnimatedVisibility(
                                visible = state.post != null,
                                enter = fadeIn(),
                                exit = fadeOut()
                            ) {
                                PostCard(forum = ForumUi.fromDomain(state.post!!))
                            }
                        }
                        item {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                CustomTextField(
                                    modifier = Modifier.weight(1f)
                                        .padding(top = 18.dp),
                                    value = state.commentText,
                                    onValueChange = {
                                        onEvent(RepliesEvent.OnRepliesTextChange(it))
                                    },
                                    label = "Berikan komentar anda",
                                    onClearClick = { },
                                    type = TextFieldType.White,
                                    leadingIcon = {
                                        Icon(Icons.Default.Textsms, contentDescription = null)
                                    }
                                )
                                IconButton(
                                    onClick = {
                                        onEvent(
                                            RepliesEvent.OnPostReplies(
                                                state.token,
                                                state.userId,
                                                forumId
                                            )
                                        )
                                    }) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.Send,
                                        contentDescription = "send comment"
                                    )
                                }
                            }
                        }
                        item {
                            PoppinsText(
                                text = "Komentar (${state.totalComment})",
                                modifier = Modifier.padding(horizontal = 16.dp),
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                        items(state.replies) {
                            RepliesCard(
                                comment = RepliesUi.fromDomain(it),
                                modifier = Modifier.padding(8.dp)
                            )
                        }
                    }
                }
            }
        )
    }
}

@Preview
@Composable
private fun RepliesScreenPrev() {
    val author = UserOnly(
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
        RepliesScreen(
            state = RepliesState(
                post = Forum(
                    id = "1",
                    profileUrl = "",
                    user = author,
                    time = "2026-12-04T10:00:00Z",
                    content = "Ada yang sudah mencoba Compose Multiplatform terbaru untuk proyek study group?",
                    comment = "1",
                ),
                totalComment = 1,
                replies = listOf(
                    Replies(
                        id = 1,
                        userId = 2,
                        forumId = 1,
                        content = "Sudah, integrasi Navigation dan Koin-nya terasa jauh lebih rapi.",
                        user = author.copy(id = 2, name = "nadia.putri"),
                        time = "2026-12-04T11:00:00Z",
                    ),
                ),
            ),
            onEvent = {},
            onNavigateBack = {},
            forumId = "1",
        )
    }
}