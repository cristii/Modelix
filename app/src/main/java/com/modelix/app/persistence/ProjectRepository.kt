package com.modelix.app.persistence

import com.modelix.app.core.scene.SceneState

interface ProjectRepository {
    suspend fun saveProject(sceneState: SceneState): Result<Unit>
    suspend fun loadProject(projectId: String): Result<SceneState>
}

class InMemoryProjectRepository(
    private val serializer: ProjectSerializer
) : ProjectRepository {
    private val projectFiles = mutableMapOf<String, String>()

    override suspend fun saveProject(sceneState: SceneState): Result<Unit> {
        projectFiles[sceneState.projectId] = serializer.encode(sceneState)
        return Result.success(Unit)
    }

    override suspend fun loadProject(projectId: String): Result<SceneState> {
        val raw = projectFiles[projectId]
            ?: return Result.failure(IllegalStateException("Project $projectId is not saved yet."))
        return Result.success(serializer.decode(raw))
    }
}
