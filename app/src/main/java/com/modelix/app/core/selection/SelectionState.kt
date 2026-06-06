package com.modelix.app.core.selection

import com.modelix.app.core.scene.ObjectId

data class SelectionState(
    val selectedObjectIds: Set<ObjectId>,
    val selectionMode: SelectionMode
)

enum class SelectionMode {
    Object,
    Vertex,
    Edge,
    Face
}
