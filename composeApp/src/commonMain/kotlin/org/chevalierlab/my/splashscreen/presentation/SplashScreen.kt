package org.chevalierlab.my.splashscreen.presentation

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import mychevamobile.composeapp.generated.resources.Res
import mychevamobile.composeapp.generated.resources.chevalier_logo
import org.chevalierlab.my.core.navigation.LoginScreen
import org.chevalierlab.my.core.navigation.MainGraph
import org.chevalierlab.my.core.ui.theme.MyChevaTheme
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.ui.tooling.preview.Preview

@Composable
fun SplashScreen(
    state: SplashScreenState,
    onNavigate: (destination: Any) -> Unit,
    onEvent: (SplashEvent) -> Unit
) {
    LaunchedEffect(key1 = state.token, key2 = state.isLoading) {
        if (state.token.isNotBlank()) {
            delay(1000)
            onEvent(SplashEvent.OnGetLatestAppVersion)
            if (!state.isLoading) {
                onNavigate(MainGraph)
            }
        } else {
            delay(1000)
            onNavigate(LoginScreen)
        }
    }

    Scaffold {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Image(
                modifier = Modifier
                    .size(128.dp),
                painter = painterResource(resource = Res.drawable.chevalier_logo),
                contentDescription = "Chevalier Lab"
            )
        }
    }
}

@Preview
@Composable
private fun SplashScreenPrev() {
    MyChevaTheme {
        SplashScreen(
            state = SplashScreenState(),
            onNavigate = {},
            onEvent = {},
        )
    }
}