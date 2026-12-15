package com.alexandranstr.inside.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.alexandranstr.inside.R
import com.alexandranstr.inside.models.Conflict
import com.alexandranstr.inside.models.Severity
import com.alexandranstr.inside.ui.theme.verdictColors

@Composable
fun ConflictBanner(
    conflict: Conflict,
    modifier: Modifier = Modifier,
) {
    val isAvoid = conflict.severity == Severity.AVOID
    val severityColor = if (isAvoid) MaterialTheme.verdictColors.avoid else MaterialTheme.verdictColors.caution
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = severityColor.copy(alpha = 0.15f),
            contentColor = MaterialTheme.colorScheme.onSurface,
        ),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Icon(
                imageVector = if (isAvoid) Icons.Filled.Error else Icons.Filled.Warning,
                contentDescription = stringResource(if (isAvoid) R.string.verdict_avoid else R.string.verdict_caution),
                tint = severityColor,
            )
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = if (conflict.productB != null) {
                        stringResource(R.string.conflict_pair, conflict.productA, conflict.productB)
                    } else {
                        conflict.productA
                    },
                    style = MaterialTheme.typography.titleSmall,
                )
                Text(text = conflict.message, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}
