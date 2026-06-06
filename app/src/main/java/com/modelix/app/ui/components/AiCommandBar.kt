package com.modelix.app.ui.components

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.modelix.app.ai.AiBackend
import com.modelix.app.ai.AiCommandPreview
import com.modelix.app.ai.AiModelConfig
import com.modelix.app.ai.CommandRisk
import com.modelix.app.ui.theme.ModelixPurple

@Composable
fun AiCommandBar(
    preview: AiCommandPreview?,
    isBusy: Boolean,
    modelConfig: AiModelConfig,
    modelStatus: String,
    onSubmit: (String) -> Unit,
    onApplyPreview: () -> Unit,
    onCancelPreview: () -> Unit,
    onAddCube: () -> Unit,
    onSetModelPath: (String) -> Unit,
    onClearModel: () -> Unit,
    onBackendSelected: (AiBackend) -> Unit,
    modifier: Modifier = Modifier
) {
    var text by remember { mutableStateOf("Make the walls dark wood") }
    val modelPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        uri?.let { onSetModelPath(it.toString()) }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clipAndPanel()
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Default.AutoAwesome,
                contentDescription = null,
                tint = ModelixPurple
            )
            Text(
                text = "AI Command",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f)
            )
            ModePill(modelConfig.modeLabel)
            IconButton(onClick = onAddCube) {
                Icon(Icons.Default.Add, contentDescription = "Add cube")
            }
        }

        LocalModelPanel(
            modelConfig = modelConfig,
            modelStatus = modelStatus,
            onSelectModel = { modelPicker.launch(arrayOf("*/*")) },
            onClearModel = onClearModel,
            onBackendSelected = onBackendSelected
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 54.dp),
                singleLine = true,
                placeholder = { Text("Make the walls dark wood") },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = { onSubmit(text) }),
                trailingIcon = {
                    Icon(Icons.Default.Mic, contentDescription = "Voice command")
                }
            )
            FilledTonalButton(
                onClick = { onSubmit(text) },
                enabled = !isBusy
            ) {
                Icon(Icons.Default.Send, contentDescription = "Send")
            }
        }

        if (preview != null) {
            AiPreviewCard(
                preview = preview,
                onApplyPreview = onApplyPreview,
                onCancelPreview = onCancelPreview
            )
        }
    }
}

@Composable
private fun LocalModelPanel(
    modelConfig: AiModelConfig,
    modelStatus: String,
    onSelectModel: () -> Unit,
    onClearModel: () -> Unit,
    onBackendSelected: (AiBackend) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White.copy(alpha = 0.035f), RoundedCornerShape(16.dp))
            .border(1.dp, Color.White.copy(alpha = 0.07f), RoundedCornerShape(16.dp))
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Local Model",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = modelConfig.modelPath ?: "No .litertlm model selected",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            BackendButton(
                label = "CPU",
                selected = modelConfig.backend == AiBackend.CPU,
                onClick = { onBackendSelected(AiBackend.CPU) }
            )
            BackendButton(
                label = "GPU",
                selected = modelConfig.backend == AiBackend.GPU,
                onClick = { onBackendSelected(AiBackend.GPU) }
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(
                onClick = onSelectModel,
                modifier = Modifier.weight(1f)
            ) {
                Text("Select .litertlm", maxLines = 1)
            }
            TextButton(onClick = onClearModel) {
                Text("Clear")
            }
        }
        Text(
            text = modelStatus,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 11.sp,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun BackendButton(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    TextButton(
        onClick = onClick,
        modifier = Modifier.widthIn(min = 42.dp),
        colors = ButtonDefaults.textButtonColors(
            containerColor = if (selected) ModelixPurple.copy(alpha = 0.25f) else Color.Transparent,
            contentColor = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
        )
    ) {
        Text(label, fontSize = 11.sp)
    }
}

@Composable
private fun AiPreviewCard(
    preview: AiCommandPreview,
    onApplyPreview: () -> Unit,
    onCancelPreview: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White.copy(alpha = 0.04f), RoundedCornerShape(14.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "AI understood:",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = "\"${preview.userPrompt}\"",
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = if (preview.isRejected) {
                preview.rejectedReason ?: preview.summary
            } else {
                "Planned actions:"
            },
            color = if (preview.isRejected) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 12.sp
        )
        preview.plannedActions.forEachIndexed { index, action ->
            Text(
                text = "${index + 1}. $action",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 12.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (preview.risk == CommandRisk.Destructive || preview.requiresConfirmation) {
            Text(
                text = "Destructive action requires confirmation.",
                color = MaterialTheme.colorScheme.tertiary,
                fontSize = 12.sp
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onCancelPreview) {
                Text("Cancel")
            }
            if (!preview.isRejected && preview.proposedCommands.isNotEmpty()) {
                TextButton(onClick = onApplyPreview) {
                    Text(if (preview.requiresConfirmation) "Confirm" else "Apply")
                }
            }
        }
    }
}

@Composable
private fun ModePill(text: String) {
    Text(
        text = text,
        modifier = Modifier
            .background(ModelixPurple.copy(alpha = 0.18f), RoundedCornerShape(999.dp))
            .padding(horizontal = 10.dp, vertical = 5.dp),
        color = Color.White,
        fontSize = 11.sp,
        fontWeight = FontWeight.SemiBold
    )
}

private fun Modifier.clipAndPanel(): Modifier {
    return this
        .background(Color(0xF2181B21), RoundedCornerShape(24.dp))
        .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(24.dp))
}
