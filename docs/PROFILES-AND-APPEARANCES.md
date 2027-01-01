# Keybind profiles, microphone clips and modern appearances

Available in **BridgeTap 1.8.0**, for Minecraft 1.8.9.

## Replay storage and large libraries

Automatic server-folder classification no longer saves every recording to disk. The latest **100 recent runs** are kept in `config/bridgetap/recent` by default; save, pin, rename or import a replay to keep it permanently. You can choose the exact number, turn automatic deletion off, or keep recent runs in memory only.

Open **Storage** in the replay library, **Settings > Replays > Storage and auto-save**, or OneClient's Replay storage button. Optional auto-save can keep only successful runs or all runs, with an exact limit of 1 to 100000 automatic recordings (default 100). Excess automatic recordings are moved to an archive, unless archiving is turned off. Manual saves, favorites, imports and older recordings without an explicit unprotected flag are excluded.

For an existing oversized library, click **Archive older automatic replays**. This runs in the background and moves unprotected automatic metadata/recording pairs under `config/bridgetap/automatic-replay-archive`. Nothing is deleted. **Open archive** opens that directory. To restore after restarting, close the game and move a pair of `.properties` / `.btr` files back into `config/bridgetap/saved`, then use Refresh. A manual save of a just-archived run also restores and protects it during the same session.

Library metadata loads in the background and stays cached. Rendering does not rescan thousands of files, folder assignment is batched, and legacy mode indexing uses a small bounded queue instead of decoding the entire replay library at startup. Refresh explicitly reloads files changed outside the mod.

## Keybinds and profiles

Forge now registers BridgeTap shortcuts during pre-initialization, before Forge reloads game options. The shared late-registration fallback also restores BridgeTap's saved codes from the active game's `options.txt`, including mouse bindings and unbound shortcuts. It does not reload or reset other game options.

Open **Settings > Controls**, or the OneClient **Tools > Keybind profiles** button. Set up your Minecraft/mod controls, enter a profile name, and click **Save current as new**. Select a saved profile to apply, rename, replace its saved keys or delete it. Renaming preserves the original saved keybindings.

In **Minecraft Options > Controls > BridgeTap**, bind **Next keybind profile**. It starts unbound and cycles saved profiles in list order when no screen is open. Switching applies and saves game settings immediately; it does not generate timed input or gameplay actions. The cycle shortcut itself stays unchanged across profiles. Up to 50 profiles are stored locally.

## Microphone clips

Open **Video clips** and enable **Microphone** independently of **System audio**. Microphone capture defaults to OFF and uses the default Java/OS input device, subject to OS microphone permissions. Recording starts only with the video buffer ON, a world open and the game window active/visible. Closing the buffer, losing focus, exporting a replay video or exiting Minecraft stops microphone capture.

The microphone uses a bounded 65-second PCM ring. Saving a clip trims it to the video interval. Samples follow a continuous audio clock rather than each thread wake-up timestamp, avoiding packet-boundary gaps and overlaps that can make voices robotic. When both sound sources are available, FFmpeg mixes them during background export. The existing optional clip tools are still required for native audio/video encoding; no extra executable or microphone helper is downloaded. A missing input device is reported in the clip screen, and an unavailable source does not prevent exporting the other recorded source. System audio can include other applications using the default output. Replay-video exports remain silent.

## Placed blocks, held items and 26.2

**Islands & blocks > Placed blocks** changes the client rendering of your own placed blocks. The selected construction block also appears in the hand and hotbar, while the actual inventory stack, item count, server block and collisions remain unchanged. Only locally initiated placement sounds are substituted; sounds made by other players are preserved.

In **Placed blocks**, click **Download** once, or **Import a JAR** to select an existing Minecraft Java 26.2 client archive. BridgeTap downloads the official client resource archive, verifies its published SHA-1 and size (for downloads), and caches it under `config/bridgetap/modern-blocks`. Minecraft code from this archive is never loaded or executed, and no Mojang assets are distributed inside the mod. After the import, the new blocks appear in the grid; choose **Only 26.2** to see nothing else. Choosing one of them reloads textures once.

## Island materials and Bastion

In **Islands & blocks**, select an island and open **Materials**. Click one of its
blocks on the left, then click its replacement in the grid. The island changes at
once; **Undo** goes back one step. Repeat for other blocks and choose **Save as new island**.
The original stays in the library. Geometry, attachment points and start/finish
roles are preserved; modern block keys survive `.btisland` export/import and
copying a placed island with the selection editor.

Import Minecraft 26.2 in **Placed blocks** before choosing
its blocks. Recipients of a shared modern island need the same resource
import. These are client-side decorative models, with no new server blocks or
collisions. Modern blocks use the catalog's representative block state; special
models may use a cube approximation in the 1.8.9 renderer.

**Bastion** is supplied as a separate `.btisland` file to import. It is not
installed in **Defaults**. The exact sample installed by the earlier development
build is moved from Defaults to Imports on the next library refresh. It reuses Default's 715 block positions,
platform layout and pressure plates, with blackstone, basalt, cracked bricks,
gilded accents, crying obsidian and crimson roots. It requires the modern resource
import. Native stair facings and slab halves are retained. Rebuild the bundled
template with `python scripts/create-bastion-island.py`.

The imported catalog lists **1,198 blocks** with **1,524 representative JSON model parts**. It uses a representative state, not an editor for every modern block-state combination. The legacy model parser/bakery accepts the imported geometry after normalization. **96 special/missing models or textures use a cube/stone approximation**. Block entities, modern render effects, biome tinting and translucent materials cannot be promised to match 26.2 in the 1.8.9 renderer. Modern placement samples are fetched lazily from Mojang's official 26.2 asset index, with SHA-1 verification, and cached locally. Wait for the original-sound status before testing a newly selected modern material. Until its samples are available, the old material fallback is used. The current optional clip-tools ZIP must replace the previous tools when installing 1.8.0 because the loopback sample-clock fix changes its helper checksum. Vanilla 1.8.9 choices use their native sound.

## Branding and Discord

The supplied PNG is the Fabric/Forge mod icon and native OneClient card icon. Dropdown arrows are drawn icons rather than a `v` text suffix.

The GitHub README links to [the Discord community](https://discord.gg/7gYxewvgjD). Published GitHub releases trigger an announcement containing the release additions/fixes and download link. The webhook is stored as the `DISCORD_UPDATE_WEBHOOK` Actions secret, never shipped inside the mod or committed to source. No announcement is sent just by building a local test JAR.

## Validation limits

Tests use synthetic microphone data and never open the user's recording device. They check WAV timing, lossless continuity under simulated recording-thread jitter and real FFmpeg mixing. Forge tests exercise native keybind restoration, model substitution without inventory mutation and local placement sound selection. Modern catalog tests read the verified 26.2 archive, resolve textures, and parse/bake model parts with the actual 1.8.9 classes. These are not a substitute for in-game visual and real microphone-device testing.

## Compatibility fixes

The Replay Tools menu is now a four-section screen: selected replay, islands/appearance, recordings, and settings/organization. OneClient uses a separate JSON configuration file instead of colliding with the `config/bridgetap` directory, and its title/icon constructor arguments are corrected. Imported texture aliases are resolved before the 1.8.9 model parser; held items also use the selected block-state geometry when a legacy item model is missing.

### Creation guide and previews

Open the **Guide** tab for the complete in-game walkthrough. Choose a card in the lesson gallery. Each lesson has an animated, rotatable 3D diorama with a four-step timeline. Drag the scene to rotate it, scroll to zoom, press Space to pause/play, or click a step/timeline to seek. Replay restarts the demonstration; Try it opens the relevant feature. Escape returns to the gallery. Scenes are simplified local illustrations, not recordings or live-world edits; they do not use Create code or assets.

Settings now groups controls in HUD & layout, Detection, Replay, Visuals, and Tools & support. Menus use an antialiased system sans-serif atlas generated once, translucent surfaces and orange accents. The in-game coordinate HUD and the resource pack manager keep their own fonts.

BridgeTap no longer injects recursive pack discovery or folder-name prefixes into Minecraft's resource-pack repository. The native/OneClient pack manager keeps control of ordering and folder navigation; no pack files or selected-pack priority are rewritten. Restart once after installing this fix to discard the previous repository mixins.

In **Islands & blocks > Materials**, the island is shown in 3D and updates with each change. Click **3D** to see it from above. **Preview in world** shows the actual Minecraft models and textures.

**Sky** and **Sandstone** show a card with a real picture for each pack that has one. Choose a folder in the list, or search all of them. Browsing does not move files or change active resource packs.

### Generated sky folder

Every new sky overlay is created under `resourcepacks/BridgeTap Sky Overlays/`. Reusing a name creates a numbered ZIP rather than replacing an existing pack. Existing packs are not moved. The sky creator discovers this folder recursively without flattening the native resource-pack manager. Explicit activation loads only the chosen generated ZIP; automatic rediscovery after a resource-pack-manager refresh depends on that manager's support for nested packs.

Tutorials and the compact island preview now use textured faces for supported vanilla materials, directional face shading, a contact shadow, and more detailed characters. Native tutorial textures follow the current resource pack. These remain simplified illustrations: special block geometry and unsupported/newer materials can be approximate. Use Preview in world for actual models.
