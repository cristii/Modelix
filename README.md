# Modelix

Modelix is a touch-first 3D modelling app prototype for Android. This first implementation focuses on the mobile editor shell, command-driven scene state, and scaffolding for rendering, persistence, and AI-assisted modelling.

## Current Features

- Kotlin Android app with Jetpack Compose and Material 3.
- Dark phone-first editor UI with purple active states.
- Canvas-based 3D viewport mock with grid, tiny-house model, selection outline, transform axes, stats card, and camera control.
- Object, Edit, and Material mode tabs.
- Bottom transform toolbar for Select, Move, Rotate, Scale, and Add.
- Selected object inspector card with transform readout and material pill.
- AI command bar with a fake AI engine that returns safe command previews.
- Local AI / function-calling scaffold for `.litertlm` model selection.
- Command flow from UI event to `EditorCommand` to `SceneState` update.

## Project Structure

```text
app/src/main/java/com/modelix/app/
  MainActivity.kt
  ModelixApp.kt
  di/                 App graph and dependency wiring
  ui/                 Compose editor, viewport, components, sheets, theme
  core/               Scene models, commands, selection, history
  render/             Renderer abstraction and render-node mapping
  geometry/           Mesh data and primitive scaffolding
  persistence/        Project file, serializer, repository scaffolding
  ai/                 AI engine, fake implementation, tools, validation
```

## Build

Open this `modelix/` directory in Android Studio and run the `app` configuration, or build from the command line:

```bash
gradle -p modelix :app:assembleDebug
```

If you use a Gradle wrapper later, run:

```bash
./gradlew :app:assembleDebug
```

## Specs

The engineering spec lives one directory above this app at `../technical_blueprint.md`.

The visual reference lives at `../mobile_design.png`. The current UI follows its phone-first hierarchy: top editor bar, dominant viewport, floating stats and camera controls, segmented mode tabs, bottom transform toolbar, selected-object card, and AI command input.

## Local AI / Function Calling

Modelix has two AI modes:

- Fake mode: active when no model is selected. It returns deterministic sample previews so the command preview and safe-apply flow can be tested without a model.
- Local mode: active when the AI panel has a selected `.litertlm` model URI/path. `LocalLiteRtAiEngine` builds a Modelix prompt, exposes tool definitions, and keeps a compile-safe LiteRT-LM runtime boundary ready.

Use the AI Command card's Local Model section to select a `.litertlm` file with Android's document picker. The current repository stores the selected URI/path in memory only; DataStore persistence and model-file permission handling are TODOs.

The local model is instructed to return compact JSON-like tool calls:

```json
{
  "tool_calls": [
    {
      "name": "set_material",
      "arguments": {
        "target": "selected",
        "colorHex": "#5A331A",
        "roughness": 0.55,
        "metallic": 0.0
      }
    }
  ]
}
```

Supported v1 tools are `create_primitive`, `select_object`, `move_selected`, `rotate_selected`, `scale_selected`, `set_material`, `delete_selected`, and `duplicate_selected`. Tool calls are parsed, validated, converted to `EditorCommand`s, previewed, then applied through the command bus. The model never mutates `SceneState` directly.

Current limitations:

- LiteRT-LM engine initialization is scaffolded but not active in this build.
- Selected model URI/path storage is in memory only.
- Rotation remains a placeholder command until transform math supports Euler-to-quaternion updates.
- Roughness and metallic are supported in the material command path, but the visual material editor remains minimal.

Next AI milestone: fine-tune FunctionGemma 270M on Modelix-specific commands and wire the LiteRT-LM runtime adapter once the API is pinned in CI.

## Next Milestones

- Replace the Compose viewport mock with a SceneView/Filament renderer behind `ModelixRenderer`.
- Add real save/load for `.modelix` project files.
- Expand undo/redo to restore deleted object graphs and command metadata.
- Add an object add sheet with cube, sphere, cylinder, and plane choices.
- Add tests for `SceneReducer`, AI validation, serializer behavior, and phone layout goldens.
