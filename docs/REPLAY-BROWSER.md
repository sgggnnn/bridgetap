# Replay browser

The default Replay files screen separates folder controls (left), filters and recordings (middle), and the selected run (right). Folder counts are totals before search/status/source/mode filters. Success and failure always have text and a check/cross, not only color.

## Browse and play

- Search, status, source and mode share one filter row. Clear filters resets them without changing the selected folder.
- Every table heading sorts its column, including Mode. Click again to reverse. The active heading has an arrow; times use fixed character cells.
- Each row includes its jumps, axis and server. Hover truncated text for the complete value.
- Double-click an active recording or press Enter to play. Statistics-only runs explain why playback is unavailable.
- Up/Down selects rows and moves between pages. Ctrl+F focuses search. Escape closes the context menu, dialog or search focus before leaving.
- Right-click a row for Play, Rename, Save, Move and Delete. Tab visits enabled buttons and shows a focus ring.
- Seven expanded rows are drawn per page. First/Previous/Next/Last and Page X / Y retain bounded rendering and the existing indexing pipeline; continuous scrolling is not implemented in this iteration.

## Folders and safety

Create/Rename/Delete folder is grouped above the folder list. Built-in folders cannot be renamed/deleted; hover disabled actions for an explanation. Folder deletion is confirmed and preserves recordings. Drag a recording onto a highlighted destination; its floating preview identifies what will move.

Delete/Suppr opens a confirmation to move a replay into **library Trash**. This is a reversible visibility state in `config/bridgetap/replay-browser.properties`: it never rewrites or deletes replay files and does not change RunHistory's API. Choose Trash and Restore replay to show it again. Other legacy views still retain their source recordings. Unsaved recent attempts retain their original temporary lifecycle; Trash does not secretly save or protect them. Existing automatic cleanup/retention rules still apply. Save important runs before using Trash if you need to retain them.

The last folder, sort/direction, search and filters persist between openings and restarts. If a remembered custom folder has been removed, the browser falls back to All replays.

## Appearance and scaling

Use Theme in the library header or Settings > Theme to open **BridgeGlass**. Choose Dark Glass, Light Glass or OLED; a See-through, Frosted or Flat surface; an accent preset or custom RGB/HEX; and blur/opacity/radius settings. The default orange is `#FF6B00`. Settings persist separately in `config/bridgetap/bridgeglass-theme.json`. Gameplay HUD palettes and OneClient's own theme stay independent. See [BridgeGlass rendering](BRIDGEGLASS.md) for architecture and compatibility.

The wide browser uses a 1120 x 640 logical canvas that fits the available Minecraft GUI size, including GUI scales 1–4. On very small game windows the whole canvas shrinks to avoid overlap; text is inevitably smaller. Tooltips expose clipped values. Disabled controls show a portable forbidden indicator beside the pointer; the operating-system cursor is not replaced.

### Tools navigation (dev.8)

Settings is directly accessible in the replay window header. Tools shows one category at a time: **Share & review** for the selected run, **Islands & overlays** for appearance, **Clips & statistics** for recording and progress, and **Library management** for import, storage and cleanup. Each action has a short description; replay-specific actions stay disabled until a run is selected.
