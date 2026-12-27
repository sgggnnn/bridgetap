package com.bridger.momentum;

/** Last completed client tick, sampled before the next jump can be queued. */
public final class JumpAngle {
    private int tick;
    private Object world, player;
    private double yaw;

    public void record(int tick, Object world, Object player, double yaw) {
        this.tick = tick;
        this.world = world;
        this.player = player;
        this.yaw = yaw;
    }

    public double atJump(int jumpTick, Object world, Object player, double currentYaw, boolean previousTick) {
        if (!previousTick) return currentYaw;
        if (world == null || player == null || world != this.world || player != this.player || tick != jumpTick - 1)
            return Double.NaN;
        return yaw;
    }

    public void clear() {
        world = player = null;
    }
}
