# Replay browser

The bar at the top of every menu opens Replays, Islands & blocks, Clips, Statistics, Settings and Guide. It stays at the same place, and the X closes the menus.

The replay library shows the list on the left and the selected replay on the right, in every menu style.

## Browse and play

- **Recent** lists the latest bridges, **Saved** opens the library, and **TAS** lists local TAS files. The TAS tab only appears in the TAS edition.
- The menu next to the search field lists all locations and folders. The search field filters the current location. Ctrl+F focuses it.
- **Filter** (the funnel) combines the result, source and mode. **Clear filters** resets them and the search.
- **Sort** orders the list. Choose the same entry again to reverse it. **Best gain** is the highest gain of the Tap and Hold Speeds.
- Double-click a replay or press Enter to watch it. Arrows, Page Up and Page Down move the selection, F2 renames, and Delete moves the replay to Trash.
- Right-click a replay for its actions.
- **Actions** holds everything for the selected replay: share link or code, export file or video, comparison, bookmarks, fail analysis, details, moving to a folder and opening it on disk.
- **Import** adds replays shared by other players. F5 reads the list again.

## Selected replay

The right panel lists the coordinates of the run. Click one to highlight its ticks:

- The key table shows W, A, S, D, jump and the angle for every tick. Orange lines mark takeoffs.

**Row height** changes the size of the key table. TAS files contain inputs only, so they have no coordinates.

## Storage and automatic deletion

Click **Storage** below the list or open **Settings > Replays**.

- Recent replays are kept in `config/bridgetap/recent` and stay available after closing the game. The latest 100 are kept by default.
- Enter the exact number to keep, from 1 to 10000. A confirmation appears if the new number would delete existing recent replays.
- Turn off **Automatically delete the oldest recent replays** to keep all of them. Nothing limits the disk space in that case.
- Choose **Memory only** to stop writing recent replays to disk. They then disappear when the game closes, and a limit always applies.

This limit never deletes saved, pinned or imported replays.

## Folders and safety

**+** creates a folder. To rename or delete a folder, open it and use the folder menu. Built-in locations cannot be renamed or deleted. Folder deletion is confirmed and preserves recordings. Use **Actions > Move to folder...** to move a recording.

Delete/Suppr opens a confirmation to move a replay into **library Trash**. This is a reversible visibility state in `config/bridgetap/replay-browser.properties`: it never rewrites or deletes replay files and does not change RunHistory's API. Choose Trash and Restore replay to show it again. Other legacy views still retain their source recordings. Unsaved recent replays in Trash can still be removed by the recent limit. Existing automatic cleanup/retention rules still apply. Save important runs before using Trash if you need to retain them.

The last folder, sort/direction, search and filters persist between openings and restarts. If a remembered custom folder has been removed, the browser falls back to All replays.

## Appearance and scaling

Use **Settings > Menu style** to change the look of all BridgeTap menus. Folders, filters, selection and Trash stay the same in every style. Choose Frost, Midnight, Paper, Inventory, Classic, Noir, Slate (the default) or Carbon. Frost, Midnight, Paper and Inventory have a light and a dark mode. Frost, Midnight, Paper and Noir accept your own color, and Frost and Classic have a blur setting. Settings persist separately in `config/bridgetap/bridgeglass-theme.json`. Gameplay HUD palettes and OneClient's own theme stay independent. See [BridgeGlass rendering](BRIDGEGLASS.md) for architecture and compatibility.

The library is drawn on a canvas 540 units high, including the bar, that widens with the window. On very small windows everything shrinks to avoid overlap. Hover clipped text to read it in full.
