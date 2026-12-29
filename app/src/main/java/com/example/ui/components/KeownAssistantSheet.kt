package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.NoteAdd
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.TipsAndUpdates
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.ItemType
import com.example.data.model.LibraryCategory
import com.example.data.model.UserPreferences
import com.example.data.model.VaultItem
import com.example.ui.theme.KalamFamily
import com.example.ui.theme.MascotOrange
import com.example.ui.theme.PoppinsFamily
import com.example.ui.theme.PureBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SearchBorder
import com.example.ui.theme.SurfaceChip
import com.example.ui.theme.SurfaceDark
import com.example.ui.theme.TextMuted
import kotlinx.coroutines.launch
import java.util.UUID

private data class KeownMessage(
    val id: String = UUID.randomUUID().toString(),
    val fromKeown: Boolean,
    val text: String,
    val actionLabel: String? = null,
    val action: (() -> Unit)? = null
)

/**
 * Interactive 100% offline assistant mascot named "Keown".
 * Knows the user's last name, inspects local vault stats & security posture,
 * offers note-taking tips, templates, quick jumps, and conversational help
 * without any network access or external API calls.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KeownAssistantSheet(
    preferences: UserPreferences,
    allItems: List<VaultItem>,
    onDismiss: () -> Unit,
    onCreateType: (ItemType) -> Unit,
    onOpenLibrary: (LibraryCategory) -> Unit,
    onOpenBackupSettings: () -> Unit,
    onLockVault: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    val lastName = preferences.greetingLastName
    val addressName = lastName.ifBlank { "friend" }
    val activeItems = remember(allItems) { allItems.filter { !it.isArchived } }
    val pinnedCount = remember(activeItems) { activeItems.count { it.isPinned } }
    val lockedCount = remember(activeItems) { activeItems.count { it.isLocked } }
    val codeCount = remember(activeItems) { activeItems.count { it.type == ItemType.CODE_SNIPPET } }
    val archivedCount = remember(allItems) { allItems.count { it.isArchived } }

    var tipIndex by remember { mutableIntStateOf(0) }
    var promptIndex by remember { mutableIntStateOf(0) }
    var inputText by remember { mutableStateOf("") }
    var moodLabel by remember { mutableStateOf("Ready to help") }
    val bounce = remember { Animatable(0f) }

    val floating = rememberInfiniteTransition(label = "keown_float")
    val floatY by floating.animateFloat(
        initialValue = -4f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(
            animation = tween(1900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "keown_y"
    )
    val tilt by floating.animateFloat(
        initialValue = -2.2f,
        targetValue = 2.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(2600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "keown_tilt"
    )

    val messages = remember {
        mutableStateListOf(
            KeownMessage(
                fromKeown = true,
                text = buildString {
                    if (lastName.isNotBlank()) {
                        append("Hey $lastName! I'm Keown, your offline NoteSun companion. ")
                    } else {
                        append("Hey there! I'm Keown, your offline NoteSun companion. ")
                    }
                    if (activeItems.isEmpty()) {
                        append("Your vault is fresh and private — want a quick tip or help starting your first note?")
                    } else {
                        append("You have ${activeItems.size} active ${if (activeItems.size == 1) "item" else "items"} ($pinnedCount pinned, $lockedCount locked). Tap a shortcut below or ask me anything!")
                    }
                }
            )
        )
    }

    fun celebrateBounce(nextMood: String) {
        moodLabel = nextMood
        scope.launch {
            bounce.snapTo(1f)
            bounce.animateTo(0f, tween(420, easing = OvershootDesignEasing))
        }
    }

    fun pushKeownReply(msg: KeownMessage, mood: String) {
        messages.add(msg)
        celebrateBounce(mood)
        scope.launch {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    fun sendWritingTip() {
        val tips = listOf(
            "Keep titles short and scannable, $addressName — put details in the description and add comma-separated tags so Home search highlights them instantly.",
            "In the Text Note editor, tap the Highlight or Text Color icon and use the new HSV Mixer or Generate button to create a custom color scheme for key ideas.",
            "Try the 3-bullet rule: pin just your 3 most urgent items so they always sit cleanly inside your notched Pinned Vault card on Home.",
            "Press Preview in the editor anytime to read your note cleanly, and toggle Bold, Italic, Underline, or H1/H2 live while typing.",
            "Want to protect sensitive thoughts? Open the note menu and switch on Lock with PIN (AES-256) so it stays encrypted at rest.",
            "Store reusable snippets inside Codebase with syntax highlighting for 18 languages, and export them with their real file extension anytime."
        )
        val picked = tips[tipIndex % tips.size]
        tipIndex++
        pushKeownReply(
            KeownMessage(
                fromKeown = true,
                text = picked,
                actionLabel = "Write a note now",
                action = {
                    onDismiss()
                    onCreateType(ItemType.TEXT_NOTE)
                }
            ),
            mood = "Sharing a tip"
        )
    }

    fun sendSecurityCheck() {
        val findings = mutableListOf<String>()
        if (!preferences.screenshotsBlocked) findings.add("• Screenshot blocking is OFF — turning it on adds FLAG_SECURE on secret screens.")
        if (!preferences.biometricEnabled) findings.add("• Biometric unlock is off — enable it in Settings if your device supports it for faster unlocking.")
        if (lockedCount == 0 && activeItems.isNotEmpty()) findings.add("• None of your notes are locked yet — consider encrypting sensitive items.")
        if (preferences.clipboardClearTimeout.seconds == 0) findings.add("• Clipboard auto-clear is disabled — 30 seconds is safer for copied secrets.")
        val summary = if (findings.isEmpty()) {
            "Looking rock-solid, $addressName! Screenshots are blocked, clipboard auto-clears in ${preferences.clipboardClearTimeout.seconds}s, and you have $lockedCount encrypted ${if (lockedCount == 1) "item" else "items"}. Just remember to export an encrypted ZIP backup occasionally."
        } else {
            "Quick offline security check, $addressName:\n" + findings.joinToString("\n")
        }
        pushKeownReply(
            KeownMessage(
                fromKeown = true,
                text = summary,
                actionLabel = "Open Backup & Settings",
                action = {
                    onDismiss()
                    onOpenBackupSettings()
                }
            ),
            mood = "Security check"
        )
    }

    fun sendNoteIdea() {
        val ideas = listOf(
            Triple("Weekend Reset Checklist", "Try listing 3 small wins for this weekend, 1 meal to cook, and 1 book or movie to unwind with.", ItemType.TEXT_NOTE),
            Triple("Project Launch Spec", "Draft a 5-line problem statement, key milestones, open questions, and next action before opening your IDE.", ItemType.TEXT_NOTE),
            Triple("API Keys & .env Audit", "Group your local dev keys neatly inside an encrypted .env Vault entry so nothing leaks in plain text files.", ItemType.ENV_VAR),
            Triple("Reusable Code Snippet", "Save that one helper function you always look up — future $addressName will thank you!", ItemType.CODE_SNIPPET)
        )
        val (title, body, type) = ideas[promptIndex % ideas.size]
        promptIndex++
        pushKeownReply(
            KeownMessage(
                fromKeown = true,
                text = "Idea: $title\n$body",
                actionLabel = "Create ${type.shortLabel}",
                action = {
                    onDismiss()
                    onCreateType(type)
                }
            ),
            mood = "Sparking ideas"
        )
    }

    fun sendVaultSummary() {
        val text = "Here's your vault snapshot, $addressName:\n" +
            "• Total active items: ${activeItems.size}\n" +
            "• Pinned on Home: $pinnedCount\n" +
            "• Encrypted & locked: $lockedCount\n" +
            "• Code snippets: $codeCount\n" +
            "• Archived: $archivedCount\n" +
            "• Your style: ${preferences.preferredStyle}"
        pushKeownReply(
            KeownMessage(
                fromKeown = true,
                text = text,
                actionLabel = "Open Full Library",
                action = {
                    onDismiss()
                    onOpenLibrary(LibraryCategory.ALL)
                }
            ),
            mood = "Vault overview"
        )
    }

    fun handleUserQuestion(raw: String) {
        val q = raw.trim()
        if (q.isEmpty()) return
        messages.add(KeownMessage(fromKeown = false, text = q))
        inputText = ""
        val low = q.lowercase()
        val reply = when {
            "hello" in low || "hi" in low || "hey" in low || "salam" in low ->
                KeownMessage(
                    fromKeown = true,
                    text = "Hey again, $addressName! Good to see you. Need a writing tip, a note idea, or a quick check on your vault?"
                )
            "name" in low || "who am i" in low || "who are you" in low ->
                KeownMessage(
                    fromKeown = true,
                    text = if (lastName.isNotBlank()) {
                        "I'm Keown — your offline NoteSun mascot! And of course I remember you, $lastName. Your name is stored strictly on this device."
                    } else {
                        "I'm Keown, your offline NoteSun mascot! You can set your name in Settings anytime so I can greet you properly."
                    }
                )
            "tip" in low || "help" in low || "better" in low -> {
                sendWritingTip()
                return
            }
            "password" in low || "secret" in low || "pin" in low || "encrypt" in low || "safe" in low || "secure" in low -> {
                sendSecurityCheck()
                return
            }
            "color" in low || "highlight" in low || "bold" in low || "italic" in low || "format" in low ->
                KeownMessage(
                    fromKeown = true,
                    text = "In the Text Note editor, tap Bold/Italic/Underline/H1/H2 right above the keyboard — it renders live as you type! For custom colors or highlights, open the color picker and use the HSV sliders, hex code box, or Generate button.",
                    actionLabel = "Open Text Editor",
                    action = {
                        onDismiss()
                        onCreateType(ItemType.TEXT_NOTE)
                    }
                )
            "backup" in low || "export" in low || "zip" in low ->
                KeownMessage(
                    fromKeown = true,
                    text = "Since NoteSun is 100% offline, uninstalling erases local data. Go to Settings → Backup & Restore to create a password-protected encrypted ZIP backup anytime, $addressName.",
                    actionLabel = "Open Settings",
                    action = {
                        onDismiss()
                        onOpenBackupSettings()
                    }
                )
            "lock" in low ->
                KeownMessage(
                    fromKeown = true,
                    text = "Want to lock NoteSun right away, $addressName?",
                    actionLabel = "Lock Vault Now",
                    action = {
                        onDismiss()
                        onLockVault()
                    }
                )
            "code" in low || "snippet" in low || "env" in low ->
                KeownMessage(
                    fromKeown = true,
                    text = "You have $codeCount code snippets saved. You can create syntax-highlighted code for 18 languages or store .env pairs encrypted!",
                    actionLabel = "New Code Snippet",
                    action = {
                        onDismiss()
                        onCreateType(ItemType.CODE_SNIPPET)
                    }
                )
            "stat" in low || "count" in low || "how many" in low || "summary" in low -> {
                sendVaultSummary()
                return
            }
            "idea" in low || "prompt" in low || "template" in low -> {
                sendNoteIdea()
                return
            }
            else ->
                KeownMessage(
                    fromKeown = true,
                    text = "Got it, $addressName! I work 100% offline right on your phone, so try asking me about \"note tips\", \"formatting\", \"colors\", \"security check\", \"backups\", \"ideas\", or \"vault stats\"."
                )
        }
        pushKeownReply(reply, mood = "Happy to help")
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = SurfaceDark,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 10.dp, bottom = 6.dp)
                    .width(40.dp)
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF3A3A3A))
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.ime.union(WindowInsets.navigationBars))
                .padding(horizontal = 20.dp)
                .padding(bottom = 16.dp)
        ) {
            // Animated Keown Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clickable { celebrateBounce("Hey $addressName! ✨") },
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(58.dp)
                            .clip(CircleShape)
                            .background(MascotOrange.copy(alpha = 0.16f))
                    )
                    Image(
                        painter = painterResource(id = R.drawable.img_keown_mascot),
                        contentDescription = "Keown assistant mascot",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .size(72.dp)
                            .graphicsLayer {
                                translationY = (floatY - bounce.value * 14f) * density
                                rotationZ = tilt + bounce.value * 6f
                                scaleX = 1f + bounce.value * 0.08f
                                scaleY = 1f + bounce.value * 0.08f
                            }
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Keown",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontFamily = PoppinsFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = PureWhite
                    )
                    Text(
                        text = moodLabel,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = KalamFamily,
                            fontSize = 14.sp
                        ),
                        color = TextMuted
                    )
                }
                IconButton(onClick = onDismiss, modifier = Modifier.testTag("keown_close_button")) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close Keown", tint = TextMuted)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Quick interactive action chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                KeownQuickChip("Note Tip", Icons.Rounded.TipsAndUpdates) { sendWritingTip() }
                KeownQuickChip("Security Check", Icons.Rounded.Security) { sendSecurityCheck() }
                KeownQuickChip("Idea Spark", Icons.Rounded.Lightbulb) { sendNoteIdea() }
                KeownQuickChip("Vault Stats", Icons.Rounded.AutoAwesome) { sendVaultSummary() }
                KeownQuickChip("New Note", Icons.Rounded.NoteAdd) {
                    onDismiss()
                    onCreateType(ItemType.TEXT_NOTE)
                }
                KeownQuickChip("Lock Now", Icons.Rounded.Lock) {
                    onDismiss()
                    onLockVault()
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Conversation list
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 160.dp, max = 280.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(messages, key = { it.id }) { msg ->
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = if (msg.fromKeown) Alignment.Start else Alignment.End
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(
                                    RoundedCornerShape(
                                        topStart = 16.dp,
                                        topEnd = 16.dp,
                                        bottomStart = if (msg.fromKeown) 4.dp else 16.dp,
                                        bottomEnd = if (msg.fromKeown) 16.dp else 4.dp
                                    )
                                )
                                .background(if (msg.fromKeown) PureBlack else MascotOrange)
                                .then(
                                    if (msg.fromKeown) Modifier.border(
                                        1.dp,
                                        SearchBorder,
                                        RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomStart = 4.dp, bottomEnd = 16.dp)
                                    ) else Modifier
                                )
                                .padding(horizontal = 14.dp, vertical = 10.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = msg.text,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontSize = 13.5.sp,
                                        lineHeight = 19.sp
                                    ),
                                    color = PureWhite
                                )
                                if (msg.actionLabel != null && msg.action != null) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(20.dp))
                                            .background(MascotOrange.copy(alpha = 0.18f))
                                            .clickable { msg.action.invoke() }
                                            .padding(horizontal = 12.dp, vertical = 6.dp)
                                    ) {
                                        Text(
                                            text = msg.actionLabel,
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                            color = MascotOrange
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Offline Question Input
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(PureBlack)
                    .border(1.dp, SearchBorder, RoundedCornerShape(24.dp))
                    .padding(start = 16.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    if (inputText.isEmpty()) {
                        Text(
                            text = "Ask Keown for tips, security, backups...",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted
                        )
                    }
                    BasicTextField(
                        value = inputText,
                        onValueChange = { inputText = it },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodySmall.copy(
                            color = PureWhite,
                            fontSize = 14.sp
                        ),
                        cursorBrush = SolidColor(MascotOrange),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("keown_input_field")
                    )
                }
                IconButton(
                    onClick = { handleUserQuestion(inputText) },
                    enabled = inputText.isNotBlank(),
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(if (inputText.isNotBlank()) MascotOrange else SurfaceChip)
                        .testTag("keown_send_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Send,
                        contentDescription = "Ask Keown",
                        tint = if (inputText.isNotBlank()) PureWhite else TextMuted,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun KeownQuickChip(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(PureBlack)
            .border(1.dp, SearchBorder, RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(icon, contentDescription = null, tint = MascotOrange, modifier = Modifier.size(15.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
            color = PureWhite
        )
    }
}
