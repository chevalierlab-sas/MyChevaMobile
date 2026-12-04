package org.chevalierlab.my.forum.add.presentation

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.font.FontWeight.Companion.Bold
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import org.chevalierlab.my.core.ui.components.LargeTopBar
import org.chevalierlab.my.core.ui.components.PlainTextField
import org.chevalierlab.my.core.ui.components.PoppinsText
import org.chevalierlab.my.core.ui.layout.NotificationBox
import org.chevalierlab.my.core.ui.theme.MyChevaTheme
import org.chevalierlab.my.core.ui.theme.Neutral300
import org.chevalierlab.my.core.ui.theme.Neutral50
import org.chevalierlab.my.core.ui.theme.Neutral700
import org.chevalierlab.my.core.ui.theme.Primary500
import org.jetbrains.compose.ui.tooling.preview.Preview

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddPostScreen(
    state: AddPostForumState,
    onEvent: (AddPostForumEvent) -> Unit,
    onNavigateBack: () -> Unit,
) {
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(true) {
        focusRequester.requestFocus()
    }

    LaunchedEffect(key1 = state.notificationMessage) {
        if (state.notificationMessage.asString().isNotBlank()) {
            delay(2000)
            onEvent(AddPostForumEvent.OnClearState)
        }
    }

    LaunchedEffect(key1 = state.isRequestSuccess) {
        if (state.isRequestSuccess) {
            delay(2000)
            onNavigateBack()
        }
    }

    NotificationBox(
        message = state.notificationMessage.asComposableString(),
        isLoading = state.isLoading,
        isErrorNotification = state.isRequestError
    ) {
        Scaffold(
            topBar = {
                LargeTopBar(
                    title = "Buat Postingan",
                    navigationIcon = Icons.AutoMirrored.Rounded.ArrowBack,
                    navigationAction = { onNavigateBack() }
                )
            },
            content = { paddingValues ->
                val padding = PaddingValues(
                    top = paddingValues.calculateTopPadding() + 16.dp,
                    start = 16.dp,
                    end = 16.dp
                )
                LazyColumn(
                    contentPadding = padding
                ) {
                    item {
                        PlainTextField(
                            modifier = Modifier
                                .fillMaxWidth()
                                .focusRequester(focusRequester),
                            value = state.postText,
                            placeholder = "Apa yang ingin ditanyakan?",
                            onValueChange = {
                                onEvent(AddPostForumEvent.OnPostTextChanged(it))
                            }
                        )
                    }
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Button(
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Primary500,
                                    disabledContainerColor = Neutral300,
                                    disabledContentColor = Neutral700
                                ),
                                modifier = Modifier
                                    .weight(1f),
                                onClick = { },
                                content = {
                                    PoppinsText(
                                        text = "Unggah gambar",
                                        fontWeight = Bold,
                                        color = Neutral50
                                    )
                                },
                                shape = RoundedCornerShape(8.dp),
                                enabled = false
                            )
                            Spacer(modifier = Modifier.width(16.dp))
                            Button(
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Primary500
                                ),
                                modifier = Modifier
                                    .weight(1f),
                                onClick = {
                                    onEvent(
                                        AddPostForumEvent.OnPost(
                                            state.token,
                                            state.userId,
                                            state.postText
                                        )
                                    )
                                },
                                content = {
                                    PoppinsText(
                                        text = "Kirim",
                                        fontWeight = Bold,
                                        color = Neutral50
                                    )
                                },
                                shape = RoundedCornerShape(8.dp),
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
private fun AddPostScreenPrev() {
    MyChevaTheme {
        AddPostScreen(
            state = AddPostForumState(postText = "Bagaimana cara setup Ktor client di KMP?"),
            onEvent = {},
            onNavigateBack = {},
        )
    }
}
