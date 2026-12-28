package com.example.ui.screens.export

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.model.ExportFormat
import com.example.ui.theme.LocalNoteSunColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExportBottomSheet(
    itemCount: Int,
    includesSensitive: Boolean,
    defaultFormat: ExportFormat,
    onDismiss: () -> Unit,
    onProceedExport: (format: ExportFormat, backupPassword: String) -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val extras = LocalNoteSunColors.current
    var selectedFormat by remember { mutableStateOf(defaultFormat) }
    var backupPassword by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = cs.background,
        tonalElevation = 0.dp,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 26.dp)
        ) {
            Text(
                text = "Export $itemCount item${if (itemCount == 1) "" else "s"}",
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                color = cs.onSurface
            )
            Text(
                text = "Save directly to a device folder you choose. Existing files are never silently overwritten.",
                style = MaterialTheme.typography.bodySmall,
                color = cs.onSurfaceVariant
            )

            if (includesSensitive && selectedFormat != ExportFormat.ENCRYPTED_ZIP) {
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(extras.warning.copy(alpha = 0.12f))
                        .border(1.dp, extras.warning.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                        .padding(12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(Icons.Rounded.WarningAmber, null, tint = extras.warning, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Security Warning: Exporting passwords, API keys, or credentials in ${selectedFormat.label} saves them unencrypted. Choose Encrypted Backup ZIP for password-protected storage.",
                        style = MaterialTheme.typography.bodySmall,
                        color = cs.onSurface
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            Text("CHOOSE FORMAT", style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)
            Spacer(modifier = Modifier.height(8.dp))

            ExportFormat.entries.chunked(2).forEach { pair ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    pair.forEach { format ->
                        val active = selectedFormat == format
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (active) cs.primary else cs.surfaceVariant.copy(alpha = 0.6f))
                                .border(1.dp, if (active) cs.primary else cs.outline, RoundedCornerShape(14.dp))
                                .clickable {
                                    selectedFormat = format
                                    errorMsg = null
                                }
                                .padding(horizontal = 12.dp, vertical = 12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = ".${format.extension}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (active) cs.onPrimary.copy(alpha = 0.78f) else cs.onSurfaceVariant
                                )
                                if (format == ExportFormat.ENCRYPTED_ZIP) {
                                    Icon(
                                        Icons.Rounded.Lock,
                                        null,
                                        tint = if (active) cs.onPrimary else extras.success,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = format.label,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (active) cs.onPrimary else cs.onSurface,
                                maxLines = 1
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            if (selectedFormat == ExportFormat.ENCRYPTED_ZIP) {
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = backupPassword,
                    onValueChange = { backupPassword = it; errorMsg = null },
                    label = { Text("Archive Encryption Password (min 6 chars)") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Uses PBKDF2-HMAC-SHA256 + AES-256-GCM. Includes RECOVERY_README.txt inside the archive.",
                    style = MaterialTheme.typography.labelSmall,
                    color = cs.onSurfaceVariant
                )
            }

            if (errorMsg != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(errorMsg!!, style = MaterialTheme.typography.bodySmall, color = cs.error)
            }

            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = {
                    if (selectedFormat == ExportFormat.ENCRYPTED_ZIP && backupPassword.length < 6) {
                        errorMsg = "Enter a backup password with at least 6 characters."
                    } else {
                        onProceedExport(selectedFormat, backupPassword)
                    }
                },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = cs.primary, contentColor = cs.onPrimary)
            ) {
                Text(
                    if (includesSensitive) "Verify PIN & Choose Destination" else "Choose Export Destination",
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }
    }
}
