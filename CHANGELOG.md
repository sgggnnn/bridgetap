# Changelog

## [1.11.1](https://github.com/sgggnnn/bridgetap/releases/tag/v1.11.1) - Bundled islands removed

- Remove the bundled islands: Anniversary, Default, Fall Island, Halloween, Speedcubing, Summer, Winter and the Bastion sample. BridgeTap does not have permission to distribute them.
- Open **Islands & blocks** on **My islands** when there is no default island. Islands already installed by an earlier version stay on your computer.

## [1.11.0](https://github.com/sgggnnn/bridgetap/releases/tag/v1.11.0) - New menus and eight styles

Stable release for Forge and OneClient. It includes the three 1.11.0 previews below.

- Add a bar of tabs at the top of every menu: Replays, Islands & blocks, Clips, Statistics, Settings and Guide. It replaces the **More** and **Tools** menus and stays at the same place in every menu.
- Open **Islands & blocks** directly on a gallery of islands, drawn in 3D with your resource packs. A list on the left shows the other tools and what is active: Presets, Placed blocks, Sky and Sandstone. **Place island** replaces **Apply automatically**, and the rare actions are in **More...**.
- Put everything you can do with a replay in one **Actions** menu: share, export, video, comparison, bookmarks, fail analysis and moving to a folder.
- Reorganize the settings into HUD, Detection, Replays, Controls, Menu style, and Updates & help, with named groups and a search field.
- Show the replay library in two columns: the list on the left, and the statistics, coordinates and keys of the selected replay on the right. Menus now fill the window.
- Give every BridgeTap menu a square, dark, compact style with the Minecraft font. This **Slate** style is now the default, and existing setups switch to it once.
- Add a **Carbon** menu style: near-black menus with thin grey frames, blue titles, black text fields and green or red switches.
- Add six menu styles: **Frost** (clear glass over your blurred world), **Midnight** (deep blue and violet), **Paper** (light), **Inventory** (like a chest), **Classic** (the buttons of your resource pack) and **Noir** (black with one bright color). They replace Dark Glass, Light Glass, OLED and Vanilla; players of these styles move to the closest new one.
- Choose a style in **Settings > Menu style** from cards that show what it looks like. Frost, Midnight, Paper and Noir accept your own color; Frost and Classic have a blur setting.
- Add a **Light** and a **Dark** mode to Frost, Midnight, Paper and Inventory, in **Settings > Menu style**. Each style remembers its own mode.
- Use the same layout in every style: changing the style only changes how the menus look.
- Choose blocks like in the creative inventory: a grid of block icons with tabs, a search by name, a 1.8.9 / 26.2 filter and your last blocks. One click applies the block. Every block has a readable name and an icon, including banners, chests, beds and heads.
- Redesign **Placed blocks** with a preview of your bridge, and **Island blocks** (Materials): click a block of the island, then its replacement, with Undo.
- Show skies and sandstones as pictures of your own packs in **Sky** and **Sandstone**, with a before and after preview. **Create and use now** makes the pack and turns it on.
- Keep recent replays on disk, so they are still there after closing the game. The latest **100** are kept by default instead of 10. They are stored in `config/bridgetap/recent`, separately from saved replays.
- Choose the exact number of recent replays to keep, from 1 to 10000, or turn automatic deletion off. The limit for automatic saves is now an exact number too, and archiving can be turned off. Click **Storage** in the replay library.
- Add an island shortcut. Press it to apply the last placed island automatically, press it again to remove the island. Set the key with the **Key** button next to **Place island**, or in Minecraft Controls. It has no key by default.
- Add **Show angle on flats only**, in the OneConfig HUD settings or in **Settings > Detection**. When on, the jump angle appears on flats, including 4b Flats, and is hidden on every other jump. Off by default.
- Detect 4b Tap Speed and 4b Hold Speed from the blocks placed during the jump. A regular speed whose momentum crosses a block edge, such as .950 to .078, is no longer labelled 4b, and real 4b speeds are no longer missed.
- Detect 5b Late and 6b Late from the backwards jump after the opening, which covers about two blocks instead of three. 6b Late is back, and a speed after a 1.0 Flat is no longer labelled 5b Late. The takeoff before a late is shown as Jump instead of a flat.
- Keep the Tap Speed, Hold Speed, 4b Flat and opening flat labels when a block is placed slightly further ahead than usual. These jumps were sometimes shown as Jump.

## [1.11.0-dev.3](https://github.com/sgggnnn/bridgetap/releases/tag/v1.11.0-dev.3) - Respawn item detection

- End the bridge as a failed run when a server respawn item teleports the player, even at the same height or close to the start.
- End the run on any other server teleport of 6 blocks or more. Short anticheat setbacks while holding blocks are ignored.

## [1.11.0-dev.2](https://github.com/sgggnnn/bridgetap/releases/tag/v1.11.0-dev.2) - Scrolling labels and replay Space key

- Keep the latest 10 labels in the live coordinate overlay. Each new label removes the oldest one. Change the limit from 1 to 50, or turn scrolling off to show every label. Counters, chat output, saved runs and replays keep the full run.
- Add an optional one-tick flash for each press of the jump key in replays, video exports and the web player. Holding the key keeps it dark after the first tick. Live keystrokes and other keys keep their usual behavior.
- Show replay keys and mouse clicks on their recorded tick.

## [1.11.0-dev.1](https://github.com/sgggnnn/bridgetap/releases/tag/v1.11.0-dev.1) - Jump counters and angle timing

- Move and resize the 4B and Speed Tap counters independently of the coordinates in OneConfig. Both overlays can stay visible together.
- Count opening and chained 4B flats, Tap Speeds and Hold Speeds. Turn off counter labels for two numbers only.
- Record yaw at takeoff or one client tick earlier, independently of the coordinate offset. Hide the Yaw label to show just the angle in degrees.

## 1.10.1 — Small UI fixes

- Rename the replay sharing buttons to **Share replay**.
- Preserve the host Minecraft client window title and icon, including integrated installs.

## [1.10.0](https://github.com/sgggnnn/bridgetap/releases/tag/v1.10.0) - Web replays, comparison and the BridgeTap Launcher

- Web replay player at https://bridgetap.vercel.app/replay with A/B comparison and publish-to-link sharing from the game.
- BridgeTap Launcher (https://github.com/sgggnnn/bridgetap-launcher) installs the latest BridgeTap release every time Minecraft starts.
- Shared replays are complete by default; **Anonymize shared replays** hides identity and run metadata.
- Jump rows and angles appear on the jump tick in game and on the web player.
- Includes every 1.10.0 development build below. See `docs/releases/v1.10.0.md`.

## 1.10.0-dev.14 — Bridge coordinates in every replay

- Show the saved Flat/Tap Speed/Turn/Fail coordinate table during all replay playback, including imports and comparisons, independently of live chat output and compact/hidden replay information.
- Follow playback and rewind; preserve saved labels/colors/gain markers, and reconstruct generic jump coordinates when old captures lack saved rows.
- Use the main HUD layout and add an independent replay-coordinate toggle.
- Share complete replays by default (player name, UUID, skin, server, date and saved coordinate rows); add a remembered **Anonymize shared replays** option, off by default, to remove them.
- Show jump rows and their angles on the jump tick instead of one tick early, in game and on the web player.

## 1.10.0-dev.13 — Replay comparison and full telemetry

- Add a full tick/takeoff inspector to normal and compared replays, with XYZ, angles, velocity, inputs, placement counts and CSV exports. Show the last jump Z fraction above each replay ghost.
- Compare two recordings from the replay library with a shared timeline, aligned trajectory view, per-takeoff time differences and optional synchronized 3D ghosts.
- Keep both recordings unchanged; use terrain A for the 3D overlay and hold the shorter recording at its final pose. Flag incomplete or differently sized bridges.

## 1.10.0-dev.12 — Persistent islands and Vanilla appearance

- Auto reapply now stores a private island snapshot per server and restores it after restarting, once the start platform is loaded.
- Add a Vanilla appearance with the Minecraft font, tiled options background, square panels and grey bevelled buttons; blur is disabled in this mode.

## 1.10.0-dev.11 — Island alignment and OptiFine compatibility

- Fixed automatic island placement picking the wrong start/finish when you stood at the back or side of the start island: without a recorded bridge, the standing edge is now only a tie-break and all four directions are searched for the weighted-plate finish.
- Fixed islands set one block back from the bridge: start and finish edges now follow the narrow nose of each platform to its tip, and copied islands classify snow layers, stairs, fences and similar blocks exactly like native terrain.
- Fixed islands placed one block too low and one block off on start platforms with a half-slab floor: the layer under your feet is now the reference.
- Fixed the Forge build failing to start with OptiFine (seen with 1.8.9 HD U M5: `ReplayExportHandMixin` "expected 1 invocation(s) but 0 succeeded", then `Could not initialize class net.optifine.reflect.Reflector`). The replay-export hand override now also follows OptiFine's own `renderHand` overload and is optional, as is the island scenery hook in OptiFine's rewritten `renderWorldPass`; every other mixin stays mandatory. The hook check now rejects any body-dependent hook in an OptiFine-rewritten class that is not optional.

## 1.10.0-dev.10 — Selective recolors and clearer settings

- Added Select pixels for sky/sandstone recolors: single-pixel pen, brush, rectangle, similar-color selection, tolerance, eraser, undo, invert, select all and clear.
- Selection is scoped to the edited texture. Other textures remain unchanged; preview and export use the same selection grid, including modern sandstone aliases. High-resolution sources use sampled regions, explicitly labeled in the editor.
- Renamed the mod settings entry to BridgeTap Settings, with BridgeGlass appearance kept separate.


## 1.10.0-dev.9 — Unified replay-style workspace and one-click recolors

- Unified Settings, Tools, Replay details and BridgeGlass with the actual Replays window component: identical dimensions, glass, blur mask, header and secondary controls.
- Replaced solid sidebar tabs with tinted selections and an accent edge; removed opaque nested panels.
- Moved replay-detail navigation and sharing buttons clear of the status footer.
- Simplified sky/sandstone recolors to color swatches or custom HEX, with immediate preview. Texture shading and transparency are preserved, and Original colors restores the source.
- Added shared-layout, detail-navigation and colorization regressions; refreshed the in-game guide.


## 1.10.0-dev.8 — Clearer tools and compatible overlay sources

- Added a direct Settings button to the replay library header.
- Replaced the crowded Tools overview with four focused categories: Share & review, Islands & overlays, Clips & statistics, and Library management.
- Sky and sandstone creators now index compatible texture sources asynchronously using the same inventory as the preview loader. Unrelated packs are hidden and the initial selection opens the matching folder.
- Added Refresh packs, a preview retry action, readable source-specific errors and corrected selected-pack text contrast.
- Changing the sun/moon inclusion option now invalidates the preview, just like the sandstone option.
- Added screen-level source-selection/recolor regression tests and read-only checks against local sky and sandstone packs.


## 1.10.0-dev.7 — Floating replay library

- Rebuilt the replay browser as one rounded glass window with quiet column dividers, borderless controls and time-first replay rows.
- Added compact theme/refresh/close icons, a header search field, text-only sortable headings and minimal pagination with mouse-wheel support.
- Removed the nested details card; added directly accessible Move and Delete actions while keeping tools, full details and reversible Trash.
- Masked the real Gaussian framebuffer blur to the rounded replay window; the surrounding game remains sharp. Theme colors, solid modes and opacity controls remain available.


## Unreleased — 1.10.0-dev.6

- Allow bounded subsampled previews of high-resolution sky textures independently of the full-resolution recolor export limit.
- Prioritize actual sky layers over colormaps/celestials, show transparency over a checkerboard and display readable decode errors.
- Reuse the decoded original thumbnail for color-only changes and use a dedicated preview worker so export/import jobs cannot block previews.

## Unreleased — 1.10.0-dev.5

- Label the first failed launch sample (9 ticks) **Fail Tap** and the second (12 ticks) **Fail 4b**. Timing, coordinates, filtering and shared color settings are unchanged.

## Unreleased — 1.10.0-dev.4

- Add optional hue, saturation and brightness recoloring to sky and sandstone overlay creation. Neutral settings preserve the original PNG bytes; edited PNGs preserve alpha and animation frame dimensions. Sources stay untouched.
- Add asynchronous, debounced original/recolored texture previews with layer/face navigation, bounded thumbnail decoding and a bounded GPU thumbnail cache. No preview settings change the live world or activate a pack.
- Add a sandstone walkthrough and update sky/bookmark lessons for recoloring, previews and A/B loops.
- Keep all previous development JARs alongside dev.4.


## Unreleased — 1.10.0-dev.3

- Replace diagonal backdrop filtering with separable Gaussian blur to avoid star-shaped highlights.
- Add a local sandstone overlay creator alongside sky overlays, with folder browsing, legacy/modern texture-name normalization, optional red sandstone, animation metadata and explicit activation. Outputs go to `resourcepacks/BridgeTap Sandstone Overlays/`; source packs stay unchanged.
- Add replay timeline scrubbing and session-only A/B loop playback in Bookmarks, including range validation and exact block reconstruction on rewind. Video exports keep their original full-run clock.
- Use 3D guides only for spatial features. Correct visible-face ordering, stabilize framing through animations, enlarge the lesson viewport, and use labeled 2D workflows for folders, sharing, controls and settings.
- Fix OFF switch text overlapping its thumb and keep footer placement aligned with each screen's actual height.
- Keep previous dev.1/dev.2 JARs; build new dev.3 artifacts separately.


## Unreleased — BridgeGlass

- Add Dark Glass, Light Glass and OLED appearances, with See-through, Frosted and Flat surfaces.
- Add real GPU Kawase background blur, private reusable framebuffers, SDF antialiased corners, subtle reflections and thin physical-pixel borders.
- Replace fixed Segoe atlas cells with bundled Inter and tightly bounded, padded DPI atlases to remove row bleed and text fringes.
- Add JSON theme persistence/migration, five accent presets, RGB/HEX controls and blur/opacity/radius sliders with live preview.
- Share semantic light/dark palettes across replay submenus, with hover/selection/opening transitions and unchanged replay data flows.
- Verify actual GPU blur, glyph/corner pixels and foreign-render-state restoration; retain a local zero-blur fallback.

## Unreleased — Replay browser refresh

- Separate folder controls from global actions; align filters with search and add result counts and Clear filters.
- Add two-line rows, accessible status badges, all-column sorting, fixed-width times, stronger selection and First/Last pagination.
- Add folder counts, drag targets/ghost previews and grouped metadata/statistics with a consistent action grid.
- Add tooltips, disabled/press/focus feedback, keyboard navigation, double-click playback and row context menus.
- Persist browser state and provide confirmed reversible library Trash without modifying replay files or RunHistory's API.
- Add configurable menu accents with orange default, swatches, custom HEX and live preview.
- File new sky overlays in BridgeTap Sky Overlays, preserving existing same-name outputs.
- Improve 3D illustrations with resource-pack textures, face shading, contact shadows and character details.

## Unreleased — Guided creation menus

- Add an in-game guide covering coordinates, HUD styling, playback, inputs, bookmarks, folders, sharing, storage, statistics, fail analysis, islands, materials, presets, focus, blocks, sky overlays, clips, video export, keybind profiles and updates.
- Add an illustrated lesson gallery and 22 animated 3D dioramas under Settings / Tools > Guide. Scrub the four-step timeline, pause, restart, rotate or zoom without touching the live world.
- Add category-based Settings, translucent rounded surfaces, orange accents and a menu-only antialiased system font. Gameplay HUD and resource pack fonts stay unchanged.
- Stop overriding the native resource-pack repository and description list: the installed pack manager owns its folder order. Recursive discovery is restricted to the sky creator.
- Organize custom sky sources into separate folder, pack and creation panels; keep global search and folder paths on separate lines.
- Add live isometric before/after material previews, with a top-view toggle and existing in-world preview.
- Refresh common menu panels, buttons and headers while keeping existing hit boxes and workflows.

## Unreleased — Replay sharing

- Add bounded offline BTR1 share codes with SHA-256 integrity, privacy review, explicit identity opt-in and shared-file fallback.
- Preview clipboard and file imports before confirmation, then file confirmed recordings into Imported. Preserve v4/v5 recording provenance and bound actual decompressed bytes.

## [1.9.0](https://github.com/sgggnnn/bridgetap/releases/tag/v1.9.0) - Replay tools, automatic islands and HUD customization

For Minecraft **1.8.9**, with separate Forge and OneClient / Ornithe downloads.

### Replays and video

- Add named bookmarks and automatic markers for recorded jumps, with a dedicated hotbar book and direct Go actions.
- Offer compact, detailed or hidden replay information. Add an independent keystrokes option outside replays; it is OFF by default and shares the input overlay's layout and colors.
- Use the original recorded-tick keystroke timing in playback and exports.
- Show the current session's interactive chat in replays, and improve custom-sky support with recorded world, weather and biome context.
- Freeze the ghost's walking animation during pause and prevent duplicate tick skips from a single physical click.
- Include the recorded hand and crosshair in clean POV video exports, and center the final bridge time.

### Bridge tracking and HUD

- Wait for server confirmation before retaining a bridge started by a predicted block, so rejected ghost blocks do not create attempts, replays or statistics.
- Detect iron finish plates as well as gold plates. Distinguish 9-tick 4b Tap Speed and 10-tick 4b Hold Speed while preserving opening-only 5b/6b Late detection.
- Add independent technique-label colors and a separate zero-delta color, including OneClient RGB controls.
- Choose whether to show failed runs or only Fail Tap/4b entries. Optional short, colored fail-analysis messages are OFF by default and use recorded placement evidence; uncertain cases remain inconclusive.
- Add Discord entry points and a master Enable BridgeTap switch in OneClient.

### Custom islands and appearances

- Apply paired islands directly from the library using native platform edges and finish plates; retain Preview / Adjust and advanced independent controls.
- Improve copied-floor selection, orientation, lane centering and connected-texture compatibility.
- Random island and Random block now change **after a completed success or fail**, once back on a start platform, rather than on the first placed block.
- Auto reapply runs the same **Apply automatically** action after each completed attempt **only when no custom island is displayed**. Existing islands are left untouched. The separate mode-monitor and transform-restoration loop has been removed.
- Reduce appearance-change terrain rebuilds; prepare modern textures together, cache models and register placement sounds without restarting the audio engine.
- Recognize McPlay modes despite small decorative platform-edge variations; these distance rules remain specific to McPlay.

### Downloads

- `BridgeTap-1.9.0-Forge-1.8.9.jar` — Forge 1.8.9.
- `BridgeTap-1.9.0-OneClient.jar` — OneClient / Ornithe Fabric 1.8.9.
- `BridgeTap-clip-tools-windows-x64.zip` — optional Windows clip/audio tools.
- `SHA256SUMS.txt` — release artifact checksums.

Replace the previous JAR and keep one BridgeTap edition per instance. Existing recordings, settings and personal islands remain in their usual config folders. Native OneClient integration requires Java 21+; the core/Forge mod targets Java 8.

## [1.8.1](https://github.com/sgggnnn/bridgetap/releases/tag/v1.8.1) - Statistics and replay fixes

## Added
- Persistent local bridge statistics: average successful time, personal best, success rate, attempts, worst time and standard deviation.
- Average-time and success-rate charts with server, mode and date filters. Single-day views show minute-based progress; longer histories use daily groups. Existing hourly statistics are retained.
- One-time import of retained local replay history. Statistics remain available independently of replay cleanup.
- Anniversary start/finish island pair in Island library > Defaults.

## Fixed
- Twelve-tick turns now sample 12 ticks after the latest jump and subtract 100 thousandths from the coordinate fraction (584 becomes 484), including X/Z display. Fifteen-tick turns are unchanged.
- Replay worlds load neighboring chunks required by Argentum/Celeritas to render sparse terrain and entities. Replay renderers also rebind after texture, shader or island reloads.
- McPlayHD mode detection checks original loaded finish platforms for Extra Short (16), Short (28), Normal (51) and Long (83), independently of height. Own placed blocks are excluded. Valid measurements survive saving, sharing and import.
- Startup update prompts remain pending after quick server joins and support custom OneClient title screens. In-world prompts wait for a pause menu or two seconds stationary, outside bridges and replays.

## [1.8.0](https://github.com/sgggnnn/bridgetap/releases/tag/v1.8.0) - Profiles, audio, appearances and performance

## Fixed and optimized
- Forge keybindings persist across game restarts.
- OneClient integration is searchable again and uses a separate native configuration file.
- Modern texture references and OneClient connected-texture compatibility preserve the selected appearance beside other blocks.
- Original placement sounds and local server echoes are suppressed when the selected material sound plays; placement cadence is unchanged.
- Microphone and output audio follow continuous sample clocks to avoid packet-boundary gaps/overlaps; clip audio mixes to stereo 48 kHz.
- Large replay libraries load and organize in the background instead of saving every run implicitly.
- Removed redundant terrain rebuilds after each placement, cached block models and HUD formatting, and reduced island-mask lookups and unnecessary texture/shader reloads.
- Folder saves tolerate brief Windows sharing locks.

## Downloads and upgrade
Choose **one** Minecraft 1.8.9 JAR: **Forge** or **OneClient / Ornithe**. Close Minecraft and replace your previous BridgeTap JAR.

**Clips/audio:** also replace the optional **BridgeTap-clip-tools-windows-x64.zip** tools by extracting it into your game directory, so the files land in `config/bridgetap/tools/`. The updated loopback helper has a new checksum; an older tools pack will be rejected. No administrator permissions are needed. Microphone recording defaults to OFF.

Modern Minecraft resources are downloaded from Mojang or imported from a local 26.2 client JAR; they are not bundled with the mod. Special models, block entities, tinting and modern rendering effects have documented 1.8.9 limitations.

Source code is available under **GPL-3.0-only**. Development used AI assistance.

[Usage and compatibility](https://github.com/sgggnnn/bridgetap/blob/main/docs/PROFILES-AND-APPEARANCES.md) · [Discord](https://discord.gg/7gYxewvgjD)

## [1.7.5](https://github.com/sgggnnn/bridgetap/releases/tag/v1.7.5) - Axis delta and angle colors

- Adds independent positive/negative X-Z delta colors and a jump-angle color in the palette menu and native OneClient color pickers.
- Keeps these colors separate from speed deltas and tick text, with persistence and live preview.
- Includes the Windows update installation fix from local 1.7.4.

## 1.7.4 - Windows update installation (local build)

- Handles an authenticated parent socket reset as game exit, fixing Windows updates that downloaded correctly but failed during installation with Connection reset.
- Rejects resets before the parent handshake, retaining the current JAR.
- Reproduces both cases with real helper processes and abortive TCP closes.

## [1.7.3](https://github.com/sgggnnn/bridgetap/releases/tag/v1.7.3) - Jump details, default islands and confirmed updates

- Adds **Both axes + X-Z difference**, showing both sampled horizontal decimals and their signed difference, with independent previous-tick X/Z decimals when Velo is enabled.
- Moves the existing previous-tick Z decimal next to each jump coordinate when Velo is enabled, using `coordinate/velo` and retaining its independent color.
- Adds an optional viewing angle (yaw in degrees) captured at each actual jump, independent of the coordinate offset.
- Renames failed tap entries to Fail Tap/4b and shows the saved 9-tick and 10-tick coordinates separately when available.

## 1.7.3 - Jump details (local build)

- Moves the existing previous-tick Z decimal next to each jump coordinate when Velo is enabled, retaining its independent color.
- Adds an optional viewing angle (yaw in degrees) captured at each actual jump, independent of the coordinate offset.
- Renames failed tap entries to Fail Tap/4b and shows the saved 9-tick and 12-tick coordinates separately when available.

## 1.7.2 - Confirmed updates (local build)

- Checks the latest stable GitHub release once on startup, with a title-menu prompt before downloading.
- Selects the current edition and verifies SHA-256, size and mod/Minecraft metadata.
- Installs after the game exits, removes the old JAR from mods, and keeps a recovery backup.
- Offers same-profile OneClient restart where supported, or an explicit close/manual relaunch flow for other launchers.
- Adds manual update settings, an opt-out, installation logs and next-launch failure reporting. See [update behavior and limits](docs/UPDATES.md).

## 1.7.1 - Bundled default islands (local build)

- Includes Default, Halloween, Summer, Winter, Fall Island and Speedcubing scenery, each with start and finish islands.
- Opens the island library on a new Defaults tab, with normal placement/export and a Save a copy action for customization.
- Keeps bundled files separate from My islands and preserves existing local files. Default templates are protected from library rename/delete actions.

## [1.7.0](https://github.com/sgggnnn/bridgetap/releases/tag/v1.7.0) - OneClient styles, server presets and replay video

Adds native OneClient HUD colors including an independent Velo color, per-speed previous-tick Z decimals, per-server/shareable island presets, island undo/redo, replay MP4 exports with recorded keystrokes/hotbar/final time, fail analysis, McPlay modes and mode subfolders. Fixes replay block/input alignment and removes stick navigation cooldowns. Native clip executables move into a separate, explicit-install tools pack.

See the [full release notes](docs/releases/v1.7.0.md) for installation, compatibility, validation and remaining limits.

## [1.6.0](https://github.com/sgggnnn/bridgetap/releases/tag/v1.6.0) - Islands, clips and replay organization

Final release of dev.11. Adds island copying and one-click presets, independent start/finish placement, Focus mode, readable island exports, a Windows hardware H.264/audio buffer, replay folders and filters, protected saves and optional failed-run cleanup. Fixes preset drift and parallelizes conversion for 120 FPS capture.

See the [full release notes](docs/releases/v1.6.0.md) and [feature guide](docs/ISLANDS-AND-CLIPS.md).

### Development history

Development JARs were preserved without separate source snapshots. Tags for dev.1-dev.10 contain manifests and checksums only; their release assets are the original binaries. The final v1.6.0 tag contains the complete consolidated source.

- [1.6.0-dev.10 - Hardware clip buffer, presets, Focus and protected saves](docs/releases/v1.6.0-dev.10.md)
- [1.6.0-dev.9 - LWJGL GPU-fence compatibility](docs/releases/v1.6.0-dev.9.md)
- [1.6.0-dev.8 - Reliable island masking, connected panes and server folders](docs/releases/v1.6.0-dev.8.md)
- [1.6.0-dev.7 - Island rotation, capture recovery and server metadata](docs/releases/v1.6.0-dev.7.md)
- [1.6.0-dev.6 - Finish-island positioning and island renaming](docs/releases/v1.6.0-dev.6.md)
- [1.6.0-dev.5 - Async GPU capture and endpoint visibility fixes](docs/releases/v1.6.0-dev.5.md)
- [1.6.0-dev.4 - Visual island copying and file-manager replay browser](docs/releases/v1.6.0-dev.4.md)
- [1.6.0-dev.3 - Island previews and original-terrain replacement](docs/releases/v1.6.0-dev.3.md)
- [1.6.0-dev.2 - Higher-quality clips, Windows audio and replay-island copying](docs/releases/v1.6.0-dev.2.md)
- [1.6.0-dev.1 - Island scenery, silent clips and replay folders](docs/releases/v1.6.0-dev.1.md)

## [1.5.0](https://github.com/sgggnnn/bridgetap/releases/tag/v1.5.0) — Visual HUD studio, replay library and opening detection

### Added

- Drag-and-drop positioning, handle resizing, snapping and saved layout for three overlays.
- Replay-only directional/jump/LMB/RMB input overlay using recorded ticks.
- 3-tick 1.0 Flat and opening-only 5b/6b Late detection, with timing, axial distance, height and placement checks.
- Combined replay filters, multi-term search and two-way sorting by date, time, name and jump count.

### Redesigned

- Replay tabs, cards, grouped details, secondary tools and a primary PLAY REPLAY action.
- Categorized settings, consistent toggles/steppers, color swatches and live preview.

### Changed

- Five client ticks of cooldown after a completed attempt, excluding intervening placements from the finished replay.
- Jump and plate offsets default to zero; existing custom values are retained.
- The barrier is the only replay exit control; library keys and Escape no longer exit playback.

[Full release notes](docs/releases/v1.5.0.md).

## [1.4.5](https://github.com/sgggnnn/bridgetap/releases/tag/v1.4.5) — Forge HUD and replay block rendering fixes

### Fixed

- Rendered the coordinates HUD through RenderGameOverlayEvent.Post on Forge, since GuiIngameForge bypasses the previously targeted vanilla method.
- Explicitly refreshed replay chunk geometry when a block appears or is removed, including when seeking backward.
- Fixed placed blocks remaining invisible in synthetic replay chunks.

### Validated

- Ten regression programs and all 34 native hooks/accessors.
- Real Forge/LaunchWrapper startup, HUD event subscription, and reproduction of the synthetic-chunk notification issue.
- The headless test does not replace visual verification in Minecraft.

[Full release notes and provenance](docs/releases/v1.4.5.md).

## [1.4.4](https://github.com/sgggnnn/bridgetap/releases/tag/v1.4.4) — First Forge edition and final-tick fix

### Added

- A Forge 1.8.9 edition, tested with Forge 11.15.1.2318 and Java 8.
- Forge/Mixin bootstrap and bundled private dependencies in the Forge JAR, retaining the existing features.

### Fixed

- Captured the arrival tick previously omitted when a run ended: a 3.85-second run now reaches 77 ticks.
- Compatibility for legacy recordings missing exactly that final tick: their last known pose is held until the saved run time, without inventing movement or telemetry.

### Archive notes

- The Forge HUD and invisible placed-block rendering issues were fixed in version 1.4.5.

[Full release notes and provenance](docs/releases/v1.4.4.md).

## [1.4.3](https://github.com/sgggnnn/bridgetap/releases/tag/v1.4.3) — Display options and playback speed

### Added

- A Replay info option to show or hide the entire replay information panel.
- A LAST_TURN mode showing only the latest jump and turn coordinates.
- A choice between No Gain and No Gay indicator labels, with visibility still controlled by Gain type.

### Changed

- Restored playback speed control with a clock in slot 4: 0.25x, 0.5x, 1x, 2x, and 4x.
- Removed Player XYZ outside replays while retaining regular bridge coordinates.

[Full release notes and provenance](docs/releases/v1.4.3.md).

## [1.4.2](https://github.com/sgggnnn/bridgetap/releases/tag/v1.4.2) — Live coordinate display restored

### Fixed

- Restored the regular bridge coordinates HUD during normal gameplay.
- Restored the Player XYZ line above the hotbar, without the detailed replay-only telemetry.
- Restored coordinate chat output at the end of an attempt.

[Full release notes and provenance](docs/releases/v1.4.2.md).

## [1.4.1](https://github.com/sgggnnn/bridgetap/releases/tag/v1.4.1) — Simplified hotbar and click-to-POV

### Changed

- Limited the replay hotbar to two seeking sticks, Pause / Play, and an exit barrier.
- Pause / Play becomes Replay at the end to restart from the beginning.
- Left-clicking the recorded player activates POV; Sneak returns to the free camera.
- Restricted the new telemetry information to replay playback.

### Removed

- The replay shortcut in the second hotbar slot during normal gameplay.
- Separate speed, restart, and camera-switching tools in this version.

[Full release notes and provenance](docs/releases/v1.4.1.md).

## [1.4.0](https://github.com/sgggnnn/bridgetap/releases/tag/v1.4.0) — Replay library, sharing, and continuous POV

### Added

- Persistent replay names, name search, and sorting by date, time, or name.
- Export and import of self-contained .btreplay files for sharing recordings.
- Platform-edge gap and height-difference measurements when recorded placement markers support them.
- Continuous POV following the recorded bridge movement and rotations.

### Retained

- Detailed per-tick telemetry, favorites, and support for older replay formats.

[Full release notes and provenance](docs/releases/v1.4.0.md).

## [1.3.0](https://github.com/sgggnnn/bridgetap/releases/tag/v1.3.0) — Per-tick inputs, clicks, and velocity

### Added

- Per-tick recording of held, pressed, and released keyboard and mouse inputs.
- Left/right/middle click counts, trailing-one-second CPS, and XYZ/horizontal velocity.
- A telemetry panel above the hotbar.
- A shortcut in the second hotbar slot to replay the last bridge after a run.

### Changed

- Seeking sticks now move by one second during playback and by one tick while paused.

[Full release notes and provenance](docs/releases/v1.3.0.md).

## [1.2.2](https://github.com/sgggnnn/bridgetap/releases/tag/v1.2.2) — Camera directions and ghost inspection

### Fixed

- Aligned left/right camera movement with Minecraft orientation.
- Increased free-flight speed to 12 blocks per second, or 36 while sprinting.
- Allowed the camera to enter the recorded player for position inspection, hiding the nearby model while keeping its hitbox visible.
- Synchronized camera rotations and respected custom Minecraft movement bindings.

### Changed

- Moved replay information above the hotbar.

[Full release notes and provenance](docs/releases/v1.2.2.md).

## [1.2.1](https://github.com/sgggnnn/bridgetap/releases/tag/v1.2.1) — Independent free camera and gallery restoration

### Fixed

- Restored the previous gallery interface while retaining the native replay engine.
- Made the replay camera independent of the live player and controllable with Minecraft keybindings during playback or pause.
- Separated the replay render context and controller, restoring the live client after rendering.
- Reused renderer resources and cleaned up replay-world buffers.

[Full release notes and provenance](docs/releases/v1.2.1.md).

## [1.2.0](https://github.com/sgggnnn/bridgetap/releases/tag/v1.2.0) — Native Minecraft replay playback

### Added

- Replay playback in a local Minecraft world using native block textures and models.
- A ghost using the recorded player name, skin, rotations, sneak state, and animations, with a visible white hitbox.
- Timed block placement reconstruction, including removing and restoring blocks when seeking backward.
- Hotbar controls for playback, pause, seeking, and speed, with Action Bar status messages.
- Gallery favorites.

### Archive notes

- Free-camera movement fixes were introduced in versions 1.2.1 and 1.2.2.

[Full release notes and provenance](docs/releases/v1.2.0.md).

## [1.1.0](https://github.com/sgggnnn/bridgetap/releases/tag/v1.1.0) — First replays and coordinate customization

### Added

- Movement and block recording, replays saved with runs, and an initial 3D replay viewer.
- Gallery with search, run cards, and run details.
- Choice between an on-screen coordinate overlay and coordinate messages in chat at the end of a run.
- Individual color settings for HUD elements.

### Fixed

- No Gain wording and consistent application of the gain-type visibility setting.

[Full release notes and provenance](docs/releases/v1.1.0.md).

## [1.0.0](https://github.com/sgggnnn/bridgetap/releases/tag/v1.0.0) — First bridge HUD and run history

### Added

- Bridge and jump tracking: coordinates, deltas, ticks, timing, and turn detection.
- Configurable HUD position, scale, background, shadow, display modes, and visibility while F3 is open.
- Recent run history and saved run summaries.
- Jump and arrival tick offsets, plus a Gain / No Gain indicator.

[Full release notes and provenance](docs/releases/v1.0.0.md).
