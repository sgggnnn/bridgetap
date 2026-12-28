import com.bridger.momentum.*;
import java.util.*;

/** The live overlay keeps the newest labels; chat and the recorded entries stay complete. */
public final class LabelScrollRegression {
    private static void check(boolean value, String why) { if (!value) throw new AssertionError(why); }

    private static List<String> hud(List<JumpEntry> run) { return EntryFormatter.runLines(run, false, true); }

    private static void write(Properties props) throws Exception {
        try (java.io.FileWriter writer = new java.io.FileWriter("config/bridgetap.properties")) { props.store(writer, ""); }
        BridgeConfig.load();
    }

    public static void main(String[] args) throws Exception {
        check(BridgeConfig.scrollLabels && BridgeConfig.maxLabels == 10, "Scrolling must default to 10 labels");
        BridgeConfig.displayMode = "ALL";
        List<JumpEntry> run = new ArrayList<>();
        run.add(new JumpEntry("1.1 Flat", .5, .5, Double.NaN, 5, JumpEntry.EntryType.FLAT));
        for (int i = 1; i <= 9; i++) run.add(new JumpEntry("Tap Speed #" + i, .5, .5, .01, 9, JumpEntry.EntryType.TAP));
        check(hud(run).size() == 10 && hud(run).get(0).contains("1.1 Flat"), "Opening left before the overlay was full");

        run.add(new JumpEntry("Tap Speed #10", .5, .5, .01, 9, JumpEntry.EntryType.TAP));
        check(hud(run).size() == 10 && hud(run).get(0).contains("Tap Speed #1:") && hud(run).get(9).contains("Tap Speed #10:"),
                "The next tap must push out the opening");
        run.add(new JumpEntry("Turn", .5, .5, .01, 12, JumpEntry.EntryType.TURN));
        check(hud(run).get(0).contains("Tap Speed #2:") && hud(run).get(9).contains("Turn"), "Scrolling stopped after one label");
        check(run.size() == 12 && EntryFormatter.runLines(run, false, false).size() == 12, "Chat or recorded labels were trimmed");

        BridgeConfig.maxLabels = 3;
        check(hud(run).size() == 3 && hud(run).get(0).contains("Tap Speed #9:"), "Custom limit ignored");
        BridgeConfig.scrollLabels = false;
        check(hud(run).size() == 12, "Disabled scrolling still hides labels");
        BridgeConfig.scrollLabels = true;
        BridgeConfig.maxLabels = 1;
        BridgeConfig.displayMode = "LAST_TURN";
        check(hud(run).size() == 2, "Last + Turn summary was trimmed");

        BridgeConfig.scrollLabels = false;
        BridgeConfig.maxLabels = 7;
        BridgeConfig.save();
        BridgeConfig.scrollLabels = true;
        BridgeConfig.maxLabels = 10;
        BridgeConfig.load();
        check(!BridgeConfig.scrollLabels && BridgeConfig.maxLabels == 7, "Scroll settings did not persist");
        for (String bad : new String[]{"0", "51", "many"}) {
            Properties props = new Properties();
            props.setProperty("maxLabels", bad);
            write(props);
            check(BridgeConfig.maxLabels == 10, "Invalid limit accepted: " + bad);
        }
        write(new Properties());
        check(BridgeConfig.scrollLabels && BridgeConfig.maxLabels == 10, "Older settings files need the defaults");
        System.out.println("PASS: label scrolling, custom limit, on/off switch, complete chat and saved settings");
    }
}
