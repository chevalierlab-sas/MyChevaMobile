package org.chevalierlab.my.meeting.detail.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.chevalierlab.my.core.ui.theme.ChevaSpacing
import org.chevalierlab.my.core.ui.theme.MyChevaTheme
import org.jetbrains.compose.ui.tooling.preview.Preview

@Composable
fun DescriptionSection(
    description: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(ChevaSpacing.gutterSm),
    ) {
        Text(
            text = "Deskripsi",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            text = description.ifBlank { "-" },
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Preview
@Composable
private fun DescriptionSectionPrev() {
    MyChevaTheme {
        DescriptionSection(
            description = "Pengenalan kurikulum study group, pembagian kelompok, dan persiapan proyek semester ini.",
            modifier = Modifier.padding(16.dp),
        )
    }
}
