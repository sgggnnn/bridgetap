# Sandstone overlays

Open **Tools > Sandstone overlay**, **Block appearance > Sandstone overlay**, or switch from the Sky Overlay screen.

1. Browse your resource-pack folders and select a ZIP or directory pack.
2. Wait for the sandstone scan, name the overlay and choose whether to include red sandstone.
3. Click **Create Sandstone Overlay**. The source pack is never edited.
4. Click **Activate in Minecraft now** to put it above your current packs. Activation reloads resources only after this explicit action. Remove it through Resource Packs to restore the underlying pack textures.

Output: `resourcepacks/BridgeTap Sandstone Overlays/<name>.zip`. Existing files receive numbered suffixes rather than being overwritten. Nothing is uploaded.

This extracts the five vanilla sandstone texture slots (normal, top, bottom, carved/chiseled and smooth/cut), their red equivalents and attached animation metadata. Modern texture paths are normalized to Minecraft 1.8.9 names. When both legacy and modern assets exist, legacy assets take priority. Missing faces continue to use lower-priority packs. Custom block models, shaders, CTM rules and arbitrary model dependencies are not extracted. The creator does not invent a texture for a missing slot or download Minecraft assets.

ZIPs and directory packs are supported. Extraction uses fixed output paths, rejects duplicate relevant archive entries and escaping file links, validates PNG image dimensions, and bounds expanded reads (8 MiB per texture, 64 KiB per animation, 64 MiB combined, 100,000 ZIP entries). Incomplete temporary outputs are removed on failure. Very large textures or unsupported packs produce an error instead of changing existing packs.

## Recolors and previews

Click a color swatch to recolor the texture immediately, or enter a six-digit **Custom color (HEX)**. There are no hue/saturation/brightness sliders to balance. Compare **Original** and **Recolored**, and use the arrows to cycle sandstone faces or sky layers. **Original colors** disables the recolor.

The selected color replaces the texture hue and saturation while preserving its light/dark detail and alpha, including gray source pixels. The same transform runs during export. Disabled recoloring leaves PNG bytes unchanged; the source pack is never overwritten. Recoloring bounds each input PNG to 64 MiB and 16 million decoded pixels. Thumbnails are subsampled to at most 512×256, processed off the render thread, and cached for color changes. Animated strips retain their dimensions; the thumbnail is static.

The sky creator offers the same controls and original/recolored layer preview. It transforms only included PNG assets; sky properties and other metadata remain unchanged. Sun/moon recolors follow the existing include toggle. Source pack icons remain unchanged.

High-resolution sky previews may exceed the full export pixel limit: thumbnail decoding accepts images up to 16384 per side / 268 million pixels, but subsamples before allocating the displayed image. Full-resolution recolor export retains its separate 16-million-pixel bound and reports that explicitly if exceeded. Color-only changes reuse the decoded thumbnail. Actual sky layers appear before auxiliary colormaps and celestial textures; transparency is shown over a checkerboard.

### Choosing a source (dev.8)

Open **Replays > Tools > Islands & overlays**, then choose Sky overlay or Sandstone overlay. Each creator lists only packs containing the corresponding supported PNG textures, keeping your folder organization. Indexing runs in the background; **Refresh packs** picks up files added while the screen is open. The selected source is also shown above a preview error, with a **Reload preview** action.

A font-only pack, silencer or unrelated overlay is not a recolor source. Sandstone extraction currently supports vanilla legacy/modern texture names; CTM-only textures are not added by this change. The original pack is never rewritten.

### Select only part of a texture (dev.10)

Choose your color, then click **Select pixels...**. Use Pen for single-cell clicks and strokes, paint larger areas with Brush, drag a Rectangle, or click a pixel with Similar color to select matching colors (RGB tolerance is adjustable). Erase removes pixels from the selection. Undo, Invert, Select all and Clear are available. Use selection applies the mask; Cancel discards changes in the editor. Turn off Show selection highlight to inspect the actual recolor.

Selections affect only the current texture/layer; all other textures are exported unchanged. Starting a selection on another layer replaces the previous layer selection. **All textures** returns to the global recolor. The source pack is never modified. The selection grid uses the preview resolution (at most 512×256): on small textures each cell is a source pixel; on large textures each cell covers a region of the original. This mapping is identical in preview and export. An empty selection changes no pixels.
