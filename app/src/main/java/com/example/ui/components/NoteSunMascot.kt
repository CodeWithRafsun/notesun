package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.dp
import com.example.ui.theme.MascotOrange
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

val DefaultDesignEasing = CubicBezierEasing(0.4f, 0f, 0.2f, 1f)
val OvershootDesignEasing = CubicBezierEasing(0.34f, 1.56f, 0.64f, 1f)

private const val SMALL_MASCOT_PATH =
    "M150.0 140.0 C148.8 137.7 147 137.4 147.3 134.8 C147.5 132.2 150.5 132.9 151 130.3 C151.6 127.8 148.6 127.2 149.4 124.7 C150.2 122.2 152.9 123.5 154 121.1 C155.1 118.7 152.3 117.5 153.6 115.2 C154.9 113 157.3 114.8 158.9 112.7 C160.4 110.5 158 108.8 159.7 106.9 C161.5 104.9 163.4 107.2 165.4 105.4 C167.3 103.7 165.3 101.5 167.4 100 C169.5 98.4 171 101 173.2 99.7 C175.5 98.4 174 95.9 176.4 94.8 C178.8 93.7 179.6 96.6 182.1 95.8 C184.6 95 183.6 92.1 186.2 91.6 C188.8 91 189 94 191.6 93.8 C194.3 93.5 193.9 90.5 196.5 90.5 C199.1 90.5 198.7 93.5 201.4 93.8 C204 94 204.2 91 206.8 91.6 C209.4 92.1 208.4 95 210.9 95.8 C213.4 96.6 214.2 93.7 216.6 94.8 C219 95.9 217.5 98.4 219.8 99.7 C222 101 223.5 98.4 225.6 100 C227.7 101.5 225.7 103.7 227.6 105.4 C229.6 107.2 231.5 104.9 233.3 106.9 C235 108.8 232.6 110.5 234.1 112.7 C235.7 114.8 238.1 113 239.4 115.2 C240.7 117.5 237.9 118.7 239 121.1 C240.1 123.5 242.8 122.2 243.6 124.7 C244.4 127.2 241.4 127.8 242 130.3 C242.5 132.9 245.5 132.2 245.7 134.8 C246 137.4 243 137.4 243 140 C243 142.6 246 142.6 245.7 145.2 C245.5 147.8 242.5 147.1 242 149.7 C241.4 152.2 244.4 152.8 243.6 155.3 C242.8 157.8 240.1 156.5 239 158.9 C237.9 161.3 240.7 162.5 239.4 164.8 C238.1 167 235.7 165.2 234.1 167.3 C232.6 169.5 235 171.2 233.3 173.1 C231.5 175.1 229.6 172.8 227.6 174.6 C225.7 176.3 227.7 178.5 225.6 180 C223.5 181.6 222 179 219.8 180.3 C217.5 181.6 219 184.1 216.6 185.2 C214.2 186.3 213.4 183.4 210.9 184.2 C208.4 185 209.4 187.9 206.8 188.4 C204.2 189 204 186 201.4 186.2 C198.7 186.5 199.1 189.5 196.5 189.5 C193.9 189.5 194.3 186.5 191.6 186.2 C189 186 188.8 189 186.2 188.4 C183.6 187.9 184.6 185 182.1 184.2 C179.6 183.4 178.8 186.3 176.4 185.2 C174 184.1 175.5 181.6 173.3 180.3 C171 179 169.5 181.6 167.4 180 C165.3 178.5 167.3 176.3 165.4 174.6 C163.4 172.8 161.5 175.1 159.7 173.1 C158 171.2 160.4 169.5 158.9 167.3 C157.3 165.2 154.9 167 153.6 164.8 C152.3 162.5 155.1 161.3 154 158.9 C152.9 156.5 150.2 157.8 149.4 155.3 C148.6 152.8 151.6 152.2 151 149.7 C150.5 147.1 147.5 147.8 147.3 145.2 C147 142.6 148.8 142.3 150 140 L243 160 L150 160 Z"

/**
 * Giant bottom-anchored scalloped orange mascot matching the user's screenshot:
 * fills ~48% of the screen height edge-to-edge along the bottom with ~15 soft
 * cloud-like rounded scallops arching smoothly over the top, two tall white
 * oval eyes with large black pupils, and a playful curved smirk smile.
 * Animated with gentle breathing bounce, eye look-around, blinking eyelids,
 * and subtle smirk/squash life.
 */
@Composable
fun LargeWelcomeMascot(
    modifier: Modifier = Modifier,
    bobEnabled: Boolean = true
) {
    val lookX = remember { Animatable(0f) }
    val lookY = remember { Animatable(0f) }
    val blink = remember { Animatable(0f) }

    val infiniteTransition = rememberInfiniteTransition(label = "mascot_breathe")
    val bobOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = if (bobEnabled) 1f else 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = DefaultDesignEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bob"
    )
    val tiltDeg by infiniteTransition.animateFloat(
        initialValue = -1.2f,
        targetValue = if (bobEnabled) 1.2f else 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2400, easing = DefaultDesignEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "tilt"
    )

    // Expressive look-around loop
    LaunchedEffect(Unit) {
        val targets = listOf(
            -0.14f to -0.10f,
            0.12f to -0.06f,
            0f to 0f,
            -0.16f to 0.10f,
            0.10f to 0.08f
        )
        var idx = 0
        while (true) {
            delay(Random.nextLong(900L, 1500L))
            val (tx, ty) = targets[idx % targets.size]
            idx++
            lookX.animateTo(tx, tween(340, easing = DefaultDesignEasing))
            lookY.animateTo(ty, tween(340, easing = DefaultDesignEasing))
        }
    }

    // Playful eyelid blink loop every 2.8–4.6s
    LaunchedEffect(Unit) {
        while (true) {
            delay(Random.nextLong(2800L, 4600L))
            blink.animateTo(1f, tween(85, easing = DefaultDesignEasing))
            delay(28)
            blink.animateTo(0f, tween(95, easing = DefaultDesignEasing))
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        // Mascot spans full width edge-to-edge and occupies ~48% bottom height
        val archPeakY = h * 0.47f + bobOffset * 8.dp.toPx()
        val shoulderY = h * 0.56f + bobOffset * 6.dp.toPx()
        val bottomExtendY = h + 40.dp.toPx()
        val sidePad = w * 0.02f

        val rx = (w * 0.5f) + sidePad
        val ry = (shoulderY - archPeakY) * 1.45f
        val cx = w * 0.5f
        val cy = archPeakY + ry

        // Build smooth scalloped dome path arching cleanly edge-to-edge
        val scallopCount = 13
        val amp = minOf(w, h) * 0.032f
        val path = Path().apply {
            moveTo(-sidePad, bottomExtendY)
            lineTo(-sidePad, shoulderY)

            val samples = 180
            for (i in 0..samples) {
                val t = i.toFloat() / samples
                val angle = PI + t * PI // PI (left) -> 2*PI (right)
                // Smooth cloud-like rounded scallop bump wave using abs(sin)
                val wave = kotlin.math.abs(sin(t * scallopCount * PI)).toFloat()
                // Taper slightly near very left/right edges so silhouette looks organic
                val edgeFade = 0.65f + 0.35f * sin(t * PI).toFloat()
                val localAmp = amp * wave * edgeFade

                val nx = cos(angle).toFloat()
                val ny = sin(angle).toFloat() // negative along upper dome
                val px = cx + nx * (rx + localAmp * 0.35f)
                val py = cy + ny * (ry + localAmp)
                lineTo(px, py)
            }

            lineTo(w + sidePad, bottomExtendY)
            close()
        }

        // Draw solid bright orange mascot body
        drawPath(path = path, color = MascotOrange)

        // Face center positioned comfortably in the upper-middle of the orange area
        // (leaving clear room underneath for the white "Get Started" pill button)
        val faceCenterX = cx
        val faceCenterY = h * 0.635f + bobOffset * 6.dp.toPx()
        val eyeW = minOf(w * 0.23f, h * 0.13f)
        val eyeH = eyeW * 1.62f
        val eyeGap = eyeW * 0.18f

        val leftEyeCx = faceCenterX - eyeGap / 2f - eyeW / 2f
        val rightEyeCx = faceCenterX + eyeGap / 2f + eyeW / 2f

        val leftEyeRect = Rect(
            left = leftEyeCx - eyeW / 2f,
            top = faceCenterY - eyeH / 2f,
            right = leftEyeCx + eyeW / 2f,
            bottom = faceCenterY + eyeH / 2f
        )
        val rightEyeRect = Rect(
            left = rightEyeCx - eyeW / 2f,
            top = faceCenterY - eyeH / 2f,
            right = rightEyeCx + eyeW / 2f,
            bottom = faceCenterY + eyeH / 2f
        )

        withTransform({
            rotate(degrees = tiltDeg * 0.35f, pivot = Offset(faceCenterX, faceCenterY))
        }) {
            // Two big crisp white tall-oval eyes
            drawOval(
                color = Color.White,
                topLeft = leftEyeRect.topLeft,
                size = leftEyeRect.size
            )
            drawOval(
                color = Color.White,
                topLeft = rightEyeRect.topLeft,
                size = rightEyeRect.size
            )

            // Large solid black oval pupils clipped inside the eyes
            val pupilW = eyeW * 0.56f
            val pupilH = eyeH * 0.54f
            val pxShift = lookX.value * eyeW
            val pyShift = lookY.value * eyeH

            val leftClip = Path().apply { addOval(leftEyeRect) }
            val rightClip = Path().apply { addOval(rightEyeRect) }

            clipPath(leftClip) {
                drawOval(
                    color = Color.Black,
                    topLeft = Offset(leftEyeCx + pxShift - pupilW / 2f, faceCenterY + eyeH * 0.08f + pyShift - pupilH / 2f),
                    size = Size(pupilW, pupilH)
                )
            }
            clipPath(rightClip) {
                drawOval(
                    color = Color.Black,
                    topLeft = Offset(rightEyeCx + pxShift - pupilW / 2f, faceCenterY + eyeH * 0.08f + pyShift - pupilH / 2f),
                    size = Size(pupilW, pupilH)
                )
            }

            // Straight-edged orange eyelid blink covering both eyes smoothly
            val lidH = (eyeH + 8f) * blink.value
            if (lidH > 0.5f) {
                drawRect(
                    color = MascotOrange,
                    topLeft = Offset(leftEyeRect.left - 8f, leftEyeRect.top - 4f),
                    size = Size(rightEyeRect.right - leftEyeRect.left + 16f, lidH)
                )
            }

            // One-sided cute thick curved black smirk smile under the right eye
            val smirkStartX = faceCenterX + eyeW * 0.16f
            val smirkStartY = faceCenterY + eyeH * 0.62f
            val smirkEndX = rightEyeCx + eyeW * 0.42f
            val smirkEndY = faceCenterY + eyeH * 0.45f
            val smirkPath = Path().apply {
                moveTo(smirkStartX, smirkStartY)
                quadraticTo(
                    x1 = (smirkStartX + smirkEndX) * 0.56f,
                    y1 = smirkStartY + eyeH * 0.16f,
                    x2 = smirkEndX,
                    y2 = smirkEndY
                )
            }
            drawPath(
                path = smirkPath,
                color = Color.Black,
                style = Stroke(
                    width = (eyeW * 0.115f).coerceIn(5.dp.toPx(), 13.dp.toPx()),
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round
                )
            )
        }
    }
}

/**
 * Small home-header scalloped orange mascot peeking behind the search bar.
 * Supports squinting when the orange sparkle button is tapped.
 */
@Composable
fun SmallPeekingMascot(
    squintTrigger: Int = 0,
    modifier: Modifier = Modifier
) {
    val bodyPath = remember { PathParser().parsePathString(SMALL_MASCOT_PATH).toPath() }
    val mouthPath = remember {
        Path().apply {
            moveTo(201f, 141.5f)
            quadraticTo(208f, 145f, 217f, 136f)
        }
    }

    val lookX = remember { Animatable(0f) }
    val lookY = remember { Animatable(0f) }
    val lidProgress = remember { Animatable(0f) }
    var lastSquint by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(Unit) {
        val targets = listOf(-2f to -2.2f, 0f to 0f, -2.5f to 1.8f, 1.5f to -1f)
        var idx = 0
        while (true) {
            delay(Random.nextLong(900L, 1500L))
            val (tx, ty) = targets[idx % targets.size]
            idx++
            lookX.animateTo(tx, tween(350, easing = DefaultDesignEasing))
            lookY.animateTo(ty, tween(350, easing = DefaultDesignEasing))
        }
    }

    LaunchedEffect(Unit) {
        while (true) {
            delay(Random.nextLong(3200L, 5000L))
            lidProgress.animateTo(1f, tween(90, easing = DefaultDesignEasing))
            delay(20)
            lidProgress.animateTo(0f, tween(90, easing = DefaultDesignEasing))
        }
    }

    LaunchedEffect(squintTrigger) {
        if (squintTrigger > 0 && squintTrigger.toFloat() != lastSquint) {
            lastSquint = squintTrigger.toFloat()
            lidProgress.animateTo(0.55f, tween(140, easing = DefaultDesignEasing))
            delay(360)
            lidProgress.animateTo(0f, tween(180, easing = DefaultDesignEasing))
        }
    }

    Canvas(modifier = modifier) {
        val sx = size.width / 99f
        val sy = size.height / 63f
        val scale = minOf(sx, sy)
        val dx = (size.width - 99f * scale) / 2f
        val dy = size.height - 63f * scale

        withTransform({
            translate(left = dx - 147f * scale, top = dy - 90f * scale)
            scale(scaleX = scale, scaleY = scale, pivot = Offset.Zero)
        }) {
            drawPath(path = bodyPath, color = MascotOrange)

            drawOval(
                color = Color.White,
                topLeft = Offset(185.5f - 8f, 119f - 13.6f),
                size = Size(16f, 27.2f)
            )
            drawOval(
                color = Color.White,
                topLeft = Offset(207.3f - 8f, 119f - 13.6f),
                size = Size(16f, 27.2f)
            )

            val px = lookX.value
            val py = lookY.value
            drawOval(
                color = Color.Black,
                topLeft = Offset(186f + px - 4.3f, 122.5f + py - 6.4f),
                size = Size(8.6f, 12.8f)
            )
            drawOval(
                color = Color.Black,
                topLeft = Offset(207.8f + px - 4.3f, 123.5f + py - 6.4f),
                size = Size(8.6f, 12.8f)
            )

            val lidH = 29f * lidProgress.value
            if (lidH > 0.3f) {
                drawRect(
                    color = MascotOrange,
                    topLeft = Offset(175f, 105f),
                    size = Size(44f, lidH)
                )
            }

            drawPath(
                path = mouthPath,
                color = Color.Black,
                style = Stroke(width = 2f, cap = StrokeCap.Round)
            )
        }
    }
}

/**
 * Minimal thin paperclip outline (8x30 dp) used on welcome stickers and grid cards.
 */
@Composable
fun PaperclipDoodle(
    color: Color = Color(0xFF9A9A9A),
    strokeWidthDp: Float = 1.5f,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val sw = strokeWidthDp * density
        val p = Path().apply {
            moveTo(w * 0.72f, h * 0.25f)
            lineTo(w * 0.72f, h * 0.78f)
            cubicTo(w * 0.72f, h * 0.96f, w * 0.28f, h * 0.96f, w * 0.28f, h * 0.78f)
            lineTo(w * 0.28f, h * 0.16f)
            cubicTo(w * 0.28f, h * 0.03f, w * 0.85f, h * 0.03f, w * 0.85f, h * 0.18f)
            lineTo(w * 0.85f, h * 0.72f)
            cubicTo(w * 0.85f, h * 0.84f, w * 0.45f, h * 0.84f, w * 0.45f, h * 0.70f)
            lineTo(w * 0.45f, h * 0.30f)
        }
        drawPath(p, color = color, style = Stroke(width = sw, cap = StrokeCap.Round))
    }
}

/**
 * Orange four-point sparkle with tiny companion star.
 */
@Composable
fun SparkleMark(
    color: Color = MascotOrange,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w * 0.44f
        val cy = h * 0.52f
        val r = minOf(w, h) * 0.42f
        val inner = r * 0.26f

        val mainStar = Path().apply {
            moveTo(cx, cy - r)
            quadraticTo(cx + inner, cy - inner, cx + r, cy)
            quadraticTo(cx + inner, cy + inner, cx, cy + r)
            quadraticTo(cx - inner, cy + inner, cx - r, cy)
            quadraticTo(cx - inner, cy - inner, cx, cy - r)
            close()
        }
        drawPath(mainStar, color = color)

        val sx = w * 0.82f
        val sy = h * 0.22f
        val sr = minOf(w, h) * 0.15f
        val si = sr * 0.3f
        val tinyStar = Path().apply {
            moveTo(sx, sy - sr)
            quadraticTo(sx + si, sy - si, sx + sr, sy)
            quadraticTo(sx + si, sy + si, sx, sy + sr)
            quadraticTo(sx - si, sy + si, sx - sr, sy)
            quadraticTo(sx - si, sy - si, sx, sy - sr)
            close()
        }
        drawPath(tinyStar, color = color)
    }
}
