package com.modelix.app.core.scene

data class SceneObject(
    val id: ObjectId,
    val name: String,
    val kind: ObjectKind,
    val parentId: ObjectId? = null,
    val childIds: List<ObjectId> = emptyList(),
    val transform: Transform = Transform(),
    val meshId: MeshId? = null,
    val materialId: MaterialId? = null,
    val visible: Boolean = true,
    val locked: Boolean = false
)
