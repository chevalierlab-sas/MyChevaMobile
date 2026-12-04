package org.chevalierlab.my.dashboard.presentation.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import org.chevalierlab.my.core.ui.theme.ChevaMotion
import org.chevalierlab.my.core.ui.theme.ChevaShapes
import org.chevalierlab.my.core.ui.theme.ChevaSpacing
import org.chevalierlab.my.core.ui.theme.ChevaTheme
import org.chevalierlab.my.core.ui.theme.MyChevaTheme
import org.chevalierlab.my.core.ui.theme.Primary200
import org.jetbrains.compose.ui.tooling.preview.Preview

@Composable
fun DashboardHeader(
    greeting: String,
    name: String,
    profileUrl: String,
    isLoading: Boolean,
    onProfileClick: () -> Unit,
    onNotificationClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val safeUrl = profileUrl.replace("http://", "https://")

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = ChevaSpacing.pageMargin),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(ChevaSpacing.gutterMd),
        ) {
            Surface(
                modifier = Modifier
                    .size(52.dp)
                    .border(width = 2.dp, color = Primary200, shape = CircleShape)
                    .clip(CircleShape)
                    .clickable(onClick = onProfileClick),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceContainerLow,
            ) {
                if (safeUrl.isNotBlank()) {
                    AsyncImage(
                        model = safeUrl,
                        contentDescription = "Profil",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Person,
                            contentDescription = "Profil",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(24.dp),
                        )
                    }
                }
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = greeting,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                AnimatedContent(
                    targetState = isLoading,
                    label = "DashboardGreetingName",
                    transitionSpec = {
                        fadeIn(ChevaMotion.stateChangeSpec())
                            .togetherWith(fadeOut(ChevaMotion.stateChangeSpec()))
                    },
                ) { loading ->
                    if (loading) {
                        Box(
                            modifier = Modifier
                                .size(width = 128.dp, height = 28.dp)
                                .clip(ChevaShapes.Sm)
                                .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                        )
                    } else {
                        val displayName = name.ifBlank { "Anggota" }
                        Text(
                            text = "$displayName!",
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }
        }

        Surface(
            modifier = Modifier.size(ChevaSpacing.minTouchTarget),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceContainerLow,
        ) {
            IconButton(
                onClick = onNotificationClick,
                modifier = Modifier.fillMaxSize(),
            ) {
                Box(contentAlignment = Alignment.TopEnd) {
                    Icon(
                        imageVector = Icons.Outlined.Notifications,
                        contentDescription = "Pengumuman",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(22.dp),
                    )
                    Box(
                        modifier = Modifier
                            .offset(x = (-1).dp, y = 1.dp)
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(ChevaTheme.colors.chevaOrange),
                    )
                }
            }
        }
    }
}

@Preview
@Composable
private fun DashboardHeaderPrev() {
    MyChevaTheme {
        DashboardHeader(
            greeting = "Selamat pagi,",
            name = "Raka",
            profileUrl = "",
            isLoading = false,
            onProfileClick = {},
            onNotificationClick = {},
            modifier = Modifier.padding(vertical = 8.dp),
        )
    }
}
