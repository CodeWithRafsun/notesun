package com.example.ui.screens.create

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.ItemType
import com.example.ui.components.itemTypeIcon
import com.example.ui.theme.MascotOrange
import com.example.ui.theme.PureBlack
import com.example.ui.theme.SurfaceDark
import com.example.ui.theme.TextMuted

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateItemBottomSheet(
    onDismiss: () -> Unit,
    onSelectType: (ItemType) -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val noteTypes = listOf(
        Triple(ItemType.TEXT_NOTE, "Text Note", "Live bold, italic, lists, links"),
        Triple(ItemType.CODE_SNIPPET, "Code Snippet", "Syntax highlight & line numbers")
    )
    val mediaTypes = listOf(
        Triple(ItemType.DOCUMENT, "Document", "PDF, TXT, docs in private storage"),
        Triple(ItemType.IMAGE, "Image", "Private Photo Picker import"),
        Triple(ItemType.VIDEO, "Video", "Local video vault & playback")
    )
    val secureTypes = listOf(
        Triple(ItemType.PASSWORD, "Password", "Encrypted login & generator"),
        Triple(ItemType.API_KEY, "API Key", "Encrypted token & endpoint"),
        Triple(ItemType.ENV_VAR, "Env Variable", "Key-value pairs & .env export"),
        Triple(ItemType.OTHER_SECURE, "Other Secure", "PINs, credentials & secrets")
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = PureBlack,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        tonalElevation = 0.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp)
                .padding(bottom = 26.dp)
        ) {
            Text(
                text = "Create in Vault",
                style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
                color = cs.onBackground
            )
            Text(
                text = "Choose a dedicated editor. Everything stays offline on your device.",
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted
            )

            Spacer(modifier = Modifier.height(18.dp))
            Text("NOTES & CODE", style = MaterialTheme.typography.labelSmall, color = TextMuted)
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                noteTypes.forEach { (type, title, desc) ->
                    CreateTypeCard(type, title, desc, null, onClick = { onSelectType(type) }, modifier = Modifier.weight(1f))
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            Text("PRIVATE MEDIA & FILES", style = MaterialTheme.typography.labelSmall, color = TextMuted)
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                mediaTypes.forEach { (type, title, desc) ->
                    CreateTypeCard(type, title, desc, null, compact = true, onClick = { onSelectType(type) }, modifier = Modifier.weight(1f))
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            Text("ENCRYPTED VAULT · AES-256-GCM", style = MaterialTheme.typography.labelSmall, color = MascotOrange)
            Spacer(modifier = Modifier.height(8.dp))
            secureTypes.chunked(2).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    row.forEach { (type, title, desc) ->
                        CreateTypeCard(type, title, desc, "LOCKED", onClick = { onSelectType(type) }, modifier = Modifier.weight(1f))
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
            }
        }
    }
}

@Composable
private fun CreateTypeCard(
    type: ItemType,
    title: String,
    desc: String,
    badge: String?,
    compact: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(SurfaceDark)
            .clickable(onClick = onClick)
            .padding(if (compact) 12.dp else 14.dp)
            .testTag("create_type_${type.name.lowercase()}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = itemTypeIcon(type),
                contentDescription = title,
                tint = MascotOrange,
                modifier = Modifier.size(20.dp)
            )
            if (badge != null) {
                Text(text = badge, style = MaterialTheme.typography.labelSmall, color = MascotOrange)
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
            color = cs.onSurface,
            maxLines = 1
        )
        if (!compact) {
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = desc, style = MaterialTheme.typography.bodySmall, color = TextMuted, maxLines = 1)
        }
    }
}
