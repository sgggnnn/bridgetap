# BridgeGlass rendering and themes

BridgeGlass is BridgeTap's local menu renderer. Open **Theme** in the replay library (or Settings) to adjust the live interface. It does not change OneClient's own theme, gameplay HUD colors or replay files.

## Theme controls

- Appearance: **Dark Glass**, **Light Glass**, **OLED / Solid Dark**.
- Surface: **See-through Glass**, **Tinted / Frosted**, **Flat / Minimal**.
- Accent presets: Orange `#FF6B00`, Violet `#8B5CF6`, Blue `#3B82F6`, Emerald `#10B981`, Pink `#EC4899`; custom RGB sliders and six-digit HEX.
- Blur radius: 0–30. Glass opacity: 10–95%. Corner radius: 4–16 logical pixels.
- OLED and Flat skip BridgeGlass's blur and use opaque surfaces. Opacity/blur controls are inactive where those settings do not apply. Frosted increases tint and effective blur relative to See-through.

Settings live in `config/bridgetap/bridgeglass-theme.json`:

```json
{
  "version": 1,
  "appearance": "DARK_GLASS",
  "surface": "SEE_THROUGH",
  "accent": "#FF6B00",
  "blurRadius": 14,
  "glassOpacity": 48,
  "cornerRadius": 12
}
```

ThemeManager validates enum values, finite numbers, color syntax and limits; rejects configurations over 16 KiB; and falls back to defaults for invalid JSON. Changes preview immediately, persist after a short idle period or mouse release, and use an atomic replacement where supported. The previous `menu-theme.properties` accent, and an intermediate `polyglass-theme.json` if present, migrate without deleting their source files.

## Rendering architecture

- **ThemeManager** owns an immutable Settings snapshot and JSON persistence. **UiTheme** derives semantic colors for all three appearances.
- **BackdropBlur** captures the currently bound color framebuffer when the menu draws, then downsamples into two reusable private color targets. Four bounded separable Gaussian passes (horizontal/vertical pairs, with bilinear weighted taps instead of sparse diagonal samples) produce real dynamic background blur. Working resolution is capped at 1280 x 720; source captures are bounded to 16,777,216 pixels. Targets are replaced only when size changes.
- **GlUiState** restores the incoming shader program, draw/read framebuffers, viewport, texture unit/bindings, scissor, alpha/depth/blend settings and write masks. The renderer does not install a Minecraft shader group, reload game resources or replace another mod's render targets.
- **GlassRenderer** uses GLSL 1.20 signed-distance rounded rectangles with derivative-based antialiasing. Borders are one physical pixel, dark/light semantic tints use subtle reflections, and buttons/selections have bounded exponential hover transitions. Native menu opening fades without moving hit targets.
- **MenuTypography / MenuFontRenderer** load the bundled static Inter Regular font. Logical metrics stay constant; physical pixel density selects a 1x–4x atlas. Glyphs have six physical pixels of transparent padding, tight ink bounds and isolated UV rectangles. GL_LINEAR and CLAMP_TO_EDGE avoid the old fixed-cell row bleed. All four atlas densities are cached to avoid upload churn between headers and body text. Shader text samples coverage only, so transparent RGB cannot create colored fringes.
- **UiCanvas** remains the drawing boundary; its antialiased software fallback supports UI tests. Native menu rendering does not replace the gameplay HUD font.

The replay browser's folders, imports, playback, saving, renaming, reversible library Trash, sorting, drag-and-drop and persistent filters continue to use their existing data paths. Theme changes never rewrite recordings.

## Compatibility boundaries

The preferred path uses OpenGL 2 shaders and core/EXT framebuffer objects. Multisampled color resolves require OpenGL 3; otherwise blur falls back to tinted rendering. Shader/FBO failures disable only the menu effect. OLED/Flat also offer a zero-blur option. Island copying/placement and transparent world-preview screens keep a clear background.

OneClient/OptiFine shader programs and render targets are preserved, rather than unloaded or edited. Automated GPU tests simulate a foreign shader and a non-default client framebuffer. An actual installation with its specific shader pack still requires an in-game visual check. If another mod applies its own global GUI blur, Flat disables BridgeGlass's blur only; the other mod keeps its setting.

## Verification

The normal regression suite includes `BridgeGlassRegression` for JSON round trips, migration, bounds, corrupt inputs, all appearance/surface combinations, font padding and stable DPI metrics.

`scripts/test-bridgeglass.ps1` runs replay/theme interaction tests plus offscreen OpenGL tests and generates native GPU screenshots. Pass the existing LWJGL 2 native-library directory with `-Natives`, or use `-SkipGpu` for software-only checks. GPU tests check actual blur pixels, antialiased corner coverage, absence of font-row bleed at densities 1–4, state restoration, framebuffer reuse/resizing and Flat/OLED bypass. Screenshot backgrounds are a textured test diorama, not a live gameplay capture.

Inter 4.1 is from the [official Inter release](https://github.com/rsms/inter/releases/tag/v4.1) and retains the [SIL Open Font License](https://github.com/rsms/inter/blob/v4.1/LICENSE.txt), included in both JAR editions. No runtime font download or new native UI library is needed.

### Replay window (dev.7)

The replay library uses a single 16 px rounded window. Its default dark tint is 72% opaque, with a 12% inner edge and 6% column dividers. The existing opacity control adjusts this window too; Flat and OLED remain solid. A rounded SDF mask limits Gaussian compositing to the window, preserving the sharp world outside it.

Search lives in the header next to Theme, Refresh and Close icon buttons (hover for labels). Sort using the quiet uppercase column labels. Use the wheel or the compact page arrows to browse. Tools and Discord remain above the list; full details are below the main replay actions. Delete continues to use confirmation and reversible library Trash.

### Shared workspace shell (dev.9)

Replays, Settings, Tools, Replay details and BridgeGlass now extend `BridgeGlassScreen`. They share the same 1120×640 window, 16 px outer radius, opacity calculation, rounded framebuffer-blur mask and header position. Settings/Tools use the replay sidebar treatment rather than solid accent tabs. Only primary actions use solid accent buttons; secondary controls stay translucent. Expanded replay details reserve the bottom action row at y=550, separately from the status text at y=622.

**Vanilla** appearance uses the installed Minecraft font and options-background texture, square surfaces, grey bevelled buttons, blue hover and yellow focused labels. It disables blur while preserving other appearance settings for switching back.
