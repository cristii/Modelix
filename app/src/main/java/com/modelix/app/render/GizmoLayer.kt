package com.modelix.app.render

import com.modelix.app.core.scene.EditorTool
import com.modelix.app.core.scene.ObjectId

data class GizmoLayer(
    val selectedObjectIds: Set<ObjectId>,
    val activeTool: EditorTool
)
