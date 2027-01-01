# Bridge technique detection

- **5b Late**: the first jump after the opening is made facing backwards, 9 or 10 ticks later and one block higher. It covers about two blocks (1.5 to 2.5), where a speed covers about three, and the bridge then spans five columns.
- **6b Late**: the same jump, with the bridge spanning six columns.

The takeoff before a late is shown as **Jump** instead of 1.0 or 1.05 Flat.

- **4b Tap Speed**: 9 ticks between jumps, one block higher, with the end of the bridge moved four block columns forward by blocks placed during the jump (usually six blocks).
- **4b Hold Speed**: the same placements at 10 ticks.

A regular speed places five blocks over three columns. Only placed columns count for 4b speeds: the player's coordinates can cross four block edges on a regular speed, for example from .950 to .078.

The 5b/6b Late rules apply only to the opening and do not count placed blocks. The 4b speed rules can apply to subsequent jumps before the recorded turn. Heights allow 0.12 blocks of sampling tolerance. All rules work in both directions on X and Z.

Labels and numbered speed entries appear in the HUD/chat and saved run details. Technique filters distinguish 4b Tap Speed and 4b Hold Speed. Existing saved text is retained; it is not rewritten by the new rules.

Both gold and iron weighted pressure plates can mark the finish. Touching either stops the bridge and records the same Plates-1t / Plates samples. Remaining on either plate prevents a new run from starting.

## Replay video presentation

With Player POV selected, clean exports preserve the recorded skin, held item and swing animation while the ordinary Minecraft HUD is hidden. A centered crosshair is composed into clean POV frames. With the native HUD enabled, its existing crosshair is used. Follow and overview cameras have no first-person hand or added crosshair. The render-only hand override does not alter ordinary gameplay's F1 setting.
