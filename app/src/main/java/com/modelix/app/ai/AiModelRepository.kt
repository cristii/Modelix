package com.modelix.app.ai

interface AiModelRepository {
    suspend fun getConfig(): AiModelConfig
    suspend fun setModelPath(path: String)
    suspend fun clearModel()
    suspend fun setBackend(backend: AiBackend)
}

class InMemoryAiModelRepository : AiModelRepository {
    private var config = AiModelConfig(modelPath = null)

    override suspend fun getConfig(): AiModelConfig = config

    override suspend fun setModelPath(path: String) {
        config = config.copy(
            modelPath = path,
            enabled = path.isNotBlank()
        )
        // TODO: Persist selected model URI/path and backend with DataStore.
    }

    override suspend fun clearModel() {
        config = config.copy(
            modelPath = null,
            enabled = false
        )
    }

    override suspend fun setBackend(backend: AiBackend) {
        config = config.copy(backend = backend)
    }
}
