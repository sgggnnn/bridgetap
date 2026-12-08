const JUMP = 1 << 4;
const pressedJump = frame => frame.inputs != null && ((frame.inputs[0] | frame.inputs[1]) & JUMP) !== 0;

/**
 * Takeoff frames (first airborne frame), with the same rules as the mod's
 * ReplayJumpBookmarks: a jump-sized rise from the ground, no teleport, and a
 * Space press when the recording has inputs. The jump tick itself is takeoff - 1.
 */
export function takeoffs(frames) {
  return frames.flatMap((b, i) => {
    if (!i) return [];
    const a = frames[i - 1], rise = b.y - a.y;
    if (!a.ground || b.ground || rise <= .001 || rise > .65 ||
        Math.abs(b.x - a.x) > 2 || Math.abs(b.z - a.z) > 2) return [];
    const telemetry = a.inputs != null || b.inputs != null;
    if (telemetry ? !pressedJump(a) && !pressedJump(b) : rise < .2) return [];
    return [i];
  });
}

/** The frame the mod samples a jump's coordinate from: the last one on the ground. */
export const jumpFrame = takeoff => Math.max(0, takeoff - 1);

export function quarterTurn(a, b) {
  function direction(frames) {
    const start = frames[0];
    const sample = frames.find(f => Math.hypot(f.x - start.x, f.z - start.z) >= 2);
    return sample ? Math.round(Math.atan2(sample.x - start.x, sample.z - start.z) / (Math.PI / 2)) : 0;
  }
  return (direction(a) - direction(b)) * Math.PI / 2;
}

export function compareRows(a, b, tick) {
  const values = replay => {
    const index = Math.min(tick, replay.frames.length - 1);
    const frame = replay.frames[index], previous = replay.frames[Math.max(0, index - 1)];
    const sample = replay.frames[Math.min(index + Number(replay.legacyPhase), replay.frames.length - 1)];
    const axes = ['x', 'y', 'z'];
    const velocity = sample.velocity ?? axes.map(axis => frame[axis] - previous[axis]);
    const inputs = ((sample.inputs?.[0] ?? 0) | (sample.inputs?.[1] ?? 0));
    return [
      index,
      ...(axes.map(axis => frame[axis].toFixed(3))),
      frame.yaw.toFixed(2) + '° / ' + frame.pitch.toFixed(2) + '°',
      Math.hypot(velocity[0], velocity[2]).toFixed(3) + (sample.velocity ? '' : ' (estimated)'),
      frame.ground ? 'On ground' : 'In the air',
      frame.sneak ? 'Yes' : 'No',
      sample.inputs ? ['↑', '↓', '←', '→', 'Jump', 'Sneaking', 'Sprint', 'LMB', 'RMB', 'MMB']
        .filter((_, bit) => inputs & (1 << bit)).join(' ') || 'None' : 'Not recorded'
    ];
  };
  const valuesA = values(a), valuesB = values(b);
  return ['Tick', 'X', 'Y', 'Z', 'Yaw / pitch', 'Horizontal speed (blocks/tick)',
    'State', 'Sneaking', 'Inputs'].map((label, index) => [label, valuesA[index], valuesB[index]]);

}

export function momentum(z) {
  return Math.round((Math.abs(z) % 1) * 1000) % 1000;
}

export function jumpSamples(replay) {
  const {frames, legacyPhase} = replay;
  return takeoffs(frames).map(tick => {
    // Angles: the takeoff frame holds the rotation used during the jump tick.
    // Position and inputs: the jump tick's own frame (last on the ground), as in the mod.
    const frame = frames[tick], ground = frames[jumpFrame(tick)];
    const inputs = frames[Math.min(jumpFrame(tick) + (legacyPhase ? 1 : 0), frames.length - 1)].inputs;
    const mask = inputs ? inputs[0] | inputs[1] : 0;
    return {
      tick,
      momentum: momentum(ground.z),
      yaw: frame.yaw,
      pitch: frame.pitch,
      cps: inputs?.slice(6, 9),
      keys: inputs && ['W', 'S', 'A', 'D', 'Space', 'Sneak', 'Sprint', 'LMB', 'RMB', 'MMB']
        .filter((_, bit) => mask & (1 << bit))
    };
  });
}
