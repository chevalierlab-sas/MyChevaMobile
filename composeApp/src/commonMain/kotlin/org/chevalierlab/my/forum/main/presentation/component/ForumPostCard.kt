package org.chevalierlab.my.forum.main.presentation.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChatBubbleOutline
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
import org.chevalierlab.my.core.ui.theme.ChevaElevation
import org.chevalierlab.my.core.ui.theme.ChevaShapes
import org.chevalierlab.my.core.ui.theme.ChevaSpacing
import org.chevalierlab.my.core.ui.theme.MyChevaTheme
import org.chevalierlab.my.core.ui.theme.chevaShadow
import org.chevalierlab.my.core.ui.utils.timeAgo
import org.chevalierlab.my.forum.main.domain.models.UserDataOnly
import org.chevalierlab.my.forum.main.domain.models.UserOnly
import org.chevalierlab.my.forum.main.presentation.ForumUi
import org.jetbrains.compose.ui.tooling.preview.Preview

@Composable
fun ForumPostCard(
    modifier: Modifier = Modifier,
    forum: ForumUi,
    onNavigate: (String) -> Unit,
) {
    val avatarUrl = forum.profileUrl.replace("http://", "https://").trim()
    val displayName = forum.data.data.fullName.ifBlank { forum.username }
    val relativeTime = timeAgo(forum.time)
    val divisionName = forum.data.data.divisionName.trim()
    val subtitle = listOfNotNull(
        relativeTime.takeIf { it.isNotBlank() },
        divisionName.takeIf { it.isNotBlank() },
    ).joinToString(" · ")
    val replyCount = forum.comment.trim().ifEmpty { "0" }

    Card(
        onClick = { onNavigate(forum.id) },
        shape = ChevaShapes.Lg,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
            .fillMaxWidth()
            .chevaShadow(
                elevation = ChevaElevation.Subtle,
                shape = ChevaShapes.Lg,
                alpha = ChevaElevation.SubtleAlpha,
            ),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
            contentColor = MaterialTheme.colorScheme.onSurface,
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(ChevaSpacing.gutterLg),
            verticalArrangement = Arrangement.spacedBy(ChevaSpacing.gutterMd),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(ChevaSpacing.gutterMd),
            ) {
                Surface(
                    modifier = Modifier.size(44.dp),
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                ) {
                    if (avatarUrl.isNotBlank()) {
                        AsyncImage(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape),
                            model = avatarUrl,
                            contentDescription = "Foto Profil",
                            contentScale = ContentScale.Crop,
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
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = displayName,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (subtitle.isNotBlank()) {
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            Text(
                text = forum.content,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.fillMaxWidth(),
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(ChevaSpacing.gutterSm),
            ) {
                Icon(
                    imageVector = Icons.Outlined.ChatBubbleOutline,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = "$replyCount balasan",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Preview
@Composable
private fun ForumPostCardPrev() {
    MyChevaTheme {
        ForumPostCard(
            modifier = Modifier.padding(16.dp),
            forum = ForumUi(
                id = "1",
                profileUrl = "",
                username = "nadia.putri",
                time = "12 mnt lalu",
                content = "Ada rekomendasi plugin Figma untuk mengecek kontras warna WCAG AA langsung di komponen varian?",
                comment = "6",
                data = UserOnly(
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
                ),
            ),
            onNavigate = {},
        )
    }
}
