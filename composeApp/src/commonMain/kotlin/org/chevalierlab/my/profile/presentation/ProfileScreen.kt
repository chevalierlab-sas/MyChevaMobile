package org.chevalierlab.my.profile.presentation

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import org.chevalierlab.my.core.navigation.DashboardScreen
import org.chevalierlab.my.core.navigation.SplashScreen
import org.chevalierlab.my.core.ui.components.CenteredAppBar
import org.chevalierlab.my.core.ui.layout.NotificationBox
import org.chevalierlab.my.core.ui.theme.MyChevaTheme
import org.chevalierlab.my.profile.presentation.component.PasswordSheet
import org.chevalierlab.my.profile.presentation.component.ProfileButtons
import org.chevalierlab.my.profile.presentation.component.ProfileDetails
import org.chevalierlab.my.profile.presentation.component.ProfileHeaderCard
import org.chevalierlab.my.profile.presentation.component.UsernameSheet
import org.jetbrains.compose.ui.tooling.preview.Preview
import kotlin.time.Duration.Companion.seconds

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    state: ProfileState,
    onEvent: (ProfileEvent) -> Unit,
    onNavigate: (destination: Any) -> Unit,
) {
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()

    LaunchedEffect(key1 = state.token) {
        if (state.token.isNotBlank())
            onEvent(ProfileEvent.OnGetProfile(state.token, state.id))
    }

    LaunchedEffect(key1 = state.isLogoutSuccess) {
        if (state.isLogoutSuccess) {
            delay(1000)
            onNavigate(SplashScreen)
        }
    }

    LaunchedEffect(key1 = state.isChangingPasswordSuccess) {
        if (state.isChangingPasswordSuccess) {
            delay(1.seconds)
            onEvent(ProfileEvent.OnClearState)
        }
    }

    LaunchedEffect(key1 = state.isEditUsernameSuccess) {
        if (state.isEditUsernameSuccess) {
            delay(1.seconds)
            onEvent(ProfileEvent.OnClearState)
            onEvent(ProfileEvent.OnGetProfile(state.token, state.id))
        }
    }

    LaunchedEffect(key1 = state.notificationMessage, key2 = state.isPasswordNotMatch) {
        if (state.notificationMessage.asString().isNotBlank() && !state.isPasswordNotMatch) {
            delay(1.seconds)
            onEvent(ProfileEvent.OnClearState)
        }
    }

    LaunchedEffect(key1 = state.isError) {
        if (state.isError) {
            delay(2.seconds)
            onEvent(ProfileEvent.OnClearMessage)
        }
    }

    NotificationBox(
        message = if (state.isPasswordNotMatch) "" else state.notificationMessage.asComposableString(),
        isLoading = false,
        isErrorNotification = state.isError,
        content = {
            Scaffold(
                topBar = {
                    CenteredAppBar(
                        title = "Profile",
                        onNavigateBack = { onNavigate(DashboardScreen) }
                    )
                }
            ) { paddingValues ->
                Column(
                    modifier = Modifier
                        .padding(top = paddingValues.calculateTopPadding())
                        .fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ProfileHeaderCard(
                        name = state.name,
                        username = state.username,
                        division = state.division,
                        imageUrl = state.imageUrl,
                        isLoading = state.isLoading,
                        modifier = Modifier.padding(
                            start = 16.dp,
                            end = 16.dp,
                            top = 8.dp,
                        ),
                    )
                    LazyColumn(
                        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        contentPadding = PaddingValues(
                            start = 16.dp,
                            end = 16.dp,
                            top = 8.dp,
                            bottom = paddingValues.calculateBottomPadding() + 16.dp,
                        )
                    ) {
                        item {
                            ProfileDetails(
                                isLoading = state.isLoading,
                                email = state.email,
                                nim = state.nim,
                                faculty = state.faculty,
                                major = state.major,
                            )
                        }
                        item {
                            ProfileButtons(
                                enabled = !state.isLoading,
                                onEditUsername = {
                                    onEvent(ProfileEvent.OnUsernameSheetToggle(!state.isEditingUsername))
                                },
                                onEditPassword = {
                                    onEvent(ProfileEvent.OnPasswordSheetToggle(!state.isChangingPassword))
                                },
                                onLogout = {
                                    onEvent(ProfileEvent.OnLogout(state.token))
                                },
                            )
                        }
                    }
                }
                if (state.isEditingUsername) {
                    UsernameSheet(
                        onChange = {
                            onEvent(ProfileEvent.OnUsernameEdit(it))
                        },
                        onDismiss = {
                            onEvent(ProfileEvent.OnUsernameSheetToggle(false))
                        },
                        isLoading = state.isLoadingUsername,
                        isSuccess = state.isEditUsernameSuccess,
                        isError = state.isError
                    )
                }
                if (state.isChangingPassword) {
                    PasswordSheet(
                        onChange = { pass, newPass ->
                            onEvent(
                                ProfileEvent.OnPasswordEdit(
                                    password = newPass,
                                    oldPassword = pass
                                )
                            )
                        },
                        onDismiss = {
                            onEvent(ProfileEvent.OnPasswordSheetToggle(false))
                        },
                        isLoading = state.isLoadingPassword,
                        isSuccess = state.isChangingPasswordSuccess,
                        isError = state.isPasswordNotMatch
                    )
                }
            }
        }
    )
}

@Preview
@Composable
private fun ProfileScreenPrev() {
    MyChevaTheme {
        ProfileScreen(
            state = ProfileState(
                id = "1",
                username = "raka.pratama",
                name = "Raka Pratama",
                email = "raka.pratama@student.telkomuniversity.ac.id",
                nim = "1301220001",
                faculty = "Fakultas Informatika",
                major = "S1 Informatika",
                division = "UI/UX Design",
                isLoading = false,
            ),
            onEvent = {},
            onNavigate = {},
        )
    }
}

@Preview
@Composable
private fun ProfileScreenLoadingPrev() {
    MyChevaTheme {
        ProfileScreen(
            state = ProfileState(isLoading = true),
            onEvent = {},
            onNavigate = {},
        )
    }
}
