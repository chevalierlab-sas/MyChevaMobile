package org.chevalierlab.my.forum.replies.presentation.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.HorizontalDivider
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
import org.chevalierlab.my.core.ui.theme.ChevaSpacing
import org.chevalierlab.my.core.ui.theme.MyChevaTheme
import org.chevalierlab.my.core.ui.utils.timeAgo
import org.chevalierlab.my.forum.main.domain.models.UserDataOnly
import org.chevalierlab.my.forum.main.domain.models.UserOnly
import org.chevalierlab.my.forum.main.presentation.ForumUi
import org.jetbrains.compose.ui.tooling.preview.Preview

@Composable
fun PostCard(
    modifier: Modifier = Modifier,
    forum: ForumUi,
) {
    val avatarUrl = forum.profileUrl.replace("http://", "https://").trim()
    val displayName = forum.data.data.fullName.ifBlank { forum.username }
    val relativeTime = timeAgo(forum.time)
    val divisionLabel = forum.data.data.divisionName.trim().let { name ->
        when {
            name.isBlank() -> ""
            name.startsWith("Divisi", ignoreCase = true) -> name
            else -> "Divisi $name"
        }
    }
    val subtitle = listOfNotNull(
        relativeTime.takeIf { it.isNotBlank() },
        divisionLabel.takeIf { it.isNotBlank() },
    ).joinToString(" · ")

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = ChevaSpacing.pageMargin),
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

        Spacer(modifier = Modifier.height(ChevaSpacing.gutterLg))

        Text(
            text = forum.content,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(modifier = Modifier.height(ChevaSpacing.pageMargin))

        HorizontalDivider(
            thickness = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
        )
    }
}

@Preview
@Composable
private fun PostCardPrev() {
    MyChevaTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            PostCard(
                modifier = Modifier.padding(top = 16.dp),
                forum = ForumUi(
                    id = "1",
                    profileUrl = "",
                    username = "nadia.putri",
                    time = "12 mnt lalu",
                    content = "Ada rekomendasi plugin Figma untuk mengecek kontras warna WCAG AA langsung di komponen varian? Supaya tim kita konsisten sebelum handoff ke developer.",
                    comment = "2",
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
            )
        }
    }
}
