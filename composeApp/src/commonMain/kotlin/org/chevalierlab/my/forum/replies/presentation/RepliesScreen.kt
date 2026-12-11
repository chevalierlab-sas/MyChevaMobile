package org.chevalierlab.my.forum.replies.presentation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.style.TextAlign
import kotlinx.coroutines.delay
import org.chevalierlab.my.core.ui.components.CenteredAppBar
import org.chevalierlab.my.core.ui.components.ChevaPullToRefreshBox
import org.chevalierlab.my.core.ui.layout.NotificationBox
import org.chevalierlab.my.core.ui.theme.ChevaSpacing
import org.chevalierlab.my.core.ui.theme.MyChevaTheme
import org.chevalierlab.my.forum.core.domain.Forum
import org.chevalierlab.my.forum.main.domain.models.UserDataOnly
import org.chevalierlab.my.forum.main.domain.models.UserOnly
import org.chevalierlab.my.forum.main.presentation.ForumUi
import org.chevalierlab.my.forum.replies.domain.Replies
import org.chevalierlab.my.forum.replies.presentation.component.PostCard
import org.chevalierlab.my.forum.replies.presentation.component.RepliesCard
import org.chevalierlab.my.forum.replies.presentation.component.ReplyInputBar
import org.jetbrains.compose.ui.tooling.preview.Preview
import kotlin.time.Duration.Companion.seconds

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RepliesScreen(
    state: RepliesState,
    onEvent: (RepliesEvent) -> Unit,
    onNavigateBack: () -> Unit,
    forumId: String,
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
            delay(2.seconds)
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
            bottomBar = {
                ReplyInputBar(
                    value = state.commentText,
                    onValueChange = { onEvent(RepliesEvent.OnRepliesTextChange(it)) },
                    onSendClick = {
                        onEvent(
                            RepliesEvent.OnPostReplies(
                                state.token,
                                state.userId,
                                forumId,
                            )
                        )
                    },
                    enabled = !state.isLoading,
                )
            },
            content = { paddingValues ->
                ChevaPullToRefreshBox(
                    isRefreshing = state.isRefreshing,
                    onRefresh = { onEvent(RepliesEvent.OnRefresh(forumId)) },
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                ) {
                    LazyColumn(
                        contentPadding = PaddingValues(
                            top = ChevaSpacing.gutterLg,
                            bottom = ChevaSpacing.gutterXl,
                        ),
                        modifier = Modifier
                            .nestedScroll(scrollBehavior.nestedScrollConnection)
                            .fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(ChevaSpacing.gutterMd),
                    ) {
                        item(key = "post_detail") {
                            AnimatedVisibility(
                                visible = state.post != null,
                                enter = fadeIn(),
                                exit = fadeOut(),
                            ) {
                                state.post?.let { post ->
                                    PostCard(forum = ForumUi.fromDomain(post))
                                }
                            }
                        }

                        item(key = "replies_header") {
                            Text(
                                text = "Balasan (${state.totalComment})",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(
                                        start = ChevaSpacing.pageMargin,
                                        end = ChevaSpacing.pageMargin,
                                        top = ChevaSpacing.gutterXs,
                                    ),
                            )
                        }

                        if (!state.isLoading && state.replies.isEmpty() && state.post != null) {
                            item(key = "replies_empty") {
                                Text(
                                    text = "Belum ada balasan. Jadilah yang pertama membalas diskusi ini.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(
                                            horizontal = ChevaSpacing.pageMargin,
                                            vertical = ChevaSpacing.gutterXl,
                                        ),
                                )
                            }
                        } else {
                            items(
                                items = state.replies,
                                key = { it.id },
                            ) { reply ->
                                RepliesCard(
                                    comment = RepliesUi.fromDomain(reply),
                                    modifier = Modifier.padding(horizontal = ChevaSpacing.pageMargin),
                                )
                            }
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
    val nadia = UserOnly(
        id = 1,
        name = "nadia.putri",
        profileUrl = "",
        data = UserDataOnly(
            fullName = "Nadia Putri",
            nim = "1301223045",
            email = "nadia.putri@student.telkomuniversity.ac.id",
            major = "S1 Desain Komunikasi Visual",
            faculty = "Industri Kreatif",
            division = 2,
            divisionName = "UI/UX Design",
        ),
    )
    val raka = nadia.copy(
        id = 2,
        name = "raka.pratama",
        data = nadia.data.copy(fullName = "Raka Pratama", divisionName = "Mobile Development"),
    )
    val dimas = nadia.copy(
        id = 3,
        name = "dimas.saputra",
        data = nadia.data.copy(fullName = "Dimas Saputra", divisionName = "UI/UX Design"),
    )
    MyChevaTheme {
        RepliesScreen(
            state = RepliesState(
                post = Forum(
                    id = "1",
                    profileUrl = "",
                    user = nadia,
                    time = "12 mnt lalu",
                    content = "Ada rekomendasi plugin Figma untuk mengecek kontras warna WCAG AA langsung di komponen varian? Supaya tim kita konsisten sebelum handoff ke developer.",
                    comment = "2",
                ),
                totalComment = 2,
                replies = listOf(
                    Replies(
                        id = 1,
                        userId = 2,
                        forumId = 1,
                        content = "Coba pakai plugin Stark atau Contrast, Nadia! Keduanya ringan dan bisa cek teks di atas warna token langsung.",
                        user = raka,
                        time = "8 mnt lalu",
                    ),
                    Replies(
                        id = 2,
                        userId = 3,
                        forumId = 1,
                        content = "Setuju dengan Raka! Kalau butuh cek cepat antar variabel Figma, plugin Color Contrast Checker juga oke.",
                        user = dimas,
                        time = "3 mnt lalu",
                    ),
                ),
            ),
            onEvent = {},
            onNavigateBack = {},
            forumId = "1",
        )
    }
}
