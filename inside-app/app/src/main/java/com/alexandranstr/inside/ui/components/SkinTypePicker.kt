package com.alexandranstr.inside.ui.components

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenu
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.alexandranstr.inside.R
import com.alexandranstr.inside.models.SkinType
import com.alexandranstr.inside.ui.theme.FieldShape
import com.alexandranstr.inside.ui.theme.insideFieldColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SkinTypePicker(
    selected: SkinType?,
    onSelect: (SkinType) -> Unit,
    enabled: Boolean,
    modifier: Modifier = Modifier,
    @StringRes error: Int? = null,
    @StringRes hint: Int? = null,
    fieldModifier: Modifier = Modifier,
) {
    val errorText = error?.let { stringResource(it) }
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { if (enabled) expanded = it },
        modifier = modifier,
    ) {
        OutlinedTextField(
            value = selected?.let { skinTypeLabel(it) } ?: "",
            onValueChange = {},
            readOnly = true,
            enabled = enabled,
            label = { Text(stringResource(R.string.skin_type)) },
            placeholder = { Text(stringResource(R.string.choose_skin_type)) },
            isError = error != null,
            supportingText = if (errorText != null || hint != null) {
                { Text(errorText ?: stringResource(requireNotNull(hint))) }
            } else {
                null
            },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            shape = FieldShape,
            colors = insideFieldColors(),
            modifier = fieldModifier
                .fillMaxWidth()
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable, enabled),
        )
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            SkinType.entries.forEach { type ->
                DropdownMenuItem(
                    text = { Text(skinTypeLabel(type)) },
                    onClick = {
                        onSelect(type)
                        expanded = false
                    },
                )
            }
        }
    }
}

@Composable
fun skinTypeLabel(type: SkinType): String = stringResource(
    when (type) {
        SkinType.NORMAL -> R.string.skin_normal
        SkinType.OILY -> R.string.skin_oily
        SkinType.DRY -> R.string.skin_dry
        SkinType.COMBINATION -> R.string.skin_combination
        SkinType.SENSITIVE -> R.string.skin_sensitive
    },
)
