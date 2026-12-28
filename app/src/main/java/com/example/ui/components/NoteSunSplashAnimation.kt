package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.InkBlack
import com.example.ui.theme.KalamFamily
import com.example.ui.theme.MascotOrange
import com.example.ui.theme.PoppinsFamily
import com.example.ui.theme.PureBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.StickerYellow
import com.example.ui.theme.TextFaint
import com.example.ui.theme.TextMuted
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Shared animated mascot hero screen matching the user's screenshot:
 * - Pure #000000 black background
 * - Top-right subtle grey pen doodle drawing a curvy squiggle
 * - Rotated yellow #FFAC00 "Your notes" sticker with paperclip & dashed bracket
 * - Rotated orange #FF6B00 "right here" sticker with paperclip & dashed bracket
 * - Two staggered handwritten Kalam subtitle lines
 * - Giant scalloped orange mascot covering the bottom ~48% with breathing bob,
 *   expressive look-around pupils, blinking eyelids, and curved smirk
 * - Optional white pill "Get Started" CTA floating over the lower mascot
 */
@Composable
fun MascotWelcomeHero(
    showCta: Boolean,
    onGetStarted: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    val mascotY = remember { Animatable(90f) }
    val yellowSlide = remember { Animatable(-200f) }
    val yellowAlpha = remember { Animatable(0f) }
    val orangeSlide = remember { Animatable(200f) }
    val orangeAlpha = remember { Animatable(0f) }
    val ctaOffset = remember { Animatable(32f) }
    val ctaAlpha = remember { Animatable(0f) }
    val doodleProgress = remember { Animatable(0f) }
    val subtitle1Alpha = remember { Animatable(0f) }
    val subtitle2Alpha = remember { Animatable(0f) }
    var exiting by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        launch {
            mascotY.animateTo(0f, tween(440, easing = OvershootDesignEasing))
        }
        launch {
            delay(80)
            launch { yellowAlpha.animateTo(1f, tween(180)) }
            yellowSlide.animateTo(0f, tween(280, easing = OvershootDesignEasing))
        }
        launch {
            delay(180)
            launch { orangeAlpha.animateTo(1f, tween(180)) }
            orangeSlide.animateTo(0f, tween(280, easing = OvershootDesignEasing))
        }
        launch {
            delay(300)
            doodleProgress.animateTo(1f, tween(450, easing = DefaultDesignEasing))
        }
        launch {
            delay(340)
            subtitle1Alpha.animateTo(1f, tween(280, easing = DefaultDesignEasing))
            delay(120)
            subtitle2Alpha.animateTo(1f, tween(280, easing = DefaultDesignEasing))
        }
        if (showCta) {
            launch {
                delay(380)
                launch { ctaAlpha.animateTo(1f, tween(240)) }
                ctaOffset.animateTo(0f, tween(280, easing = OvershootDesignEasing))
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(PureBlack)
    ) {
        // 1. Giant living scalloped orange mascot anchored flush to the bottom ~48%
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { translationY = mascotY.value * density }
        ) {
            LargeWelcomeMascot(bobEnabled = !exiting)
        }

        // 2. Top-right subtle grey pen doodle drawing a curvy squiggle line
        Canvas(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(top = 46.dp, end = 34.dp)
                .size(width = 76.dp, height = 68.dp)
        ) {
            val squiggle = Path().apply {
                moveTo(size.width * 0.05f, size.height * 0.80f)
                cubicTo(size.width * 0.20f, size.height * 0.62f, size.width * 0.26f, size.height * 0.94f, size.width * 0.44f, size.height * 0.78f)
                cubicTo(size.width * 0.60f, size.height * 0.62f, size.width * 0.72f, size.height * 0.92f, size.width * 0.94f, size.height * 0.74f)
            }
            val pm = PathMeasure()
            pm.setPath(squiggle, false)
            val drawn = Path()
            pm.getSegment(0f, pm.length * doodleProgress.value, drawn, true)
            drawPath(drawn, color = TextFaint.copy(alpha = 0.75f), style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round))

            // Slanted line-art pen body hovering above the squiggle
            if (doodleProgress.value > 0.2f) {
                val pAlpha = ((doodleProgress.value - 0.2f) / 0.8f).coerceIn(0f, 1f) * 0.75f
                val penBody = Path().apply {
                    moveTo(size.width * 0.24f, size.height * 0.62f)
                    lineTo(size.width * 0.68f, size.height * 0.16f)
                    lineTo(size.width * 0.82f, size.height * 0.28f)
                    lineTo(size.width * 0.36f, size.height * 0.70f)
                    close()
                }
                drawPath(penBody, color = TextFaint.copy(alpha = pAlpha), style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round))
                // Pen clip accent
                drawLine(
                    color = TextFaint.copy(alpha = pAlpha),
                    start = Offset(size.width * 0.50f, size.height * 0.42f),
                    end = Offset(size.width * 0.68f, size.height * 0.50f),
                    strokeWidth = 1.6.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
        }

        // 3. Yellow & Orange tilted paper stickers + paperclips + dashed brackets + Kalam subtitle
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(top = 122.dp, start = 20.dp, end = 20.dp)
        ) {
            // Yellow sticker: "Your notes" rotated -4°
            Box(
                modifier = Modifier
                    .graphicsLayer {
                        translationX = yellowSlide.value * density
                        alpha = yellowAlpha.value
                    }
                    .rotate(-4f)
                    .align(Alignment.Start)
            ) {
                Box(
                    modifier = Modifier
                        .background(StickerYellow)
                        .padding(horizontal = 18.dp, vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Your notes",
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontFamily = PoppinsFamily,
                            fontSize = 40.sp,
                            lineHeight = 46.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = (-1.1).sp
                        ),
                        color = PureWhite
                    )
                }
                PaperclipDoodle(
                    color = Color(0xFFC4C4C4),
                    strokeWidthDp = 1.5f,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .offset(x = 12.dp, y = (-14).dp)
                        .size(width = 10.dp, height = 34.dp)
                )
                DashedBracketOutline(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .offset(x = 34.dp, y = 7.dp)
                        .size(width = 56.dp, height = 14.dp)
                )
            }

            Spacer(modifier = Modifier.height(2.dp))

            // Orange sticker: "right here" rotated +3°
            Box(
                modifier = Modifier
                    .graphicsLayer {
                        translationX = orangeSlide.value * density
                        alpha = orangeAlpha.value
                    }
                    .rotate(3f)
                    .align(Alignment.End)
            ) {
                Box(
                    modifier = Modifier
                        .background(MascotOrange)
                        .padding(horizontal = 20.dp, vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "right here",
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontFamily = PoppinsFamily,
                            fontSize = 40.sp,
                            lineHeight = 46.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = (-1.1).sp
                        ),
                        color = PureWhite
                    )
                }
                PaperclipDoodle(
                    color = Color(0xFFC4C4C4),
                    strokeWidthDp = 1.5f,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = (-10).dp, y = (-14).dp)
                        .size(width = 10.dp, height = 34.dp)
                )
                DashedBracketOutline(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .offset(x = (-8).dp, y = 7.dp)
                        .size(width = 56.dp, height = 14.dp)
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Staggered handwritten Kalam subtitle lines
            Text(
                text = "Jot things down",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = KalamFamily,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Light,
                    fontStyle = FontStyle.Italic
                ),
                color = TextMuted.copy(alpha = 0.85f),
                modifier = Modifier
                    .padding(start = 10.dp)
                    .graphicsLayer { alpha = subtitle1Alpha.value }
            )
            Text(
                text = "privately on your device.",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = KalamFamily,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Light,
                    fontStyle = FontStyle.Italic
                ),
                color = TextMuted.copy(alpha = 0.85f),
                modifier = Modifier
                    .padding(start = 84.dp, top = 2.dp)
                    .graphicsLayer { alpha = subtitle2Alpha.value }
            )
        }

        // 4. Optional white pill "Get Started" CTA over bottom of orange mascot
        if (showCta) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 36.dp)
                    .graphicsLayer {
                        translationY = ctaOffset.value * density
                        alpha = ctaAlpha.value
                    }
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp)
                        .clip(RoundedCornerShape(30.dp))
                        .background(PureWhite)
                        .clickable(enabled = !exiting) {
                            exiting = true
                            scope.launch {
                                launch { ctaAlpha.animateTo(0f, tween(180)) }
                                launch { yellowSlide.animateTo(-420f, tween(280, easing = DefaultDesignEasing)) }
                                launch { orangeSlide.animateTo(420f, tween(280, easing = DefaultDesignEasing)) }
                                launch { mascotY.animateTo(50f, tween(260, easing = DefaultDesignEasing)) }
                                delay(240)
                                onGetStarted()
                            }
                        }
                        .testTag("onboarding_next_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Get Started",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = InkBlack
                    )
                }
            }
        }
    }
}

/**
 * Opening screen animation replacing the old NOTESUN pencil-fill splash:
 * displays the animated cute scalloped orange mascot hero with welcome text
 * and auto-transitions smoothly (or immediately on tap).
 */
@Composable
fun NoteSunSplashAnimation(
    onFinished: () -> Unit,
    modifier: Modifier = Modifier,
    autoDismiss: Boolean = true
) {
    LaunchedEffect(autoDismiss) {
        if (autoDismiss) {
            delay(1850)
            onFinished()
        }
    }

    MascotWelcomeHero(
        showCta = false,
        modifier = modifier.clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null
        ) {
            if (autoDismiss) onFinished()
        }
    )
}

@Composable
private fun DashedBracketOutline(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        drawRoundRect(
            color = PureWhite.copy(alpha = 0.78f),
            topLeft = Offset.Zero,
            size = Size(size.width, size.height),
            cornerRadius = CornerRadius(5.dp.toPx(), 5.dp.toPx()),
            style = Stroke(
                width = 1.2.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)
            )
        )
    }
}
