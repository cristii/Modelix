package com.modelix.app.geometry

import com.modelix.app.core.scene.MeshId
import com.modelix.app.core.scene.Vec2
import com.modelix.app.core.scene.Vec3

data class MeshData(
    val id: MeshId,
    val name: String,
    val vertices: List<Vec3>,
    val normals: List<Vec3>,
    val uvs: List<Vec2>,
    val indices: List<Int>
)
