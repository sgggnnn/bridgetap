# Replay timeline and A/B loops

While watching a replay, open the **Bookmarks** book (hotbar slot 5). The new timeline lets you click or drag to an exact tick; scrubbing pauses playback.

- **Set A** marks the current tick as the beginning.
- Scrub or use a jump marker to reach a later tick, then **Set B**.
- **Play A-B** closes the menu and repeats that passage at the current playback speed.
- **Clear loop** returns to normal playback. Manual navigation remains available.

The range is local to the current playback session and disappears when that session ends. B must be after A. Moving A past B clears B and disables the loop. Looping rewinds both the ghost and placed blocks, using the same scene reconstruction as ordinary seeking. Pausing stops loop progression. Video rendering keeps its original full-run timing and never advances through the A/B loop.

For a run opened from the library, **Watch replay** starts playback paused before you edit the range. Bookmark persistence and the saved replay format are unchanged.
