import com.bridger.momentum.*;
import java.util.Collections;

public final class JumpAngleRegression {
    private static void check(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }

    public static void main(String[] args) {
        Object world = new Object(), player = new Object();
        JumpAngle sample = new JumpAngle();
        check(!BridgeConfig.jumpAnglePreviousTick && BridgeConfig.showYawLabel, "Legacy defaults");
        check(Double.isNaN(sample.atJump(1, world, player, 90, true)), "No previous sample");
        sample.record(50, world, player, 541);
        check(sample.atJump(51, world, player, 42, false) == 42, "At jump");
        check(Double.isNaN(sample.atJump(52, world, player, 42, true)), "Stale tick");
        check(Double.isNaN(sample.atJump(51, new Object(), player, 42, true)), "Different world");
        check(Double.isNaN(sample.atJump(51, world, new Object(), 42, true)), "Different player");
        double selected = sample.atJump(51, world, player, 42, true);
        sample.record(51, world, player, 90);
        JumpEntry entry = new JumpEntry("Tap Speed", 12.345, .345, 0, 9, JumpEntry.EntryType.TAP);
        entry.setJumpYaw(selected);
        check(entry.getJumpYaw() == -179 && sample.atJump(52, world, player, 0, true) == 90, "Per-jump yaw");
        sample.clear();
        check(Double.isNaN(sample.atJump(52, world, player, 90, true)), "Cleared sample");

        BridgeConfig.showJumpAngle = true;
        check(EntryFormatter.format(entry).endsWith("[Yaw: -179.0\u00b0]"), "Original label");
        BridgeConfig.showYawLabel = false;
        for (String mode : new String[]{"ALL", "COORDS", "COORDS_ONLY", "LAST_TURN"}) {
            BridgeConfig.displayMode = mode;
            String chat = EntryFormatter.lines(Collections.singletonList(entry)).get(0);
            String hud = EntryFormatter.hudLines(Collections.singletonList(entry)).get(0);
            for (String line : new String[]{chat, hud})
                check(line.endsWith("-179.0\u00b0") && !line.contains("Yaw"), mode + " " + line);
        }
        BridgeConfig.showJumpAngle = false;
        check(!EntryFormatter.format(entry).contains("\u00b0"), "Angle visibility");
        BridgeConfig.showJumpAngle = true;
        entry.setJumpYaw(Double.NaN);
        check(!EntryFormatter.format(entry).contains("\u00b0"), "Unavailable angle");

        BridgeConfig.displayMode = "ALL";
        BridgeConfig.jumpAnglePreviousTick = true;
        BridgeConfig.save();
        BridgeConfig.jumpAnglePreviousTick = false;
        BridgeConfig.showYawLabel = true;
        BridgeConfig.load();
        check(BridgeConfig.jumpAnglePreviousTick && !BridgeConfig.showYawLabel, "Persisted settings");
        BridgeConfig.showJumpAngle = BridgeConfig.jumpAnglePreviousTick = false;
        BridgeConfig.showYawLabel = true;
        BridgeConfig.save();
        System.out.println("PASS: jump yaw timing, continuity, numeric degrees and persistence");
    }
}
