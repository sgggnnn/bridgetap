# Replay comparison

In Replays, select recording A and click **Compare** in the details panel. Choose recording B. Statistics-only entries and Trash are excluded.

The comparison starts paused. Use Play/Pause, speed, the shared timeline, or the left/right arrows to step one tick. Space toggles playback. Starts and cardinal bridge directions are aligned for the trajectory view. A is blue; B is pink. Each takeoff row compares the same numbered jump: a positive **B - A** means B took off later. Missing jumps show `--`.

**Watch 3D overlay** opens both ghosts in the isolated replay world when a live world is available. The scene and block placements come from A; B is an aligned reference ghost labelled `[B]`. Both ghosts share pause, speed, restart and seeking. The shorter recording holds its last recorded pose until the longer ends. No recording or live-world blocks are modified.

Final times are durations, not an automatic winner: failures, different platform distances/heights and incomplete captures need interpretation. The panel flags known geometry differences and truncation. Jump numbers alone do not prove the same technique.

**Tick / jump data** opens the full inspector, also available in normal Replay details and the in-play Bookmarks screen. Switch between every recorded tick and numbered takeoffs. Inspect XYZ and fractions, view/head/body angles and angle changes, velocity components and speeds (b/t and b/s), displacement, acceleration, ground/sneak state, input edges, clicks/CPS and block placements. Old recordings distinguish estimated velocity from unavailable input telemetry.

A/B values are raw recorded data. Numeric differences align positions, vectors and yaw to the first recording. Jump mode compares the same numbered takeoff even when its tick differs; missing samples stay `--`. CSV exports include every tick or every jump for the selected mode. Replay ghost nametags show the last detected takeoff's original Z fraction (three digits, the same absolute-coordinate convention as jump labels), updating correctly on seek and rewind.

The bridge-coordinate table (Flat, Tap Speed, Turn, Fail) is also visible in normal, imported and compared replays. It uses the main HUD position/style and remains independent of live chat output and compact/hidden replay telemetry. Saved rows are revealed at their sample tick when timings are available; untimed legacy rows appear at the end. Captures without saved coordinates use generic detected-jump rows instead of invented technique labels. Toggle it under Settings > Replays > Bridge coordinate table in replays.
