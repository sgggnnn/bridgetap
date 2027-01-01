package com.bridger.momentum;

import java.util.*;
import net.minecraft.unmapped.C_85740840;

/** Settings in named groups. Every row is listed once, so the search can show it outside its page. */
public class BridgeSettingsScreen extends BridgeGlassScreen {
    private interface Control{void paint(int x,int y,int width);}
    private static final class Row {final String name;final Control control;Row(String name,Control control){this.name=name;this.control=control;}}
    private static final class Group {
        final int page,column;final String title;final List<Row> rows=new ArrayList<>();
        Group(int page,int column,String title){this.page=page;this.column=column;this.title=title;}
    }
    private static final int HUD=0,DETECTION=1,REPLAYS=2,CONTROLS=3,STYLE=4,HELP=5,ROW=32;
    private static final String[][] PAGES={{"HUD","On-screen display"},{"Detection","Jumps and timing"},{"Replays","Playback and library"},{"Controls","Keybind profiles"},{"Menu style","Look of these menus"},{"Updates & help","Version, guide, Discord"}};
    private static final String[] DESCRIPTIONS={"Choose what is shown while you bridge.","Coordinates, timing and jump calculations.","What you see in replays, and how the library sorts itself.","","","Keep BridgeTap up to date and get help."};
    private final C_85740840 parent;private final List<Group> groups=new ArrayList<>();private int category;private String search="",message="";private ReplayFolders folders;

    public BridgeSettingsScreen(){this(null);}
    public BridgeSettingsScreen(C_85740840 parent){
        this.parent=parent;try{folders=ReplayFolders.local();}catch(Exception ex){message="Library settings are unavailable.";}
        hud();detection();replays();
        group(CONTROLS,0,"Controls");link("Keybind profiles","Open",()->open(new KeybindProfilesScreen(this)));
        group(STYLE,0,"Menu style");link("Menu style and colors","Open",()->open(new MenuThemeScreen(this)));
        group(HELP,0,"BridgeTap");link("Check for updates","Check",()->UpdateManager.open(this));link("Guide and tutorials","Open",()->open(new BridgeTutorialScreen(this)));link("Discord community","Join",()->message=CommunityLinks.discord());
    }
    private void group(int page,int column,String title){groups.add(new Group(page,column,title));}
    private void row(String name,Control control){groups.get(groups.size()-1).rows.add(new Row(name,control));}
    private void onOff(String name,java.util.function.BooleanSupplier value,Runnable change){row(name,(x,y,w)->{toggle("",value.getAsBoolean(),x,y+3,w,change);clipped(name,x,y+10,w-76,TEXT);});}
    private void link(String name,String action,Runnable run){row(name,(x,y,w)->{clipped(name,x,y+10,w-158,TEXT);button(action,x+w-146,y+3,146,26,true,false,run);});}
    private void number(String name,java.util.function.Supplier<String> value,Runnable less,Runnable more){row(name,(x,y,w)->{stepper("",value.get(),x,y+4,w,less,more);clipped(name,x,y+10,w-134,TEXT);});}
    private void pick(String name,String id,String[] options,java.util.function.IntSupplier selected,java.util.function.IntConsumer change){
        row(name,(x,y,w)->{int width=Math.min(210,w/2);clipped(name,x,y+10,w-width-12,TEXT);int at=selected.getAsInt();dropdown(id,options[at],options,at,x+w-width,y+3,width,i->{change.accept(i);BridgeConfig.save();});});
    }
    private void library(String name,java.util.function.BooleanSupplier value,java.util.concurrent.Callable<?> change){
        onOff(name,value,()->{try{change.call();}catch(Exception ex){message=ex.getMessage()==null?"Could not save this setting.":ex.getMessage();}});
    }

    private void hud(){
        group(HUD,0,"Coordinates");
        onOff("Bridge coordinates",()->BridgeConfig.enabled,()->BridgeConfig.enabled=!BridgeConfig.enabled);
        onOff("Hide while F3 is open",()->BridgeConfig.hideOnF3,()->BridgeConfig.hideOnF3=!BridgeConfig.hideOnF3);
        number("Coordinate scale",()->String.format(Locale.US,"%.1fx",BridgeConfig.hudScale),
            ()->BridgeConfig.hudScale=Math.max(.5,Math.round((BridgeConfig.hudScale-.1)*10)/10.0),
            ()->BridgeConfig.hudScale=Math.min(2,Math.round((BridgeConfig.hudScale+.1)*10)/10.0));
        onOff("Coordinate text shadow",()->BridgeConfig.textShadow,()->BridgeConfig.textShadow=!BridgeConfig.textShadow);
        onOff("Coordinate background",()->BridgeConfig.backgroundEnabled,()->BridgeConfig.backgroundEnabled=!BridgeConfig.backgroundEnabled);
        String[] modes={"ALL","COORDS","COORDS_ONLY","LAST_TURN","TICKS","TIME"};
        pick("Shown values","display",new String[]{"All statistics","Coordinates with labels","Coordinates only","Last + Turn coordinates","Ticks only","Run time only"},()->Math.max(0,Arrays.asList(modes).indexOf(BridgeConfig.displayMode)),i->BridgeConfig.displayMode=modes[i]);
        group(HUD,0,"Scrolling labels");
        onOff("Auto-scroll coordinate labels",()->BridgeConfig.scrollLabels,()->BridgeConfig.scrollLabels=!BridgeConfig.scrollLabels);
        number("Labels shown before scrolling",()->String.valueOf(BridgeConfig.maxLabels),
            ()->BridgeConfig.maxLabels=Math.max(1,BridgeConfig.maxLabels-1),
            ()->BridgeConfig.maxLabels=Math.min(BridgeConfig.MAX_LABELS_LIMIT,BridgeConfig.maxLabels+1));
        group(HUD,1,"Jump counters");
        onOff("4B & Speed Tap counters",()->BridgeConfig.showJumpCounters,()->BridgeConfig.showJumpCounters=!BridgeConfig.showJumpCounters);
        onOff("Show counter labels",()->BridgeConfig.showCounterLabels,()->BridgeConfig.showCounterLabels=!BridgeConfig.showCounterLabels);
        group(HUD,1,"Layout and colors");
        link("Move and resize the overlays","Edit layout",()->open(new BridgeLayoutScreen(this)));
        link("Overlay colors","Edit colors",()->open(new BridgeColorsScreen(this)));
        group(HUD,1,"Keystrokes");
        onOff("Keystrokes outside replays",()->BridgeConfig.showLiveInputs,()->BridgeConfig.showLiveInputs=!BridgeConfig.showLiveInputs);
        onOff("Keystrokes in replays",()->BridgeConfig.showReplayInputs,()->BridgeConfig.showReplayInputs=!BridgeConfig.showReplayInputs);
        onOff("Show Space for 1 tick per press (replays)",()->BridgeConfig.replayJumpPressOnly,()->BridgeConfig.replayJumpPressOnly=!BridgeConfig.replayJumpPressOnly);
    }
    private void detection(){
        group(DETECTION,0,"Timing");
        number("Jump offset",()->BridgeConfig.tickOffset+" ticks",()->BridgeConfig.tickOffset=Math.max(-40,BridgeConfig.tickOffset-1),()->BridgeConfig.tickOffset=Math.min(40,BridgeConfig.tickOffset+1));
        number("Plate offset",()->BridgeConfig.plateTickOffset+" ticks",()->BridgeConfig.plateTickOffset=Math.max(-40,BridgeConfig.plateTickOffset-1),()->BridgeConfig.plateTickOffset=Math.min(40,BridgeConfig.plateTickOffset+1));
        number("Turn detection",()->BridgeConfig.turnTicks+" ticks",()->BridgeConfig.turnTicks=12,()->BridgeConfig.turnTicks=15);
        link("Put both offsets back to 0","Reset offsets",()->{BridgeConfig.tickOffset=BridgeConfig.plateTickOffset=0;BridgeConfig.save();});
        group(DETECTION,1,"Details of each jump");
        onOff("Show Gain / No Gain",()->BridgeConfig.showGainType,()->BridgeConfig.showGainType=!BridgeConfig.showGainType);
        pick("Indicator label","gain",new String[]{"No Gain","No Gay"},()->BridgeConfig.useNoGayLabel?1:0,i->BridgeConfig.useNoGayLabel=i==1);
        onOff("Pre-jump coordinate (jump -1t)",()->BridgeConfig.showBridgeVelocity,()->BridgeConfig.showBridgeVelocity=!BridgeConfig.showBridgeVelocity);
        onOff("Both axes + X-Z difference",()->BridgeConfig.showBothAxes,()->BridgeConfig.showBothAxes=!BridgeConfig.showBothAxes);
        group(DETECTION,1,"Viewing angle");
        onOff("Jump viewing angle (yaw)",()->BridgeConfig.showJumpAngle,()->BridgeConfig.showJumpAngle=!BridgeConfig.showJumpAngle);
        onOff("Jump angle 1 tick earlier",()->BridgeConfig.jumpAnglePreviousTick,()->BridgeConfig.jumpAnglePreviousTick=!BridgeConfig.jumpAnglePreviousTick);
        onOff("Show Yaw label",()->BridgeConfig.showYawLabel,()->BridgeConfig.showYawLabel=!BridgeConfig.showYawLabel);
        onOff("Show angle on flats only",()->BridgeConfig.angleOnFlatOnly,()->BridgeConfig.angleOnFlatOnly=!BridgeConfig.angleOnFlatOnly);
    }
    private void replays(){
        group(REPLAYS,0,"Playback");
        pick("Replay information","replay-info",new String[]{"Compact","Detailed","Hidden"},()->!BridgeConfig.showReplayInfo?2:BridgeConfig.detailedReplayInfo?1:0,i->{BridgeConfig.showReplayInfo=i!=2;BridgeConfig.detailedReplayInfo=i==1;});
        onOff("Bridge coordinate table in replays",()->BridgeConfig.showReplayCoordinates,()->BridgeConfig.showReplayCoordinates=!BridgeConfig.showReplayCoordinates);
        group(REPLAYS,0,"After a run");
        pick("Coordinates output","output",new String[]{"Overlay","Chat at end of run"},()->BridgeConfig.chatOutput?1:0,i->BridgeConfig.chatOutput=i==1);
        link("Failed bridge display","Edit",()->open(new FailureDisplayScreen(this)));
        group(REPLAYS,1,"Library");
        link("Storage and auto-save","Edit",()->open(new ReplayStorageScreen(this)));
        if(folders!=null){
            library("Group replays by server",folders::autoServers,()->{folders.toggleAutoServers();return null;});
            library("Delete unprotected fails after 2 days",folders::cleanupFailures,()->{folders.toggleCleanupFailures();ReplayStorage.organize(BridgeTracker.history(),BridgeTracker.history().savedCached());return null;});
        }
    }

    @Override protected void paint(){
        windowHeader("Settings");button("Back",972,25,116,32,true,false,this::back);sideColumn();
        input("setting-search",search,"Find a setting...",24,96,200,28,32,value->search=value);String query=search.trim().toLowerCase(Locale.ROOT);
        for(int i=0;i<PAGES.length;i++){final int page=i;sidebarItem(PAGES[i][0],PAGES[i][1],136+i*48,query.isEmpty()&&category==i,()->choose(page));}
        if(query.isEmpty())page();else results(query);
        windowStatus(message.isEmpty()?"Saved automatically / Esc: back":message);
    }
    private void choose(int page){
        search="";message="";focus="";
        if(page==CONTROLS)open(new KeybindProfilesScreen(this));else if(page==STYLE)open(new MenuThemeScreen(this));else category=page;
    }
    private void title(String title,String detail){ui.strongText(title,264,94,UiTheme.waypoints()?UiTheme.LIGHT:TEXT,UiTheme.pixel()&&!UiTheme.waypoints()&&!UiTheme.explorer()?1:1.2f);clipped(detail,264,118,824,MUTED);}
    private void page(){
        title(PAGES[category][0],DESCRIPTIONS[category]);int[] tops={144,144};
        for(Group group:groups)if(group.page==category){int x=264+group.column*418;tops[group.column]=paint(group.title,group.rows,x,tops[group.column],406)+12;}
    }
    private int paint(String title,List<Row> rows,int x,int y,int width){
        int height=32+rows.size()*ROW;group(title,x,y,width,height);for(int i=0;i<rows.size();i++)rows.get(i).control.paint(x+14,y+28+i*ROW,width-28);return y+height;
    }
    private void results(String query){
        List<Row> found=new ArrayList<>();for(Group group:groups)for(Row row:group.rows)if((row.name+" "+group.title+" "+PAGES[group.page][0]).toLowerCase(Locale.ROOT).contains(query))found.add(row);
        int shown=Math.min(13,found.size());title("Search",found.isEmpty()?"No setting matches. Try another word.":found.size()+" setting"+(found.size()==1?"":"s")+(shown<found.size()?", first "+shown+" shown":""));
        if(shown>0)paint("Matching settings",found.subList(0,shown),264,144,824);
    }
    @Override protected boolean escapeModal(){if(focus.isEmpty()&&search.isEmpty())return false;focus="";search="";return true;}
    @Override protected void back(){BridgeConfig.save();open(parent==null?ReplayFolderScreen.home():parent);}
}
