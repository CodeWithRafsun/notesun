package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.res.ResourcesCompat
import com.example.R
import kotlinx.coroutines.delay
import kotlin.math.sin

/**
 * Signature NoteSun loading & startup animation:
 * Displays bold uppercase "NOTESUN" initially as crisp outlined glyphs,
 * then an animated minimalist pencil tip travels across the letters,
 * progressively filling their interior with solid white ink.
 */
@Composable
fun NoteSunSplashAnimation(
    onFinished: () -> Unit,
    modifier: Modifier = Modifier,
    autoDismiss: Boolean = true
) {
    val progress = remember { Animatable(0f) }
    val subtitleAlpha = remember { Animatable(0f) }
    val context = LocalContext.current
    val displayTypeface = remember(context) {
        runCatching { ResourcesCompat.getFont(context, R.font.space_grotesk) }.getOrNull()
            ?: android.graphics.Typeface.create(android.graphics.Typeface.SANS_SERIF, android.graphics.Typeface.BOLD)
    }

    LaunchedEffect(Unit) {
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 1650, easing = FastOutSlowInEasing)
        )
        subtitleAlpha.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 360)
        )
        if (autoDismiss) {
            delay(380)
            onFinished()
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF0A0A0A)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp)
            ) {
                val word = "NOTESUN"
                val strokePaint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
                    style = android.graphics.Paint.Style.STROKE
                    strokeWidth = 2.6f
                    color = android.graphics.Color.argb(170, 245, 245, 245)
                    textAlign = android.graphics.Paint.Align.CENTER
                    typeface = android.graphics.Typeface.create(displayTypeface, android.graphics.Typeface.BOLD)
                    letterSpacing = 0.14f
                }

                // Scale text cleanly to fit container width
                val maxTextWidth = size.width * 0.88f
                var fontSizePx = size.height * 0.56f
                strokePaint.textSize = fontSizePx
                val measured = strokePaint.measureText(word)
                if (measured > maxTextWidth && measured > 0f) {
                    fontSizePx *= (maxTextWidth / measured)
                    strokePaint.textSize = fontSizePx
                }

                val fillPaint = android.graphics.Paint(strokePaint).apply {
                    style = android.graphics.Paint.Style.FILL
                    color = android.graphics.Color.rgb(245, 245, 245)
                }

                val fm = strokePaint.fontMetrics
                val centerX = size.width / 2f
                val baselineY = size.height * 0.60f - (fm.ascent + fm.descent) / 2f
                val textWidth = strokePaint.measureText(word)
                val textLeft = centerX - textWidth / 2f
                val textTop = baselineY + fm.ascent
                val textBottom = baselineY + fm.descent

                val p = progress.value
                val sweepX = textLeft + textWidth * p

                // Draw crisp empty outlined typography across the full word
                drawContext.canvas.nativeCanvas.drawText(word, centerX, baselineY, strokePaint)

                // Reveal solid ink progressively behind the pencil tip
                clipRect(
                    left = 0f,
                    top = 0f,
                    right = sweepX,
                    bottom = size.height
                ) {
                    drawContext.canvas.nativeCanvas.drawText(word, centerX, baselineY, fillPaint)
                }

                // Baseline hairline guide
                drawLine(
                    color = Color.White.copy(alpha = 0.12f),
                    start = Offset(textLeft, textBottom + 18f),
                    end = Offset(textLeft + textWidth, textBottom + 18f),
                    strokeWidth = 1.5f
                )
                drawLine(
                    color = Color.White.copy(alpha = 0.72f),
                    start = Offset(textLeft, textBottom + 18f),
                    end = Offset(sweepX, textBottom + 18f),
                    strokeWidth = 2.2f,
                    cap = StrokeCap.Round
                )

                // Draw animated pencil tip traveling vertically across each letter stroke
                if (p < 0.995f) {
                    val osc = sin(p * Math.PI * 14.0).toFloat() * 0.5f + 0.5f
                    val tipY = textTop + (textBottom - textTop) * (0.20f + 0.68f * osc)
                    drawPencilTip(tip = Offset(sweepX, tipY))
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "YOUR PRIVATE DIGITAL VAULT",
                style = MaterialTheme.typography.labelMedium.copy(
                    color = Color(0xFF98989F).copy(alpha = subtitleAlpha.value),
                    letterSpacing = 2.8.sp,
                    fontWeight = FontWeight.Medium
                )
            )
        }

        // Bottom subtle brand mark
        Text(
            text = "CODESUN",
            style = MaterialTheme.typography.labelSmall.copy(
                color = Color(0xFF52525B).copy(alpha = subtitleAlpha.value),
                letterSpacing = 3.2.sp
            ),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 44.dp)
        )
    }
}

private fun DrawScope.drawPencilTip(tip: Offset) {
    // Subtle ink glow right under the nib
    drawCircle(
        color = Color.White.copy(alpha = 0.25f),
        radius = 12f,
        center = tip
    )
    drawCircle(
        color = Color.White,
        radius = 3.5f,
        center = tip
    )

    rotate(degrees = 32f, pivot = tip) {
        val bodyWidth = 14f
        val bodyHeight = 52f
        val coneHeight = 20f

        // Pencil body
        drawRoundRect(
            color = Color(0xFF1F1F23),
            topLeft = Offset(tip.x - bodyWidth / 2f, tip.y - coneHeight - bodyHeight),
            size = Size(bodyWidth, bodyHeight),
            cornerRadius = CornerRadius(3f, 3f)
        )
        drawRoundRect(
            color = Color(0xFFF5F5F5),
            topLeft = Offset(tip.x - bodyWidth / 2f, tip.y - coneHeight - bodyHeight),
            size = Size(bodyWidth, bodyHeight),
            cornerRadius = CornerRadius(3f, 3f),
            style = Stroke(width = 1.8f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        // Band near tip
        drawRect(
            color = Color(0xFFF5F5F5),
            topLeft = Offset(tip.x - bodyWidth / 2f, tip.y - coneHeight - 6f),
            size = Size(bodyWidth, 4f)
        )
        // Wooden cone
        val cone = Path().apply {
            moveTo(tip.x - bodyWidth / 2f, tip.y - coneHeight)
            lineTo(tip.x + bodyWidth / 2f, tip.y - coneHeight)
            lineTo(tip.x, tip.y)
            close()
        }
        drawPath(path = cone, color = Color(0xFFD4D4D8))
        drawPath(
            path = cone,
            color = Color.White,
            style = Stroke(width = 1.2f, join = StrokeJoin.Round)
        )
        // Graphite nib
        val nib = Path().apply {
            moveTo(tip.x - 2.6f, tip.y - 6.5f)
            lineTo(tip.x + 2.6f, tip.y - 6.5f)
            lineTo(tip.x, tip.y)
            close()
        }
        drawPath(path = nib, color = Color(0xFF0A0A0A))
    }
    // Keep unused import check clean
    val _ignore = Rect(0f, 0f, 0f, 0f)
    _ignore.let {}
}
