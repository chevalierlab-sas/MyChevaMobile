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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import org.chevalierlab.my.core.ui.theme.ChevaMotion
import org.chevalierlab.my.core.ui.theme.ChevaShapes
import org.chevalierlab.my.core.ui.theme.ChevaSpacing
import org.chevalierlab.my.core.ui.theme.MyChevaTheme
import org.jetbrains.compose.ui.tooling.preview.Preview

@Composable
fun ProfileDetails(
    email: String,
    nim: String,
    faculty: String,
    major: String,
    isLoading: Boolean,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = ChevaShapes.Lg,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
            contentColor = MaterialTheme.colorScheme.onSurface,
        ),
    ) {
        AnimatedContent(
            targetState = isLoading,
            label = "ProfileDetailsContent",
            transitionSpec = {
                fadeIn(ChevaMotion.stateChangeSpec())
                    .togetherWith(fadeOut(ChevaMotion.stateChangeSpec()))
            },
        ) { loading ->
            if (!loading) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    ProfileDetailRow(label = "NIM", value = nim, isMono = true)
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    ProfileDetailRow(label = "Email", value = email)
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    ProfileDetailRow(label = "Fakultas", value = faculty)
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    ProfileDetailRow(label = "Jurusan", value = major)
                }
            } else {
                Column(modifier = Modifier.fillMaxWidth()) {
                    repeat(4) { index ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = ChevaSpacing.gutterLg, vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .height(16.dp)
                                    .width(64.dp)
                                    .clip(ChevaShapes.Sm)
                                    .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                            )
                            Box(
                                modifier = Modifier
                                    .height(16.dp)
                                    .width(148.dp)
                                    .clip(ChevaShapes.Sm)
                                    .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                            )
                        }
                        if (index < 3) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        }
                    }
                }
            }
        }
    }
}

@Preview
@Composable
private fun ProfileDetailsPrev() {
    MyChevaTheme {
        ProfileDetails(
            nim = "1301223045",
            email = "raka.pratama@student.telkomuniversity.ac.id",
            faculty = "Informatika",
            major = "S1 Teknik Informatika",
            isLoading = false,
            modifier = Modifier.padding(16.dp),
        )
    }
}
