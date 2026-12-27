package com.bridger.momentum;

/** Stable OneConfig IDs and the layout fields shared by both HUD editors. */
public final class HudLayout {
    public static final int COORDINATES = 0, REPLAY = 1, INPUTS = 2, COUNTERS = 3;
    private static final String[] TITLES = {
        "Bridge coordinates", "Replay information", "Replay keystrokes", "4B & Speed Tap counters"
    };
    public static final int COUNT = TITLES.length;

    private HudLayout() {}

    static String title(int type) { return TITLES[type]; }

    static int x(int type) {
        switch (type) {
            case COORDINATES: return BridgeConfig.hudX;
            case REPLAY: return BridgeConfig.replayHudX;
            case INPUTS: return BridgeConfig.inputHudX;
            case COUNTERS: return BridgeConfig.counterHudX;
            default: throw new IllegalArgumentException("Unknown HUD " + type);
        }
    }

    static int y(int type) {
        switch (type) {
            case COORDINATES: return BridgeConfig.hudY;
            case REPLAY: return BridgeConfig.replayHudY;
            case INPUTS: return BridgeConfig.inputHudY;
            case COUNTERS: return BridgeConfig.counterHudY;
            default: throw new IllegalArgumentException("Unknown HUD " + type);
        }
    }

    static void position(int type, int x, int y) {
        switch (type) {
            case COORDINATES: BridgeConfig.hudX=x; BridgeConfig.hudY=y; break;
            case REPLAY: BridgeConfig.replayHudX=x; BridgeConfig.replayHudY=y; break;
            case INPUTS: BridgeConfig.inputHudX=x; BridgeConfig.inputHudY=y; break;
            case COUNTERS: BridgeConfig.counterHudX=x; BridgeConfig.counterHudY=y; break;
            default: throw new IllegalArgumentException("Unknown HUD " + type);
        }
    }

    static double scale(int type) {
        switch (type) {
            case COORDINATES: return BridgeConfig.hudScale;
            case REPLAY: return BridgeConfig.replayHudScale;
            case INPUTS: return BridgeConfig.inputHudScale;
            case COUNTERS: return BridgeConfig.counterHudScale;
            default: throw new IllegalArgumentException("Unknown HUD " + type);
        }
    }

    static void scale(int type, double value) {
        value = Math.max(.5, Math.min(2, value));
        switch (type) {
            case COORDINATES: BridgeConfig.hudScale=value; break;
            case REPLAY: BridgeConfig.replayHudScale=value; break;
            case INPUTS: BridgeConfig.inputHudScale=value; break;
            case COUNTERS: BridgeConfig.counterHudScale=value; break;
            default: throw new IllegalArgumentException("Unknown HUD " + type);
        }
    }

    static boolean visible(int type) {
        switch (type) {
            case COORDINATES: return BridgeConfig.enabled;
            case REPLAY: return BridgeConfig.showReplayInfo;
            case INPUTS: return ReplaySession.active() ? BridgeConfig.showReplayInputs : BridgeConfig.showLiveInputs;
            case COUNTERS: return BridgeConfig.showJumpCounters;
            default: throw new IllegalArgumentException("Unknown HUD " + type);
        }
    }

    static void visible(int type, boolean visible) {
        switch (type) {
            case COORDINATES: BridgeConfig.enabled=visible; break;
            case REPLAY: BridgeConfig.showReplayInfo=visible; break;
            case INPUTS:
                if (ReplaySession.active()) BridgeConfig.showReplayInputs=visible;
                else BridgeConfig.showLiveInputs=visible;
                break;
            case COUNTERS: BridgeConfig.showJumpCounters=visible; break;
            default: throw new IllegalArgumentException("Unknown HUD " + type);
        }
    }
}
