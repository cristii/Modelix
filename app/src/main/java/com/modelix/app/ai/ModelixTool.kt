package com.modelix.app.ai

data class ModelixTool(
    val name: String,
    val description: String,
    val parameters: List<ModelixToolParameter>
)

data class ModelixToolParameter(
    val name: String,
    val type: String,
    val description: String,
    val required: Boolean
)
