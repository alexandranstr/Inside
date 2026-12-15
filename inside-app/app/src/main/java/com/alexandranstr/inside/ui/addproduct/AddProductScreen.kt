package com.alexandranstr.inside.ui.addproduct

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.alexandranstr.inside.R
import com.alexandranstr.inside.model.TimeOfDay
import com.alexandranstr.inside.ui.components.InsideTopBar

@Composable
fun AddProductScreen(
    timeOfDay: TimeOfDay,
    onSaved: () -> Unit,
    onBack: () -> Unit,
) {
    val title = stringResource(
        if (timeOfDay == TimeOfDay.MORNING) R.string.add_morning_product else R.string.add_evening_product,
    )
    Scaffold(topBar = { InsideTopBar(title, onBack = onBack) }) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Button(onClick = onSaved) { Text(stringResource(R.string.save_to_routine)) }
        }
    }
}
