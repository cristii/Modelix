package com.modelix.app.ui.sheets

import com.modelix.app.core.scene.ObjectKind

data class AddObjectSheetState(
    val availablePrimitives: List<ObjectKind> = listOf(
        ObjectKind.Cube,
        ObjectKind.Sphere,
        ObjectKind.Cylinder,
        ObjectKind.Plane
    )
)
