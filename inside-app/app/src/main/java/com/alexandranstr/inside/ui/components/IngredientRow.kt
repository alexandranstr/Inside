package com.alexandranstr.inside.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.alexandranstr.inside.R
import com.alexandranstr.inside.models.IngredientResult
import com.alexandranstr.inside.models.Verdict
import com.alexandranstr.inside.ui.theme.verdictColors

@Composable
fun IngredientRow(
    result: IngredientResult,
    modifier: Modifier = Modifier,
) {
    val verdictLabel = verdictLabel(result.verdict)
    Row(
        modifier = modifier.fillMaxWidth().padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Box(
            modifier = Modifier
                .padding(top = 6.dp)
                .size(12.dp)
                .background(verdictColor(result.verdict), CircleShape)
                .semantics { contentDescription = verdictLabel },
        )
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = result.matched?.name ?: result.input,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = result.reason,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
fun verdictColor(verdict: Verdict): Color = when (verdict) {
    Verdict.GOOD -> MaterialTheme.verdictColors.good
    Verdict.CAUTION -> MaterialTheme.verdictColors.caution
    Verdict.AVOID -> MaterialTheme.verdictColors.avoid
    Verdict.UNKNOWN -> MaterialTheme.verdictColors.unknown
}

@Composable
fun verdictLabel(verdict: Verdict): String = stringResource(
    when (verdict) {
        Verdict.GOOD -> R.string.verdict_good
        Verdict.CAUTION -> R.string.verdict_caution
        Verdict.AVOID -> R.string.verdict_avoid
        Verdict.UNKNOWN -> R.string.verdict_unknown
    },
)
