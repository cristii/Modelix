package com.modelix.app.ai

data class AiModelConfig(
    val modelPath: String?,
    val backend: AiBackend = AiBackend.CPU,
    val enabled: Boolean = false
) {
    val modeLabel: String
        get() = if (enabled && !modelPath.isNullOrBlank()) "Local" else "Fake"
}

enum class AiBackend {
    CPU,
    GPU
}
