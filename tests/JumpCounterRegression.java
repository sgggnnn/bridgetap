import com.bridger.momentum.*;
import com.bridger.momentum.JumpEntry.EntryType;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.nio.file.Files;
import java.nio.file.Paths;

public final class JumpCounterRegression {
    private static final class Canvas implements UiCanvas {
        final List<String> text = new ArrayList<>();
        final List<Integer> positions = new ArrayList<>();
        final List<Integer> xPositions = new ArrayList<>();
        public int width(String s) { return HudText.unformatted(s).length() * 6; }
        public void rect(int x, int y, int w, int h, int color) {}
        public void text(String s, int x, int y, int color) {
            text.add(HudText.unformatted(s));
            positions.add(y);
            xPositions.add(x);
            if (BridgeConfig.showCounterLabels && text.size() % 2 == 0 && x + width(s) != JumpCounterOverlay.PREVIEW.width(this) - 4)
                throw new AssertionError("Counter column moved");
        }
        public void textScaled(String s, int x, int y, int color, float scale) { text(s, x, y, color); }
    }

    private static JumpEntry entry(String label, EntryType type) {
        return new JumpEntry(label, .52, .52, .02, 9, type);
    }

    private static void expect(List<JumpEntry> entries, int flats, int speeds) {
        Canvas canvas = new Canvas();
        JumpCounterOverlay overlay = JumpCounterOverlay.from(entries);
        overlay.paint(canvas, overlay.width(canvas));
        if (!canvas.text.equals(Arrays.asList("4B", "" + flats, "Speed Tap", "" + speeds))
                || !canvas.positions.equals(Arrays.asList(4, 4, 16, 16)))
            throw new AssertionError("Unexpected counter rows " + canvas.text);
    }

    public static void main(String[] args) throws Exception {
        List<JumpEntry> run = new ArrayList<>();
        expect(run, 0, 0);
        run.add(entry(BridgeDetection.flatLabel(12, 1.05), EntryType.FLAT));
        expect(run, 1, 0);
        run.add(entry("4b Flat #1", EntryType.TAP));
        expect(run, 2, 0);
        run.add(entry("4b Flat #2", EntryType.TAP));
        expect(run, 3, 0);
        run.add(entry("Tap Speed #1", EntryType.TAP));
        expect(run, 3, 1);
        run.add(entry("Hold Speed #2", EntryType.TAP));
        expect(run, 3, 2);
        run.add(entry("4b Tap Speed #3", EntryType.TAP));
        run.add(entry("4b Hold Speed #4", EntryType.TAP));
        run.add(entry("5b Late", EntryType.TAP));
        run.add(entry("4b Jump #12", EntryType.TAP));
        run.add(entry("Turn", EntryType.TURN));
        run.add(entry("Fail Tap", EntryType.FAIL_TAP));
        run.add(entry("Fail 4b", EntryType.FAIL_TAP));
        run.add(entry("Head hitter", EntryType.HEAD_HITTER));
        run.add(entry("Plates", EntryType.PLATES));
        List<String> original = EntryFormatter.lines(run);
        expect(run, 3, 4);
        expect(run, 3, 4);
        if (!original.equals(EntryFormatter.lines(run))) throw new AssertionError("Run history changed");
        for (int i = 0; i < 100; ++i) run.add(entry("Tap Speed #" + (i + 5), EntryType.TAP));
        expect(run, 3, 104);
        JumpCounterOverlay current = JumpCounterOverlay.from(run);
        Canvas digits = new Canvas();
        int labeledWidth = current.width(digits);
        BridgeConfig.showCounterLabels = false;
        int compactWidth = current.width(digits);
        current.paint(digits, compactWidth);
        if (compactWidth >= labeledWidth || compactWidth != JumpCounterOverlay.PREVIEW.width(digits)
                || !digits.text.equals(Arrays.asList("3", "104")) || !digits.positions.equals(Arrays.asList(4, 16)))
            throw new AssertionError("Compact mode must keep exactly two numbers and match the editor bounds");
        for (int i = 0; i < 2; i++)
            if (2 * digits.xPositions.get(i) + digits.width(digits.text.get(i)) != compactWidth)
                throw new AssertionError("Numbers must be centered");
        BridgeConfig.showCounterLabels = true;
        expect(run, 3, 104);
        run.clear();
        expect(run, 0, 0);
        run.add(entry("1.0 Flat", EntryType.FLAT));
        run.add(entry("Tap Speed #2", EntryType.TAP));
        expect(run, 0, 1);
        BridgeConfig.save();
        Files.write(Paths.get("config/bridgetap.properties"), Arrays.asList("displayMode=ALL", "hudY=77"));
        BridgeConfig.load();
        if (!BridgeConfig.showJumpCounters || !BridgeConfig.showCounterLabels || !BridgeConfig.enabled || BridgeConfig.hudY != 77
                || BridgeConfig.counterHudY + JumpCounterOverlay.HEIGHT > BridgeConfig.hudY)
            throw new AssertionError("Old profile must show both overlays separately");
        BridgeConfig.counterHudX = 181;
        BridgeConfig.counterHudY = 62;
        BridgeConfig.counterHudScale = 1.25;
        BridgeConfig.showJumpCounters = false;
        BridgeConfig.save();
        BridgeConfig.showJumpCounters = true;
        BridgeConfig.load();
        if (BridgeConfig.showJumpCounters || !BridgeConfig.shouldShowHud(false))
            throw new AssertionError("Hiding counters hid the coordinate HUD");
        BridgeConfig.enabled = false;
        BridgeConfig.showJumpCounters = true;
        BridgeConfig.showCounterLabels = false;
        BridgeConfig.save();
        BridgeConfig.showCounterLabels = true;
        BridgeConfig.showJumpCounters = false;
        BridgeConfig.counterHudX = BridgeConfig.counterHudY = 0;
        BridgeConfig.counterHudScale = 1;
        BridgeConfig.load();
        if (!BridgeConfig.shouldShowCounters(false) || BridgeConfig.showCounterLabels || BridgeConfig.shouldShowHud(false)
                || BridgeConfig.counterHudX != 181 || BridgeConfig.counterHudY != 62
                || BridgeConfig.counterHudScale != 1.25 || BridgeConfig.hudY != 77)
            throw new AssertionError("Layout or independent visibility not saved");
        BridgeConfig.chatOutput = true;
        if (!BridgeConfig.shouldShowCounters(false) || BridgeConfig.shouldShowCounters(true))
            throw new AssertionError("Chat output or F3 interfered with counter visibility");
        BridgeConfig.enabled = true;
        BridgeConfig.chatOutput = false;
        BridgeConfig.showCounterLabels = true;
        BridgeConfig.save();
        System.out.println("PASS: fixed 4B and Speed Tap rows, tap/hold variants, reset and HUD settings");
    }
}
