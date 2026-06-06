package com.modelix.app.ui.components

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.ViewInAr
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.modelix.app.ui.editor.SelectedObjectSummary
import com.modelix.app.ui.theme.toComposeColor

@Composable
fun InspectorCard(
    selectedObject: SelectedObjectSummary?,
    errorMessage: String?,
    onDarkWood: () -> Unit,
    onNudge: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(26.dp))
            .background(Color(0xF2181B21))
            .border(
                width = 1.dp,
                color = Color.White.copy(alpha = 0.08f),
                shape = RoundedCornerShape(26.dp)
            )
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .width(48.dp)
                .height(4.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(Color.White.copy(alpha = 0.28f))
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(58.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.ViewInAr,
                    contentDescription = null,
                    modifier = Modifier.size(34.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = selectedObject?.name ?: "No selection",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = selectedObject?.kind?.name ?: "Tap an object",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 13.sp
                )
            }
            MaterialPill(
                selectedObject = selectedObject,
                onClick = onDarkWood
            )
        }
        TransformFields(
            selectedObject = selectedObject,
            onNudge = onNudge,
            modifier = Modifier.padding(top = 12.dp)
        )
        if (errorMessage != null) {
            Text(
                text = errorMessage,
                color = MaterialTheme.colorScheme.tertiary,
                fontSize = 12.sp,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}

@Composable
private fun MaterialPill(
    selectedObject: SelectedObjectSummary?,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .height(52.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White.copy(alpha = 0.03f))
            .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(16.dp))
            .clickable(enabled = selectedObject != null, onClick = onClick)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(CircleShape)
                .background(selectedObject?.material?.baseColor?.toComposeColor() ?: Color.DarkGray)
        )
        Spacer(Modifier.width(10.dp))
        Text(
            text = selectedObject?.material?.name ?: "Material",
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            fontSize = 13.sp
        )
        Icon(
            imageVector = Icons.Default.ChevronRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
fun TransformFields(
    selectedObject: SelectedObjectSummary?,
    onNudge: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .border(1.dp, Color.White.copy(alpha = 0.07f), RoundedCornerShape(16.dp))
            .clickable(enabled = selectedObject != null, onClick = onNudge)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        TransformGroup(
            label = "Position",
            x = selectedObject?.transform?.position?.x ?: 0f,
            y = selectedObject?.transform?.position?.y ?: 0f,
            z = selectedObject?.transform?.position?.z ?: 0f,
            modifier = Modifier.weight(1f)
        )
        TransformGroup(
            label = "Rotation",
            x = 0f,
            y = if (selectedObject != null) 90f else 0f,
            z = 0f,
            suffix = " deg",
            modifier = Modifier.weight(1f)
        )
        TransformGroup(
            label = "Scale",
            x = selectedObject?.transform?.scale?.x ?: 1f,
            y = selectedObject?.transform?.scale?.y ?: 1f,
            z = selectedObject?.transform?.scale?.z ?: 1f,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun TransformGroup(
    label: String,
    x: Float,
    y: Float,
    z: Float,
    modifier: Modifier = Modifier,
    suffix: String = ""
) {
    Column(modifier = modifier) {
        Text(
            text = label,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 11.sp,
            maxLines = 1
        )
        Text(
            text = "X ${x.formatValue()}$suffix",
            fontSize = 11.sp,
            maxLines = 1
        )
        Text(
            text = "Y ${y.formatValue()}$suffix",
            fontSize = 11.sp,
            maxLines = 1
        )
        Text(
            text = "Z ${z.formatValue()}$suffix",
            fontSize = 11.sp,
            maxLines = 1
        )
    }
}

@Composable
fun CubeWireIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val stroke = Stroke(width = 1.4.dp.toPx())
        drawRect(
            color = Color.White.copy(alpha = 0.8f),
            topLeft = Offset(size.width * 0.2f, size.height * 0.25f),
            size = Size(size.width * 0.5f, size.height * 0.5f),
            style = stroke
        )
    }
}

private fun Float.formatValue(): String {
    return "%.2f".format(this)
}
