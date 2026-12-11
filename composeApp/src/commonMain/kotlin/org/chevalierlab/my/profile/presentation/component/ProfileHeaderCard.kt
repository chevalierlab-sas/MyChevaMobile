package org.chevalierlab.my.profile.presentation.component

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import mychevamobile.composeapp.generated.resources.Res
import mychevamobile.composeapp.generated.resources.image_error
import org.chevalierlab.my.core.ui.components.ChevaChipVariant
import org.chevalierlab.my.core.ui.components.ChevaStatusChip
import org.chevalierlab.my.core.ui.theme.ChevaMotion
import org.chevalierlab.my.core.ui.theme.ChevaShapes
import org.chevalierlab.my.core.ui.theme.ChevaSpacing
import org.chevalierlab.my.core.ui.theme.ChevaTheme
import org.chevalierlab.my.core.ui.theme.MyChevaTheme
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.ui.tooling.preview.Preview

@Composable
fun ProfileHeaderCard(
    name: String,
    username: String,
    division: String,
    imageUrl: String,
    isLoading: Boolean,
    modifier: Modifier = Modifier,
) {
    val safeUrl = imageUrl.replace("http://", "https://")

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = ChevaShapes.Lg,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            contentColor = MaterialTheme.colorScheme.onSurface,
        ),
    ) {
        AnimatedContent(
            targetState = isLoading,
            label = "ProfileHeaderCardContent",
            transitionSpec = {
                fadeIn(ChevaMotion.stateChangeSpec())
                    .togetherWith(fadeOut(ChevaMotion.stateChangeSpec()))
            },
        ) { loading ->
            if (loading) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(ChevaSpacing.gutterLg),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(ChevaSpacing.gutterLg),
                ) {
                    Box(
                        modifier = Modifier
                            .size(68.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(ChevaSpacing.gutterSm),
                    ) {
                        Box(
                            modifier = Modifier
                                .height(22.dp)
                                .width(156.dp)
                                .clip(ChevaShapes.Sm)
                                .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                        )
                        Box(
                            modifier = Modifier
                                .height(16.dp)
                                .width(112.dp)
                                .clip(ChevaShapes.Sm)
                                .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                        )
                        Box(
                            modifier = Modifier
                                .height(24.dp)
                                .width(96.dp)
                                .clip(ChevaShapes.Full)
                                .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                        )
                    }
                }
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(ChevaSpacing.gutterLg),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(ChevaSpacing.gutterLg),
                ) {
                    Surface(
                        modifier = Modifier.size(68.dp),
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                        border = BorderStroke(2.dp, MaterialTheme.colorScheme.primaryContainer),
                    ) {
                        if (safeUrl.isNotBlank()) {
                            AsyncImage(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(CircleShape),
                                model = safeUrl,
                                contentDescription = "Foto Profil",
                                contentScale = ContentScale.Crop,
                                error = painterResource(resource = Res.drawable.image_error),
                            )
                        } else {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Person,
                                    contentDescription = "Foto Profil",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(28.dp),
                                )
                            }
                        }
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(ChevaSpacing.gutterXs),
                    ) {
                        Text(
                            text = name.ifBlank { "-" },
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (username.isNotBlank()) {
                            Text(
                                text = "@${username.removePrefix("@")}",
                                style = ChevaTheme.typography.monoSm,
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        if (division.isNotBlank()) {
                            ChevaStatusChip(
                                label = division,
                                variant = ChevaChipVariant.Primary,
                                modifier = Modifier.padding(top = 2.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview
@Composable
private fun ProfileHeaderCardPrev() {
    MyChevaTheme {
        ProfileHeaderCard(
            name = "Raka Pratama",
            username = "raka.pratama",
            division = "UI/UX Design",
            imageUrl = "",
            isLoading = false,
            modifier = Modifier.padding(16.dp),
        )
    }
}
