import assert from 'node:assert/strict';
import {replayKeyMask} from '../web/replay.js';

const frames = [[0, 0], [16, 256], [0, 0], [4, 128]].map(inputs => ({inputs}));
const replay = {frames};
assert.equal(replayKeyMask(replay, 0), 0);
assert.equal(replayKeyMask(replay, 0.99), 0);
assert.equal(replayKeyMask(replay, 1), 16 | 256);
assert.equal(replayKeyMask(replay, 2), 0);
assert.equal(replayKeyMask(replay, 3), 4 | 128);
assert.equal(replayKeyMask(replay, 25), 4);
assert.equal(replayKeyMask(replay, 2), 0);
assert.equal(replayKeyMask({frames, legacyPhase: true}, 1), 0);
assert.equal(replayKeyMask({frames, legacyPhase: true}, 2), 4 | 128);
assert.equal(replayKeyMask({frames: [frames[3]]}, 0), 4 | 128);
assert.equal(replayKeyMask({frames: [{}]}, 0), null);
assert.deepEqual(frames[3].inputs, [4, 128]);
const jumps = {frames: [[16, 0, 0], [16, 0, 0], [0, 0, 16], [16, 16, 0], [17, 256, 0],
  [16, 16, 0], [16, 16, 16], [0, 0, 16], [0, 16, 16]].map(inputs => ({inputs}))};
assert.equal(replayKeyMask(jumps, 0), 16);
assert.deepEqual(jumps.frames.map((_, tick) => replayKeyMask(jumps, tick, true)),
  [0, 0, 0, 16, 257, 0, 16, 0, 16]);
assert.equal(replayKeyMask(jumps, 2.99, true), 0);
assert.equal(replayKeyMask(jumps, 3.99, true), 16);
assert.equal(replayKeyMask(jumps, 4, false), 273);
assert.equal(replayKeyMask({frames: jumps.frames.slice(3)}, 0, true), 16);
assert.equal(replayKeyMask({frames: [{}]}, 0, true), null);
console.log('PASS: web replay keys, legacy timing, seeking and end-of-recording holds');
