package com.alexandranstr.inside.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.dp

@Composable
fun Blobs(modifier: Modifier = Modifier) {
    val left = MaterialTheme.colorScheme.primary
    val rightLine = MaterialTheme.colorScheme.secondary
    val rightFill = lerp(rightLine, MaterialTheme.colorScheme.background, 0.62f)
    Canvas(modifier = modifier.fillMaxWidth().aspectRatio(1.1f)) {
        val w = size.width
        fun path(closed: Boolean, build: Path.(Float) -> Unit) = Path().apply {
            build(w)
            if (closed) close()
        }
        val stroke = Stroke(width = 3.dp.toPx())

        translate(top = -0.075f * w) {
            drawPath(
                path(closed = true) {
                    moveTo(0f, 0.16f * it)
                    cubicTo(0.15f * it, 0.13f * it, 0.37f * it, 0.17f * it, 0.375f * it, 0.30f * it)
                    cubicTo(0.38f * it, 0.38f * it, 0.25f * it, 0.42f * it, 0.25f * it, 0.50f * it)
                    cubicTo(0.25f * it, 0.58f * it, 0.12f * it, 0.62f * it, 0f, 0.67f * it)
                },
                color = left,
            )
            drawPath(
                path(closed = false) {
                    moveTo(0.47f * it, -0.02f * it)
                    cubicTo(0.44f * it, 0.12f * it, 0.47f * it, 0.29f * it, 0.39f * it, 0.37f * it)
                    cubicTo(0.32f * it, 0.44f * it, 0.31f * it, 0.50f * it, 0.30f * it, 0.56f * it)
                    cubicTo(0.28f * it, 0.64f * it, 0.12f * it, 0.69f * it, 0f, 0.74f * it)
                },
                color = left,
                style = stroke,
            )
        }
        drawPath(
            path(closed = true) {
                moveTo(w, 0.20f * it)
                cubicTo(0.93f * it, 0.19f * it, 0.88f * it, 0.25f * it, 0.90f * it, 0.36f * it)
                cubicTo(0.92f * it, 0.45f * it, 0.78f * it, 0.54f * it, 0.78f * it, 0.65f * it)
                cubicTo(0.78f * it, 0.76f * it, 0.88f * it, 0.81f * it, w, 0.77f * it)
            },
            color = rightFill,
        )
        drawPath(
            path(closed = false) {
                moveTo(w, 0.13f * it)
                cubicTo(0.88f * it, 0.12f * it, 0.82f * it, 0.22f * it, 0.85f * it, 0.38f * it)
                cubicTo(0.87f * it, 0.47f * it, 0.71f * it, 0.54f * it, 0.71f * it, 0.66f * it)
                cubicTo(0.71f * it, 0.80f * it, 0.85f * it, 0.88f * it, w, 0.85f * it)
            },
            color = rightLine,
            style = stroke,
        )
    }
}
