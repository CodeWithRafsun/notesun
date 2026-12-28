package com.example.ui.screens.about

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material3.IconButton
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.components.EditorialCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.SunSpotBannerCard
import com.example.ui.components.SunSpotData

@Composable
fun AboutScreen(
    showSunSpotPromos: Boolean,
    onOpenUrl: (String) -> Unit,
    onSendEmail: (String) -> Unit,
    onBack: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    val pagerState = rememberPagerState(pageCount = { SunSpotData.promotions.size })

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(cs.background)
            .windowInsetsPadding(WindowInsets.statusBars),
        contentPadding = PaddingValues(start = 24.dp, end = 24.dp, top = 14.dp, bottom = 56.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Brand Hero
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = cs.onBackground)
                }
                Text("About NoteSun", style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold), color = cs.onBackground)
            }
        }

        item {
            EditorialCard {
                Text(
                    text = "NoteSun",
                    style = MaterialTheme.typography.displayMedium,
                    color = cs.onSurface
                )
                Text(
                    text = "Your Private Digital Vault.",
                    style = MaterialTheme.typography.titleMedium,
                    color = cs.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Your data. Your device. Your control. NoteSun is an offline-first personal knowledge vault built for privacy, calm focus, and complete ownership — without accounts, cloud sync, or third-party trackers.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = cs.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    InfoPill("VERSION 1.0")
                    InfoPill("OFFLINE-FIRST")
                    InfoPill("AES-256-GCM")
                }
            }
        }

        // CodeSun Updates Horizontal Banner Slider
        if (showSunSpotPromos) {
            item {
                SectionHeader(title = "CodeSun Updates")
                Spacer(modifier = Modifier.height(8.dp))
                HorizontalPager(
                    state = pagerState,
                    pageSpacing = 12.dp,
                    modifier = Modifier.fillMaxWidth()
                ) { page ->
                    SunSpotBannerCard(
                        promo = SunSpotData.promotions[page],
                        onOpenUrl = onOpenUrl
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    repeat(SunSpotData.promotions.size) { index ->
                        val active = pagerState.currentPage == index
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 4.dp)
                                .height(5.dp)
                                .width(if (active) 20.dp else 6.dp)
                                .clip(CircleShape)
                                .background(if (active) cs.primary else cs.outlineVariant)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "CodeSun features local-only announcements for official projects. Zero ad networks or tracking.",
                    style = MaterialTheme.typography.labelSmall,
                    color = cs.onSurfaceVariant.copy(alpha = 0.75f)
                )
            }
        }

        // Developer & Official Links
        item {
            SectionHeader(title = "Developer & Links")
            Spacer(modifier = Modifier.height(8.dp))
            EditorialCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(cs.surfaceVariant)
                            .border(1.dp, cs.outline, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Person, null, tint = cs.primary, modifier = Modifier.size(22.dp))
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text("Mahedi Hasan Rafsun", style = MaterialTheme.typography.titleMedium, color = cs.onSurface)
                        Text("Creator · CodeSun · @codewithrafsun", style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(color = cs.outline.copy(alpha = 0.6f))
                LinkRow(Icons.Rounded.Language, "Official Website", "codesunorg.vercel.app") {
                    onOpenUrl("https://codesunorg.vercel.app")
                }
                LinkRow(Icons.Rounded.Code, "GitHub", "github.com/CodeWithRafsun") {
                    onOpenUrl("https://github.com/CodeWithRafsun")
                }
                LinkRow(Icons.Rounded.PlayCircle, "YouTube", "Code With Rafsun") {
                    onOpenUrl("https://www.youtube.com/@codewithrafsun")
                }
                LinkRow(Icons.Rounded.Public, "Facebook", "@codewithrafsun") {
                    onOpenUrl("https://www.facebook.com/codewithrafsun")
                }
                LinkRow(Icons.Rounded.Email, "Email", "codewithrafsun@gmail.com") {
                    onSendEmail("codewithrafsun@gmail.com")
                }
            }
        }

        // Philosophy & Privacy Policy
        item {
            SectionHeader(title = "Guide & Privacy")
            Spacer(modifier = Modifier.height(8.dp))
            EditorialCard {
                ExpandableSection(
                    title = "Usage Guide",
                    body = "1. Tap the center + button to create rich notes, code snippets, encrypted passwords, API keys, .env configs, or import private media.\n\n2. Long-press any item in Library to multi-select, archive, delete, or batch export.\n\n3. Use Settings → Backup & Restore to save password-protected AES-256-GCM encrypted ZIP archives before switching or resetting devices."
                )
                HorizontalDivider(color = cs.outline.copy(alpha = 0.6f), modifier = Modifier.padding(vertical = 6.dp))
                ExpandableSection(
                    title = "Privacy Policy",
                    body = "NoteSun requires no account, contains no analytics SDKs, uses no external advertising networks, and requests no INTERNET permission for core operation. All notes, credentials, and files reside strictly inside your device's private sandbox. Uninstalling removes all local data permanently."
                )
                HorizontalDivider(color = cs.outline.copy(alpha = 0.6f), modifier = Modifier.padding(vertical = 6.dp))
                ExpandableSection(
                    title = "Security Architecture",
                    body = "Sensitive payloads are encrypted with AES-256-GCM using Android Keystore master keys. Your Vault PIN is verified via salted PBKDF2-HMAC-SHA256 (100,000 iterations) using constant-time comparison. Clipboard copies mark content sensitive and auto-clear after your chosen timeout. Encrypted backup ZIPs use PBKDF2 (120,000 iterations) + AES-256-GCM."
                )
                HorizontalDivider(color = cs.outline.copy(alpha = 0.6f), modifier = Modifier.padding(vertical = 6.dp))
                ExpandableSection(
                    title = "Open-Source Licenses",
                    body = "Built with Kotlin, Jetpack Compose, Material 3, AndroidX Room, DataStore, Navigation Compose, Biometric, Coil, and Poppins / Kalam / Caveat / Plus Jakarta Sans / JetBrains Mono open-source fonts (Apache 2.0 & SIL OFL)."
                )
            }
        }

        // Footer Note
        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Rounded.Shield, null, tint = cs.onSurfaceVariant.copy(alpha = 0.6f), modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    "Crafted by CodeSun · 100% Local & Private",
                    style = MaterialTheme.typography.labelSmall,
                    color = cs.onSurfaceVariant.copy(alpha = 0.7f)
                )
            }
        }
    }
}

@Composable
private fun InfoPill(label: String) {
    val cs = MaterialTheme.colorScheme
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(cs.surfaceVariant)
            .border(1.dp, cs.outline, RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)
    }
}

@Composable
private fun LinkRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = cs.onSurface, modifier = Modifier.size(19.dp))
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold), color = cs.onSurface)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
        }
        Icon(Icons.AutoMirrored.Rounded.OpenInNew, null, tint = cs.onSurfaceVariant, modifier = Modifier.size(16.dp))
    }
}

@Composable
private fun ExpandableSection(title: String, body: String) {
    var expanded by remember { mutableStateOf(false) }
    val cs = MaterialTheme.colorScheme
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { expanded = !expanded }
            .padding(vertical = 6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = cs.onSurface)
            Icon(
                if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                contentDescription = if (expanded) "Collapse" else "Expand",
                tint = cs.onSurfaceVariant
            )
        }
        AnimatedVisibility(visible = expanded) {
            Text(
                text = body,
                style = MaterialTheme.typography.bodySmall,
                color = cs.onSurfaceVariant,
                modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
            )
        }
    }
}
