package org.chevalierlab.my.forum.replies.presentation.component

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
import androidx.compose.material.icons.outlined.Person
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
import org.chevalierlab.my.core.ui.theme.ChevaShapes
import org.chevalierlab.my.core.ui.theme.ChevaSpacing
import org.chevalierlab.my.core.ui.theme.MyChevaTheme
import org.chevalierlab.my.core.ui.utils.timeAgo
import org.chevalierlab.my.forum.main.domain.models.UserDataOnly
import org.chevalierlab.my.forum.replies.presentation.RepliesUi
import org.jetbrains.compose.ui.tooling.preview.Preview

@Composable
fun RepliesCard(
    modifier: Modifier = Modifier,
    comment: RepliesUi,
) {
    val avatarUrl = comment.profileUrl.replace("http://", "https://").trim()
    val displayName = comment.data.fullName.ifBlank { comment.username }
    val relativeTime = timeAgo(comment.time)

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = ChevaShapes.Lg,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        contentColor = MaterialTheme.colorScheme.onSurface,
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
                    modifier = Modifier.size(36.dp),
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainer,
                ) {
                    if (avatarUrl.isNotBlank()) {
                        AsyncImage(
                            model = avatarUrl,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape),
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
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(1.dp),
                ) {
                    Text(
                        text = displayName,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (relativeTime.isNotBlank()) {
                        Text(
                            text = relativeTime,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            Text(
                text = comment.content,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Preview
@Composable
private fun RepliesCardPrev() {
    MyChevaTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            RepliesCard(
                modifier = Modifier.padding(16.dp),
                comment = RepliesUi(
                    id = "1",
                    profileUrl = "",
                    username = "raka.pratama",
                    time = "8 mnt lalu",
                    content = "Coba pakai plugin Stark atau Contrast, Nadia! Keduanya ringan dan bisa cek teks di atas warna token langsung.",
                    data = UserDataOnly(
                        fullName = "Raka Pratama",
                        nim = "1301223045",
                        email = "raka.pratama@student.telkomuniversity.ac.id",
                        major = "S1 Teknik Informatika",
                        faculty = "Informatika",
                        division = 1,
                        divisionName = "Mobile Development",
                    ),
                ),
            )
        }
    }
}
