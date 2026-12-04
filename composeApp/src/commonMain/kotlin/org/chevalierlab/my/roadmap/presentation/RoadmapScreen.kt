package org.chevalierlab.my.roadmap.presentation

import androidx.compose.animation.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.dp
import com.mycheva.app.roadmap.presentation.RoadMapEvent
import kotlinx.coroutines.delay
import mychevamobile.composeapp.generated.resources.Res
import mychevamobile.composeapp.generated.resources.not_found
import org.chevalierlab.my.core.ui.components.CardSkeleton
import org.chevalierlab.my.core.ui.components.CenteredAppBar
import org.chevalierlab.my.core.ui.components.ChevaPullToRefreshBox
import org.chevalierlab.my.core.ui.layout.NotificationBox
import org.chevalierlab.my.core.ui.theme.MyChevaTheme
import org.chevalierlab.my.roadmap.presentation.component.RoadMapCard
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.ui.tooling.preview.Preview

@OptIn(ExperimentalSharedTransitionApi::class, ExperimentalMaterial3Api::class)
@Composable
fun SharedTransitionScope.RoadMapScreen(
    state: RoadMapState,
    onEvent: (RoadMapEvent) -> Unit,
    animationVisibility: AnimatedVisibilityScope,
    onNavigateBack: () -> Unit,
    divisionId: String,
) {
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()

    LaunchedEffect(key1 = state.token, key2 = divisionId) {
        if (state.token.isNotBlank() && divisionId.isNotBlank())
            onEvent(RoadMapEvent.OnLoadData(token = state.token, divisionId = divisionId))
    }

    LaunchedEffect(key1 = state.notificationMessage) {
        if (state.notificationMessage.asString().isNotBlank()) {
            delay(2000)
            onEvent(RoadMapEvent.OnClearState)
        }
    }

    NotificationBox(
        message = state.notificationMessage.asComposableString(),
        isLoading = false,
        isErrorNotification = state.isRequestFailed
    ) {
        Scaffold(
            modifier = Modifier
                .sharedBounds(
                    sharedContentState = rememberSharedContentState(key = "roadmap"),
                    animatedVisibilityScope = animationVisibility
                ),
            topBar = {
                CenteredAppBar(
                    title = "Roadmap",
                    scrollBehavior = scrollBehavior,
                    onNavigateBack = onNavigateBack
                )
            },
            content = { paddingValues ->
                ChevaPullToRefreshBox(
                    isRefreshing = state.isRefreshing,
                    onRefresh = { onEvent(RoadMapEvent.OnRefresh(divisionId)) },
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = paddingValues.calculateTopPadding()),
                ) {
                    LazyColumn(
                        contentPadding = PaddingValues(
                            top = 16.dp,
                            bottom = paddingValues.calculateBottomPadding() + 16.dp,
                            start = 16.dp,
                            end = 16.dp
                        ),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .fillMaxSize()
                            .nestedScroll(scrollBehavior.nestedScrollConnection)
                    ) {
                    item {
                        AnimatedVisibility(!state.isLoading && state.roadMaps.isEmpty()) {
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
                    item {
                        (1..5).forEach { _ ->
                            AnimatedVisibility(
                                visible = state.isLoading && state.roadMaps.isEmpty(),
                                enter = expandVertically(),
                                exit = shrinkVertically()
                            ) {
                                CardSkeleton(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 16.dp)
                                )
                            }
                        }
                    }
                    items(state.roadMaps) { roadmap ->
                        RoadMapCard(
                            roadmap = roadmap,
                            modifier = Modifier
                                .padding(bottom = 16.dp)
                                .fillMaxWidth(),
                        )
                        if (state.roadMaps.last() != roadmap) {
                            Icon(
                                imageVector = Icons.Rounded.ArrowDownward,
                                contentDescription = "next",
                                modifier = Modifier.size(32.dp)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                        } else {
                            Spacer(modifier = Modifier.height(16.dp))
                        }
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
private fun RoadMapScreenPrev() {
    MyChevaTheme {
        SharedTransitionLayout {
            AnimatedContent(targetState = Unit, label = "RoadMapPreview") {
                RoadMapScreen(
                    state = RoadMapState(
                        isLoading = false,
                        roadMaps = listOf(
                            RoadMapUi(
                                divisionId = 1,
                                title = "Fundamental Kotlin & OOP",
                                desc = "Memahami sintaks dasar Kotlin, null safety, dan prinsip OOP.",
                            ),
                            RoadMapUi(
                                divisionId = 1,
                                title = "Jetpack Compose UI",
                                desc = "Membangun antarmuka deklaratif dengan Material 3.",
                            ),
                        ),
                    ),
                    onEvent = {},
                    animationVisibility = this,
                    onNavigateBack = {},
                    divisionId = "1",
                )
            }
        }
    }
}
