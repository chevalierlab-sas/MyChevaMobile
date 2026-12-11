package org.chevalierlab.my.announcement.main.presentation.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import org.chevalierlab.my.announcement.main.presentation.AnnouncementUi
import org.chevalierlab.my.core.ui.theme.ChevaElevation
import org.chevalierlab.my.core.ui.theme.ChevaMotion
import org.chevalierlab.my.core.ui.theme.ChevaShapes
import org.chevalierlab.my.core.ui.theme.ChevaSpacing
import org.chevalierlab.my.core.ui.theme.MyChevaTheme
import org.chevalierlab.my.core.ui.theme.chevaShadow
import org.chevalierlab.my.core.ui.utils.timeAgo
import org.jetbrains.compose.ui.tooling.preview.Preview

@Composable
fun AnnouncementCard(
    modifier: Modifier = Modifier,
    announcement: AnnouncementUi,
    onAddBookMark: () -> Unit,
) {
    val imageUrl = announcement.imageUrl?.replace("http://", "https://")
    val relativeTime = timeAgo(announcement.time)
    val bookmarkTint by animateColorAsState(
        targetValue = if (announcement.isBookmarked) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
        animationSpec = ChevaMotion.stateChangeSpec(),
        label = "AnnouncementBookmarkTint",
    )

    Card(
        shape = ChevaShapes.Xl,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
            .fillMaxWidth()
            .chevaShadow(
                elevation = ChevaElevation.Card,
                shape = ChevaShapes.Xl,
                alpha = ChevaElevation.AmbientAlpha,
            ),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
            contentColor = MaterialTheme.colorScheme.onSurface,
        ),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
        ) {
            if (!imageUrl.isNullOrBlank()) {
                AsyncImage(
                    model = imageUrl,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp),
                    contentDescription = announcement.title,
                    contentScale = ContentScale.Crop,
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = ChevaSpacing.pageMargin),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            start = ChevaSpacing.pageMargin,
                            end = ChevaSpacing.gutterSm,
                        ),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(ChevaSpacing.gutterSm),
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(ChevaSpacing.gutterXs),
                    ) {
                        if (relativeTime.isNotBlank()) {
                            Text(
                                text = relativeTime,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Text(
                            text = announcement.title,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }

                    IconButton(onClick = onAddBookMark) {
                        Icon(
                            imageVector = if (announcement.isBookmarked) {
                                Icons.Rounded.Bookmark
                            } else {
                                Icons.Rounded.BookmarkBorder
                            },
                            contentDescription = if (announcement.isBookmarked) {
                                "Hapus dari bookmark"
                            } else {
                                "Simpan ke bookmark"
                            },
                            tint = bookmarkTint,
                        )
                    }
                }

                if (announcement.content.isNotBlank()) {
                    Spacer(modifier = Modifier.height(ChevaSpacing.gutterMd))
                    Text(
                        text = announcement.content,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = ChevaSpacing.pageMargin),
                    )
                }
            }
        }
    }
}

@Preview
@Composable
private fun AnnouncementCardPrev() {
    MyChevaTheme {
        AnnouncementCard(
            modifier = Modifier.padding(16.dp),
            announcement = AnnouncementUi(
                id = "1",
                profileUrl = "",
                username = "chevalierlab",
                time = "2 jam lalu",
                title = "Open Recruitment Asisten Lab 2026",
                content = "Pendaftaran asisten laboratorium Chevalier Lab periode genap resmi dibuka hingga 15 Desember. Siapkan CV dan portofolio proyekmu!",
                isBookmarked = true,
                imageUrl = "https://example.com/banner.png",
            ),
            onAddBookMark = {},
        )
    }
}