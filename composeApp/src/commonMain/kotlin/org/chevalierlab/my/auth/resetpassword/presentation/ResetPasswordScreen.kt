package org.chevalierlab.my.auth.resetpassword.presentation

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material3.Icon
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontWeight.Companion.Bold
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import mychevamobile.composeapp.generated.resources.Res
import mychevamobile.composeapp.generated.resources.chv
import org.chevalierlab.my.core.ui.components.CustomTextField
import org.chevalierlab.my.core.ui.components.PoppinsText
import org.chevalierlab.my.core.ui.components.PrimaryButton
import org.chevalierlab.my.core.ui.layout.NotificationBox
import org.chevalierlab.my.core.ui.theme.ChevaOrange
import org.chevalierlab.my.core.ui.theme.MyChevaTheme
import org.chevalierlab.my.core.ui.theme.NeutralWhite
import org.chevalierlab.my.core.ui.theme.Primary950
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.ui.tooling.preview.Preview
import kotlin.time.Duration.Companion.seconds


@Composable
fun ResetPasswordScreen(
    state: ResetPasswordState,
    onEvent: (ResetPasswordEvent) -> Unit,
    onNavigateBack: () -> Unit,
) {

    LaunchedEffect(key1 = state.notificationMessage) {
        if (state.notificationMessage.asString().isNotBlank()) {
            delay(2.seconds)
            onEvent(ResetPasswordEvent.ClearState)
        }
    }

    LaunchedEffect(key1 = state.isRequestSuccess) {
        if (state.isRequestSuccess) {
            delay(2.seconds)
            onNavigateBack()
        }
    }


    NotificationBox(
        message = state.notificationMessage.asComposableString(),
        isLoading = state.isLoading,
        isErrorNotification = state.isRequestFailed
    ) {
        Column(
            verticalArrangement = Arrangement.Top,
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .background(ChevaOrange)
        ) {
            Image(
                modifier = Modifier
                    .size(256.dp)
                    .weight(1f),
                painter = painterResource(resource = Res.drawable.chv),
                contentDescription = "logo cheva"
            )
            Column(
                modifier = Modifier
                    .clip(RoundedCornerShape(
                        topEnd = 16.dp,
                        topStart = 16.dp
                    ))
                    .background(NeutralWhite)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    PoppinsText(
                        text = "Reset Password",
                        fontSize = 24.sp,
                        modifier = Modifier.fillMaxWidth(),
                        fontWeight = Bold
                    )
                    PoppinsText(
                        text = "Gunakan email anda untuk reset password",
                        fontSize = 16.sp,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                CustomTextField(
                    label = "Masukkan email anda",
                    value = state.emailText,
                    onValueChange = { onEvent(ResetPasswordEvent.OnEmailTextChange(it)) },
                    onClearClick = { onEvent(ResetPasswordEvent.OnEmailTextChange("")) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    leadingIcon = {
                        Icon(imageVector = Icons.Default.Email, contentDescription = "email")
                    }
                )
                PrimaryButton(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    onClick = {
                        onEvent(ResetPasswordEvent.OnResetPassword(state.token, state.emailText))
                    },
                    text = "Reset Password",
                )
                Spacer(modifier = Modifier.height(16.dp))
                TextButton(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    onClick = onNavigateBack,
                    content = {
                        PoppinsText(
                            text = "Kembali ke halaman login",
                            fontWeight = FontWeight.Normal,
                            textAlign = TextAlign.Center,
                            color = Primary950
                        )
                    },
                )
                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}

@Preview
@Composable
private fun ResetPasswordScreenPrev() {
    MyChevaTheme {
        ResetPasswordScreen(
            state = ResetPasswordState(emailText = "raka@student.telkomuniversity.ac.id"),
            onEvent = {},
            onNavigateBack = {},
        )
    }
}