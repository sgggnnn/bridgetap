package com.bridger.momentum;

import java.nio.file.*;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.CompletableFuture;

/**
 * The replay library: a list on the left, and the coordinates and inputs of the selected run on the right.
 * Styles only change how it looks.
 */
public final class ReplayFolderScreen extends BridgeScreen {
    public static final int VIEW_WIDTH=960,VIEW_HEIGHT=MenuTabs.BASE;
    /** Built-in locations. Others are ReplayFolders ids. */
    public static final String RECENT="recent",SUCCESSES="successes",WEEK="week",TAS="tas",TAS_DRAFTS="tas-drafts",TAS_RESULTS="tas-results",TRASH="browser-trash";
        /** The list on the left, then the selected replay. */
    private static final int PAD=16,LEFT_END=310,LIST_TOP=62,LIST_BOTTOM=478,PANE=324,PANELS=84,PANELS_END=480,FOOT=488;
    /** Colors of the current style, set before each frame. */
    private static int INK,DIM,FAINT,BLUE,LINE,EDGE,POPUP,RIM,FIELD,CYAN,GOLD,YELLOW,LIME,ROSE,WELL,CELL,BAND,TITLE;
    private static final String[] SORTS={"Date","Name","Time","Mode","Result","Jumps","Blocks","Best gain"};

    private static final class Choice {final String text;final boolean enabled,checked;final Runnable action;Choice(String text,boolean enabled,boolean checked,Runnable action){this.text=text;this.enabled=enabled;this.checked=checked;this.action=action;}}
    /** One decoded recording, prepared away from the game thread. */
    private static final class Loaded {
        final String key;final ReplayData data;final ReplayCoordinates coordinates;final List<Integer> takeoffs=new ArrayList<>();final int[][] ranges;
        Loaded(String key,ReplayData data,ReplayCoordinates coordinates){
            this.key=key;this.data=data;this.coordinates=coordinates;
            if(data==null){ranges=new int[coordinates.rows.size()][];return;}
            for(ReplayBookmarks.Bookmark jump:ReplayJumpBookmarks.detect(data))takeoffs.add(jump.tick);
            ranges=coordinates.ranges(takeoffs,data.frames.size()-1);
        }
    }

    private final BridgeHistoryScreen parent;private final boolean home;private ReplayFolders library;private ReplayBrowserPreferences preferences;
    private List<RunHistory.Run> all=new ArrayList<>(),rows=new ArrayList<>();private List<ReplayTas.Entry> tasAll=new ArrayList<>(),tasRows=new ArrayList<>();
    private final Set<String> recent=new HashSet<>(),pinned=new HashSet<>();
    private Map<String,Integer> counts=new HashMap<>();
    private String folder=RECENT,selected="",search="",message="",modal="",name="",modalTarget="",menu="",requestedTool="";private long messageAt;
    private int offset,sortKey,menuX,menuY;private boolean ascending,scrolling;private int menuOffset;
    private String lastClick="";private long clickTime;
    private ReplayQuery.Status status=ReplayQuery.parse(ReplayQuery.Status.class,BridgeConfig.replayStatus,ReplayQuery.Status.ALL);
    private int source="IMPORTED".equals(BridgeConfig.replaySource)?1:"LOCAL".equals(BridgeConfig.replaySource)?2:0;
    private ServerMode.Filter mode=ReplayQuery.parse(ServerMode.Filter.class,BridgeConfig.replayMode,ServerMode.Filter.ALL);
    private long catalogVersion=-1,folderVersion=-1,nextIndex;private int indexCursor,indexed=-1;
    private CompletableFuture<Loaded> loading;private Loaded loaded;private String loadingKey="";
    private int jump=-1,jumpOffset,tickOffset;

    private static ReplayFolderScreen last;
    /** The library the player last saw, with its location and selection, for the menu bar. */
    static ReplayFolderScreen latest(){return last!=null&&last.home&&last.requestedTool.isEmpty()?last:home();}
    public static ReplayFolderScreen home(){return new ReplayFolderScreen(new BridgeHistoryScreen(),null,true);}
    public static ReplayFolderScreen forTool(String tool){ReplayFolderScreen screen=home();screen.requestedTool=tool;screen.say("Select a replay, then click Open tool.");return screen;}
    public ReplayFolderScreen(BridgeHistoryScreen parent,RunHistory.Run run){this(parent,run,false);}
    private ReplayFolderScreen(BridgeHistoryScreen parent,RunHistory.Run run,boolean home){
        this.parent=parent;this.home=home;Path file=Paths.get("config/bridgetap/replay-browser.properties");boolean remembered=Files.isRegularFile(file);
        try{preferences=new ReplayBrowserPreferences(file);
            if(remembered){folder=preferences.folder;search=preferences.search;sortKey=preferences.sort;ascending=preferences.ascending;status=ReplayQuery.parse(ReplayQuery.Status.class,preferences.status,ReplayQuery.Status.ALL);source="IMPORTED".equals(preferences.source)?1:"LOCAL".equals(preferences.source)?2:0;mode=ReplayQuery.parse(ServerMode.Filter.class,preferences.mode,ServerMode.Filter.ALL);}
        }catch(Exception ex){say("Browser preferences could not be read. Your replays are unchanged.");}
        if(run!=null)selected=run.id;loadTas();refresh();
        if(run!=null&&indexOf(run.id)<0){folder=ReplayFolders.ALL;selected=run.id;filter();}
    }

    // The canvas keeps a fixed height and widens with the window, so the library fills the screen.
    @Override protected int canvasHeight(){return VIEW_HEIGHT;}
    @Override protected int canvasWidth(){return f_07021018<=0?VIEW_WIDTH:Math.max(VIEW_WIDTH,Math.min(1600,Math.round((VIEW_HEIGHT+MenuTabs.HEIGHT)*f_05230747/(float)f_07021018)));}
    @Override protected boolean keyboardNavigation(){return true;}
    @Override protected boolean ownLayout(){return true;}
    @Override protected double controlRadius(int height){return Math.min(Math.min(6,UiTheme.radius()),height/2.0);}
    @Override protected UiCanvas content(UiCanvas canvas){return UiTheme.pixel()?canvas:new CompactTextCanvas(canvas,.78f,1);}
    /** Slate and Carbon keep the colors made for the dark overlay. */
    private static boolean dark(){return UiTheme.explorer()||UiTheme.waypoints();}

    private interface Operation{void run()throws Exception;}
    private void say(String text){message=text==null?"":text;messageAt=System.currentTimeMillis();}
    private void action(Operation op){try{op.run();}catch(Exception ex){say(ex instanceof AccessDeniedException?"This file is busy. Try again in a moment.":ex instanceof java.io.IOException?"Could not update the library. Check folder permissions and try again.":ex.getMessage()==null?"This action could not be completed.":ex.getMessage());}}
    private boolean trashed(RunHistory.Run run){return preferences!=null&&preferences.trash.contains(run.id);}
    private boolean tas(){return folder.startsWith(TAS);}
    private static String title(RunHistory.Run run){return run.name().isEmpty()?(run.status.equals("SUCCESS")?"Success ":"Fail ")+seconds(run.time):run.name();}
    private String title(ReplayTas.Entry entry){String made="";for(RunHistory.Run run:all)if(run.id.equals(entry.id))made=" - "+title(run);return (entry.draft()?"Draft":"TAS "+seconds(entry.ticks/20.0))+made;}
    private static String seconds(double value){return String.format(Locale.US,"%.2fs",value);}
    private static String date(long time,String pattern){return new SimpleDateFormat(pattern,Locale.US).format(new Date(time));}
    private static int gainColor(double gain){return Double.isNaN(gain)?DIM:gain<0?ROSE:LIME;}

    private void remember(){
        BridgeConfig.replayStatus=status.name();BridgeConfig.replaySource=new String[]{"ALL","IMPORTED","LOCAL"}[source];BridgeConfig.replayMode=mode.name();
        if(preferences!=null){preferences.folder=folder;preferences.search=search;preferences.status=status.name();preferences.source=BridgeConfig.replaySource;preferences.mode=mode.name();preferences.sort=sortKey;preferences.ascending=ascending;preferences.changed();}
    }
    private void persist(){if(preferences!=null)action(preferences::flush);BridgeConfig.save();}
    private void loadTas(){try{tasAll=ReplayTas.list();}catch(Exception ex){tasAll=new ArrayList<>();say("Could not read the TAS folder.");}}
    public void reload(){refresh();}
    private void refresh(){action(()->{
        library=ReplayFolders.local();RunHistory history=BridgeTracker.history();long observed=history.catalogVersion();Map<String,RunHistory.Run> unique=new LinkedHashMap<>();
        // A saved copy has the current name and protection, so it replaces the recent one.
        recent.clear();for(RunHistory.Run run:history.recent()){unique.put(run.id,run);recent.add(run.id);}for(RunHistory.Run run:history.savedCached())unique.put(run.id,run);
        all=new ArrayList<>(unique.values());pinned.clear();for(RunHistory.Run run:all)if(history.isFavorite(run))pinned.add(run.id);catalogVersion=observed;
        ReplayStorage.organize(history,all);if(!known(folder))folder=ReplayFolders.ALL;
        recount();filter();
    });}
    private boolean known(String id){return tas()?ReplayTas.available():Arrays.asList(ReplayFolders.ALL,ReplayFolders.SAVED,ReplayFolders.UNFILED,TRASH,RECENT,SUCCESSES,WEEK).contains(id)||library.folders().containsKey(id);}
    private void recount(){counts=ReplayBrowserModel.counts(all,library,preferences==null?Collections.emptySet():preferences.trash);}
    private boolean customFolder(String id){return library!=null&&library.folders().containsKey(id);}
    private boolean located(RunHistory.Run run){
        if(folder.equals(TRASH))return trashed(run);if(trashed(run))return false;
        if(folder.equals(RECENT))return recent.contains(run.id);if(folder.equals(SUCCESSES))return run.status.equals("SUCCESS");if(folder.equals(WEEK))return run.created>=System.currentTimeMillis()-7L*24*60*60*1000;
        return folder.equals(ReplayFolders.SAVED)?run.isProtected():library.matches(run.id,folder);
    }
    private void filter(){
        rows=new ArrayList<>();tasRows=new ArrayList<>();String query=search.trim().toLowerCase(Locale.ROOT);
        if(tas()){for(ReplayTas.Entry item:tasAll)if((folder.equals(TAS)||item.draft()==folder.equals(TAS_DRAFTS))&&title(item).toLowerCase(Locale.ROOT).contains(query))tasRows.add(item);}
        else{
            for(RunHistory.Run run:all)if(located(run)&&(mode==ServerMode.Filter.ALL||(run.modeReady()&&mode.matches(run.mode())))&&(source==0||run.isImported()==(source==1))&&(status==ReplayQuery.Status.ALL||run.status.equals(status.name()))&&(title(run)+" "+run.displayName()+" "+run.id+" "+run.serverLabel()).toLowerCase(Locale.ROOT).contains(query))rows.add(run);
            rows.sort(ReplayBrowserModel.order(sortKey,ascending));
        }
        if(indexOf(selected)<0)selected=size()==0?"":idAt(0);reveal();
    }
    private int size(){return tas()?tasRows.size():rows.size();}
    private String idAt(int index){return tas()?tasRows.get(index).key:rows.get(index).id;}
    private int indexOf(String id){for(int i=0;i<size();i++)if(idAt(i).equals(id))return i;return -1;}
    private RunHistory.Run current(){if(tas())return null;for(RunHistory.Run run:rows)if(run.id.equals(selected))return run;return null;}
    private ReplayTas.Entry currentTas(){if(!tas())return null;for(ReplayTas.Entry item:tasRows)if(item.key.equals(selected))return item;return null;}
    private void changed(){offset=0;selected="";filter();lastClick="";remember();}

    private void go(String id){if(!id.equals(folder))show(id);}
    private void show(String id){folder=id;if(!known(id))folder=ReplayFolders.ALL;if(tas())loadTas();changed();}
    private String location(){
        if(folder.equals(RECENT))return "Recent bridges ("+(ReplayStorage.recentAutoDelete()?"last "+ReplayStorage.recentLimit():"all kept")+(ReplayStorage.recentDisk()?")":", cleared when the game closes)");
        return folder.equals(ReplayFolders.ALL)?"All replays":folder.equals(ReplayFolders.SAVED)?"Saved replays":folder.equals(SUCCESSES)?"Successes":folder.equals(WEEK)?"Recent 7 days":folder.equals(TRASH)?"Trash":folder.equals(TAS)?"TAS":folder.equals(TAS_DRAFTS)?"TAS / Drafts":folder.equals(TAS_RESULTS)?"TAS / Finished":library.pathLabel(folder);
    }

    private void tool(String id){say(BridgeTapMenus.openReplayTool(id,this,current()));}
    private void export(){action(()->{Path file=BridgeTracker.history().exportReplay(active());say("Exported: "+file.getFileName());BridgeFileActions.open(BridgeTracker.history().exportsFolder());});}
    private void reread(){loadTas();BridgeTracker.history().reloadSaved();refresh();}
    private void newFolder(){modal="create";name="";focus="name";}
    private RunHistory.Run active(){RunHistory.Run run=current();if(run==null||trashed(run))throw new IllegalArgumentException("Select an active replay first.");return run;}
    private void move(String id){action(()->{RunHistory.Run run=active();BridgeTracker.history().save(run);library.move(run.id,id);say("Moved to "+library.pathLabel(id)+".");refresh();});}
    private void sort(int key){if(sortKey==key)ascending=!ascending;else{sortKey=key;ascending=key==1||key==3;}filter();remember();}
    private void watch(){action(()->{
        if(BridgeTracker.isBridging())throw new IllegalArgumentException("Finish the current bridge first.");ReplayTas.Entry item=currentTas();if(item!=null){persist();ReplayTas.watch(item);return;}
        RunHistory.Run run=active();ReplayData data=BridgeTracker.history().replay(run);if(data==null)throw new IllegalArgumentException("This recording has statistics only.");net.minecraft.client.Minecraft mc=net.minecraft.client.Minecraft.m_20213497();if(mc==null||mc.f_26407825==null||mc.f_28396371==null)throw new IllegalArgumentException("Join a world before watching a replay.");persist();if(!ReplaySession.start(run,data))throw new IllegalArgumentException("Join a world before watching a replay.");
    });}
    private void open(){RunHistory.Run run=current();if(requestedTool.isEmpty()||run==null)watch();else say(BridgeTapMenus.openReplayTool(requestedTool,this,run));}
    private void makeTas(){action(()->{persist();ReplayTas.Entry item=currentTas();if(item!=null)ReplayTas.edit(item,new ReplayToolsScreen(this,parent,null));else ReplayTas.make(active());});}
    private void save(){action(()->{BridgeTracker.history().save(active());say("Replay saved. It will not be deleted automatically.");refresh();});}
    private void pin(){action(()->{RunHistory.Run run=active();say(BridgeTracker.history().toggleFavorite(run)?"Pinned and saved.":"Unpinned. The replay stays saved.");refresh();});}
    private void rename(){RunHistory.Run run=current();if(run!=null){modal="replay";modalTarget=run.id;name=run.name();focus="name";}}
    private void requestDelete(){RunHistory.Run run=current();if(run!=null&&preferences!=null&&!trashed(run)){modal="trash";modalTarget=run.id;focus="";}}
    private void restore(){RunHistory.Run run=current();if(run!=null&&preferences!=null){preferences.trash.remove(run.id);remember();persist();recount();filter();say("Replay restored to the library.");}}
    private void openFolder(){action(()->{RunHistory.Run run=current();say(BridgeFileActions.open(tas()?ReplayTas.folder():run==null?BridgeTracker.history().recentFolder().resolveSibling("saved"):BridgeTracker.history().recordingFolder(run)));});}
    private void compare(){RunHistory.Run run=current();List<RunHistory.Run> choices=new ArrayList<>();for(RunHistory.Run candidate:all)if(!trashed(candidate))choices.add(candidate);open(new ReplayComparisonScreen(this,run,choices));}
    private void clearFilters(){search="";status=ReplayQuery.Status.ALL;source=0;mode=ServerMode.Filter.ALL;focus="";changed();}
    private boolean filtered(){return status!=ReplayQuery.Status.ALL||source!=0||mode!=ServerMode.Filter.ALL;}

    private void tick(){
        if(preferences!=null)action(preferences::tick);RunHistory history=BridgeTracker.history();if(catalogVersion!=history.catalogVersion())refresh();load();
        long now=System.currentTimeMillis();if(now<nextIndex)return;nextIndex=now+500;
        if(!tas()&&!rows.isEmpty()){int from=Math.min(offset,rows.size()-1);List<RunHistory.Run> shown=rows.subList(from,Math.min(rows.size(),from+visible()));history.indexModes(shown);history.indexBlocks(sortKey==6?rows:shown);}
        if(mode!=ServerMode.Filter.ALL&&!all.isEmpty()){indexCursor=Math.min(indexCursor,all.size()-1);history.indexModes(all.subList(indexCursor,Math.min(indexCursor+16,all.size())));indexCursor=(indexCursor+16)%all.size();}
        int ready=0;for(RunHistory.Run run:all)ready+=(run.modeReady()?1:0)+(sortKey==6&&run.blocks()!=-1?1:0);if(ready!=indexed){indexed=ready;ReplayStorage.organize(history,all);filter();}
        if(library!=null&&folderVersion!=library.revision()){folderVersion=library.revision();recount();filter();}
    }
    private void load(){
        if(!loadingKey.equals(selected)){
            loadingKey=selected;loaded=null;loading=null;jump=-1;jumpOffset=tickOffset=0;RunHistory.Run run=current();ReplayTas.Entry item=currentTas();String key=selected;
            if(run!=null)loading=CompletableFuture.supplyAsync(()->{try{RunHistory history=BridgeTracker.history();return new Loaded(key,history.replay(run),run.coordinates());}catch(Exception ex){return new Loaded(key,null,run.coordinates());}});
            else if(item!=null)loading=CompletableFuture.supplyAsync(()->{ReplayCoordinates none=new ReplayCoordinates(Collections.emptyList());try{return new Loaded(key,ReplayTas.read(item),none);}catch(Exception ex){return new Loaded(key,null,none);}});
        }
        if(loading!=null&&loading.isDone()){loaded=loading.join();loading=null;for(int i=0;i<loaded.ranges.length;i++)if(loaded.ranges[i]!=null)jump=i;aim();}
    }
    /** Bring the selected jump into the input table. */
    private void aim(){
        if(loaded==null||loaded.data==null)return;int start=0;if(jump>=0&&loaded.ranges[jump]!=null)start=loaded.ranges[jump][0];int shown=tickRows();
        tickOffset=clamp(start-shown/2,0,Math.max(0,loaded.data.frames.size()-shown));
        if(jump>=0)jumpOffset=clamp(jumpOffset,Math.max(0,jump-jumpRows()+1),jump);
    }
    private static int clamp(int value,int low,int high){return Math.max(low,Math.min(high,value));}

    // --- painting -------------------------------------------------------------------------------
    @Override protected void paintBackground(){
        CYAN=0xFF55FFFF;GOLD=0xFFFFAA00;YELLOW=0xFFFFFF55;LIME=0xFF55FF55;ROSE=0xFFFF5555;WELL=0xB0000000;CELL=0xFF262626;BAND=0xFF333333;TITLE=UiTheme.LIGHT;
        if(!dark()){colors();super.paintBackground();return;}
        // Slate and Carbon are always dark: coordinate lines keep the colors made for the dark overlay.
        boolean way=UiTheme.waypoints();INK=way?0xFFEAEAEA:0xFFF2F4F7;DIM=way?0xFF8FA0B3:0xFF8B929C;FAINT=way?0xFF5C6168:0xFF555B64;BLUE=UiTheme.ACTIVE;LINE=UiTheme.LINE;EDGE=way?0xFF2E3031:0xFF2B313A;
        POPUP=way?0xFF0C0F11:0xFF12161C;RIM=way?0xFF5B5C5D:0xFF4A525E;FIELD=way?WaypointsMenu.FIELD:0x66000000;
        if(way){LIME=UiTheme.SUCCESS;ROSE=UiTheme.FAILURE;BAND=0xFF2B2F33;}
        TEXT=INK;MUTED=DIM;ACCENT=BLUE;GREEN=LIME;RED=ROSE;if(!way){PANEL=0xF20E1116;RAISED=0xFF1C2026;BORDER=0xFF343A43;}
        rect(0,0,canvasWidth(),VIEW_HEIGHT,way?UiTheme.BACKGROUND:0xD60B0E13);
    }
    private void colors(){
        boolean inventory=UiTheme.style()==ThemeManager.Appearance.INVENTORY;INK=UiTheme.TEXT;DIM=UiTheme.SECONDARY;FAINT=UiTheme.DISABLED_TEXT;LIME=UiTheme.SUCCESS;ROSE=UiTheme.FAILURE;CYAN=UiTheme.KEY;GOLD=UiTheme.GOLD;YELLOW=UiTheme.YELLOW;TITLE=UiTheme.LIGHT;
        BLUE=UiTheme.SELECTED;LINE=UiTheme.LINE;EDGE=LINE;POPUP=UiTheme.PANEL;RIM=UiTheme.BORDER;FIELD=inventory?0xFF000000:UiTheme.alpha(INK,.07);WELL=0;CELL=inventory?UiTheme.light()?0xFF7A7A7A:0xFF484848:UiTheme.alpha(INK,.1);BAND=inventory?UiTheme.light()?0xFFC8C8C8:0xFF4A4A4A:UiTheme.light()?UiTheme.SELECTED:UiTheme.alpha(INK,.09);
    }

    private static boolean tas(String id){return id.startsWith(TAS);}
    private String tasCount(String id){int total=0;for(ReplayTas.Entry item:tasAll)if(id.equals(TAS)||item.draft()==id.equals(TAS_DRAFTS))total++;return total==0?"":""+total;}
    private String count(String id){if(id.equals(RECENT)){int total=0;for(RunHistory.Run run:all)if(recent.contains(run.id)&&!trashed(run))total++;return ""+total;}Integer total=counts.get(id);return total==null?"":""+total;}
    private void bar(int x,int y,int height,int total,int shown,int at){if(total<=shown)return;int length=Math.max(8,height*shown/total);rect(x,y+(height-length)*at/Math.max(1,total-shown),2,length,0xFF9AA2AD);}

    private int visible(){return (LIST_BOTTOM-LIST_TOP)/26;}
    private void scrollTo(int value){offset=clamp(value,0,Math.max(0,size()-visible()));}
    private void reveal(){int at=indexOf(selected);if(at>=0)offset=clamp(offset,at-visible()+1,at);scrollTo(offset);}
    private int hit(int x,int y){int row=offset+(y-LIST_TOP)/26;return x<PAD||x>=LEFT_END||y<LIST_TOP||y>=LIST_TOP+visible()*26||row>=size()?-1:row;}
    private void dragBar(int y){scrollTo((int)Math.round((y-LIST_TOP)/(double)(LIST_BOTTOM-LIST_TOP)*size()-visible()/2.0));}
    private void press(String id){long now=System.nanoTime();boolean twice=id.equals(lastClick)&&now-clickTime<400000000L;selected=id;lastClick=id;clickTime=now;if(twice){lastClick="";open();}}

    /** Height of one tick in the input table. */
    private int tickHeight(){int zoom=preferences==null?8:preferences.tableZoom;return zoom+3;}
    private int tickRows(){return (PANELS_END-4-PANELS-34)/tickHeight();}
    private int jumpRows(){return (PANELS_END-4-PANELS-22)/17;}
    private void clippedRight(String value,int right,int y,int width,int color){int used=Math.min(width,ui.width(value));clipped(value,right-used,y,width,color);}
    private String jumpLabel(int tick){for(int i=0;i<loaded.ranges.length;i++)if(loaded.ranges[i]!=null&&loaded.ranges[i][1]==tick)return loaded.coordinates.rows.get(i).label;return loaded.takeoffs.contains(tick)?"Jump":"";}
    private static String degrees(double yaw){String value=String.format(Locale.US,"%.1f",ReplayTelemetry.angle(yaw));return value.equals("-0.0")?"0.0":value;}
    private void adjust(Runnable change){change.run();preferences.changed();aim();}

    /** Button with its text centered, at the height this dense view needs. */
    private void control(String title,int x,int y,int w,int h,boolean enabled,boolean primary,boolean danger,String hint,Runnable action){
        button("",x,y,w,h,enabled,primary,danger,hint,action);label(title,x,y,w,h,enabled,primary,danger,0);
    }
    /** Text of a button, moved right by the room of its icon. Returns its color. */
    private int label(String title,int x,int y,int w,int h,boolean enabled,boolean primary,boolean danger,int icon){
        int ink=dark()?!enabled?FAINT:danger?ROSE:INK:MenuSkin.buttonInk(enabled,primary,danger,over(x,y,w,h)),wide=primary&&enabled&&!UiTheme.pixel()?headingWidth(title):ui.width(title),tx=x+Math.max(4,(w-wide-icon)/2)+icon,ty=y+(h-8)/2;
        if(!dark()&&wide<=w-8)MenuSkin.buttonText(ui,title,tx,ty,ink,enabled,primary);else clipped(title,tx,ty,w-8,ink);return ink;
    }
    private void strong(String value,int x,int y,int width,int color){
        boolean pixel=UiTheme.pixel();String code=pixel?"\u00a7l":"";float size=pixel?1:1.15f;
        if(ui.width(code+value)*size>width){while(!value.isEmpty()&&ui.width(code+value+"\u2026")*size>width)value=value.substring(0,value.offsetByCodePoints(value.length(),-1));value+="\u2026";}
        if(pixel)text(code+value,x,y,color);else ui.strongText(value,x,y-1,color,size);
    }
    private void panelBox(String title,int x,int w){
        int h=PANELS_END-PANELS;MenuSkin.section(ui,x,PANELS,w,h,17);if(UiTheme.waypoints())strong(title,x+8,PANELS+5,w-16,INK);else MenuSkin.title(ui,title,x+8,PANELS+5);
    }
    private void selector(String value,String id,int x,int y,int w){
        boolean on=over(x,y,w,20)||menu.equals(id);int ink=MenuSkin.pickerInk(on);if(UiTheme.waypoints())MenuSkin.box(ui,x,y,w,20,0,on?0xFF14181B:0xFF080B0D,on?DIM:RIM);else MenuSkin.picker(ui,x,y,w,20,menu.equals(id),on);
        clipped(value,x+7,y+6,w-22,ink);for(int i=0;i<3;i++)rect(x+w-13+i,y+9+i,5-2*i,1,ink);region(x,y,w,20,()->menu(id,x,y+22));
    }
    @Override protected void paint(){
        tick();int w=canvasWidth();if(library==null){text("The library is unavailable. Press F5 to try again.",PAD,60,DIM);return;}
        listColumn();replayColumn(w-PANE-PAD);
        if(!message.isEmpty()&&System.currentTimeMillis()-messageAt<6000){int width=Math.min(w-PANE-PAD,ui.width(message)+20),x=PANE+(w-PANE-PAD-width)/2;MenuSkin.popup(ui,x,PANELS_END-22,width,18);clipped(message,x+10,PANELS_END-17,width-20,INK);}
        if(!menu.isEmpty())popup();if(!modal.isEmpty())modal();
    }
    private int iconInk(int x,boolean enabled,boolean primary){return dark()?enabled?INK:FAINT:MenuSkin.buttonInk(enabled,primary,false,over(x,24,20,20));}
    private void listColumn(){
        int x=PAD;String at=tas()?TAS:folder.equals(RECENT)?RECENT:ReplayFolders.SAVED;String[][] tabs=ReplayTas.available()?new String[][]{{"Recent",RECENT},{"Saved",ReplayFolders.SAVED},{"TAS",TAS}}:new String[][]{{"Recent",RECENT},{"Saved",ReplayFolders.SAVED}};
        for(String[] tab:tabs){int width=ui.width(tab[0]);boolean on=at.equals(tab[1]);text(tab[0],x,8,on||over(x-4,4,width+8,15)?INK:DIM);if(on)MenuSkin.underline(ui,x,18,width);region(x-4,4,width+8,16,()->go(tab[1]));x+=width+14;}
        button("",PAD,24,20,20,!tas(),filtered(),false,tas()?"TAS files have no filters":filtered()?"Some replays are hidden by the filter":"Filter by result, source or mode",()->menu("filter",PAD,46));
        int ink=iconInk(PAD,!tas(),filtered()),plus=iconInk(PAD+24,!tas(),false);for(int i=0;i<4;i++)rect(PAD+6+i,30+i,9-2*i,1,ink);rect(PAD+9,34,3,4,ink);
        button("",PAD+24,24,20,20,!tas(),false,false,tas()?"TAS files have fixed folders":"Create a folder",this::newFolder);rect(PAD+31,33,7,1,plus);rect(PAD+34,30,1,7,plus);
        int sx=PAD+48;input("search",search,"    Search...",sx,24,106,20,64,value->{search=value;offset=0;filter();remember();});
        if(search.isEmpty()&&!focus.equals("search")){int hint=dark()?DIM:MenuSkin.fieldInk(true);rect(sx+7,30,4,1,hint);rect(sx+7,35,4,1,hint);rect(sx+6,31,1,4,hint);rect(sx+11,31,1,4,hint);rect(sx+12,36,1,1,hint);rect(sx+13,37,1,1,hint);}
        selector(folder.equals(RECENT)?"Recent bridges":location(),"location",PAD+158,24,134);
        text(size()+(tas()?" TAS file":" replay")+(size()==1?"":"s")+(BridgeTracker.history().loadingSaved()?" - loading...":""),PAD,50,DIM);
        if(!tas()){String sort="Sort: "+SORTS[sortKey];int sw=ui.width(sort),left=LEFT_END-22-sw;text(sort,left,50,over(left-3,47,sw+18,13)?INK:DIM);for(int i=0;i<3;i++)rect(left+sw+5+i,ascending?54-i:52+i,5-2*i,1,DIM);region(left-3,47,sw+18,13,()->menu("sort",left-20,61));}
        scrollTo(offset);int width=LEFT_END-PAD-4;
        for(int i=offset;i<Math.min(size(),offset+visible());i++){
            int y=LIST_TOP+(i-offset)*26;String id=idAt(i);boolean chosen=id.equals(selected),hover=over(PAD,y,width,26);RunHistory.Run run=tas()?null:rows.get(i);ReplayTas.Entry item=tas()?tasRows.get(i):null;
            boolean done=run==null?!item.draft():run.status.equals("SUCCESS");int color=done?LIME:run==null?GOLD:ROSE;
            line(PAD,y,width,24,chosen,hover);MenuSkin.dot(ui,PAD+6,y+5,color);String length=run==null?item.draft()?"Draft":seconds(item.ticks/20.0):seconds(run.time),title=run==null?title(item):title(run);int right=PAD+width-6;
            boolean starred=run!=null&&pinned.contains(run.id);int room=right-PAD-24-ui.width(length)-(starred?12:0);clipped(title,PAD+16,y+4,room,INK);if(starred)star(PAD+20+Math.min(room,ui.width(title)),y+4);
            text(length,right-ui.width(length),y+4,INK);
            if(run==null)text(date(item.modified,"yyyy-MM-dd HH:mm"),PAD+16,y+14,DIM);
            else{double best=run.coordinates().best;String gain=ReplayCoordinates.signed(best),mode=run.modeReady()&&run.mode()!=ServerMode.Mode.UNKNOWN?" - "+run.mode().label:"";text(gain,right-ui.width(gain),y+14,gainColor(best));
                clipped(run.jumps+" jumps"+(run.blocks()<0?"":" - "+run.blocks()+" blocks")+mode,PAD+16,y+14,right-PAD-24-ui.width(gain),DIM);}
            region(PAD,y,width,26,()->press(id));
        }
        if(size()==0&&!BridgeTracker.history().loadingSaved()){text("Nothing here",PAD+8,LIST_TOP+10,INK);clipped(filtered()||!search.isEmpty()?"Clear the search or the filter to see more.":tas()?"Select a replay and press Make TAS.":folder.equals(RECENT)?"Your next bridges will show up here.":"Use Actions > Move to folder to fill it.",PAD+8,LIST_TOP+23,width-12,DIM);}
        int height=LIST_BOTTOM-LIST_TOP;bar(LEFT_END-1,LIST_TOP,height,size(),visible(),offset);if(size()>visible())region(LEFT_END-3,LIST_TOP,7,height,()->{scrolling=true;dragBar(mouseY);});
        RunHistory.Run run=current();if(run!=null&&trashed(run))control("Restore",PAD,FOOT,88,20,true,false,false,"Show this replay in the library again",this::restore);
        else control("Delete",PAD,FOOT,88,20,run!=null&&preferences!=null,false,true,run==null?"Select a replay first":"Move to the Trash",this::requestDelete);
        control("Import replays",PAD+92,FOOT,112,20,true,false,false,"Add replays shared by other players",()->open(new BridgeImportScreen(parent,this)));
        control("Storage",PAD+208,FOOT,86,20,true,false,false,ReplayStorage.mode()==0?"Auto-save is off. Choose what is saved and kept":ReplayStorage.mode()==1?"Successes are saved. Choose what is saved and kept":"Every run is saved. Choose what is saved and kept",()->open(new ReplayStorageScreen(this)));
    }
    private void line(int x,int y,int w,int h,boolean on,boolean hover){if(UiTheme.waypoints()&&!on){if(hover)ui.rect(x,y,w,h,UiTheme.alpha(INK,.08));}else MenuSkin.row(ui,x,y,w,h,on,hover);}
    private int coordinateWidth(){return (canvasWidth()-PANE-PAD-8)*49/100;}
    private void replayColumn(int width){
        RunHistory.Run run=current();ReplayTas.Entry item=currentTas();if(run==null&&item==null){strong("No replay selected",PANE,10,width,INK);text("Choose a replay in the list to see its coordinates and inputs.",PANE,22,DIM);return;}
        boolean live=run==null||!trashed(run),recorded=run==null||BridgeTracker.history().hasReplay(run);int right=PANE+width,x=right-94;
        int actions=x;control("Actions...",x,11,94,18,true,menu.equals("actions"),false,"",()->menu("actions",actions-20,31));
        if(run!=null){x-=50;control(pinned.contains(run.id)?"Unpin":"Pin",x,11,46,18,live,false,false,"Pinned replays are saved and keep a star",this::pin);x-=58;control("Rename",x,11,54,18,live,false,false,"",this::rename);}
        strong(run==null?title(item):title(run),PANE,10,x-PANE-8,TITLE);String server=run==null?"TAS":run.serverLabel(),mode=run!=null&&run.modeReady()&&run.mode()!=ServerMode.Mode.UNKNOWN?" - "+run.mode().label:"";
        clipped(server+mode+" - "+date(run==null?item.modified:run.created,"yyyy-MM-dd HH:mm"),PANE,22,x-PANE-8,DIM);MenuSkin.divider(ui,PANE,34,width);
        if(UiTheme.waypoints())MenuSkin.box(ui,PANE,42,width,34,0,0x8C070A0B,LINE);else MenuSkin.panel(ui,PANE,42,width,34);boolean done=run==null?!item.draft():run.status.equals("SUCCESS");double best=run==null?Double.NaN:run.coordinates().best,average=run==null?Double.NaN:run.coordinates().average;
        String[][] stats={{"Result",run==null?done?"Finished":"Draft":done?"Success":"Fail"},{"Time",run==null?item.draft()?"-":seconds(item.ticks/20.0):seconds(run.time)},{"Jumps",run==null?"-":""+run.jumps},{"Blocks",run==null||run.blocks()<0?"-":""+run.blocks()},{"Best gain",ReplayCoordinates.signed(best)},{"Average",ReplayCoordinates.signed(average)}};
        int[] colors={done?LIME:run==null?GOLD:ROSE,INK,INK,INK,gainColor(best),gainColor(average)};for(int i=0;i<6;i++){int sx=PANE+10+i*(width-10)/6;text(stats[i][0],sx,47,DIM);text(stats[i][1],sx,61,colors[i]);}
        int first=coordinateWidth(),second=PANE+first+8;panelBox("Coordinates",PANE,first);panelBox("Inputs",second,right-second);
        if(loaded==null||!loaded.key.equals(selected))text("Loading...",PANE+12,PANELS+26,DIM);else{rowTable(run,PANE,first);tickTable(second,right);}
        boolean tas=ReplayTas.available();int wide=width-(run==null?0:120)-(tas?120:0);boolean tool=!requestedTool.isEmpty()&&run!=null;
        String hint=live?"This run has statistics only":"Restore this replay first";
        if(tool||dark())control(tool?"Open tool":"Watch replay",PANE,FOOT,wide,20,live&&(recorded||tool),true,false,hint,this::open);
        else{boolean can=live&&recorded;button("",PANE,FOOT,wide,20,can,true,false,hint,this::open);int ink=label("Watch replay",PANE,FOOT,wide,20,can,true,false,12),ax=PANE+(wide-(can&&!UiTheme.pixel()?headingWidth("Watch replay"):ui.width("Watch replay"))-12)/2;ui.polygon(new double[]{ax,ax,ax+6},new double[]{FOOT+6.5,FOOT+13.5,FOOT+10},ink);}
        if(!tool&&dark()){int ax=PANE+(wide-ui.width("Watch replay"))/2-13,ink=!live||!recorded?FAINT:INK;for(int i=0;i<4;i++)rect(ax+i,FOOT+6+i,1,7-2*i,ink);}
        int bx=PANE+wide+8;if(tas){control(run==null?"Edit TAS":"Make TAS",bx,FOOT,112,20,live&&recorded,false,false,"",this::makeTas);bx+=120;}
        if(run!=null)control(run.isProtected()?"Saved":"Save",bx,FOOT,112,20,live&&!run.isProtected(),false,false,run.isProtected()?"Already saved":"Keep this replay for good",this::save);
    }
    /** What a coordinate line measured, without its label, difference, tick count and gain tag. */
    private static String measured(ReplayCoordinates.Row row){
        String plain=HudText.unformatted(row.text).trim(),rest=plain.length()<=row.label.length()?"":plain.substring(row.label.length());if(rest.startsWith(":"))rest=rest.substring(1);
        return rest.replaceAll("\\[[^\\]]*\\]","").replaceAll("\\(\\d{1,4}t[^)]*\\)","").replaceAll("(?<=\\s)[+-]\\.(\\d{3}|n/a)(?!\\d)","").trim().replaceAll("\\s+"," ");
    }
    private void rowTable(RunHistory.Run run,int x,int width){
        List<ReplayCoordinates.Row> lines=loaded.coordinates.rows;if(lines.isEmpty()){clipped(run==null?"TAS files keep inputs only.":"No coordinates saved.",x+12,PANELS+26,width-20,DIM);return;}
        int shown=jumpRows(),right=x+width-12;jumpOffset=clamp(jumpOffset,0,Math.max(0,lines.size()-shown));
        for(int i=jumpOffset;i<Math.min(lines.size(),jumpOffset+shown);i++){
            ReplayCoordinates.Row row=lines.get(i);int y=PANELS+21+(i-jumpOffset)*17;boolean linked=loaded.ranges[i]!=null,hover=over(x+6,y,width-14,17);
            line(x+6,y,width-14,16,i==jump,linked&&hover);
            String ticks=row.ticks<0?"":row.ticks+"t",value=measured(row);boolean zero=Math.round(row.delta*1000)==0;String gain=!Double.isNaN(row.delta)?ReplayCoordinates.signed(row.delta):HudText.unformatted(row.text).contains("n/a")?"n/a":"";
            text(ticks,right-ui.width(ticks),y+4,DIM);text(gain,right-26-ui.width(gain),y+4,Double.isNaN(row.delta)?DIM:zero?YELLOW:row.delta<0?ROSE:LIME);
            int edge=right-62,room=edge-x-12,label=Math.min(ui.width(row.label),room-Math.min(ui.width(value),room*2/3)-8);clipped(row.label,x+12,y+4,label,row.fail?ROSE:CYAN);clippedRight(value,edge,y+4,room-label-8,INK);
            tooltip(HudText.unformatted(row.text),x+6,y,width-14,17);final int index=i;if(linked)region(x+6,y,width-14,17,()->{jump=index;aim();});
        }
        bar(x+width-5,PANELS+21,shown*17,lines.size(),shown,jumpOffset);
    }
    private void tickTable(int x,int right){
        if(loaded.data==null){clipped("Statistics only: no recorded inputs.",x+12,PANELS+26,right-x-20,DIM);return;}
        if(preferences!=null){String zoom=preferences.tableZoom/2+"x";int zx=right-17;step("+",zx,()->adjust(()->preferences.tableZoom=clamp(preferences.tableZoom+2,6,14)));int vw=ui.width(zoom)+8;ui.rect(zx-vw-1,PANELS+3,vw,11,FIELD);text(zoom,zx-vw+3,PANELS+5,dark()?INK:MenuSkin.fieldInk(false));step("-",zx-vw-13,()->adjust(()->preferences.tableZoom=clamp(preferences.tableZoom-2,6,14)));String name="Row height";text(name,zx-vw-18-ui.width(name),PANELS+5,DIM);}
        int left=x+6,end=right-6,top=PANELS+33,high=tickHeight(),shown=tickRows(),last=loaded.data.frames.size();tickOffset=clamp(tickOffset,0,Math.max(0,last-shown));int[] range=jump<0?null:loaded.ranges[jump];
        text("Tick",left+4,PANELS+22,DIM);text("Keys",left+30,PANELS+22,DIM);text("Angle",left+138-ui.width("Angle"),PANELS+22,DIM);text("Jump",left+148,PANELS+22,DIM);
        if(dark())rect(left,top,end-left,shown*high,WELL);else MenuSkin.well(ui,left-1,top-1,end-left+2,shown*high+2);int[] keys={4,1,2,8};String[] names={"A","W","S","D"};
        for(int row=0;row<shown&&tickOffset+row<last;row++){
            int tick=tickOffset+row,y=top+row*high,ty=y+(high-7)/2;ReplayData.Frame frame=loaded.data.frames.get(tick);int held=frame.stats==null?0:frame.stats.held;
            if(range!=null&&tick>=range[0]&&tick<=range[1])rect(left,y,end-left,high,BAND);if(over(left,y,end-left,high))rect(left,y,end-left,high,UiTheme.alpha(INK,.12));
            text(""+tick,left+4,ty,DIM);StringBuilder typed=new StringBuilder();for(int i=0;i<4;i++){boolean down=(held&keys[i])!=0;rect(left+28+i*9,y,8,high-1,down?CYAN:CELL);if(down)typed.append(names[i]);}
            text(typed.toString(),left+68,ty,GOLD);if((held&16)!=0){int ax=left+70+ui.width(typed.toString());rect(ax+1,ty+1,1,5,GOLD);rect(ax,ty+2,3,1,GOLD);}
            String yaw=degrees(frame.yaw);text(yaw,left+138-ui.width(yaw),ty,INK);String label=jumpLabel(tick);if(!label.isEmpty())clipped(label,left+148,ty,end-left-154,YELLOW);if(loaded.takeoffs.contains(tick))rect(left,y+high-1,end-left,1,GOLD);
        }
        bar(end-2,top,shown*high,last,shown,tickOffset);
    }
    private void step(String sign,int x,Runnable action){button("",x,PANELS+3,11,11,true,false,false,"",action);rect(x+3,PANELS+8,5,1,INK);if(sign.equals("+"))rect(x+5,PANELS+6,1,5,INK);}

    // --- menus and dialogs ----------------------------------------------------------------------
    private void menu(String id,int x,int y){menu=menu.equals(id)?"":id;menuOffset=0;menuX=x;menuY=y;focus="";}
    private List<Choice> choices(){
        List<Choice> list=new ArrayList<>();RunHistory.Run run=current();
        if(menu.equals("sort"))for(int i=0;i<SORTS.length;i++){final int key=i;list.add(new Choice(SORTS[i]+(sortKey==i?ascending?" (ascending)":" (descending)":""),true,sortKey==i,()->sort(key)));}
        else if(menu.equals("filter")){
            String[] states={"All results","Successes","Fails"},sources={"All sources","Imported","Local"};
            for(int i=0;i<3;i++){final ReplayQuery.Status value=ReplayQuery.Status.values()[i];list.add(new Choice(states[i],true,status==value,()->{status=value;changed();}));}list.add(null);
            for(int i=0;i<3;i++){final int value=i;list.add(new Choice(sources[i],true,source==i,()->{source=value;changed();}));}list.add(null);
            for(ServerMode.Filter value:ServerMode.Filter.values())list.add(new Choice(value.label,true,mode==value,()->{mode=value;changed();}));list.add(null);
            list.add(new Choice("Clear filters",filtered()||!search.isEmpty(),false,this::clearFilters));list.add(new Choice("Refresh the list (F5)",true,false,this::reread));
        }else if(menu.equals("actions")&&run==null)list.add(new Choice("Open on disk",true,false,this::openFolder));
        else if(menu.equals("actions")){
            boolean live=!trashed(run),recorded=live&&BridgeTracker.history().hasReplay(run);
            list.add(new Choice("Share link or code",live,false,()->tool("share")));list.add(new Choice("Export file",recorded,false,this::export));list.add(new Choice("Export video",recorded,false,()->tool("video-export")));list.add(null);
            list.add(new Choice("Compare with...",recorded,false,this::compare));list.add(new Choice("Bookmarks",recorded,false,()->tool("bookmarks")));list.add(new Choice("Analyze fail",recorded,false,()->tool("fail-analysis")));list.add(new Choice("Replay details",live,false,()->open(new BridgeReplayDetailsScreen(this,run))));list.add(null);
            list.add(new Choice("Move to folder...",live,false,()->menu("move",PANE+80,LIST_TOP)));list.add(new Choice("Open on disk",true,false,this::openFolder));
        }else if(menu.equals("move")){
            list.add(new Choice("Unfiled",true,false,()->move(ReplayFolders.UNFILED)));for(String id:library.folders().keySet())list.add(new Choice(indent(library.depth(id))+library.label(id),true,false,()->move(id)));
            list.add(null);list.add(new Choice("New folder...",true,false,this::newFolder));
        }else if(menu.equals("location")){
            place(list,RECENT,"Recent bridges",0);place(list,ReplayFolders.ALL,"All replays",0);place(list,ReplayFolders.SAVED,"Saved replays",0);place(list,SUCCESSES,"Successes",0);place(list,WEEK,"Recent 7 days",0);list.add(null);
            for(String id:library.folders().keySet())place(list,id,library.label(id),library.depth(id));place(list,ReplayFolders.UNFILED,"Unfiled",0);place(list,TRASH,"Trash",0);
            if(ReplayTas.available()){list.add(null);place(list,TAS,"TAS",0);place(list,TAS_DRAFTS,"Drafts",1);place(list,TAS_RESULTS,"Finished",1);}
            if(customFolder(folder)){String id=folder;list.add(null);list.add(new Choice("Rename this folder",true,false,()->{modal="folder";modalTarget=id;name=library.label(id);focus="name";}));list.add(new Choice("Delete this folder...",true,false,()->{modal="delete";modalTarget=id;}));}
        }else if(menu.equals("row")&&run!=null&&trashed(run))list.add(new Choice("Restore replay",true,false,this::restore));
        else if(menu.equals("row")&&run!=null){
            boolean recorded=BridgeTracker.history().hasReplay(run);list.add(new Choice("Watch",recorded,false,this::watch));if(ReplayTas.available())list.add(new Choice("Make TAS",recorded,false,this::makeTas));list.add(new Choice(run.isProtected()?"Saved":"Save",!run.isProtected(),false,this::save));list.add(new Choice(pinned.contains(run.id)?"Unpin":"Pin",true,false,this::pin));list.add(null);
            list.add(new Choice("Replay details",true,false,()->open(new BridgeReplayDetailsScreen(this,run))));list.add(new Choice("Compare with...",recorded,false,this::compare));list.add(new Choice("Rename",true,false,this::rename));list.add(new Choice("Move to folder...",true,false,()->menu("move",PANE+80,LIST_TOP)));list.add(new Choice("Delete...",preferences!=null,false,this::requestDelete));
        }else if(menu.equals("row")&&currentTas()!=null){list.add(new Choice("Watch",true,false,this::watch));list.add(new Choice("Edit TAS",true,false,this::makeTas));list.add(new Choice("Open folder",true,false,this::openFolder));}
        return list;
    }
    private static String indent(int depth){StringBuilder space=new StringBuilder();for(int i=0;i<depth;i++)space.append("   ");return space.toString();}
    private void place(List<Choice> list,String id,String title,int depth){String number=tas(id)?tasCount(id):count(id);list.add(new Choice(indent(depth)+title+(number.isEmpty()?"":"  "+number),true,folder.equals(id),()->go(id)));}
    private void popup(){
        List<Choice> list=choices();if(list.isEmpty()){menu="";return;}suppressTooltips();int width=70;for(Choice item:list)if(item!=null)width=Math.max(width,ui.width(item.text)+24);
        // Long folder lists scroll inside the window.
        int from=0,to=list.size(),height=6,room=VIEW_HEIGHT-8;for(Choice item:list)height+=item==null?5:13;
        if(height>room){int rows=(room-6)/13;menuOffset=clamp(menuOffset,0,to-rows);from=menuOffset;to=from+rows;height=6+rows*13;}
        int x=clamp(menuX,2,canvasWidth()-width-2),y=clamp(menuY,2,VIEW_HEIGHT-height-2);region(0,0,canvasWidth(),VIEW_HEIGHT,()->menu="");if(dark())ui.glassRect(x,y,width,height,0,POPUP,RIM,0);else MenuSkin.popup(ui,x,y,width,height);
        if(to-from<list.size())bar(x+width-3,y+3,height-6,list.size(),to-from,from);y+=3;
        for(Choice item:list.subList(from,to)){if(item==null){rect(x+4,y+2,width-8,1,EDGE);y+=5;continue;}
            if(item.enabled&&over(x+1,y,width-2,13)){if(dark())rect(x+2,y,width-4,13,BLUE);else MenuSkin.popupRow(ui,x+2,y,width-4,13,true);}if(item.checked)check(x+5,y+2,LIME);text(item.text,x+17,y+3,item.enabled?INK:FAINT);
            region(x+1,y,width-2,13,()->{if(item.enabled){menu="";item.action.run();}});y+=13;}
    }
    private void modal(){
        suppressTooltips();int w=canvasWidth(),x=w/2-150,y=190;rect(0,0,w,VIEW_HEIGHT,0xA0000000);region(0,0,w,VIEW_HEIGHT,()->{});if(dark())ui.glassRect(x,y,300,104,0,POPUP,RIM,0);else MenuSkin.popup(ui,x,y,300,104);
        boolean deleting=modal.equals("delete"),trash=modal.equals("trash");text(deleting?"Delete this folder?":trash?"Move this replay to the Trash?":modal.equals("create")?"New folder":modal.equals("folder")?"Rename folder":"Rename replay",x+12,y+12,INK);
        if(deleting){clipped("Its subfolders are removed too.",x+12,y+34,276,DIM);clipped("The replays are kept in Unfiled.",x+12,y+47,276,DIM);}
        else if(trash){clipped("It is only hidden: you can restore it from Trash.",x+12,y+34,276,DIM);clipped("Recent replays can still be deleted by the limit.",x+12,y+47,276,DIM);}
        else input("name",name,modal.equals("replay")?"Leave empty for the default name":"Name",x+12,y+36,276,18,64,value->name=value);
        action("Cancel",x+12,y+78,false,true,()->{modal="";focus="";});action(deleting?"Delete folder":trash?"Move to Trash":"Save",x+154,y+78,true,deleting||trash||modal.equals("replay")||!name.trim().isEmpty(),this::confirmModal);
    }
    private void action(String title,int x,int y,boolean primary,boolean enabled,Runnable run){control(title,x,y,134,16,enabled,primary,false,"",run);}
    private void confirmModal(){action(()->{
        String target=modalTarget;
        if(modal.equals("create")){library.create(name);say("Folder created. Use Actions > Move to folder to fill it.");recount();folderVersion=library.revision();}
        else if(modal.equals("folder"))library.rename(target,name);else if(modal.equals("delete")){library.delete(target);if(folder.equals(target))folder=ReplayFolders.UNFILED;}
        else if(modal.equals("trash")){int at=indexOf(target);preferences.trash.add(target);if(at>=0&&size()>1)selected=idAt(at+1<size()?at+1:at-1);say("Moved to Trash. Its files were kept.");}
        else for(RunHistory.Run run:all)if(run.id.equals(target)){BridgeTracker.history().rename(run,name);break;}
        modal="";focus="";remember();persist();refresh();
    });}

    // --- input ----------------------------------------------------------------------------------
    @Override protected void rightClick(int x,int y){
        if(!modal.isEmpty()||library==null)return;menu="";int index=hit(x,y);if(index>=0){selected=idAt(index);menu("row",x,y);return;}
    }
    @Override public void dragPreview(int x,int y){super.dragPreview(x,y);if(scrolling)dragBar(y);}
    @Override public void releasePreview(){scrolling=false;}
    @Override protected void scroll(int x,int y,int direction){
        if(!menu.isEmpty())menuOffset=Math.max(0,menuOffset+direction*3);if(!modal.isEmpty()||!menu.isEmpty())return;
        if(x<PANE-4)scrollTo(offset+direction*2);else if(y>=PANELS&&y<PANELS_END&&loaded!=null){if(x<PANE+coordinateWidth()+4)jumpOffset=Math.max(0,jumpOffset+direction);else tickOffset=Math.max(0,tickOffset+direction*3);}
    }
    @Override protected boolean shortcut(int key,boolean control){
        if(!modal.isEmpty()){if((key==28||key==156)&&!hasButtonFocus()&&(!name.trim().isEmpty()||modal.equals("replay")||modal.equals("trash")||modal.equals("delete"))){confirmModal();return true;}return false;}if(!menu.isEmpty())return false;
        if(control&&key==33){clearButtonFocus();focus="search";return true;}if(!focus.isEmpty())return false;
        int step=key==200?-1:key==208?1:key==201?-visible():key==209?visible():0;
        if(step!=0){clearButtonFocus();if(size()>0){selected=idAt(clamp(indexOf(selected)+step,0,size()-1));reveal();}return true;}
        if((key==28||key==156)&&!hasButtonFocus()){open();return true;}if(key==60){rename();return true;}if(key==63){reread();return true;}if(key==211){requestDelete();return true;}return false;
    }
    @Override protected boolean escapeModal(){if(!modal.isEmpty()){modal="";focus="";return true;}if(!menu.isEmpty()){menu="";return true;}if(!focus.isEmpty()){focus="";return true;}return false;}
    @Override public void m_47002234(){persist();}
    /** Minecraft calls this whenever the screen opens, including when another menu returns here. */
    @Override public void m_41805697(){super.m_41805697();last=this;}
    @Override protected void back(){persist();if(home)open(null);else{parent.refreshFolders();open(parent);}}
}
