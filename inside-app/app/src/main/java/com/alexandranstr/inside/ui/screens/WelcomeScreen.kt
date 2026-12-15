package com.alexandranstr.inside.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.alexandranstr.inside.R
import com.alexandranstr.inside.ui.components.Blobs
import com.alexandranstr.inside.ui.theme.LogoFontFamily
import com.alexandranstr.inside.ui.theme.ThinFontFamily

@Composable
fun WelcomeScreen(
    onLoginClick: () -> Unit,
    onRegisterClick: () -> Unit,
) {
    val entrance = remember { Animatable(0f) }
    LaunchedEffect(Unit) { entrance.animateTo(1f, tween(durationMillis = 700)) }
    val colors = MaterialTheme.colorScheme
    val buttonText = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)

    Surface(color = colors.background) {
        Blobs(modifier = Modifier.graphicsLayer { alpha = entrance.value })
        BoxWithConstraints(modifier = Modifier.fillMaxSize().safeDrawingPadding()) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .fillMaxWidth()
                    .heightIn(min = maxHeight),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Spacer(Modifier.weight(1.3f))
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .padding(horizontal = 24.dp)
                        .widthIn(max = 480.dp)
                        .graphicsLayer {
                            alpha = entrance.value
                            val scale = 0.92f + 0.08f * entrance.value
                            scaleX = scale
                            scaleY = scale
                        },
                ) {
                    BasicText(
                        text = stringResource(R.string.app_name),
                        maxLines = 1,
                        softWrap = false,
                        autoSize = TextAutoSize.StepBased(minFontSize = 24.sp, maxFontSize = 84.sp),
                        style = TextStyle(
                            fontFamily = LogoFontFamily,
                            lineHeight = 1.em,
                            textAlign = TextAlign.Center,
                            color = colors.primary,
                        ),
                    )
                    BasicText(
                        text = stringResource(R.string.tagline),
                        modifier = Modifier.padding(top = 4.dp),
                        maxLines = 1,
                        softWrap = false,
                        autoSize = TextAutoSize.StepBased(minFontSize = 12.sp, maxFontSize = 21.sp),
                        style = TextStyle(
                            fontFamily = ThinFontFamily,
                            letterSpacing = 0.01.em,
                            textAlign = TextAlign.Center,
                            color = colors.primary,
                        ),
                    )
                }
                Spacer(Modifier.weight(1f).heightIn(min = 32.dp))
                Row(
                    modifier = Modifier
                        .padding(horizontal = 24.dp)
                        .fillMaxWidth()
                        .widthIn(max = 480.dp)
                        .height(IntrinsicSize.Min),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    OutlinedButton(
                        onClick = onLoginClick,
                        modifier = Modifier.weight(1f).fillMaxHeight().heightIn(min = 56.dp),
                        shape = CircleShape,
                        border = BorderStroke(2.dp, colors.secondary),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.primary),
                    ) {
                        Text(stringResource(R.string.log_in), style = buttonText)
                    }
                    Button(
                        onClick = onRegisterClick,
                        modifier = Modifier.weight(1f).fillMaxHeight().heightIn(min = 56.dp),
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.secondary,
                            contentColor = colors.onSecondary,
                        ),
                    ) {
                        Text(stringResource(R.string.create_account), style = buttonText)
                    }
                }
                Spacer(Modifier.height(72.dp))
            }
        }
    }
}
