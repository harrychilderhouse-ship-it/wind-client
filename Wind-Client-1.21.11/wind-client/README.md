# Wind Client

A modular Fabric utility client for Minecraft 1.21.11 (client-side only, Yarn mappings).

## What's in it
- **Event bus** (`TickEvent`, `Render2DEvent`, `KeyEvent`)
- **Typed settings** (Boolean, Number, Mode, Color, Keybind) saved to `config/wind/<name>.json`
- **Chat commands** (never sent to the server): `.config save|load <name>`, `.config list`, `.gui`, `.hud`, `.help`
- **Render utilities** built on `DrawContext` (rounded rects, shadows, gradients, scissor, circles) and
  frame-rate independent exponential easing (`Animation`)
- **ClickGUI** (Right Shift): category panels, toggle switches, sliders, mode selectors, HSV color pickers, keybind listeners.
  Left click toggles, right click expands a module's settings, mouse wheel scrolls a panel.
- **HudEditor** (button in the ClickGUI, or `.hud`): drag HUD elements; positions are saved.
- **Modules**
  - Render: Fullbright, Zoom (key C)
  - Player: FastPlace
  - Movement: Sprint
  - Client: Watermark, ArrayList, TargetCard (HUD), Theme (accent colors)

## Build
You need JDK 21 and a recent Gradle (Loom 1.14 wants Gradle 9.x; use the latest).

```
gradle wrapper --gradle-version latest   # one-time, creates ./gradlew
./gradlew build                          # jar ends up in build/libs/
./gradlew runClient                      # launches Minecraft with the mod for testing
```

Drop the jar into your `mods` folder together with Fabric Loader and Fabric API.

## Adding a module
1. Create a class in `dev/wind/module/modules/` extending `Module` (or `HudModule` for a movable HUD element).
2. Add settings with `add(new BooleanSetting(...))` etc. They appear in the GUI and the config automatically.
3. Register it in the `ModuleManager` constructor.

## Not built yet
3D world-space overlays (entity boxes, tracers, trajectories, breadcrumbs), Freecam, and the mixin-based
visuals (ViewModel, NoRender) need the 1.21.11 world-render API and are best added once the base
project compiles on your machine.

## Notes
- 1.21.11 is the last Yarn-mapped release. Minecraft 26.1+ needs Mojang mappings
  (`./gradlew migrateMappings --mappings "net.minecraft:mappings:1.21.11"`) and renamed Fabric API classes.
- This project has not been compiled by the author. If Gradle or javac reports an error, send it over.
