package com.modelix.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Redo
import androidx.compose.material.icons.filled.Undo
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.modelix.app.ui.theme.ModelixPurple

@Composable
fun ModelixTopBar(
    projectName: String,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding(),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = { }) {
            Icon(Icons.Default.Menu, contentDescription = "Menu")
        }
        ModelixLogo(Modifier.size(30.dp))
        Text(
            text = "Modelix",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
        Spacer(Modifier.width(10.dp))
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = projectName,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 15.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Icon(
                imageVector = Icons.Default.KeyboardArrowDown,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        IconButton(onClick = onUndo) {
            Icon(Icons.Default.Undo, contentDescription = "Undo")
        }
        IconButton(onClick = onRedo) {
            Icon(Icons.Default.Redo, contentDescription = "Redo")
        }
        IconButton(onClick = { }) {
            Icon(Icons.Default.MoreVert, contentDescription = "More")
        }
    }
}

@Composable
private fun ModelixLogo(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val top = Path().apply {
            moveTo(w * 0.5f, 0f)
            lineTo(w, h * 0.25f)
            lineTo(w * 0.5f, h * 0.5f)
            lineTo(0f, h * 0.25f)
            close()
        }
        val left = Path().apply {
            moveTo(0f, h * 0.25f)
            lineTo(w * 0.5f, h * 0.5f)
            lineTo(w * 0.5f, h)
            lineTo(0f, h * 0.72f)
            close()
        }
        val right = Path().apply {
            moveTo(w, h * 0.25f)
            lineTo(w * 0.5f, h * 0.5f)
            lineTo(w * 0.5f, h)
            lineTo(w, h * 0.72f)
            close()
        }
        drawPath(top, Brush.linearGradient(listOf(ModelixPurple, androidx.compose.ui.graphics.Color(0xFF9F8BFF))))
        drawPath(left, androidx.compose.ui.graphics.Color(0xFF5739D6))
        drawPath(right, androidx.compose.ui.graphics.Color(0xFF3920A1))
        drawLine(
            color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.35f),
            start = Offset(0f, h * 0.25f),
            end = Offset(w, h * 0.25f),
            strokeWidth = 1.dp.toPx()
        )
        drawPath(top, androidx.compose.ui.graphics.Color.White.copy(alpha = 0.35f), style = Stroke(1.dp.toPx()))
    }
}
