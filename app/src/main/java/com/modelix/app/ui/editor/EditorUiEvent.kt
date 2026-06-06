package com.modelix.app.ui.editor

import com.modelix.app.ai.AiBackend
import com.modelix.app.core.scene.ColorRgba
import com.modelix.app.core.scene.EditorMode
import com.modelix.app.core.scene.EditorTool
import com.modelix.app.core.scene.ObjectId
import com.modelix.app.core.scene.ObjectKind
import com.modelix.app.core.scene.TransformDelta

sealed interface EditorUiEvent {
    data class SelectObject(val objectId: ObjectId) : EditorUiEvent
    data class SetActiveTool(val tool: EditorTool) : EditorUiEvent
    data class SetActiveMode(val mode: EditorMode) : EditorUiEvent
    data class AddPrimitive(val kind: ObjectKind) : EditorUiEvent
    data class TransformSelected(val delta: TransformDelta) : EditorUiEvent
    data class SetSelectedMaterialColor(
        val color: ColorRgba,
        val materialName: String
    ) : EditorUiEvent

    data class SubmitAiCommand(val text: String) : EditorUiEvent
    data class SetLocalModelPath(val path: String) : EditorUiEvent
    data class SetAiBackend(val backend: AiBackend) : EditorUiEvent
    data object ApplyAiPreview : EditorUiEvent
    data object CancelAiPreview : EditorUiEvent
    data object ClearLocalModel : EditorUiEvent
    data object Undo : EditorUiEvent
    data object Redo : EditorUiEvent
}
