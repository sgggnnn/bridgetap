package com.bridger.momentum;

import java.util.List;

/** Two fixed rows for the current attempt, shared by live play and both HUD editors. */
public final class JumpCounterOverlay {
    public static final JumpCounterOverlay PREVIEW = new JumpCounterOverlay(3, 5);
    public static final int HEIGHT = 28;
    private static final int PADDING = 4;
    private static final String FLAT = "4B", SPEED = "Speed Tap";
    private final String flats, speeds;

    private JumpCounterOverlay(int flats, int speeds) {
        this.flats = Integer.toString(flats);
        this.speeds = Integer.toString(speeds);
    }

    /** Rebuild from confirmed entries so resets, corrected labels and repeated draws are idempotent. */
    public static JumpCounterOverlay from(List<JumpEntry> entries) {
        int flats = 0, speeds = 0;
        for (JumpEntry entry : entries) {
            JumpEntry.EntryType type = entry.getType();
            if (type != JumpEntry.EntryType.FLAT && type != JumpEntry.EntryType.TAP) continue;
            String label = entry.getLabel();
            // The opening flat is unnumbered. Later flats are stored as TAP in both builds.
            if (label.equals("4b Flat") || label.startsWith("4b Flat #")) {
                flats++;
            } else if (type == JumpEntry.EntryType.TAP && (label.startsWith("Tap Speed")
                    || label.startsWith("Hold Speed") || label.startsWith("4b Tap Speed")
                    || label.startsWith("4b Hold Speed"))) {
                speeds++;
            }
        }
        return new JumpCounterOverlay(flats, speeds);
    }

    public int width(UiCanvas ui) {
        int digits = Math.max(ui.width("999"), Math.max(ui.width(flats), ui.width(speeds)));
        int labels = BridgeConfig.showCounterLabels ? Math.max(ui.width(FLAT), ui.width(SPEED)) + 8 : 0;
        return PADDING * 2 + labels + digits;
    }

    public void render(UiCanvas canvas, int screenWidth, int screenHeight) {
        int width = width(canvas);
        OneClientIntegration.recordSize(HudLayout.COUNTERS, width, HEIGHT);
        float scale = (float)Math.min(BridgeConfig.counterHudScale,
                Math.min((screenWidth - 8.0) / width, (screenHeight - 8.0) / HEIGHT));
        int x = OverlayPlacement.clamp(BridgeConfig.counterHudX, (int)Math.ceil(width * scale), screenWidth);
        int y = OverlayPlacement.clamp(BridgeConfig.counterHudY, (int)Math.ceil(HEIGHT * scale), screenHeight);
        paint(new ScaledUiCanvas(canvas, x, y, scale), width);
    }

    public void paint(UiCanvas ui, int width) {
        if (OverlayStyle.backgroundShown(HudLayout.COUNTERS)) ui.rect(0, 0, width, HEIGHT, OverlayStyle.background(HudLayout.COUNTERS));
        row(ui, width, PADDING, FLAT, 20, flats);
        row(ui, width, PADDING + 12, SPEED, 22, speeds);
    }

    private static void row(UiCanvas ui, int width, int y, String label, int color, String value) {
        int space = width - ui.width(value);
        if (BridgeConfig.showCounterLabels) {
            ui.text(OverlayStyle.styled(HudLayout.COUNTERS, OverlayStyle.color(color) + label), PADDING, y, 0xFFFFFFFF);
        }
        int x = BridgeConfig.showCounterLabels ? space - PADDING : space / 2;
        ui.text(OverlayStyle.styled(HudLayout.COUNTERS, OverlayStyle.color(1) + value), x, y, 0xFFFFFFFF);
    }
}
