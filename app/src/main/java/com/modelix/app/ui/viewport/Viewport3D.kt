package com.modelix.app.ui.viewport

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.modelix.app.core.scene.ObjectId
import com.modelix.app.core.scene.SceneState
import com.modelix.app.ui.editor.SelectedObjectSummary
import com.modelix.app.ui.theme.ModelixPurple
import com.modelix.app.ui.theme.ModelixViewport

@Composable
fun Viewport3D(
    sceneState: SceneState,
    selectedObject: SelectedObjectSummary?,
    onSelectObject: (ObjectId) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .background(ModelixViewport)
            .pointerInput(sceneState.selectedObjectIds) {
                detectTapGestures {
                    selectedObject?.id?.let(onSelectObject)
                }
            }
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF11151B), Color(0xFF050608))
                )
            )

            val gridColor = Color.White.copy(alpha = 0.055f)
            val spacing = 42.dp.toPx()
            var x = -size.width
            while (x < size.width * 2f) {
                drawLine(
                    color = gridColor,
                    start = Offset(x, 0f),
                    end = Offset(x + size.height * 0.45f, size.height),
                    strokeWidth = 1f
                )
                x += spacing
            }
            var y = size.height * 0.1f
            while (y < size.height) {
                drawLine(
                    color = gridColor,
                    start = Offset(0f, y),
                    end = Offset(size.width, y - size.width * 0.18f),
                    strokeWidth = 1f
                )
                y += spacing
            }

            val center = Offset(size.width * 0.55f, size.height * 0.48f)
            val body = Size(size.width * 0.34f, size.height * 0.22f)
            val deck = Path().apply {
                moveTo(center.x - body.width * 0.85f, center.y + body.height * 0.52f)
                lineTo(center.x + body.width * 0.85f, center.y + body.height * 0.46f)
                lineTo(center.x + body.width * 0.55f, center.y + body.height * 0.72f)
                lineTo(center.x - body.width * 1.05f, center.y + body.height * 0.78f)
                close()
            }
            drawPath(deck, Color(0xFF5B3B20))

            val house = Path().apply {
                moveTo(center.x - body.width * 0.55f, center.y - body.height * 0.35f)
                lineTo(center.x + body.width * 0.38f, center.y - body.height * 0.45f)
                lineTo(center.x + body.width * 0.56f, center.y + body.height * 0.42f)
                lineTo(center.x - body.width * 0.50f, center.y + body.height * 0.55f)
                close()
            }
            drawPath(
                path = house,
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFFA66E3A), Color(0xFF2F1A10)),
                    start = Offset(center.x - body.width, center.y),
                    end = Offset(center.x + body.width, center.y)
                )
            )

            val roof = Path().apply {
                moveTo(center.x - body.width * 0.68f, center.y - body.height * 0.38f)
                lineTo(center.x - body.width * 0.15f, center.y - body.height * 0.86f)
                lineTo(center.x + body.width * 0.58f, center.y - body.height * 0.50f)
                lineTo(center.x + body.width * 0.40f, center.y - body.height * 0.35f)
                lineTo(center.x - body.width * 0.54f, center.y - body.height * 0.27f)
                close()
            }
            drawPath(roof, Color(0xFF20242A))
            drawPath(roof, Color.White.copy(alpha = 0.18f), style = Stroke(1.2.dp.toPx()))

            drawRoundRect(
                color = Color(0xFFFFC06A).copy(alpha = 0.52f),
                topLeft = Offset(center.x - body.width * 0.38f, center.y - body.height * 0.17f),
                size = Size(body.width * 0.32f, body.height * 0.48f),
                cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
            )
            drawRoundRect(
                color = Color(0xFFFFC06A).copy(alpha = 0.45f),
                topLeft = Offset(center.x + body.width * 0.03f, center.y - body.height * 0.23f),
                size = Size(body.width * 0.26f, body.height * 0.56f),
                cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
            )

            val selectionTop = Offset(center.x + body.width * 0.18f, center.y - body.height * 0.35f)
            val selectionSize = Size(body.width * 0.38f, body.height * 0.88f)
            drawRoundRect(
                color = Color(0xFFFFA726),
                topLeft = selectionTop,
                size = selectionSize,
                cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
                style = Stroke(width = 2.dp.toPx())
            )

            val axisOrigin = Offset(selectionTop.x + selectionSize.width * 0.55f, selectionTop.y + selectionSize.height * 0.42f)
            drawAxisArrow(axisOrigin, Offset(axisOrigin.x + 86.dp.toPx(), axisOrigin.y), Color(0xFFFF2E2E))
            drawAxisArrow(axisOrigin, Offset(axisOrigin.x, axisOrigin.y - 94.dp.toPx()), Color(0xFF12D85F))
            drawAxisArrow(axisOrigin, Offset(axisOrigin.x - 58.dp.toPx(), axisOrigin.y + 16.dp.toPx()), Color(0xFF3388FF))
        }

        StatsCard(
            objectCount = sceneState.objects.size,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(start = 20.dp, top = 18.dp)
        )
        CameraControl(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 24.dp, bottom = 24.dp)
        )
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawAxisArrow(
    start: Offset,
    end: Offset,
    color: Color
) {
    drawLine(color = color, start = start, end = end, strokeWidth = 3.dp.toPx())
    drawCircle(color = color, radius = 5.dp.toPx(), center = end)
}

@Composable
private fun StatsCard(
    objectCount: Int,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Color.Black.copy(alpha = 0.36f))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        StatLine("Objects", objectCount.toString())
        StatLine("Vertices", "1.2M")
        StatLine("Faces", "2.4M")
    }
}

@Composable
private fun StatLine(label: String, value: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = label,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 12.sp,
            modifier = Modifier.width(72.dp)
        )
        Text(
            text = value,
            color = Color.White,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun CameraControl(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(76.dp)
            .clip(CircleShape)
            .background(Color.Black.copy(alpha = 0.36f))
            .border(1.dp, Color.White.copy(alpha = 0.22f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.86f))
        )
        Text("^", modifier = Modifier.align(Alignment.TopCenter).offset(y = 5.dp), color = Color.White)
        Text("v", modifier = Modifier.align(Alignment.BottomCenter).offset(y = (-5).dp), color = Color.White)
        Text("<", modifier = Modifier.align(Alignment.CenterStart).offset(x = 9.dp), color = Color.White)
        Text(">", modifier = Modifier.align(Alignment.CenterEnd).offset(x = (-9).dp), color = Color.White)
    }
}
