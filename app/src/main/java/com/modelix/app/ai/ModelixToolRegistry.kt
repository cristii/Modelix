package com.modelix.app.ai

class ModelixToolRegistry {
    val tools: List<ModelixTool> = listOf(
        ModelixTool(
            name = "create_primitive",
            description = "Create a primitive object in the scene.",
            parameters = listOf(
                ModelixToolParameter("kind", "string", "cube, sphere, cylinder, or plane.", true),
                ModelixToolParameter("name", "string", "Optional object name.", false),
                ModelixToolParameter("colorHex", "string", "Optional #RRGGBB material color.", false)
            )
        ),
        ModelixTool(
            name = "select_object",
            description = "Select an object by visible name or object id.",
            parameters = listOf(
                ModelixToolParameter("target", "string", "Object name or id.", true)
            )
        ),
        ModelixTool(
            name = "move_selected",
            description = "Move the selected object to a safe editor-space position.",
            parameters = listOf(
                ModelixToolParameter("x", "number", "Target X position.", true),
                ModelixToolParameter("y", "number", "Target Y position.", true),
                ModelixToolParameter("z", "number", "Target Z position.", true)
            )
        ),
        ModelixTool(
            name = "rotate_selected",
            description = "Rotate the selected object in degrees. Rotation is scaffolded in v1.",
            parameters = listOf(
                ModelixToolParameter("xDegrees", "number", "X rotation in degrees.", true),
                ModelixToolParameter("yDegrees", "number", "Y rotation in degrees.", true),
                ModelixToolParameter("zDegrees", "number", "Z rotation in degrees.", true)
            )
        ),
        ModelixTool(
            name = "scale_selected",
            description = "Scale the selected object with safe editor limits.",
            parameters = listOf(
                ModelixToolParameter("x", "number", "X scale.", true),
                ModelixToolParameter("y", "number", "Y scale.", true),
                ModelixToolParameter("z", "number", "Z scale.", true)
            )
        ),
        ModelixTool(
            name = "set_material",
            description = "Set material properties for the selected object or named target.",
            parameters = listOf(
                ModelixToolParameter("target", "string", "Object name, object id, or selected.", false),
                ModelixToolParameter("colorHex", "string", "Optional #RRGGBB material color.", false),
                ModelixToolParameter("roughness", "number", "Optional roughness 0.0..1.0.", false),
                ModelixToolParameter("metallic", "number", "Optional metallic 0.0..1.0.", false)
            )
        ),
        ModelixTool(
            name = "delete_selected",
            description = "Delete the selected object. Requires user confirmation.",
            parameters = emptyList()
        ),
        ModelixTool(
            name = "duplicate_selected",
            description = "Duplicate the selected object as a primitive approximation.",
            parameters = emptyList()
        )
    )

    fun hasTool(name: String): Boolean = tools.any { it.name == name }
}
