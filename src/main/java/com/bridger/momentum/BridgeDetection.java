package com.bridger.momentum;

import java.util.Locale;

/** Timing and launch geometry rules shared by the tracker and regression tests. */
public final class BridgeDetection {
    private BridgeDetection() {}

    public static String flatLabel(int ticks, double duration) {
        if (ticks >= 11 && ticks <= 12) return "4b Flat";
        if (ticks == 3) return "1.0 Flat";
        if (ticks == 4) return "1.05 Flat";
        if (ticks == 5) return "1.1 Flat";
        if (ticks == 6) return duration >= 1.175 ? "1.2 Flat" : "1.15 Flat";
        if (duration <= 1.075) return "1.05 Flat";
        if (duration <= 1.125) return "1.1 Flat";
        if (duration <= 1.175) return "1.15 Flat";
        if (duration <= 1.225) return "1.2 Flat";
        return String.format(Locale.US, "%.2f Flat", duration);
    }

    /**
     * A late opens with a jump made facing backwards: one block up but only about
     * two blocks forward, where a speed covers about three. The bridge then spans
     * five or six columns, however many blocks were placed.
     */
    public static String lateLabel(int jumpIndex, int ticks, double distance, double rise, int length) {
        if (jumpIndex != 1 || (ticks != 9 && ticks != 10) || Math.abs(rise - 1.0) > 0.12) return null;
        if (Math.abs(distance) < 1.5 || Math.abs(distance) > 2.5) return null;
        return length == 5 ? "5b Late" : length == 6 ? "6b Late" : null;
    }

    /**
     * A regular speed moves the bridge end by three columns (five blocks), a 4b
     * speed by four (six blocks). See {@link PlacementEvidence#advance}.
     */
    public static String speedTellyLabel(int ticks, double fromY, double toY, int columns) {
        if ((ticks != 9 && ticks != 10) || columns != 4 || Math.abs((toY - fromY) - 1.0) > 0.12) return null;
        return ticks == 9 ? "4b Tap Speed" : "4b Hold Speed";
    }
}
