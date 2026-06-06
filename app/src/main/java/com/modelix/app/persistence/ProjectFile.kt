package com.modelix.app.persistence

import com.modelix.app.core.scene.MaterialDef
import com.modelix.app.core.scene.MaterialId
import com.modelix.app.core.scene.ObjectId
import com.modelix.app.core.scene.SceneObject

data class ProjectFile(
    val format: String = "modelix-project",
    val version: Int = 1,
    val project: ProjectInfo,
    val scene: ProjectScene,
    val materials: Map<MaterialId, MaterialDef>,
    val assets: Map<String, String> = emptyMap()
)

data class ProjectInfo(
    val id: String,
    val name: String
)

data class ProjectScene(
    val rootObjectIds: List<ObjectId>,
    val objects: Map<ObjectId, SceneObject>
)
