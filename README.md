# BridgeTap

A **Minecraft 1.8.9** client mod for analyzing your bridges: jump coordinates, run history, and replays with a free camera, a ghost player, and first-person playback.

[Download the latest version](https://github.com/sgggnnn/bridgetap/releases/latest) · [All releases](https://github.com/sgggnnn/bridgetap/releases) · [Changelog](CHANGELOG.md) · [Report a bug](https://github.com/sgggnnn/bridgetap/issues) · [Discord: updates and support](https://discord.gg/7gYxewvgjD)

### 4B and Speed Tap counters

In **OneConfig → BridgeTap → HUD**, turn on **Bridge coordinates** and **4B & Speed Tap counters** to see both during a run. In **Edit HUD**, drag or resize each overlay independently. You can also use **BridgeTap Settings → HUD & layout**. Hiding coordinates or sending them to chat leaves the counters visible.

- **4B** counts opening and chained 4b flats.
- **Speed Tap** counts tap speeds and hold speeds, including both 4b speed variants. Each jump increments at most one row.

Turn off **Show counter labels** in the HUD settings to display just the two numbers. The upper number counts 4B and the lower number counts Speed Tap. The overlay becomes narrower and keeps its position and scale.

The totals reset on each attempt. Failed taps, turns, late openings and plates are excluded. Saved runs and replays retain the full details. See [the local TAS3 build instructions](integrations/oneclient/README.md#local-tas3-build) to reproduce the OneClient JAR.

### Scrolling labels

The live coordinate overlay shows the latest 10 labels by default. When it is full, each new label removes the oldest one and moves the others up. In **OneConfig → BridgeTap → HUD** or **BridgeTap Settings → HUD & layout**:

- **Auto-scroll coordinate labels** turns scrolling on or off. When off, every label of the run stays visible.
- **Labels shown before scrolling** sets the limit, from 1 to 50.

Turns, fails and plates count as labels. The header stays in place. Counters, chat output, saved runs and replays keep the full run.

### Replay keystrokes

In **OneConfig → BridgeTap → HUD** or **BridgeTap Settings → Replay**, enable **Show Space for 1 tick per press (replays)** to highlight Space for one tick when the jump key is pressed. A held key stays dark until the next press. This option is off by default and also applies to replay video exports. Live keystrokes are unaffected.

### Jump angle

Enable **Jump viewing angle (yaw)** in **OneConfig → BridgeTap → HUD** or **BridgeTap Settings → Detection**.

- **Jump angle 1 tick earlier** is off by default. Turn it on to use the yaw at the end of the previous client tick. If that tick is missing, the angle is omitted. The coordinate offset and the timing of the jump stay unchanged.
- **Show Yaw label** is on by default. Turn it off to display `45.0°` instead of `[Yaw: 45.0°]` in the coordinate overlay and chat.

**1.6.0** promotes the tested dev.11 build to the final release. It adds island scenery and one-click presets, MP4 clips with Windows output audio, a replay file manager, protected saves, block appearance customization and Focus mode. See the [islands and clips guide](docs/ISLANDS-AND-CLIPS.md) for controls and limitations.

**1.7.0** adds OneClient HUD integration and RGB colors, per-speed Velo Z decimals with a dedicated color, per-server/shareable island presets, replay MP4 export, fail analysis and McPlay mode folders. Native clip tools are now a separate optional download. See the [1.7.0 release notes](docs/releases/v1.7.0.md).

**1.7.3:** adds adjacent coordinate/velo values, optional X/Z coordinates with their difference, optional per-jump yaw and 9t/12t Fail Tap/4b coordinates. It also adds confirmed, checksum-verified updates with deferred JAR replacement and supported OneClient restart. See the [update guide](docs/UPDATES.md). It also includes Default, Halloween, Summer, Winter, Fall Island and Speedcubing scenery in the new **Defaults** island tab. Each model includes both endpoints. Personal copies, placement and presets use the existing tools.

**1.7.5** adds independent axis-delta and jump-angle colors, including native OneClient RGB pickers, and fixes Windows update installation after an authenticated connection reset. Versions 1.7.2/1.7.3 need one manual upgrade to obtain the fixed installer. See the [1.7.5 release notes](docs/releases/v1.7.5.md).

**1.8.0** adds keybind profiles, microphone clips, imported 26.2 block appearances and original placement sounds, replay storage controls, a grouped Tools menu and performance improvements. It fixes Forge keybind persistence and OneClient connected-texture compatibility. See the [1.8.0 release notes](docs/releases/v1.8.0.md) and [profiles, audio and appearances guide](docs/PROFILES-AND-APPEARANCES.md).

**1.8.1** adds persistent statistics and minute-level charts, Anniversary islands, and fixes for 12-tick turns, McPlay modes, replay visibility and startup update prompts. See the [1.8.1 release notes](docs/releases/v1.8.1.md).

**1.9.0** adds replay bookmarks, automatic jump markers, optional live keystrokes, technique colors and one-click island fitting. Random appearances now change after completed attempts; Auto reapply only restores a missing island. It also improves replay chat/sky support, video presentation, confirmed bridge starts and appearance performance. See the [1.9.0 release notes](docs/releases/v1.9.0.md).

## Installation

1. Open [release 1.9.0](https://github.com/sgggnnn/bridgetap/releases/tag/v1.9.0).
2. Download the file matching your setup:
   - **Forge 1.8.9**: `BridgeTap-1.9.0-Forge-1.8.9.jar`.
   - **OneClient / Ornithe Fabric 1.8.9**: `BridgeTap-1.9.0-OneClient.jar`, for an environment using Ornithe mappings.
3. Place the JAR in your instance's `mods` folder, replacing the previous BridgeTap version.
4. Launch Minecraft with **Java 8+** and your chosen loader. Native OneClient/OneConfig integration requires **Java 21+**.
5. For Windows clips/audio, extract the optional tools pack from the release into the game directory containing `mods`, then enable the buffer. See the [tools installation instructions](docs/releases/v1.7.0.md#downloads-and-upgrade).

Keep only one BridgeTap edition installed per instance. The Forge edition bundles its Mixin runtime, so no additional Mixin loader is required. The Forge version used for testing is **11.15.1.2318**.

Download JARs from the **GitHub release assets**. The “Source code” archives contain the project sources for development.

## Features

- **Bridge HUD**: jump coordinates, deltas, ticks, turns, finish coordinates, and a Gain / No Gain indicator.
- **Customizable display**: position, scale, background, shadow, individual element colors, chat output, and a `LAST_TURN` mode showing only the latest jump and turn coordinates.
- **Run library**: Recent / Saved / Favorites tabs, multi-term search, renaming, and ascending or descending sorting by date, time, name, or jump count. Combine status, axis, technique, recording type, and minimum/maximum time filters.
- **Local-world replays**: recorded movement, jumps, rotations, sneaking, animations, skin, and block placements.
- **Per-tick analysis**: held, pressed, and released inputs, clicks, CPS, velocity, and ghost coordinates.
- **Visual HUD layout editor**: drag overlays into place, resize with the lower-right handle, snap to guides, and save independent positions and scales.
- **Opening detection**: 3-tick 1.0 Flat, plus opening-only 5b Late and 6b Late using jump timing, distance, height, and bridge length.
- **Recorded input overlay**: directional arrows, jump bar, LMB, and RMB during replays, plus an independent option outside replays, including short clicks and paused ticks.
- **Free camera and POV**: fly around the bridge, inspect the white hitbox, or follow the recorded player's view.
- **Sharing**: copy a complete offline replay code, preview/confirm clipboard imports, or use compatible `.btreplay` files. See the [sharing guide](docs/REPLAY-SHARING.md) for limits and privacy.
- **Replay browser:** folders, filters, shortcuts, reversible library Trash and menu accent colors. [Browser guide](docs/REPLAY-BROWSER.md). [BridgeGlass themes](docs/BRIDGEGLASS.md).
- **Bridge measurements**: the gap between platform edges and their height difference, when the recording contains the required data.

Use **Replay info: ON/OFF** to show or hide the replay information panel. The regular bridge coordinates HUD is independent of this setting. Choose the indicator wording with **No gain label**, and control its visibility with **Gain type**.

## Usage

### Open and save a replay

Press **B** to open the gallery, including during playback. You can change the binding in Minecraft's controls. The tabs at the top open Replays, Islands & blocks, Clips, Statistics, Settings and Guide from any menu. In **Settings > HUD**, choose **Edit layout** to move the bridge coordinates, replay information, and recorded-input overlays visually. During a replay, **F4** opens the editor with recorded inputs selected. Drag overlays anywhere on the screen, resize with the lower-right handle, and press **Tab** to hide or show the floating controls. **Escape** saves the layout and returns to the previous screen.

- Choose a folder and a replay, then click **Watch replay** or double-click the replay.
- **Save replay** protects a recording from optional failed-run cleanup.
- Use **Pin** to keep a replay marked with a star. Pinning a recent replay also saves it.
- **Sort** orders the list. Choose the same entry again to reverse it.
- **Filter** combines the result, source and mode.
- Filter and sort preferences are saved. Search ignores case and accents and matches all entered terms.
- **Actions** contains everything for the selected replay: share, export, video, comparison, bookmarks, fail analysis and moving to a folder.

### Replay controls

Select a hotbar tool, then click to use it:

- **Slot 1 — backward stick**: move back one second during playback, or one tick while paused.
- **Slot 2 — Pause / Play**: pause or resume. At the end, the tool becomes **Replay** to start again.
- **Slot 3 — forward stick**: move forward one second during playback, or one tick while paused.
- **Slot 4 — clock**: cycle through `0.25x`, `0.5x`, `1x`, `2x`, and `4x` playback speed.
- **Slot 9 — barrier**: exit the replay.

The mouse wheel cycles through occupied slots. Use your Minecraft movement keys, **Jump** to move up, **Sneak** to move down, and **Sprint** to fly faster.

**Left-click the recorded player** to enter their POV. Press **Sneak** to return to the free camera. **The barrier is the only replay exit control.** **B** opens the library and **Escape** opens Minecraft's pause menu without leaving playback. Playback holds its current position while a menu is open and resumes when you close it; an already paused replay stays paused. World disconnection still cleans up the replay automatically.

### Share a replay with a friend

1. Select a run and choose **Actions > Export file**.
2. Find its `.btreplay` file in `config/bridgetap/exports/`; it opens after the export.
3. Send the file to your friend.
4. Your friend places it in `config/bridgetap/imports/`, opens **Import replays**, clicks **Refresh**, and imports the file.

The mod does not send files automatically. Settings are stored in `config/bridgetap.properties`, and saved runs in `config/bridgetap/saved/`. You can copy this data between your Forge and Ornithe instances.

## In-game screenshots

The replay library below was captured in Minecraft 1.8.9 with OneClient.

![The eight BridgeTap menu styles](docs/screenshots/menu-styles.jpg)

[Replay playback in game](docs/screenshots/replay-playback.jpg)

Menu previews: [Settings](docs/images/settings.png) · [Color editor](docs/images/overlay-colors.png) · [HUD layout studio](docs/images/hud-layout.png)

## Islands, clips and replay organization

- **B > Islands & blocks**: choose an island in a gallery of 3D pictures, copy both islands from a replay, preview them, move start and finish independently, rotate, then confirm. Save a named preset and click **Apply** to restore it in one step.
- **Focus mode** hides other map terrain and filters remote spatial sounds. Placed-block appearance can be changed through **Islands & blocks > Placed blocks** without changing server collisions.
- **B > Clips**: enable the rolling buffer, choose duration, resolution and 60/120 FPS, then press **F9** to save an MP4. Windows x64 includes hardware H.264 encoding when supported and default-output audio; other platforms use the silent compatibility exporter. Actual captured FPS depends on game/rendering performance. The buffer starts OFF each launch.
- The replay library shows the replays on the left, and the coordinates and keys of the selected one on the right. The latest 100 bridges are kept on disk; change the number or turn automatic deletion off in **Storage**. It supports automatic server folders, **Successful only**, **Imported only**, search and sorting.
- **Save replay** protects a recording. **Settings > Replays > Delete unprotected fails after 2 days** optionally removes unprotected failed runs after 48 hours; cleanup defaults OFF.
- Island exports use readable filenames. Legacy presets need to be positioned correctly and saved again once to use the fixed island anchor.

## Compatibility and validation

BridgeTap targets Minecraft **1.8.9**. Older recordings remain readable with the information they originally contained; missing metrics are not recreated. Accurate platform measurements require placement markers from recording format 4; otherwise, they may display `N/A`.

New bridge attempts are ignored for **5 client ticks** after success or failure. Placements during that delay are excluded from the finished replay, and standing on the finish plate cannot repeatedly restart attempts.

Jump and plate offsets default to **0 ticks**. Existing custom values are preserved; **Reset offsets** in Settings sets both to zero.

A **1.0 Flat** is a 3-tick opening; **1.05 Flat** remains 4 ticks. A **5b Late** is an opening followed by a backwards jump 9 or 10 ticks later: one block up and about two blocks forward, with the bridge spanning five columns. A **6b Late** spans six. Later jumps cannot receive these opening labels.

Version 1.4.5 fixes the Forge coordinates HUD and placed blocks remaining invisible during replays. Since 1.4.4, the missing arrival tick is also fixed: a **3.85-second** run correctly reaches **77 ticks**.

Validation covers replay, island, folder, retention and clip regressions, all 43 native hooks, and a real Forge/LaunchWrapper startup test. The startup test also reproduces the synthetic-chunk notification issue and verifies rendering updates. Menu previews also check real filter/sort click targets, swatches, dragging, and tracker integration. These checks do not replace visual testing in Minecraft with the other mods in your instance.

## Development

Build both release editions with the checked-in Gradle Wrapper:

```sh
./gradlew build
# Windows: .\gradlew.bat build
```

Use JDK 17+ and Python 3.10+. Gradle provisions JDK 21 for the optional OneClient adapter; `-PoneclientJavaHome=/path/to/jdk21-or-newer` can select an existing JDK. Set `-PpythonExecutable=/path/to/python` when needed. Linux release builds also need a .NET SDK to cross-compile the bundled Windows audio helper (the Ubuntu GitHub-hosted runner includes it).

Outputs are `build/libs/BridgeTap-<version>-OneClient.jar` and `build/libs/BridgeTap-<version>-Forge-1.8.9.jar`. The build downloads pinned public compile dependencies and remaps Minecraft from the official 1.8.9 client; no local launcher installation is required. Neither Minecraft nor OneConfig is bundled in the mod.

**Pre-jump velocity:** enable `Pre-jump velocity (tick -1)` in HUD settings. During a bridge, the HUD displays X/Y/Z and horizontal velocity from the completed tick immediately before the latest jump, in blocks per tick. It stays frozen until the next jump, ignores jump-coordinate offsets and never substitutes a later/current tick if the previous sample is unavailable.

See [docs/BUILDING.md](docs/BUILDING.md) for build and test instructions, and [CONTRIBUTING.md](CONTRIBUTING.md) for contribution guidelines.

- `src/main/`: shared Java sources, mixins, and resources.
- `forge/`: Forge entry point, Mixin bootstrap, and mappings.
- `scripts/`: build scripts and the test runner.
- `tests/`: Java regressions and native hook checks.
- `docs/`: technical documentation and release notes.
- `dist/`: locally compiled JARs, ignored by Git.
- `build/`: caches, compiled classes, and temporary data, ignored by Git.

## Credits

Maintained at [sgggnnn/bridgetap](https://github.com/sgggnnn/bridgetap). Thanks to **pavelpuchika** for their help.

BridgeTap uses Minecraft Forge, Ornithe, Fabric Loader, Mixin, and their mapping tools. Licenses for bundled libraries are included in the JARs under `META-INF/licenses/`.

Replay tick navigation now has no stick cooldown: paused sticks move one tick per action, while playing sticks still skip one second. New v5 recordings keep the initial pose and align block placement and recorded inputs with the start of each tick. v4 recordings with placement provenance are corrected at playback without rewriting their source files; older provenance-free recordings keep their original timing.

The Defaults island library also includes **Anniversary**.

Local preview features: [Sandstone overlays](docs/SANDSTONE-OVERLAYS.md) · [Replay timeline and A/B loops](docs/REPLAY-LOOPS.md).
