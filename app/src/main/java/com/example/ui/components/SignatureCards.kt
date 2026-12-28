package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.VaultItem
import com.example.ui.theme.CardPressedBorder
import com.example.ui.theme.CaveatFamily
import com.example.ui.theme.MascotOrange
import com.example.ui.theme.PlusJakartaSansFamily
import com.example.ui.theme.PureBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SurfaceDark
import com.example.ui.theme.SurfaceHeader
import com.example.ui.theme.TextDim
import com.example.ui.theme.TextMuted
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class PinnedChecklistRow(
    val id: String,
    val text: String,
    val accentWord: String? = null,
    val checked: Boolean = false,
    val isLocked: Boolean = false,
    val onClick: () -> Unit
)

/**
 * Signature notched Pinned Card (design.md section 7a).
 * Renders the flat #191919 rounded rectangle with a black top-center pocket cut,
 * orange sparkle in the left raised tab, grey pencil in the right tab,
 * centered title + timestamp inside the pocket, and up to 3 rows below.
 */
@Composable
fun NotchedPinnedCard(
    title: String,
    timestampText: String,
    rows: List<PinnedChecklistRow>,
    onEditClick: () -> Unit,
    onSparkleClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(174.dp)
            .drawBehind {
                val w = size.width
                val h = size.height
                // Scale pocket notch proportionally around center from 345x170 reference
                val sx = w / 345f
                val pocketLeft = 59f * sx
                val pocketRight = 287f * sx
                val pocketDepth = 49f * (h / 170f)
                val r = 16f * sx
                val notchCurve = 10f * sx
                val bottomR = 14f * sx

                val p = Path().apply {
                    moveTo(r, 0f)
                    lineTo(pocketLeft - notchCurve, 0f)
                    quadraticTo(pocketLeft, 0f, pocketLeft, notchCurve)
                    lineTo(pocketLeft, pocketDepth - bottomR)
                    quadraticTo(pocketLeft, pocketDepth, pocketLeft + bottomR, pocketDepth)
                    lineTo(pocketRight - bottomR, pocketDepth)
                    quadraticTo(pocketRight, pocketDepth, pocketRight, pocketDepth - bottomR)
                    lineTo(pocketRight, notchCurve)
                    quadraticTo(pocketRight, 0f, pocketRight + notchCurve, 0f)
                    lineTo(w - r, 0f)
                    quadraticTo(w, 0f, w, r)
                    lineTo(w, h - r)
                    quadraticTo(w, h, w - r, h)
                    lineTo(r, h)
                    quadraticTo(0f, h, 0f, h - r)
                    lineTo(0f, r)
                    quadraticTo(0f, 0f, r, 0f)
                    close()
                }
                drawPath(path = p, color = cs.surface)
            }
    ) {
        // Left raised tab: orange sparkle
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .size(width = 58.dp, height = 46.dp)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onSparkleClick
                ),
            contentAlignment = Alignment.Center
        ) {
            SparkleMark(color = MascotOrange, modifier = Modifier.size(20.dp))
        }

        // Right raised tab: grey outline pencil
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .size(width = 58.dp, height = 46.dp)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onEditClick
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Edit,
                contentDescription = "Manage pinned",
                tint = TextMuted,
                modifier = Modifier.size(18.dp)
            )
        }

        // Inside black pocket: centered title + timestamp
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 4.dp, start = 68.dp, end = 68.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = PlusJakartaSansFamily,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium
                ),
                color = cs.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = timestampText,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                color = TextMuted,
                maxLines = 1
            )
        }

        // Three rows starting around 66dp below top
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 66.dp, start = 22.dp, end = 22.dp, bottom = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            rows.take(3).forEach { row ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = row.onClick)
                        .padding(vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val textColor by animateColorAsState(
                        targetValue = if (row.checked) TextDim else cs.onSurface,
                        animationSpec = tween(250),
                        label = "row_color"
                    )
                    if (row.checked) {
                        Box(
                            modifier = Modifier
                                .size(13.dp)
                                .clip(CircleShape)
                                .background(MascotOrange),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = "Done",
                                tint = PureWhite,
                                modifier = Modifier.size(9.dp)
                            )
                        }
                    } else if (row.isLocked) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = "Locked",
                            tint = MascotOrange,
                            modifier = Modifier.size(12.dp)
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(9.dp)
                                .clip(CircleShape)
                                .background(cs.onSurface)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = row.text,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium,
                            textDecoration = if (row.checked) TextDecoration.LineThrough else TextDecoration.None
                        ),
                        color = textColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (!row.accentWord.isNullOrBlank()) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = row.accentWord,
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontFamily = CaveatFamily,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = MascotOrange,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

/**
 * Paper-note Grid Card (design.md section 7b):
 * - Total height ~156dp, almost-square 2dp radius
 * - Header 36dp (#242424) with title & thin grey paperclip sticking 4dp above top-right
 * - Body 84dp (#000000) with centered Caveat 15sp handwritten preview (3 lines)
 * - Footer 36dp (#191919) with dim timestamp & small pencil icon
 */
@Composable
fun PaperNoteGridCard(
    item: VaultItem,
    isHighlighted: Boolean = false,
    dimmed: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val alpha by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (dimmed) 0.25f else 1f,
        animationSpec = tween(250),
        label = "card_dim"
    )
    val cs = MaterialTheme.colorScheme
    val borderColor = when {
        isHighlighted -> MascotOrange
        pressed -> CardPressedBorder
        else -> Color.Transparent
    }
    val borderWidth = if (isHighlighted) 1.5.dp else if (pressed) 1.dp else 0.dp

    val timeLabel = remember(item.updatedAt) {
        val diff = System.currentTimeMillis() - item.updatedAt
        when {
            diff < 60_000L -> "Just now"
            diff < 3_600_000L -> "${diff / 60_000L}m ago"
            diff < 86_400_000L -> "${diff / 3_600_000L}h ago"
            else -> SimpleDateFormat("MMM d", Locale.US).format(Date(item.updatedAt))
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .alpha(alpha)
            .padding(top = 5.dp) // room for paperclip protruding above
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .height(156.dp)
                .clip(RoundedCornerShape(2.dp))
                .then(
                    if (borderWidth > 0.dp) Modifier.border(borderWidth, borderColor, RoundedCornerShape(2.dp))
                    else Modifier
                )
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = onClick
                )
        ) {
            // 1. Header (#242424, 36dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(36.dp)
                    .background(if (cs.background == PureBlack) SurfaceHeader else cs.surfaceVariant)
                    .padding(start = 12.dp, end = 24.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (item.isLocked) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = "Locked",
                        tint = MascotOrange,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                }
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    color = cs.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // 2. Body (Pure black, 84dp, Caveat handwritten centered 3 lines)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(84.dp)
                    .background(if (cs.background == PureBlack) PureBlack else cs.background)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (item.isLocked) "Encrypted vault\nTap to unlock"
                    else item.previewSnippet.ifBlank { item.description.ifBlank { item.type.displayName } },
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontFamily = CaveatFamily,
                        fontSize = 16.sp,
                        lineHeight = 20.sp,
                        fontWeight = FontWeight.Normal,
                        textAlign = TextAlign.Center
                    ),
                    color = if (item.isLocked) MascotOrange else cs.onBackground,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // 3. Footer (#191919, 36dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(36.dp)
                    .background(if (cs.background == PureBlack) SurfaceDark else cs.surface)
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = timeLabel,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                    color = TextDim
                )
                Icon(
                    imageVector = Icons.Rounded.Edit,
                    contentDescription = "Edit",
                    tint = TextDim,
                    modifier = Modifier.size(13.dp)
                )
            }
        }

        // Paperclip protruding 4dp above top-right of header
        PaperclipDoodle(
            color = Color(0xFF8A8A8A),
            strokeWidthDp = 1.4f,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = (-10).dp, y = (-5).dp)
                .size(width = 8.dp, height = 30.dp)
        )
    }
}

/**
 * Centered floating orange pill FAB (160x59 dp, design.md section 7 & 9).
 * Squashes to 85% height, ripples an orange ring out to 110dp, and spins the + icon 90°.
 */
@Composable
fun OrangePillFab(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    val squash = remember { Animatable(1f) }
    val ringProgress = remember { Animatable(0f) }
    val plusRot = remember { Animatable(0f) }

    Box(
        modifier = modifier
            .size(width = 160.dp, height = 64.dp),
        contentAlignment = Alignment.Center
    ) {
        // Expanding orange ripple ring on tap
        val rp = ringProgress.value
        if (rp > 0f && rp < 1f) {
            Canvas(modifier = Modifier.size(120.dp)) {
                val radius = (30.dp.toPx() + 26.dp.toPx() * rp)
                drawCircle(
                    color = MascotOrange.copy(alpha = (1f - rp) * 0.7f),
                    radius = radius,
                    style = Stroke(width = 2.5.dp.toPx())
                )
            }
        }

        Box(
            modifier = Modifier
                .size(width = 160.dp, height = 59.dp)
                .graphicsLayer {
                    scaleY = squash.value
                    scaleX = 1f + (1f - squash.value) * 0.25f
                }
                .clip(RoundedCornerShape(30.dp))
                .background(MascotOrange)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) {
                    scope.launch {
                        launch {
                            squash.animateTo(0.85f, tween(90, easing = DefaultDesignEasing))
                            squash.animateTo(1f, tween(210, easing = OvershootDesignEasing))
                        }
                        launch {
                            ringProgress.snapTo(0f)
                            ringProgress.animateTo(1f, tween(480, easing = DefaultDesignEasing))
                        }
                        launch {
                            plusRot.snapTo(0f)
                            plusRot.animateTo(90f, tween(260, easing = OvershootDesignEasing))
                        }
                    }
                    onClick()
                }
                .testTag("home_fab_create"),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = "Create new note",
                tint = PureWhite,
                modifier = Modifier
                    .size(26.dp)
                    .graphicsLayer { rotationZ = plusRot.value }
            )
        }
    }
}
