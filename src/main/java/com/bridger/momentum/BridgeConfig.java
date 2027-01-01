package com.bridger.momentum;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.util.Properties;

public class BridgeConfig {
    private static final File CONFIG_FILE = new File("config/bridgetap.properties");

    public static boolean enabled = true;
    public static boolean showJumpCounters = true;
    public static boolean showCounterLabels = true;
    /** Live overlay only: once full, the oldest row leaves as a new one arrives. */
    public static boolean scrollLabels = true;
    public static final int DEFAULT_MAX_LABELS = 10, MAX_LABELS_LIMIT = 50;
    public static int maxLabels = DEFAULT_MAX_LABELS;
    public static boolean modEnabled = true;
    public static boolean hideOnF3 = true;
    public static int hudX = 10;
    public static int hudY = 10;
    public static double hudScale = 1.0;
    public static int counterHudX = 300, counterHudY = 10;
    public static double counterHudScale = 1.0;
    public static int replayHudX=-1,replayHudY=-1,inputHudX=10,inputHudY=10;
    public static double replayHudScale=1.0,inputHudScale=1.0;
    public static String preferredAxis = "AUTO"; // AUTO, Z, or X
    public static boolean backgroundEnabled = true;
    public static boolean textShadow = true;
    public static boolean showGainType = false;
    public static boolean chatOutput = false;
    public static boolean autoFailAnalysis = false;
    public static String failedDisplay = "ALL";
    public static boolean showReplayInfo = true;
    public static boolean showReplayCoordinates = true;
    public static boolean detailedReplayInfo = false;
    public static boolean showBridgeVelocity = false;
    public static boolean showJumpAngle = false;
    public static boolean jumpAnglePreviousTick = false;
    public static boolean showYawLabel = true;
    /** Show the jump angle on flats only, including 4b flats. */
    public static boolean angleOnFlatOnly = false;
    /** Off by default: shared replays keep the player identity and the run's saved details. */
    public static boolean anonymizeSharedReplays = false;
    public static boolean showBothAxes = false;
    public static boolean showReplayInputs = true;
    public static boolean replayJumpPressOnly = false;
    public static boolean showLiveInputs = false;
    public static boolean useNoGayLabel = false;
    public static String replaySort="NEWEST";
    public static String replayQuery="", replayStatus="ALL", replayAxis="ALL", replayTechnique="ALL", replayContent="ALL";
    public static String replaySource="ALL",replayMode="ALL";
    public static String replayMinTime="", replayMaxTime="";
    public static final String[] COLOR_NAMES = {"Labels", "Coordinates", "Positive delta", "Negative delta", "Ticks", "Gain", "No Gain", "Header", "Background", "Border", "Velo", "Axis delta positive", "Axis delta negative", "Jump angle", "Zero jump delta", "1.0 Flat", "1.05 Flat", "1.1 Flat", "1.15 Flat", "1.2 Flat", "4b Flat", "Other flats", "Tap Speed", "4b Tap Speed", "Hold Speed", "4b Hold Speed", "5b Late", "6b Late", "Turn", "Fail Tap / Fail 4b", "Head hitter", "Plates", "Other jumps"};
    public static final String[] colors = {"b", "e", "a", "c", "7", "a", "e", "b", "0", "7", "7", "a", "c", "7", "e", "b", "b", "b", "b", "b", "b", "b", "b", "b", "b", "b", "b", "b", "b", "b", "b", "b", "b"};
    public static String color(int part) { return "\u00a7" + colors[part]; }
    public static int rgb(int part) {
        int[] palette={0x000000,0x0000AA,0x00AA00,0x00AAAA,0xAA0000,0xAA00AA,0xFFAA00,0xAAAAAA,0x555555,0x5555FF,0x55FF55,0x55FFFF,0xFF5555,0xFF55FF,0xFFFF55,0xFFFFFF};
        return palette[Integer.parseInt(colors[part],16)];
    }
    public static String displayMode = "ALL"; // ALL, COORDS, COORDS_ONLY, TICKS, or TIME
    public static int tickOffset = 0;
    public static int plateTickOffset = 0;
    public static int turnTicks = 15;

    public static boolean shouldShowHud(boolean debugOpen) { return enabled && !(hideOnF3 && debugOpen); }

    public static boolean shouldShowCounters(boolean debugOpen) {
        return showJumpCounters && !(hideOnF3 && debugOpen);
    }

    public static int defaultCounterX() {
        return hudY >= 46 || hudX >= 116 ? 10 : 300;
    }

    public static void load() {
        if (!CONFIG_FILE.exists()) {
            save();
            return;
        }
        try (FileReader reader = new FileReader(CONFIG_FILE)) {
            Properties props = new Properties();
            props.load(reader);
            enabled = Boolean.parseBoolean(props.getProperty("enabled", "true"));
            modEnabled = Boolean.parseBoolean(props.getProperty("modEnabled", "true"));
            hideOnF3 = Boolean.parseBoolean(props.getProperty("hideOnF3", "true"));
            hudX = Integer.parseInt(props.getProperty("hudX", "10"));
            hudY = Integer.parseInt(props.getProperty("hudY", "10"));
            hudScale = Double.parseDouble(props.getProperty("hudScale", "1.0"));
            if (hudScale < 0.5 || hudScale > 2.0) hudScale = 1.0;
            showJumpCounters = Boolean.parseBoolean(props.getProperty("showJumpCounters", "true"));
            showCounterLabels = Boolean.parseBoolean(props.getProperty("showCounterLabels", "true"));
            scrollLabels = Boolean.parseBoolean(props.getProperty("scrollLabels", "true"));
            maxLabels = parseMaxLabels(props.getProperty("maxLabels"));
            counterHudX = Integer.parseInt(props.getProperty("counterHudX", String.valueOf(defaultCounterX())));
            counterHudY = Integer.parseInt(props.getProperty("counterHudY", "10"));
            counterHudScale = validScale(props.getProperty("counterHudScale", String.valueOf(hudScale)));
            replayHudX=Integer.parseInt(props.getProperty("replayHudX","-1"));replayHudY=Integer.parseInt(props.getProperty("replayHudY","-1"));
            inputHudX=Integer.parseInt(props.getProperty("inputHudX","10"));inputHudY=Integer.parseInt(props.getProperty("inputHudY","10"));
            replayHudScale=validScale(props.getProperty("replayHudScale","1.0"));inputHudScale=validScale(props.getProperty("inputHudScale","1.0"));
            preferredAxis = props.getProperty("preferredAxis", "AUTO");
            backgroundEnabled = Boolean.parseBoolean(props.getProperty("backgroundEnabled", "true"));
            textShadow = Boolean.parseBoolean(props.getProperty("textShadow", "true"));
            showGainType = Boolean.parseBoolean(props.getProperty("showGainType", "false"));
            chatOutput = Boolean.parseBoolean(props.getProperty("chatOutput", "false"));
            autoFailAnalysis = Boolean.parseBoolean(props.getProperty("autoFailAnalysisOptIn", "false")) && Boolean.parseBoolean(props.getProperty("autoFailAnalysis", "false"));
            failedDisplay = props.getProperty("failedDisplay", "ALL");
            if(!java.util.Arrays.asList("ALL","HIDE","FAIL_TAPS_ONLY").contains(failedDisplay))failedDisplay="ALL";
            showBridgeVelocity = Boolean.parseBoolean(props.getProperty("showBridgeVelocity", "false"));
            showJumpAngle = Boolean.parseBoolean(props.getProperty("showJumpAngle", "false"));
            jumpAnglePreviousTick = Boolean.parseBoolean(props.getProperty("jumpAnglePreviousTick", "false"));
            showYawLabel = Boolean.parseBoolean(props.getProperty("showYawLabel", "true"));
            angleOnFlatOnly = Boolean.parseBoolean(props.getProperty("angleOnFlatOnly", "false"));
            anonymizeSharedReplays = Boolean.parseBoolean(props.getProperty("anonymizeSharedReplays", "false"));
            showBothAxes = Boolean.parseBoolean(props.getProperty("showBothAxes", "false"));
            showReplayInfo = Boolean.parseBoolean(props.getProperty("showReplayInfo", "true"));
            showReplayCoordinates = Boolean.parseBoolean(props.getProperty("showReplayCoordinates", "true"));
            detailedReplayInfo = Boolean.parseBoolean(props.getProperty("detailedReplayInfo", "false"));
            showLiveInputs = Boolean.parseBoolean(props.getProperty("showLiveInputs", "false"));
            showReplayInputs = Boolean.parseBoolean(props.getProperty("showReplayInputs", "true"));
            replayJumpPressOnly = Boolean.parseBoolean(props.getProperty("replayJumpPressOnly", "false"));
            useNoGayLabel = Boolean.parseBoolean(props.getProperty("useNoGayLabel", "false"));
            replaySort=ReplaySort.parse(props.getProperty("replaySort","NEWEST")).name();
            replayQuery=props.getProperty("replayQuery", "");
            replayStatus=props.getProperty("replayStatus", "ALL");
            replaySource=props.getProperty("replaySource","ALL");
            replayMode=props.getProperty("replayMode","ALL");
            replayAxis=props.getProperty("replayAxis", "ALL");
            replayTechnique=props.getProperty("replayTechnique", "ALL");
            replayContent=props.getProperty("replayContent", "ALL");
            replayMinTime=props.getProperty("replayMinTime", "");
            replayMaxTime=props.getProperty("replayMaxTime", "");
            for(int i=0;i<colors.length;i++){
                String value=props.getProperty("color."+i,colors[i]).toLowerCase(java.util.Locale.US);
                if(value.matches("[0-9a-f]"))colors[i]=value;
            }
            displayMode = props.getProperty("displayMode", "ALL").toUpperCase(java.util.Locale.US);
            if (!displayMode.equals("ALL") && !displayMode.equals("COORDS") && !displayMode.equals("COORDS_ONLY") && !displayMode.equals("LAST_TURN") && !displayMode.equals("TICKS") && !displayMode.equals("TIME")) {
                displayMode = "ALL";
            }
            tickOffset = parseOffset(props.getProperty("tickOffset", "0"), 0);
            plateTickOffset = parseOffset(props.getProperty("plateTickOffset", "0"), 0);
            turnTicks = Integer.parseInt(props.getProperty("turnTicks", "15"));
            if (turnTicks != 12 && turnTicks != 15) turnTicks = 15;
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void save() {
        try {
            File parent = CONFIG_FILE.getParentFile();
            if (parent != null && !parent.exists()) {
                parent.mkdirs();
            }
            try (FileWriter writer = new FileWriter(CONFIG_FILE)) {
                Properties props = new Properties();
                props.setProperty("enabled", String.valueOf(enabled));
                props.setProperty("showJumpCounters", String.valueOf(showJumpCounters));
                props.setProperty("showCounterLabels", String.valueOf(showCounterLabels));
                props.setProperty("scrollLabels", String.valueOf(scrollLabels));
                props.setProperty("maxLabels", String.valueOf(maxLabels));
                props.setProperty("counterHudX", String.valueOf(counterHudX));
                props.setProperty("counterHudY", String.valueOf(counterHudY));
                props.setProperty("counterHudScale", String.valueOf(counterHudScale));
                props.setProperty("modEnabled", String.valueOf(modEnabled));
                props.setProperty("hideOnF3", String.valueOf(hideOnF3));
                props.setProperty("hudX", String.valueOf(hudX));
                props.setProperty("hudY", String.valueOf(hudY));
                props.setProperty("hudScale", String.valueOf(hudScale));
                props.setProperty("replayHudX",String.valueOf(replayHudX));props.setProperty("replayHudY",String.valueOf(replayHudY));
                props.setProperty("inputHudX",String.valueOf(inputHudX));props.setProperty("inputHudY",String.valueOf(inputHudY));
                props.setProperty("replayHudScale",String.valueOf(replayHudScale));props.setProperty("inputHudScale",String.valueOf(inputHudScale));
                props.setProperty("preferredAxis", preferredAxis);
                props.setProperty("backgroundEnabled", String.valueOf(backgroundEnabled));
                props.setProperty("textShadow", String.valueOf(textShadow));
                props.setProperty("showGainType", String.valueOf(showGainType));
                props.setProperty("chatOutput", String.valueOf(chatOutput));
                props.setProperty("autoFailAnalysis", String.valueOf(autoFailAnalysis));
                props.setProperty("autoFailAnalysisOptIn", "true");
                props.setProperty("failedDisplay", failedDisplay);
                props.setProperty("showBridgeVelocity",String.valueOf(showBridgeVelocity));
                props.setProperty("showJumpAngle",String.valueOf(showJumpAngle));
                props.setProperty("jumpAnglePreviousTick", String.valueOf(jumpAnglePreviousTick));
                props.setProperty("showYawLabel", String.valueOf(showYawLabel));
                props.setProperty("angleOnFlatOnly", String.valueOf(angleOnFlatOnly));
                props.setProperty("anonymizeSharedReplays",String.valueOf(anonymizeSharedReplays));
                props.setProperty("showBothAxes",String.valueOf(showBothAxes));
                props.setProperty("showReplayInfo", String.valueOf(showReplayInfo));
                props.setProperty("showReplayCoordinates", String.valueOf(showReplayCoordinates));
                props.setProperty("detailedReplayInfo", String.valueOf(detailedReplayInfo));
                props.setProperty("showLiveInputs", String.valueOf(showLiveInputs));
                props.setProperty("showReplayInputs", String.valueOf(showReplayInputs));
                props.setProperty("replayJumpPressOnly", String.valueOf(replayJumpPressOnly));
                props.setProperty("useNoGayLabel", String.valueOf(useNoGayLabel));
                props.setProperty("replaySort",replaySort);
                props.setProperty("replayQuery",replayQuery);
                props.setProperty("replayStatus",replayStatus);
                props.setProperty("replaySource",replaySource);
                props.setProperty("replayMode",replayMode);
                props.setProperty("replayAxis",replayAxis);
                props.setProperty("replayTechnique",replayTechnique);
                props.setProperty("replayContent",replayContent);
                props.setProperty("replayMinTime",replayMinTime);
                props.setProperty("replayMaxTime",replayMaxTime);
                for(int i=0;i<colors.length;i++)props.setProperty("color."+i,colors[i]);
                props.setProperty("displayMode", displayMode);
                props.setProperty("tickOffset", String.valueOf(tickOffset));
                props.setProperty("plateTickOffset", String.valueOf(plateTickOffset));
                props.setProperty("turnTicks", String.valueOf(turnTicks));
                props.store(writer, "BridgeTap Configuration");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static double validScale(String text){double value=Double.parseDouble(text);return Double.isFinite(value)&&value>=.5&&value<=2?value:1;}
    private static int parseMaxLabels(String value) {
        try {
            int count = Integer.parseInt(value);
            return count >= 1 && count <= MAX_LABELS_LIMIT ? count : DEFAULT_MAX_LABELS;
        } catch (NumberFormatException e) {
            return DEFAULT_MAX_LABELS;
        }
    }
    private static int parseOffset(String value, int fallback) {
        try {
            int offset = Integer.parseInt(value);
            return offset >= -40 && offset <= 40 ? offset : fallback;
        } catch (NumberFormatException e) {
            return fallback;
        }
    }
}
