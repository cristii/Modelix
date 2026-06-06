package com.modelix.app.core.scene

enum class ObjectKind {
    Empty,
    Cube,
    Sphere,
    Cylinder,
    Plane,
    Mesh,
    ImportedModel,
    Light,
    Camera,
    Text3D
}

enum class EditorTool {
    Select,
    Move,
    Rotate,
    Scale,
    Add,
    Measure
}

enum class EditorMode {
    Object,
    Edit,
    Material
}
