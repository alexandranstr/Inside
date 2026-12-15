package com.alexandranstr.inside.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alexandranstr.inside.R
import com.alexandranstr.inside.models.FormMessage
import com.alexandranstr.inside.ui.theme.LogoFontFamily

@Composable
fun AuthForm(
    title: String,
    submitText: String,
    onSubmit: () -> Unit,
    isLoading: Boolean,
    message: FormMessage?,
    onRetry: () -> Unit,
    switchText: String,
    onSwitch: () -> Unit,
    fields: @Composable ColumnScope.() -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Surface(color = colors.background) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 480.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 8.dp),
            ) {
                Text(
                    text = title,
                    style = TextStyle(fontFamily = LogoFontFamily, fontSize = 40.sp, lineHeight = 48.sp),
                    color = colors.primary,
                    modifier = Modifier.padding(top = 72.dp, bottom = 28.dp),
                )
                fields()
                if (message != null) {
                    MessageBanner(message, onRetry, Modifier.padding(top = 8.dp))
                }
                Spacer(Modifier.height(20.dp))
                Button(
                    onClick = onSubmit,
                    enabled = !isLoading,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.secondary,
                        contentColor = colors.onSecondary,
                        disabledContainerColor = colors.secondary.copy(alpha = 0.6f),
                        disabledContentColor = colors.onSecondary,
                    ),
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            color = colors.onSecondary,
                            strokeWidth = 2.5.dp,
                        )
                    } else {
                        Text(submitText, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    }
                }
                TextButton(
                    onClick = onSwitch,
                    enabled = !isLoading,
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                ) {
                    Text(switchText, color = colors.primary)
                }
            }
        }
    }
}

@Composable
private fun MessageBanner(message: FormMessage, onRetry: () -> Unit, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    val text = if (message.argument != null) {
        stringResource(message.text, message.argument)
    } else {
        stringResource(message.text)
    }
    Surface(
        color = if (message.isError) colors.errorContainer else colors.primaryContainer,
        contentColor = if (message.isError) colors.onErrorContainer else colors.onPrimaryContainer,
        shape = RoundedCornerShape(16.dp),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 6.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Icon(
                    imageVector = if (message.isError) Icons.Outlined.ErrorOutline else Icons.Outlined.CheckCircle,
                    contentDescription = null,
                )
                Text(text, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(bottom = 8.dp))
            }
            if (message.canRetry) {
                TextButton(onClick = onRetry, modifier = Modifier.align(Alignment.End)) {
                    Text(stringResource(R.string.try_again), fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}
