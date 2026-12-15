package com.alexandranstr.inside.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.alexandranstr.inside.R
import com.alexandranstr.inside.ui.components.InsideTopBar

@Composable
fun ProductDetailScreen(
    productId: Long,
    onDeleted: () -> Unit,
    onBack: () -> Unit,
) {
    Scaffold(topBar = { InsideTopBar(stringResource(R.string.product_details), onBack = onBack) }) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(stringResource(R.string.product_number, productId), style = MaterialTheme.typography.titleMedium)
            OutlinedButton(onClick = onDeleted) { Text(stringResource(R.string.delete)) }
        }
    }
}
