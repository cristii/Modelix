package com.modelix.app.geometry

import com.modelix.app.core.scene.MeshId
import com.modelix.app.core.scene.ObjectKind
import com.modelix.app.core.scene.Vec2
import com.modelix.app.core.scene.Vec3

object PrimitiveFactory {
    fun createPreviewMesh(kind: ObjectKind, id: MeshId): MeshData {
        return when (kind) {
            ObjectKind.Cube -> cube(id)
            ObjectKind.Plane -> plane(id)
            else -> cube(id)
        }
    }

    private fun cube(id: MeshId): MeshData {
        val vertices = listOf(
            Vec3(-0.5f, -0.5f, -0.5f),
            Vec3(0.5f, -0.5f, -0.5f),
            Vec3(0.5f, 0.5f, -0.5f),
            Vec3(-0.5f, 0.5f, -0.5f),
            Vec3(-0.5f, -0.5f, 0.5f),
            Vec3(0.5f, -0.5f, 0.5f),
            Vec3(0.5f, 0.5f, 0.5f),
            Vec3(-0.5f, 0.5f, 0.5f)
        )
        return MeshData(
            id = id,
            name = "Cube",
            vertices = vertices,
            normals = vertices.map { Vec3(0f, 1f, 0f) },
            uvs = vertices.map { Vec2() },
            indices = listOf(
                0, 1, 2, 2, 3, 0,
                4, 5, 6, 6, 7, 4,
                0, 4, 7, 7, 3, 0,
                1, 5, 6, 6, 2, 1,
                3, 2, 6, 6, 7, 3,
                0, 1, 5, 5, 4, 0
            )
        )
    }

    private fun plane(id: MeshId): MeshData {
        return MeshData(
            id = id,
            name = "Plane",
            vertices = listOf(
                Vec3(-0.5f, 0f, -0.5f),
                Vec3(0.5f, 0f, -0.5f),
                Vec3(0.5f, 0f, 0.5f),
                Vec3(-0.5f, 0f, 0.5f)
            ),
            normals = List(4) { Vec3(0f, 1f, 0f) },
            uvs = listOf(Vec2(), Vec2(1f, 0f), Vec2(1f, 1f), Vec2(0f, 1f)),
            indices = listOf(0, 1, 2, 2, 3, 0)
        )
    }
}
