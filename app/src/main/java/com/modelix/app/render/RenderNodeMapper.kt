package com.modelix.app.render

import com.modelix.app.core.scene.MaterialId
import com.modelix.app.core.scene.MeshId
import com.modelix.app.core.scene.ObjectKind
import com.modelix.app.core.scene.SceneObject
import com.modelix.app.core.scene.Transform

data class RenderNodeSpec(
    val id: String,
    val kind: ObjectKind,
    val transform: Transform,
    val meshId: MeshId?,
    val materialId: MaterialId?,
    val visible: Boolean
)

class RenderNodeMapper {
    fun toRenderNode(object3d: SceneObject): RenderNodeSpec {
        return RenderNodeSpec(
            id = object3d.id.value,
            kind = object3d.kind,
            transform = object3d.transform,
            meshId = object3d.meshId,
            materialId = object3d.materialId,
            visible = object3d.visible
        )
    }
}
