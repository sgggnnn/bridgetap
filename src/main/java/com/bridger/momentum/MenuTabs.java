package com.bridger.momentum;

import java.util.*;

/** The sections of the bar shown above every BridgeTap menu. BridgeScreen draws it. */
final class MenuTabs {
    static final String REPLAYS="Replays",BLOCKS="Islands & blocks",CLIPS="Clips",STATS="Statistics",SETTINGS="Settings",GUIDE="Guide";
    static final String[] NAMES={REPLAYS,BLOCKS,CLIPS,STATS,SETTINGS,GUIDE};
    /** Tab widths, bar height and bar width on a canvas BASE units high. Other canvases scale them, so the bar stays in place between menus. */
    static final int[] WIDTHS={56,104,46,68,60,48};
    static final int BASE=516,HEIGHT=24,WIDTH=880;
    private static final Map<String,String> SCREENS=new HashMap<>();
    /** The first screen of each list is the one its tab opens. */
    private static final Set<String> ROOTS=new HashSet<>();
    private static void section(String tab,String... screens){ROOTS.add(screens[0]);for(String screen:screens)SCREENS.put(screen,tab);}
    static{
        section(REPLAYS,"ReplayFolderScreen","BridgeReplayDetailsScreen","ReplayShareScreen","ReplayBookmarksScreen","ReplayComparisonScreen","ReplayTelemetryScreen","ReplayFailureScreen","ReplayVideoExportScreen","BridgeImportScreen","ReplayStorageScreen","TasLibraryScreen");
        section(BLOCKS,"IslandScreen","IslandPresetsScreen","IslandPresetImportScreen","IslandMaterialsScreen","PlacementAppearanceScreen","SkyOverlayScreen","SectionBlocksScreen");
        section(CLIPS,"ClipScreen");section(STATS,"StatisticsScreen");section(GUIDE,"BridgeTutorialScreen");
        section(SETTINGS,"BridgeSettingsScreen","MenuThemeScreen","BridgeColorsScreen","KeybindProfilesScreen","FailureDisplayScreen");
    }
    /** Section of a screen, or "" for dialogs and in-world tools, which have no bar. */
    static String of(Class<?> screen){return SCREENS.getOrDefault(screen.getSimpleName(),"");}
    /** True for the screen a tab opens, so its own tab does nothing there. */
    static boolean root(Class<?> screen){return ROOTS.contains(screen.getSimpleName());}
    static BridgeScreen screen(String tab){
        ReplayFolderScreen library=ReplayFolderScreen.latest();
        switch(tab){
            case BLOCKS:return new IslandScreen(library);
            case CLIPS:return new ClipScreen(library);
            case STATS:return new StatisticsScreen(library);
            case SETTINGS:return new BridgeSettingsScreen(library);
            case GUIDE:return new BridgeTutorialScreen(library);
            default:return library;
        }
    }
    private MenuTabs(){}
}
