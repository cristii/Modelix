package com.modelix.app.core.scene

data class SceneState(
    val projectId: String,
    val projectName: String,
    val objects: Map<ObjectId, SceneObject>,
    val rootObjectIds: List<ObjectId>,
    val selectedObjectIds: Set<ObjectId>,
    val materials: Map<MaterialId, MaterialDef>,
    val activeMode: EditorMode,
    val activeTool: EditorTool,
    val camera: CameraState,
    val environment: EnvironmentState,
    val dirty: Boolean
) {
    val selectedObject: SceneObject?
        get() = selectedObjectIds.firstOrNull()?.let(objects::get)

    val selectedMaterial: MaterialDef?
        get() = selectedObject?.materialId?.let(materials::get)
}
