import com.bridger.momentum.*;
import java.util.*;
import java.nio.file.*;
import java.awt.image.BufferedImage;
import java.util.zip.ZipFile;
import javax.imageio.ImageIO;

public final class ReplayBrowserPreview {
 private static void check(boolean b,String s){if(!b)throw new AssertionError(s);}
 private static java.lang.reflect.Field field(Class<?> type,String name)throws Exception{java.lang.reflect.Field f=type.getDeclaredField(name);f.setAccessible(true);return f;}
 private static Object get(Object target,String name)throws Exception{return field(target.getClass(),name).get(target);}
 private static void set(Object target,String name,Object value)throws Exception{field(target.getClass(),name).set(target,value);}
 private static Object call(Object target,String name,Class<?>[] types,Object...args)throws Exception{java.lang.reflect.Method m=target.getClass().getDeclaredMethod(name,types);m.setAccessible(true);return m.invoke(target,args);}
 private static BufferedImage font;
 private static void draw(BridgeScreen screen,String name)throws Exception{UiPreview canvas=screen instanceof ReplayFolderScreen?new UiPreview(font,false,960,ReplayFolderScreen.VIEW_HEIGHT):screen instanceof BridgeGlassScreen?new UiPreview(font,true,1120,640):screen instanceof MenuThemeScreen?new UiPreview(font,true,1120,640):new UiPreview(font,true);screen.drawPreview(canvas,-1,-1);java.lang.reflect.Method save=UiPreview.class.getDeclaredMethod("save",String.class);save.setAccessible(true);save.invoke(canvas,name);}
 private static void renameFixture(RunHistory history,RunHistory.Run run,String name)throws Exception{for(int i=0;;i++)try{history.rename(run,name);return;}catch(java.nio.file.AccessDeniedException busy){if(i==6)throw busy;Thread.sleep(10L<<i);}}
 private static List<RunHistory.Run> rows(Object screen)throws Exception{return (List<RunHistory.Run>)get(screen,"rows");}
 private static void click(BridgeScreen screen,String label){UiPreview.Labels.click(screen,font,label);}
 /** Draw first: controls belong to the last painted frame. */
 private static void press(BridgeScreen screen,int x,int y,int button){screen.drawPreview(new UiPreview(font,false,960,ReplayFolderScreen.VIEW_HEIGHT),-1,-1);screen.clickPreview(x,y,button);}
 private static void filter(BridgeScreen screen)throws Exception{call(screen,"menu",new Class[]{String.class,int.class,int.class},"filter",16,46);}
 private static void clear(BridgeScreen screen)throws Exception{filter(screen);click(screen,"Clear filters");}
 private static void go(BridgeScreen screen,String id)throws Exception{call(screen,"go",new Class[]{String.class},id);}
 private static void key(Object screen,int code,boolean control)throws Exception{call(screen,"shortcut",new Class[]{int.class,boolean.class},code,control);}
 /** Saving and pinning refresh the library in the background. */
 private static void settle(BridgeScreen screen)throws Exception{for(int i=0;i<20;i++){screen.drawPreview(new UiPreview(font,false,960,ReplayFolderScreen.VIEW_HEIGHT),-1,-1);Thread.sleep(20);}}
 /** A run with real jumps: clicking a coordinate must select its ticks in the table. */
 private static void jumps(RunHistory history)throws Exception{
  List<ReplayData.Frame> frames=new ArrayList<>();int[] takeoffs={6,15,24};for(int i=0;i<40;i++){int air=99;for(int t:takeoffs)if(i>t)air=i-t;boolean ground=air>8;double y=ground?65:65+.42*air-.04*air*air;frames.add(new ReplayData.Frame(0,Math.max(65,y),i*.3,i*20,0,0,0,false,ground,0,0,0,0,0,new ReplayData.TickStats(i%2==0?1|8|16:2|4|16,0,0,0,0,0,0,0,0,0,0,0)));}
  history.add("FAILED",1.95,3,"Z",Arrays.asList("\u00a79\u00bb \u00a7b1.1 Flat: \u00a7f.543 \u00a72+.n/a \u00a77(5t)","\u00a79\u00bb \u00a7bTap Speed #1: \u00a7f.534 \u00a74-.010 \u00a77(9t)","\u00a79\u00bb \u00a7bTap Speed #2: \u00a7f.594 \u00a72+.060 \u00a77(9t)","\u00a79\u00bb \u00a7cFail Tap: \u00a7f.624 \u00a72+.030 \u00a77(9t)"),new ReplayData(frames,Collections.emptyList(),false),"example.net");
  ReplayFolderScreen screen=new ReplayFolderScreen(new BridgeHistoryScreen(),history.recent().get(0));settle(screen);draw(screen,"jumps");check(UiPreview.Labels.shows(screen,font,"+.060")&&UiPreview.Labels.shows(screen,font,"+.025"),"Gain summary is wrong");check((Integer)get(screen,"jump")==3,"The failed jump must be selected first");
  int[] row=UiPreview.Labels.find(screen,font,"Tap Speed #1",330,600);screen.clickPreview(row[0],row[1],0);draw(screen,"jump-selected");check((Integer)get(screen,"jump")==1,"Clicking a coordinate did not select its jump");Object loaded=get(screen,"loaded");check(Arrays.equals(((int[][])get(loaded,"ranges"))[1],new int[]{7,15}),"Wrong ticks for the selected jump");
  int offset=(Integer)get(screen,"tickOffset");call(screen,"scroll",new Class[]{int.class,int.class,int.class},800,150,1);draw(screen,"table-scrolled");check((Integer)get(screen,"tickOffset")>=offset,"The input table does not scroll");

 }
 public static void main(String[] args)throws Exception{
  UiPreview.textureArchive=args[0];try(ZipFile zip=new ZipFile(args[0])){font=ImageIO.read(zip.getInputStream(zip.getEntry("assets/minecraft/textures/font/ascii.png")));}
  if(ReplayFolders.local().autoServers())ReplayFolders.local().toggleAutoServers();String destination=ReplayFolders.local().create("Practice / custom");
  RunHistory history=BridgeTracker.history();ReplayData data=new ReplayData(Arrays.asList(new ReplayData.Frame(0,65,0),new ReplayData.Frame(1,65,0)),Collections.emptyList(),false);
  for(int i=0;i<23;i++){history.add(i%2==0?"SUCCESS":"FAILED",3.85+i*.05,8+i%4,i%2==0?"Z":"X",Collections.emptyList(),data,"mcplayhd.net");RunHistory.Run r=history.recent().get(0);r.observeMeasurement(new ServerMode.Measurement(true,i%3==0?51:i%3==1?28:83,0));renameFixture(history,r,i==22?"A long replay name that must remain available in a tooltip":"Practice "+i);}
  history.saved();ReplayFolderScreen screen=new ReplayFolderScreen(new BridgeHistoryScreen(),null);draw(screen,"replay-browser");check(get(screen,"folder").equals(ReplayFolderScreen.RECENT)&&rows(screen).size()==23,"First opening must list every recent bridge");
  go(screen,ReplayFolders.ALL);filter(screen);draw(screen,"filter-menu");click(screen,"Successes");check(rows(screen).size()==12,"Success filter count is wrong");clear(screen);
  filter(screen);click(screen,"Imported");draw(screen,"imported-filter");check(rows(screen).isEmpty(),"Imported filter showed local recordings");clear(screen);
  filter(screen);click(screen,"Normal");draw(screen,"normal-filter");check(rows(screen).size()==8,"Normal mode filter count is wrong");clear(screen);check(rows(screen).size()==23,"Clear filters did not reset the list");
  String[] sorts=(String[])field(ReplayFolderScreen.class,"SORTS").get(null);for(int key=0;key<sorts.length;key++)for(int turn=0;turn<2;turn++){
   boolean before=(Boolean)get(screen,"ascending");int old=(Integer)get(screen,"sortKey");call(screen,"menu",new Class[]{String.class,int.class,int.class},"sort",200,61);if(key==7)draw(screen,"sort-menu");click(screen,old==key?sorts[key]+(before?" (ascending)":" (descending)"):sorts[key]);
   check((Integer)get(screen,"sortKey")==key,"Sort does not apply: "+sorts[key]);if(old==key)check((Boolean)get(screen,"ascending")!=before,"Sort does not reverse: "+sorts[key]);
  }
  call(screen,"sort",new Class[]{int.class},3);check((Integer)get(screen,"sortKey")==3,"Sort by mode did not apply");
  List<RunHistory.Run> runs=rows(screen);String moved=runs.get(0).id;press(screen,40,72,0);press(screen,40,72,0);check(((String)get(screen,"message")).contains("Join a world"),"Double-click did not invoke playback: "+get(screen,"message"));screen.releasePreview();
  for(int i=0;i<30;i++)key(screen,208,false);check(get(screen,"selected").equals(rows(screen).get(22).id),"Down arrow must stop on the last row");for(int i=0;i<30;i++)key(screen,200,false);check(get(screen,"selected").equals(moved),"Up arrow must stop on the first row");key(screen,209,false);check(!get(screen,"selected").equals(moved),"Page Down does nothing");key(screen,201,false);
  key(screen,33,true);check(field(BridgeScreen.class,"focus").get(screen).equals("search"),"Ctrl+F did not focus search");field(BridgeScreen.class,"focus").set(screen,"");
  java.lang.reflect.Method save=UiPreview.class.getDeclaredMethod("save",String.class);save.setAccessible(true);press(screen,40,72,0);check(get(screen,"selected").equals(moved),"Click did not select the first replay");click(screen,"Actions...");click(screen,"Move to folder...");draw(screen,"move-menu");click(screen,"Practice / custom");check(ReplayFolders.local().folderOf(moved).equals(destination),"Move to folder lost its target");
  go(screen,destination);draw(screen,"folder-selected");check(rows(screen).size()==1,"Folder contents wrong");
  click(screen,"Rename");check(get(screen,"modal").equals("replay"),"Rename action failed");set(screen,"name","Renamed practice");draw(screen,"rename-modal");click(screen,"Save");check(rows(screen).get(0).displayName().equals("Renamed practice"),"Rename changed wrong replay");
  Path metadata=Paths.get("config/bridgetap/saved",moved+".properties"),recording=Paths.get("config/bridgetap/saved",moved+".btr");settle(screen);
  click(screen,"Pin");settle(screen);check(history.isFavorite(rows(screen).get(0)),"Pin did not mark the replay");go(screen,ReplayFolders.ALL);go(screen,destination);byte[] before=Files.readAllBytes(metadata),beforeData=Files.readAllBytes(recording);
  key(screen,211,false);draw(screen,"delete-confirmation");
  for(Object control:(List<?>)field(BridgeScreen.class,"actions").get(screen))if((Boolean)get(control,"focusable")){int x=(Integer)get(control,"x");check(x>=330&&x<630,"Modal left a background button reachable");}
  check(get(screen,"modal").equals("trash"),"Delete bypassed confirmation");click(screen,"Move to Trash");draw(screen,"trashed");check(rows(screen).isEmpty(),"Trashed replay remains in folder");
  check(Arrays.equals(before,Files.readAllBytes(metadata))&&Arrays.equals(beforeData,Files.readAllBytes(recording)),"Trash changed source files");
  go(screen,ReplayFolderScreen.TRASH);draw(screen,"trash");check(rows(screen).size()==1,"Trash contents missing");click(screen,"Restore");check(rows(screen).isEmpty(),"Restore did not remove Trash entry");go(screen,destination);check(rows(screen).size()==1,"Restored replay lost its folder");
  press(screen,40,72,1);draw(screen,"context-menu");check(get(screen,"menu").equals("row"),"Right click did not open the replay menu");call(screen,"escapeModal",new Class[]{});check(get(screen,"menu").equals(""),"Escape did not close the menu");
  click(screen,"Practice / custom");draw(screen,"folder-menu");click(screen,"Rename this folder");set(screen,"name","Practice");click(screen,"Save");check(ReplayFolders.local().label(destination).equals("Practice"),"Folder rename failed");
  check(UiPreview.Labels.shows(screen,font,"Import replays"),"Import is missing");click(screen,"Actions...");draw(screen,"actions-menu");for(String tool:new String[]{"Share link or code","Export file","Export video","Compare with...","Bookmarks","Analyze fail","Replay details","Move to folder...","Open on disk"})check(UiPreview.Labels.shows(screen,font,tool),"Tool is not reachable: "+tool);call(screen,"escapeModal",new Class[]{});
  set(screen,"search","impossible query");call(screen,"changed",new Class[]{});draw(screen,"empty-filters");check(rows(screen).isEmpty(),"Search ignored");clear(screen);check(get(screen,"search").equals(""),"Clear filters did not clear search");
  call(screen,"persist",new Class[]{});ReplayFolderScreen reopened=new ReplayFolderScreen(new BridgeHistoryScreen(),null);check(get(reopened,"folder").equals(destination)&&(Integer)get(reopened,"sortKey")==3,"Folder/sort did not survive reopening");
  jumps(history);
  java.lang.reflect.Method scale=BridgeScreen.class.getDeclaredMethod("scale");scale.setAccessible(true);java.lang.reflect.Method ox=BridgeScreen.class.getDeclaredMethod("originX",float.class);ox.setAccessible(true);java.lang.reflect.Method oy=BridgeScreen.class.getDeclaredMethod("originY",float.class);oy.setAccessible(true);
  java.lang.reflect.Field w=BridgeScreen.class.getSuperclass().getDeclaredField("f_05230747"),h=BridgeScreen.class.getSuperclass().getDeclaredField("f_07021018");w.setAccessible(true);h.setAccessible(true);
  for(int[] window:new int[][]{{1920,1080},{960,540},{640,360},{480,270},{1720,720},{800,600},{427,240}}){w.setInt(screen,window[0]);h.setInt(screen,window[1]);float s=(Float)scale.invoke(screen);int wide=(Integer)call(screen,"canvasWidth",new Class[]{}),x=(Integer)ox.invoke(screen,s),y=(Integer)oy.invoke(screen,s);
   check(x>=0&&y>=MenuBarPreview.bar(screen)&&(x+wide)*s<=window[0]+1&&(y+ReplayFolderScreen.VIEW_HEIGHT)*s<=window[1]+1,"Window clips the library: "+Arrays.toString(window));check(wide*s>=window[0]-2,"The library does not fill the window: "+Arrays.toString(window));
   if(window[0]==1720){screen.drawPreview(new UiPreview(font,false,wide,ReplayFolderScreen.VIEW_HEIGHT),-1,-1);UiPreview ultrawide=new UiPreview(font,false,wide,ReplayFolderScreen.VIEW_HEIGHT);screen.drawPreview(ultrawide,-1,-1);save.invoke(ultrawide,"replay-ultrawide");}
  }w.setInt(screen,0);h.setInt(screen,0);
  MenuThemeScreen theme=new MenuThemeScreen(null);draw(theme,"theme-picker");
  for(ThemeManager.Appearance style:ThemeManager.Appearance.values()){
   click(theme,style.title);check(ThemeManager.local().current().appearance==style,"Style did not apply: "+style);draw(theme,"style-"+style.title);
   check(UiPreview.Labels.shows(theme,font,"Original")==style.colored(),"Wrong color controls in "+style);check(UiPreview.Labels.shows(theme,font,"Blur")==style.blurred(),"Wrong blur control in "+style);check(UiPreview.Labels.shows(theme,font,"Darkness")==(style==ThemeManager.Appearance.FROST),"Wrong darkness control in "+style);
  }
  for(ThemeManager.Appearance style:ThemeManager.Appearance.values()){
   click(theme,style.title);ThemeManager.Settings first=ThemeManager.local().current();boolean light=first.light(style);check(UiPreview.Labels.shows(theme,font,"Light")==style.modes()&&UiPreview.Labels.shows(theme,font,"Dark")==style.modes(),"Wrong mode buttons in "+style);if(!style.modes())continue;
   click(theme,light?"Dark":"Light");draw(theme,"mode-"+style.title);check(ThemeManager.local().current().light(style)!=light&&UiTheme.light()!=light,"Mode did not change in "+style);
   for(ThemeManager.Appearance other:ThemeManager.Appearance.values())if(other!=style)check(ThemeManager.local().current().light(other)==first.light(other),"Mode of "+style+" changed "+other);
   click(theme,light?"Light":"Dark");check(ThemeManager.local().current().light(style)==light,"Mode did not come back in "+style);
  }
  click(theme,"Frost");int[] own=UiPreview.Labels.find(theme,font,"Original");int start=UiPreview.Labels.find(theme,font,"Your own color")[0]-2;theme.clickPreview(start+108+10,own[1],0);check(ThemeManager.local().current().accent!=0,"Menu color did not change");
  set(theme,"hex","");theme.drawPreview(new UiPreview(font),-1,-1);theme.clickPreview(start+130,UiPreview.Labels.find(theme,font,"Your own color")[1],0);theme.drawPreview(new UiPreview(font),-1,-1);java.lang.reflect.Method key=BridgeScreen.class.getDeclaredMethod("m_29116903",char.class,int.class);key.setAccessible(true);for(char c:"345678".toCharArray()){key.invoke(theme,c,0);theme.drawPreview(new UiPreview(font),-1,-1);}check((ThemeManager.local().current().accent&0xFFFFFF)==0x345678,"Custom HEX did not apply");draw(theme,"theme-custom");
  click(theme,"Original");check(ThemeManager.local().current().accent==0,"Original color did not come back");
  for(String slider:new String[]{"Blur","Darkness"})for(int end=0;end<2;end++){int[] at=UiPreview.Labels.find(theme,font,slider);theme.clickPreview(at[0]+40,at[1]+20,0);theme.dragPreview(end==0?9999:-9999,at[1]+20);theme.releasePreview();check((slider.equals("Blur")?ThemeManager.local().current().blurRadius:ThemeManager.local().current().tint)==(end==0?slider.equals("Blur")?30:95:slider.equals("Blur")?0:30),slider+" did not reach its end");}
  check(!ThemeManager.local().current().blurEnabled(),"Blur 0 still blurs");draw(theme,"theme-frost-clear");
  theme.m_47002234();ThemeManager persisted=new ThemeManager(Paths.get("config/bridgetap/bridgeglass-theme.json"));check(persisted.current().appearance==ThemeManager.Appearance.FROST&&persisted.current().tint==30,"Theme screen did not persist JSON");click(theme,"Reset colors");check(ThemeManager.local().current().tint==66&&ThemeManager.local().current().appearance==ThemeManager.Appearance.FROST,"Reset colors changed the style or kept the darkness");
  System.out.println("PASS: library, every sort, keys, jump selection, window sizes, moving to a folder, rename, Trash/restore, context menu, filters, preferences, GUI scales and theme");
 }
}
