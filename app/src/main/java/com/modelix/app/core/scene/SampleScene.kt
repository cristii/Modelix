package com.modelix.app.core.scene

object SampleScene {
    fun tinyHouse(): SceneState {
        val wood = MaterialDef(
            id = MaterialId("mat_wood_panel"),
            name = "Wood Panel",
            baseColor = ColorRgba(0.62f, 0.39f, 0.18f),
            roughness = 0.42f,
            metallic = 0f
        )
        val glass = MaterialDef(
            id = MaterialId("mat_warm_glass"),
            name = "Warm Glass",
            baseColor = ColorRgba(0.86f, 0.66f, 0.36f, 0.72f),
            roughness = 0.18f,
            metallic = 0f,
            alpha = 0.72f
        )
        val roofMaterial = MaterialDef(
            id = MaterialId("mat_charcoal_roof"),
            name = "Charcoal Roof",
            baseColor = ColorRgba(0.11f, 0.12f, 0.13f),
            roughness = 0.64f,
            metallic = 0.05f
        )

        val walls = SceneObject(
            id = ObjectId("obj_walls"),
            name = "Walls",
            kind = ObjectKind.Cube,
            transform = Transform(
                position = Vec3(2.45f, 0f, -1.30f),
                rotation = Quat(y = 0.707f, w = 0.707f),
                scale = Vec3(1f, 1f, 1f)
            ),
            materialId = wood.id
        )
        val roof = SceneObject(
            id = ObjectId("obj_roof"),
            name = "Roof",
            kind = ObjectKind.Mesh,
            transform = Transform(
                position = Vec3(2.1f, 1.2f, -1.1f),
                rotation = Quat(w = 1f),
                scale = Vec3(1.25f, 0.55f, 1.1f)
            ),
            materialId = roofMaterial.id
        )
        val windows = SceneObject(
            id = ObjectId("obj_windows"),
            name = "Windows",
            kind = ObjectKind.Plane,
            transform = Transform(
                position = Vec3(2.2f, 0.25f, -1.24f),
                scale = Vec3(1.4f, 0.8f, 1f)
            ),
            materialId = glass.id
        )

        return SceneState(
            projectId = "project_001",
            projectName = "Tiny House",
            objects = listOf(walls, roof, windows).associateBy { it.id },
            rootObjectIds = listOf(walls.id, roof.id, windows.id),
            selectedObjectIds = setOf(walls.id),
            materials = listOf(wood, glass, roofMaterial).associateBy { it.id },
            activeMode = EditorMode.Object,
            activeTool = EditorTool.Select,
            camera = CameraState(),
            environment = EnvironmentState(),
            dirty = false
        )
    }
}
