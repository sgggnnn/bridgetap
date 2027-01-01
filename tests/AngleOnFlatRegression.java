import com.bridger.momentum.*;
import java.util.*;

/** Optional jump angle: visible on flats only. */
public final class AngleOnFlatRegression {
    private static void check(boolean value, String why) { if (!value) throw new AssertionError(why); }
    private static JumpEntry jump(String label, JumpEntry.EntryType type) {
        JumpEntry entry = new JumpEntry(label, .5, .5, .01, 9, type);
        entry.setJumpYaw(-69.2);
        return entry;
    }
    public static void main(String[] args) {
        check(!BridgeConfig.angleOnFlatOnly, "Option must be off by default");
        BridgeConfig.showJumpAngle = true;
        BridgeConfig.showYawLabel = false;
        List<JumpEntry> run = Arrays.asList(jump("1.15 Flat", JumpEntry.EntryType.FLAT), jump("Tap Speed #1", JumpEntry.EntryType.TAP),
                jump("4b Flat #1", JumpEntry.EntryType.TAP), jump("Hold Speed #2", JumpEntry.EntryType.TAP), jump("5b Late", JumpEntry.EntryType.TAP));
        boolean[] flats = {true, false, true, false, false};
        for (String mode : new String[]{"ALL", "COORDS", "COORDS_ONLY", "TICKS"}) for (boolean hud : new boolean[]{true, false}) {
            BridgeConfig.displayMode = mode;
            for (boolean only : new boolean[]{false, true}) {
                BridgeConfig.angleOnFlatOnly = only;
                List<String> lines = EntryFormatter.runLines(run, false, hud);
                check(lines.size() == run.size(), "A row disappeared in " + mode);
                for (int i = 0; i < flats.length; i++)
                    check(lines.get(i).contains("-69.2\u00b0") == (!only || flats[i]), run.get(i).getLabel() + " angle in " + mode + ", flats only: " + only);
            }
        }
        BridgeConfig.showJumpAngle = false;
        check(!EntryFormatter.runLines(run, false, true).get(0).contains("\u00b0"), "Option must not turn the angle on");
        BridgeConfig.save();
        BridgeConfig.angleOnFlatOnly = false;
        BridgeConfig.load();
        check(BridgeConfig.angleOnFlatOnly, "Setting did not persist");
        System.out.println("PASS: jump angle on flats only, both outputs, every display mode, complete rows and saved setting");
    }
}
