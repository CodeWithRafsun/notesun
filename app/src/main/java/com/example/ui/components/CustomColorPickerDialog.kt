package com.example.ui.components

import android.graphics.Color as AndroidColor
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.MascotOrange
import com.example.ui.theme.PoppinsFamily
import com.example.ui.theme.PureBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SearchBorder
import com.example.ui.theme.SurfaceDark
import com.example.ui.theme.TextMuted
import java.util.Locale
import kotlin.random.Random

private val CuratedSwatches = listOf(
    "#FF6B00", "#FFAC00", "#FACC15", "#A3E635",
    "#4ADE80", "#2DD4BF", "#38BDF8", "#60A5FA",
    "#818CF8", "#C084FC", "#F472B6", "#FB7185",
    "#EF4444", "#F97316", "#D4D4D8", "#FFFFFF"
)

/**
 * Full custom color picker & harmonious color generator for the NoteSun Rich Text Editor.
 * - 16 curated presets
 * - Saved recent/custom palette
 * - Interactive Hue / Saturation / Brightness sliders with real live gradient tracks
 * - Editable #RRGGBB hex input
 * - One-tap Random Color Generator
 * - Live text / highlight readability preview
 */
@Composable
fun CustomColorPickerDialog(
    isHighlight: Boolean,
    initialHex: String?,
    recentCustomColors: List<String>,
    onApply: (hex: String) -> Unit,
    onClear: () -> Unit,
    onDismiss: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val initialColorInt = remember(initialHex) {
        initialHex?.let { runCatching { AndroidColor.parseColor(it) }.getOrNull() }
            ?: AndroidColor.parseColor(if (isHighlight) "#FFAC00" else "#FF6B00")
    }
    val initialHsv = remember(initialColorInt) {
        FloatArray(3).also { AndroidColor.colorToHSV(initialColorInt, it) }
    }

    var hue by remember { mutableFloatStateOf(initialHsv[0]) }
    var sat by remember { mutableFloatStateOf(initialHsv[1]) }
    var value by remember { mutableFloatStateOf(initialHsv[2].coerceAtLeast(0.25f)) }
    var hexInput by remember { mutableStateOf(hsvToHex(hue, sat, value)) }
    var hexError by remember { mutableStateOf(false) }

    val selectedColor = remember(hue, sat, value) {
        Color(AndroidColor.HSVToColor(floatArrayOf(hue, sat, value)))
    }
    val selectedHex = remember(hue, sat, value) { hsvToHex(hue, sat, value) }

    fun setFromHex(raw: String, syncInput: Boolean = true) {
        val normalized = if (raw.startsWith("#")) raw else "#$raw"
        val parsed = runCatching { AndroidColor.parseColor(normalized) }.getOrNull()
        if (parsed != null && normalized.length == 7) {
            val hsv = FloatArray(3)
            AndroidColor.colorToHSV(parsed, hsv)
            hue = hsv[0]
            sat = hsv[1]
            value = hsv[2]
            hexError = false
            if (syncInput) hexInput = normalized.uppercase(Locale.US)
        } else {
            hexError = true
        }
    }

    fun generateHarmoniousColor() {
        val nextHue = Random.nextFloat() * 360f
        val nextSat = if (isHighlight) 0.65f + Random.nextFloat() * 0.30f else 0.55f + Random.nextFloat() * 0.42f
        val nextVal = if (isHighlight) 0.85f + Random.nextFloat() * 0.15f else 0.82f + Random.nextFloat() * 0.18f
        hue = nextHue
        sat = nextSat
        value = nextVal
        hexInput = hsvToHex(nextHue, nextSat, nextVal)
        hexError = false
    }

    val hueGradient = remember {
        Brush.horizontalGradient(
            colors = listOf(
                Color.Red, Color.Yellow, Color.Green,
                Color.Cyan, Color.Blue, Color.Magenta, Color.Red
            )
        )
    }
    val pureHueColor = remember(hue) { Color(AndroidColor.HSVToColor(floatArrayOf(hue, 1f, 1f))) }
    val satGradient = remember(hue, value) {
        Brush.horizontalGradient(
            colors = listOf(
                Color(AndroidColor.HSVToColor(floatArrayOf(hue, 0f, value))),
                Color(AndroidColor.HSVToColor(floatArrayOf(hue, 1f, value)))
            )
        )
    }
    val valGradient = remember(hue, sat) {
        Brush.horizontalGradient(
            colors = listOf(
                Color(AndroidColor.HSVToColor(floatArrayOf(hue, sat, 0.1f))),
                Color(AndroidColor.HSVToColor(floatArrayOf(hue, sat, 1f)))
            )
        )
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp),
            shape = RoundedCornerShape(22.dp),
            color = cs.surface,
            tonalElevation = 0.dp
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = if (isHighlight) "Highlight Color" else "Text Color",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = PoppinsFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = cs.onSurface
                        )
                        Text(
                            text = "Pick a preset, dial custom HSV, or generate one",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close", tint = TextMuted)
                    }
                }

                // Live Preview Card
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(PureBlack)
                        .border(1.dp, SearchBorder, RoundedCornerShape(14.dp))
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(selectedColor)
                                .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(10.dp))
                        )
                        Text(
                            text = buildAnnotatedString {
                                append("Live note ")
                                withStyle(
                                    SpanStyle(
                                        color = if (isHighlight) PureWhite else selectedColor,
                                        background = if (isHighlight) selectedColor.copy(alpha = 0.45f) else Color.Transparent,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                ) {
                                    append(if (isHighlight) "highlighted text" else "colored text")
                                }
                                append(" preview")
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = PureWhite
                        )
                    }
                }

                // Quick Preset Palette (2 clean rows of 8)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("PRESETS", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                    CuratedSwatches.chunked(8).forEach { row ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            row.forEach { hex ->
                                val c = Color(AndroidColor.parseColor(hex))
                                val isSel = selectedHex.equals(hex, ignoreCase = true)
                                Box(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(c)
                                        .border(
                                            width = if (isSel) 2.5.dp else 1.dp,
                                            color = if (isSel) PureWhite else Color.White.copy(alpha = 0.16f),
                                            shape = CircleShape
                                        )
                                        .clickable { setFromHex(hex) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isSel) {
                                        Icon(
                                            Icons.Rounded.Check,
                                            contentDescription = "Selected $hex",
                                            tint = if (luminance(c) > 0.6f) PureBlack else PureWhite,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Saved Custom Colors
                if (recentCustomColors.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("YOUR CUSTOM COLORS", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            recentCustomColors.forEach { hex ->
                                val c = runCatching { Color(AndroidColor.parseColor(hex)) }.getOrNull() ?: return@forEach
                                val isSel = selectedHex.equals(hex, ignoreCase = true)
                                Box(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .size(32.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(c)
                                        .border(
                                            width = if (isSel) 2.dp else 1.dp,
                                            color = if (isSel) PureWhite else Color.White.copy(alpha = 0.2f),
                                            shape = RoundedCornerShape(10.dp)
                                        )
                                        .clickable { setFromHex(hex) }
                                )
                            }
                        }
                    }
                }

                // HSV Custom Sliders
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("CUSTOM MIXER", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(MascotOrange.copy(alpha = 0.16f))
                                .clickable { generateHarmoniousColor() }
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                                .testTag("color_generator_button"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = "Generate", tint = MascotOrange, modifier = Modifier.size(14.dp))
                            Text("Generate", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold), color = MascotOrange)
                        }
                    }

                    GradientSliderRow("Hue", hue / 360f, hueGradient, pureHueColor) {
                        hue = (it * 360f).coerceIn(0f, 359.9f)
                        hexInput = hsvToHex(hue, sat, value)
                        hexError = false
                    }
                    GradientSliderRow("Saturation", sat, satGradient, selectedColor) {
                        sat = it.coerceIn(0f, 1f)
                        hexInput = hsvToHex(hue, sat, value)
                        hexError = false
                    }
                    GradientSliderRow("Brightness", value, valGradient, selectedColor) {
                        value = it.coerceIn(0.15f, 1f)
                        hexInput = hsvToHex(hue, sat, value)
                        hexError = false
                    }
                }

                // Hex Code Input
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("HEX", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(PureBlack)
                            .border(1.dp, if (hexError) cs.error else SearchBorder, RoundedCornerShape(12.dp))
                            .padding(horizontal = 12.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        BasicTextField(
                            value = hexInput,
                            onValueChange = { raw ->
                                val filtered = raw.uppercase(Locale.US).filter { it == '#' || it in '0'..'9' || it in 'A'..'F' }.take(7)
                                hexInput = filtered
                                if (filtered.removePrefix("#").length == 6) {
                                    setFromHex(filtered, syncInput = false)
                                } else {
                                    hexError = true
                                }
                            },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(
                                fontFamily = JetBrainsMonoFamily,
                                color = PureWhite,
                                fontSize = 14.sp
                            ),
                            cursorBrush = SolidColor(MascotOrange),
                            modifier = Modifier.fillMaxWidth().testTag("color_hex_input")
                        )
                    }
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = "Random accent",
                        tint = MascotOrange,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(SurfaceDark)
                            .clickable { generateHarmoniousColor() }
                            .padding(9.dp)
                    )
                }

                // Actions
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onClear) {
                        Text("Clear Style", color = TextMuted)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TextButton(onClick = onDismiss) {
                            Text("Cancel", color = cs.onSurfaceVariant)
                        }
                        Button(
                            onClick = { onApply(selectedHex) },
                            shape = RoundedCornerShape(24.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MascotOrange, contentColor = PureWhite),
                            modifier = Modifier.testTag("color_apply_button")
                        ) {
                            Text("Apply", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GradientSliderRow(
    label: String,
    fraction: Float,
    brush: Brush,
    thumbColor: Color,
    onChange: (Float) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = PureWhite.copy(alpha = 0.78f))
            Text("${(fraction * 100).toInt()}%", style = MaterialTheme.typography.labelSmall, color = TextMuted)
        }
        Box(modifier = Modifier.fillMaxWidth().height(34.dp), contentAlignment = Alignment.Center) {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(12.dp)
                    .padding(horizontal = 4.dp)
            ) {
                drawRoundRect(
                    brush = brush,
                    cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                )
            }
            Slider(
                value = fraction.coerceIn(0f, 1f),
                onValueChange = onChange,
                colors = SliderDefaults.colors(
                    thumbColor = thumbColor,
                    activeTrackColor = Color.Transparent,
                    inactiveTrackColor = Color.Transparent
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

private fun hsvToHex(h: Float, s: Float, v: Float): String {
    val colorInt = AndroidColor.HSVToColor(floatArrayOf(h, s, v))
    return String.format(Locale.US, "#%06X", 0xFFFFFF and colorInt)
}

private fun luminance(color: Color): Float =
    0.299f * color.red + 0.587f * color.green + 0.114f * color.blue
