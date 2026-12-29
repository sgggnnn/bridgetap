package com.bridger.momentum;

/**
 * Spots server-side respawns during a run. The client moves the player inside a tick,
 * so any displacement between two ticks comes from a server teleport.
 */
public final class RespawnDetector {
    /** Without a respawn item, ignore short anticheat setbacks. */
    static final double TELEPORT_DISTANCE = 6.0;
    /** A respawn item can be used close to the start of the bridge. */
    static final double ITEM_TELEPORT_DISTANCE = 1.0;
    /** Leaves one second for the server to answer after the item was held. */
    static final int ITEM_TICKS = 20;

    private Object player;
    private double x, y, z;
    private int tick, itemTick;
    private boolean itemHeld;

    public void clear() { player = null; itemHeld = false; }

    public void startRun() { itemHeld = false; }

    /** Records where the client left the player. Pass holdingItem only for non-block items held during a run. */
    public void endTick(Object player, double x, double y, double z, int tick, boolean holdingItem) {
        this.player = player;
        this.x = x; this.y = y; this.z = z;
        this.tick = tick;
        if (holdingItem) { itemHeld = true; itemTick = tick; }
    }

    /** Call at the start of a tick, before the client moves the player. */
    public boolean respawned(Object player, double x, double y, double z, int tick) {
        if (this.player == null || tick - this.tick != 1) return false;
        if (this.player != player) return true;
        double dx = x - this.x, dy = y - this.y, dz = z - this.z;
        double limit = itemHeld && tick - itemTick <= ITEM_TICKS ? ITEM_TELEPORT_DISTANCE : TELEPORT_DISTANCE;
        return dx * dx + dy * dy + dz * dz >= limit * limit;
    }
}
