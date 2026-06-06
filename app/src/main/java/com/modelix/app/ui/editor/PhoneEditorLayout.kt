package com.modelix.app.ui.editor

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.modelix.app.core.scene.ColorRgba
import com.modelix.app.core.scene.EditorMode
import com.modelix.app.core.scene.EditorTool
import com.modelix.app.core.scene.ObjectKind
import com.modelix.app.ui.components.AiCommandBar
import com.modelix.app.ui.components.InspectorCard
import com.modelix.app.ui.components.ModeTabs
import com.modelix.app.ui.components.ModelixTopBar
import com.modelix.app.ui.components.TransformToolbar
import com.modelix.app.ui.theme.ModelixViewport
import com.modelix.app.ui.viewport.Viewport3D

@Composable
fun PhoneEditorLayout(
    state: EditorUiState,
    onEvent: (EditorUiEvent) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(ModelixViewport)
                .navigationBarsPadding()
        ) {
            ModelixTopBar(
                projectName = state.scene.projectName,
                onUndo = { onEvent(EditorUiEvent.Undo) },
                onRedo = { onEvent(EditorUiEvent.Redo) }
            )
            Viewport3D(
                modifier = Modifier.weight(1f),
                sceneState = state.scene,
                selectedObject = state.selectedObjectSummary,
                onSelectObject = { onEvent(EditorUiEvent.SelectObject(it)) }
            )
            ModeTabs(
                activeMode = state.scene.activeMode,
                onModeSelected = { mode: EditorMode -> onEvent(EditorUiEvent.SetActiveMode(mode)) },
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)
            )
            TransformToolbar(
                activeTool = state.scene.activeTool,
                onToolSelected = { tool: EditorTool -> onEvent(EditorUiEvent.SetActiveTool(tool)) },
                modifier = Modifier.padding(horizontal = 14.dp)
            )
            InspectorCard(
                selectedObject = state.selectedObjectSummary,
                errorMessage = state.errorMessage,
                onDarkWood = {
                    onEvent(
                        EditorUiEvent.SetSelectedMaterialColor(
                            color = ColorRgba(0.19f, 0.10f, 0.05f),
                            materialName = "Dark Wood"
                        )
                    )
                },
                onNudge = {
                    onEvent(
                        EditorUiEvent.TransformSelected(
                            com.modelix.app.core.scene.TransformDelta(
                                position = com.modelix.app.core.scene.Vec3(0.1f, 0f, 0f)
                            )
                        )
                    )
                },
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
            )
            AiCommandBar(
                preview = state.commandPreview,
                isBusy = state.isAiBusy,
                modelConfig = state.aiModelConfig,
                modelStatus = state.aiModelStatus,
                onSubmit = { onEvent(EditorUiEvent.SubmitAiCommand(it)) },
                onApplyPreview = { onEvent(EditorUiEvent.ApplyAiPreview) },
                onCancelPreview = { onEvent(EditorUiEvent.CancelAiPreview) },
                onAddCube = { onEvent(EditorUiEvent.AddPrimitive(ObjectKind.Cube)) },
                onSetModelPath = { onEvent(EditorUiEvent.SetLocalModelPath(it)) },
                onClearModel = { onEvent(EditorUiEvent.ClearLocalModel) },
                onBackendSelected = { onEvent(EditorUiEvent.SetAiBackend(it)) },
                modifier = Modifier.padding(start = 14.dp, end = 14.dp, bottom = 12.dp)
            )
        }
    }
}
