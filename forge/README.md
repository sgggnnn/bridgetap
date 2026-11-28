# BridgeTap for Forge 1.8.9

Install `BridgeTap-1.5.0-Forge-1.8.9.jar` in the `mods` directory of a Forge
1.8.9 client (tested with 11.15.1.2318 and Java 8). Keep one BridgeTap JAR in
that instance. No separate Mixin loader is required. The Ornithe/Fabric JAR is
a separate build and is not installed in Forge.

On Lunar, ReplayMod may replace the renderer's hand-visibility field read.
BridgeTap's export-only hand override is optional when that target is absent,
so it does not abort startup. In that case, Lunar controls hand visibility
during video exports; the normal Forge target still receives the override.

The same recording library, replay GUI, free camera, click-to-POV, skin,
time controls, speed clock, per-tick inputs/CPS/velocity, settings, names,
sorting and sharing are retained. Existing `config/bridgetap` recordings and
`config/bridgetap.properties` can be copied between the two instances.

Version 1.4.4 also captures the arrival sample that used to be excluded when a
successful run ended. A 3.85-second run now reaches tick 77. If a legacy replay
is exactly one tick shorter than its saved run time, playback holds its last
known pose for that missing interval. No legacy position or telemetry is
fabricated, and larger discrepancies/truncated recordings are not extended.

## Build

Use JDK 9+ targeting Java 8 and Python 3. The original shared sources remain in
`src/main/java`. The build converts their Ornithe identifiers to Forge runtime
SRG identifiers using the bundled Calamus mapping and Forge MCP mapping;
generated sources stay under `build/forge/generated`. It compiles a separate
Forge entry point and core plugin, without Fabric metadata or dependencies.

```powershell
python scripts/build-forge.py --java-home '<JDK directory>' --minecraft '<original Minecraft 1.8.9 client.jar>' --classpath '<LWJGL.jar;authlib.jar;guava.jar>'
```

Build dependencies are downloaded from Forge Maven and Maven Central into
`build/forge`. The JAR bundles Mixin 0.8.5 with private copies of ASM 9.2 and
Guava 21, preserving Forge's own ASM 5 / Guava 17. The two FML remapper adapter
classes deliberately retain references to Forge's ASM so their bridge works.
Third-party licenses are included under `META-INF/licenses`.

Mapping source: [Ornithe Calamus](https://github.com/OrnitheMC/calamus), official
1.8.9 client identifiers to intermediary; Forge runtime mapping is downloaded
from `de.oceanlabs.mcp:mcp:1.8.9:srg`.

## Validation

The thirteen shared Java regressions run against the Forge artifact on Java 8,
including the 3.85s endpoint and legacy one-tick compatibility cases.

```powershell
python tests/check_forge_hooks.py build/forge/minecraft-srg.jar dist/BridgeTap-1.5.0-Forge-1.8.9.jar
python tests/run_forge_smoke.py --java '<Java 8 java.exe>' --javac '<JDK javac.exe>' --classpath '<Forge/Minecraft runtime libraries>'
```

The smoke test runs real Forge/LaunchWrapper discovery in an isolated temporary
game directory, applies all 13 Mixins, checks all 34 injected/accessor methods
and resolves the replay classes. It does not create a graphics context or
exercise a live world. Rendering and interaction still need an in-game check.

## Forge 1.4.5 rendering fixes

The live coordinates HUD now subscribes to RenderGameOverlayEvent.Post (ALL), because GuiIngameForge overrides the vanilla overlay method without calling it. The private replay GUI retains its vanilla hook, avoiding duplicate drawing.

Replay block changes explicitly notify the replay world's renderer. Synthetic chunks do not receive the populated flags from server chunk packets, so Forge's normal flags=2 notification could skip newly placed or rewound blocks. The notification includes adjacent faces through the native RenderGlobal listener and does not modify the live world. Existing recordings need no conversion.

The Forge smoke test reproduces the skipped notification on an unpopulated synthetic chunk, verifies a control notification, checks explicit edit/rewind notifications, and resolves the Forge GUI override and subscribed overlay handler. Native checks also verify event registration and the HUD render call. Visual behavior still needs a client check.

Build outputs are written to `dist/` and are ignored by Git. Download published JARs from [GitHub Releases](https://github.com/sgggnnn/bridgetap/releases); see the [shared build guide](../docs/BUILDING.md) for the repository layout and test commands.

## Version 1.5.0

The Forge edition shares the new categorized settings, color swatches/live preview, replay library with composable filters, and drag-and-drop HUD layout studio with the Ornithe edition. It adds the recorded-input HUD during replays and restricts replay exit to the barrier control. Jump/plate offsets now default to zero; existing values remain configurable. Three-tick 1.0 Flat and opening-only 5b/6b Late labels use the same rules and tests on both loaders.
