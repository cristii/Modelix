package com.modelix.app.geometry

import com.modelix.app.core.scene.Vec3

object Normals {
    fun faceNormal(a: Vec3, b: Vec3, c: Vec3): Vec3 {
        val ux = b.x - a.x
        val uy = b.y - a.y
        val uz = b.z - a.z
        val vx = c.x - a.x
        val vy = c.y - a.y
        val vz = c.z - a.z
        return Vec3(
            x = uy * vz - uz * vy,
            y = uz * vx - ux * vz,
            z = ux * vy - uy * vx
        )
    }
}
