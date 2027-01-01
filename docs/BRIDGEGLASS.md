# BridgeGlass rendering and themes

BridgeGlass is BridgeTap's local menu renderer. Open **Settings > Menu style** to change it. It does not change OneClient's own theme, gameplay HUD colors or replay files.

## Theme controls

| Style | Name in the file | Look | Settings |
| --- | --- | --- | --- |
| Frost | `FROST` | Clear glass over the blurred world | Light or dark, color, blur, darkness |
| Midnight | `MIDNIGHT` | Deep blue, or pale lavender, with violet gradients | Dark or light, color |
| Paper | `PAPER` | A white page, or a warm dark one | Light or dark, color |
| Inventory | `INVENTORY` | Grey or dark panels and slots, like a chest | Light or dark |
| Classic | `CLASSIC` | Buttons of the active resource pack | Blur |
| Noir | `NOIR` | Black with one bright color | Color |
| Slate | `EXPLORER` | Dark and compact, the default | None |
| Carbon | `WAYPOINTS` | Near-black with thin grey frames | None |

- **Color**: eight presets or six hexadecimal digits. **Original** uses the color of the style.
- **Mode**: Light or Dark, for Frost, Midnight, Paper and Inventory. Each style remembers its own in `modes`.
- **Blur**: 0-30. **Darkness**: 30-95%; it is called **Brightness** in the light mode of Frost.
- `DARK_GLASS`, `LIGHT_GLASS`, `OLED` and `VANILLA` from earlier versions become Frost, Paper, Noir and Classic.

Settings live in `config/bridgetap/bridgeglass-theme.json`:

```json
{
  "version": 1,
  "explorer": true,
  "appearance": "FROST",
  "accent": "",
  "blurRadius": 14,
  "tint": 66,
  "modes": {
    "FROST": "DARK",
    "MIDNIGHT": "DARK",
    "PAPER": "LIGHT",
    "INVENTORY": "LIGHT"
  }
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

The preferred path uses OpenGL 2 shaders and core/EXT framebuffer objects. Multisampled color resolves require OpenGL 3; otherwise blur falls back to tinted rendering. Shader/FBO failures disable only the menu effect. Styles without blur never run it. Island copying/placement and transparent world-preview screens keep a clear background.

OneClient/OptiFine shader programs and render targets are preserved, rather than unloaded or edited. Automated GPU tests simulate a foreign shader and a non-default client framebuffer. An actual installation with its specific shader pack still requires an in-game visual check. If another mod applies its own global GUI blur, Flat disables BridgeGlass's blur only; the other mod keeps its setting.

## Verification

The normal regression suite includes `BridgeGlassRegression` for JSON round trips, migration, bounds, corrupt inputs, all appearance/surface combinations, font padding and stable DPI metrics.

`scripts/test-bridgeglass.ps1` runs replay/theme interaction tests plus offscreen OpenGL tests and generates native GPU screenshots. Pass the existing LWJGL 2 native-library directory with `-Natives`, or use `-SkipGpu` for software-only checks. GPU tests check actual blur pixels, antialiased corner coverage, absence of font-row bleed at densities 1–4, state restoration, framebuffer reuse/resizing and the styles without blur. Screenshot backgrounds are a textured test diorama, not a live gameplay capture.

Inter 4.1 is from the [official Inter release](https://github.com/rsms/inter/releases/tag/v4.1) and retains the [SIL Open Font License](https://github.com/rsms/inter/blob/v4.1/LICENSE.txt), included in both JAR editions. No runtime font download or new native UI library is needed.

### Menu bar

`BridgeScreen` draws the bar of tabs above the canvas, at negative y, so a menu keeps its own coordinates. `MenuTabs` maps each screen to its section; a screen without a section has no bar. The bar is sized from the window, so it stays at the same place in every menu. Override `leaving()` to finish or save work before another tab opens.

`ReplayFolderScreen` draws the library with the same two columns in every style.

### Styles in the code

Every style uses the same positions and sizes. Screens never draw a style themselves: `BridgeScreen` and its menus call `MenuSkin`, which draws the background, bar, panels, cards, buttons, fields, switches, sliders and block slots of the current style. `UiTheme` holds the palettes; `UiTheme.pixel()` tells whether the style uses the Minecraft font (Slate, Carbon, Inventory and Classic) or Inter, and `UiTheme.light()` whether it is in its light mode. `ShadowUiCanvas` adds the text shadow of Classic. To add a style, add it to `ThemeManager.Appearance`, give it a palette in `UiTheme` and its shapes in `MenuSkin`.

### Block grid

`BlockList` names and sorts the blocks of 1.8.9 and of the imported 26.2 client. `BlockIcons` draws their icons on two worker threads from the block models of the active packs. `BlockPicker` is the grid, shared by Placed blocks, Island blocks and, in the OneClient edition, Section blocks. `PackPictures` reads the pictures of the sky and sandstone galleries; small copies of the skies are kept in `config/bridgetap/sky-pictures` and can be deleted at any time.
