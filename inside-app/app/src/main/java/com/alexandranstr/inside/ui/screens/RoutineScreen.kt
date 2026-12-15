package com.alexandranstr.inside.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.alexandranstr.inside.R
import com.alexandranstr.inside.models.TimeOfDay
import com.alexandranstr.inside.ui.components.InsideTopBar
import com.alexandranstr.inside.ui.viewmodels.RoutineViewModel

@Composable
fun RoutineScreen(
    onAddProduct: (TimeOfDay) -> Unit,
    onOpenProduct: (Long) -> Unit,
    onLoggedOut: () -> Unit,
    viewModel: RoutineViewModel = viewModel(factory = RoutineViewModel.Factory),
) {
    Scaffold(
        topBar = {
            InsideTopBar(
                title = stringResource(R.string.my_routine),
                actions = {
                    IconButton(onClick = {
                        viewModel.onLogout()
                        onLoggedOut()
                    }) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = stringResource(R.string.log_out))
                    }
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            OutlinedButton(onClick = { onAddProduct(TimeOfDay.MORNING) }) { Text(stringResource(R.string.add_morning_product)) }
            OutlinedButton(onClick = { onAddProduct(TimeOfDay.EVENING) }) { Text(stringResource(R.string.add_evening_product)) }
            OutlinedButton(onClick = { onOpenProduct(1) }) { Text(stringResource(R.string.open_sample_product)) }
        }
    }
}
