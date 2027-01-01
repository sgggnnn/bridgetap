import com.bridger.momentum.*;
import java.awt.image.BufferedImage;
import java.lang.reflect.*;
import java.nio.file.*;
import java.util.*;
import java.util.zip.ZipFile;
import javax.imageio.ImageIO;

/** The menu bar in every style, and the two-column library used by every style except Slate. */
public final class MenuBarPreview {
 private static final String[] TABS={"Replays","Islands & blocks","Clips","Statistics","Settings","Guide"};
 private static BufferedImage font;
 private static void check(boolean b,String s){if(!b)throw new AssertionError(s);}
 private static Field field(Class<?> type,String name)throws Exception{Field f=type.getDeclaredField(name);f.setAccessible(true);return f;}
 private static Object get(Object target,String name)throws Exception{return field(target.getClass(),name).get(target);}
 private static void set(Object target,String name,Object value)throws Exception{field(target.getClass(),name).set(target,value);}
 private static Object call(Class<?> type,Object target,String name,Class<?>[] types,Object...args)throws Exception{Method m=type.getDeclaredMethod(name,types);m.setAccessible(true);return m.invoke(target,args);}
 static int bar(BridgeScreen screen)throws Exception{return (Integer)call(BridgeScreen.class,screen,"barHeight",new Class[]{});}
 private static void window(BridgeScreen screen,int width,int height)throws Exception{field(BridgeScreen.class.getSuperclass(),"f_05230747").setInt(screen,width);field(BridgeScreen.class.getSuperclass(),"f_07021018").setInt(screen,height);}
 private static boolean shows(BridgeScreen screen,String label){return UiPreview.Labels.shows(screen,font,label);}
 private static void click(BridgeScreen screen,String label){UiPreview.Labels.click(screen,font,label);}
 private static List<RunHistory.Run> rows(Object library)throws Exception{return (List<RunHistory.Run>)get(library,"rows");}
 private static void style(ThemeManager.Appearance value){ThemeManager.local().set(ThemeManager.Settings.defaults().appearance(value));UiTheme.refresh();}
 private static void draw(BridgeScreen screen,String name)throws Exception{UiPreview canvas=new UiPreview(font,!UiTheme.pixel(),960,ReplayFolderScreen.VIEW_HEIGHT);screen.drawPreview(canvas,-1,-1);Method save=UiPreview.class.getDeclaredMethod("save",String.class);save.setAccessible(true);save.invoke(canvas,name);}

 public static void main(String[] args)throws Exception{
  UiPreview.textureArchive=args[0];try(ZipFile zip=new ZipFile(args[0])){font=ImageIO.read(zip.getInputStream(zip.getEntry("assets/minecraft/textures/font/ascii.png")));}
  if(ReplayFolders.local().autoServers())ReplayFolders.local().toggleAutoServers();String folder=ReplayFolders.local().create("Practice / custom");RunHistory history=BridgeTracker.history();
  ReplayData data=new ReplayData(Arrays.asList(new ReplayData.Frame(0,65,0),new ReplayData.Frame(1,65,0)),Collections.emptyList(),false);
  for(int i=0;i<23;i++){history.add(i%2==0?"SUCCESS":"FAILED",3.85+i*.05,8+i%4,i%2==0?"Z":"X",Arrays.asList("1.0 Flat: .504 +.n/a (3t)","Tap Speed #2: .541 +.081 (9t)","Plates: .102"),data,"mcplayhd.net");history.rename(history.recent().get(0),"Practice run "+i);}
  history.saved();
  for(ThemeManager.Appearance value:ThemeManager.Appearance.values()){style(value);bar();tools();if(value!=ThemeManager.Appearance.EXPLORER)library(value,folder);}
  leaving();System.out.println("PASS: menu bar on every menu and window size, block tools and island gallery, two-column library in five styles: list, filters, folders, actions, rename, Trash, keys");
 }
 /** Every tab is on screen, opens its own menu, and stays at the same place when the menu changes. */
 private static void bar()throws Exception{
  Class<?> tabs=Class.forName("com.bridger.momentum.MenuTabs");String style=ThemeManager.local().current().appearance.name();
  for(int[] size:new int[][]{{1920,1080},{960,540},{640,360},{480,270},{1720,720},{800,600}}){
   double[] places=null;
   for(String tab:TABS){
    BridgeScreen screen=(BridgeScreen)call(tabs,null,"screen",new Class[]{String.class},tab);window(screen,size[0],size[1]);
    check(tab.equals(call(BridgeScreen.class,screen,"tab",new Class[]{})),"Tab opens another section: "+tab);check((Boolean)call(tabs,null,"root",new Class[]{Class.class},screen.getClass()),"Tab does not know its own menu: "+tab);
    float s=(Float)call(BridgeScreen.class,screen,"scale",new Class[]{});int x=(Integer)call(BridgeScreen.class,screen,"originX",new Class[]{float.class},s),y=(Integer)call(BridgeScreen.class,screen,"originY",new Class[]{float.class},s),wide=(Integer)call(screen.getClass(),screen),high=(Integer)height(screen);
    String where=style+" "+tab+" "+Arrays.toString(size);check((y-bar(screen))*s>=-1,"The bar leaves the window: "+where);check((y+high)*s<=size[1]+1&&x*s>=-1&&(x+wide)*s<=size[0]+1,"The window clips the menu: "+where);
    double[] now=new double[TABS.length];for(int i=0;i<TABS.length;i++){int[] at=find(screen,TABS[i]);check(at[1]<0,"Tab drawn inside the menu: "+where);Object area=((List<?>)field(BridgeScreen.class,"actions").get(screen)).get(i);int left=(Integer)get(area,"x"),size0=(Integer)get(area,"w");check(at[0]>=left-2&&at[0]<left+size0,"Tab text outside its button: "+where);now[i]=(left+size0/2.0+x)*s;check(now[i]>=0&&now[i]<size[0],"Tab outside the window: "+where);}
    if(places!=null)for(int i=0;i<places.length;i++)check(Math.abs(places[i]-now[i])<=size[0]*.006,"Tab "+TABS[i]+" moves when opening "+where+": "+places[i]+" / "+now[i]);places=now;
   }
  }
  check(call(BridgeScreen.class,new BridgeLayoutScreen(null),"tab",new Class[]{}).equals("")&&bar(new BridgeLayoutScreen(null))==0,"The overlay editor must not show the bar");
 }
 /** The tools stay at the same place in every Islands & blocks menu, and the gallery shows, selects and filters islands. */
 private static void tools()throws Exception{
  String style=ThemeManager.local().current().appearance.name();Class<?> list=Class.forName("com.bridger.momentum.BlockTools");List<?> all=(List<?>)field(list,"ALL").get(null);check(all.size()==(ReplayTas.available()?6:5),"A block tool is missing");
  for(int[] size:new int[][]{{1920,1080},{960,540},{480,270},{1720,720},{800,600}}){
   double[] places=null;IslandScreen home=new IslandScreen(ReplayFolderScreen.home());
   for(Object tool:all){
    BridgeScreen screen=(BridgeScreen)((java.util.function.Function)get(tool,"menu")).apply(home);window(screen,size[0],size[1]);String where=style+" "+get(tool,"id")+" "+Arrays.toString(size);
    check(get(tool,"id").equals(call(list,null,"of",new Class[]{BridgeScreen.class},screen)),"Wrong tool is highlighted: "+where);
    float s=(Float)call(BridgeScreen.class,screen,"scale",new Class[]{});int x=(Integer)call(BridgeScreen.class,screen,"originX",new Class[]{float.class},s),y=(Integer)call(BridgeScreen.class,screen,"originY",new Class[]{float.class},s),wide=(Integer)call(screen.getClass(),screen),high=(Integer)height(screen);
    check((y+high)*s<=size[1]+1&&(x+wide)*s<=size[0]+1,"The window clips the tool: "+where);double[] now=new double[2*all.size()+1];int i=0;
    for(Object other:all){int[] at=find(screen,(String)get(other,"title"),-1);check(at[0]*1.0<0&&(at[0]+x)*s>=-1,"Tool is not beside the menu: "+where);now[i++]=(at[0]+x)*s;now[i++]=(at[1]+y)*s;}now[i]=(y-bar(screen))*s;
    if(places!=null)for(i=0;i<now.length;i++)check(Math.abs(places[i]-now[i])<=Math.max(2,size[0]*.004),"The list or the bar moves in "+where+": "+places[i]+" / "+now[i]);places=now;
   }
  }
  check(IslandLibrary.list("defaults").size()%7==0,"BridgeTap must not install islands");
  for(String island:new String[]{"Arch","Bay","Cove","Dune","Elm","Fjord","Glen"}){Path local=IslandLibrary.folder("defaults").resolve(island+".btisland");if(!Files.exists(local))TestIslands.paired(island).write(local);}
  IslandScreen gallery=new IslandScreen(ReplayFolderScreen.home());for(String island:new String[]{"Arch","Dune","Glen"}){check(shows(gallery,island),"Island missing in "+style+": "+island);}
  click(gallery,"Glen");check(((List<?>)get(gallery,"files")).size()==7&&(Integer)get(gallery,"selected")==6,"Clicking a picture selected another island in "+style);check(((IslandTemplate)call(IslandScreen.class,gallery,"current",new Class[]{})).name.equals("Glen"),"Wrong island in "+style);
  call(IslandScreen.class,gallery,"key",new Class[]{int.class},200);check((Integer)get(gallery,"selected")==2,"Up arrow did not move one row in "+style);
  for(String action:new String[]{"Place island","Preview / Adjust","Materials","Remove","Random island","Import","Refresh"})check(shows(gallery,action),"Action missing in "+style+": "+action);
  click(gallery,"More...");for(String action:new String[]{"Save a copy","Export","Open folder","Auto reapply: OFF","Focus: OFF"})check(shows(gallery,action),"Menu entry missing in "+style+": "+action);check((Boolean)call(BridgeScreen.class,gallery,"clickPreview",new Class[]{int.class,int.class,int.class},400,200,0)&&!shows(gallery,"Export"),"A click outside did not close the menu in "+style);
  Path bad=IslandLibrary.folder("imports").resolve("broken.btisland");Files.createDirectories(bad.getParent());Files.write(bad,new byte[]{1,2,3});click(gallery,"Import");boolean told=false;for(int i=0;i<1500&&!told;i++){told=shows(gallery,"This file cannot be read");Thread.sleep(20);}check(told,"A broken file has no message in "+style);check(!shows(gallery,"Random island"),"Random island does not use imports");
  click(gallery,"More...");click(gallery,"Delete");click(gallery,"Delete island");check(!Files.exists(bad),"Delete kept the file in "+style);
  Path file=IslandLibrary.list("defaults").get(0);BufferedImage image=null;String id=style+file;for(int i=0;i<200&&image==null;i++){image=IslandImages.island(id,()->IslandTemplate.read(file));Thread.sleep(15);}check(image!=null&&image.getWidth()<=448&&image.getHeight()<=400,"Island picture was not drawn");
  int filled=0;Set<Integer> colors=new HashSet<>();for(int y=0;y<image.getHeight();y++)for(int x=0;x<image.getWidth();x++){int c=image.getRGB(x,y);if(c>>>24>200){filled++;colors.add(c);}}check(filled>image.getWidth()*image.getHeight()/4&&colors.size()>500,"Island picture is empty or has no textures: "+filled+" / "+colors.size());
 }
 private static int[] find(BridgeScreen screen,String label,int right){UiPreview.Labels canvas=new UiPreview.Labels(font);screen.drawPreview(canvas,-999,-999);for(Object[] text:canvas.drawn)if(text[0].equals(label)&&(Integer)text[1]<right&&(Integer)text[2]>=0)return new int[]{(Integer)text[1],(Integer)text[2]};throw new AssertionError("Not on screen: "+label);}
 private static Object call(Class<?> type,Object screen)throws Exception{Method m=method(type,"canvasWidth");return m.invoke(screen);}
 private static Object height(Object screen)throws Exception{return method(screen.getClass(),"canvasHeight").invoke(screen);}
 private static Method method(Class<?> type,String name)throws Exception{for(Class<?> c=type;c!=null;c=c.getSuperclass())try{Method m=c.getDeclaredMethod(name);m.setAccessible(true);return m;}catch(NoSuchMethodException next){}throw new NoSuchMethodException(name);}
 /** First match: the bar is painted before the menu. */
 private static int[] find(BridgeScreen screen,String label){UiPreview.Labels canvas=new UiPreview.Labels(font);screen.drawPreview(canvas,-999,-999);for(Object[] text:canvas.drawn)if(text[0].equals(label))return new int[]{(Integer)text[1],(Integer)text[2]};throw new AssertionError("Not on screen: "+label);}

 private static void library(ThemeManager.Appearance value,String folder)throws Exception{
  String name=value.name().toLowerCase(Locale.ROOT);ReplayFolderScreen screen=new ReplayFolderScreen(new BridgeHistoryScreen(),null);set(screen,"folder","");call(ReplayFolderScreen.class,screen,"changed",new Class[]{});draw(screen,"library-"+name);
  check(rows(screen).size()==23,"Library is missing replays in "+name);for(String label:new String[]{"Import replays","Storage","Delete","Search...","All replays","Coordinates","Inputs","Actions...","Watch replay"})check(shows(screen,label.equals("Search...")?"    Search...":label),"Missing in "+name+": "+label);check(!shows(screen,"More"),"More is back in "+name);
  click(screen,"Practice run 20");RunHistory.Run run=rows(screen).stream().filter(r->r.id.equals(read(screen,"selected"))).findFirst().get();check(run.displayName().equals("Practice run 20"),"Row click selected another replay in "+name);
  for(int i=0;i<200&&get(screen,"loaded")==null;i++){draw(screen,"library-"+name);Thread.sleep(10);}draw(screen,"library-"+name);check(shows(screen,"Tap Speed #2")&&shows(screen,"+.081")&&shows(screen,".541"),"Coordinates are not in columns in "+name);
  click(screen,"Actions...");draw(screen,"actions-"+name);for(String action:new String[]{"Share link or code","Export file","Export video","Compare with...","Bookmarks","Analyze fail","Replay details","Move to folder...","Open on disk"})check(shows(screen,action),"Action missing in "+name+": "+action);
  click(screen,"Move to folder...");draw(screen,"move-"+name);click(screen,"Practice / custom");check(ReplayFolders.local().folderOf(run.id).equals(folder),"Move to folder failed in "+name);
  click(screen,"All replays");draw(screen,"folders-"+name);UiPreview.Labels canvas=new UiPreview.Labels(font);screen.drawPreview(canvas,-1,-1);int[] at=null;for(Object[] text:canvas.drawn)if(((String)text[0]).startsWith("Practice / custom"))at=new int[]{(Integer)text[1]+2,(Integer)text[2]+2};check(at!=null,"Folder missing from the folder menu in "+name);screen.clickPreview(at[0],at[1],0);
  check(get(screen,"folder").equals(folder)&&rows(screen).size()==1,"Folder menu opened another folder in "+name);click(screen,"Practice run 20");
  call(ReplayFolderScreen.class,screen,"shortcut",new Class[]{int.class,boolean.class},60,false);check(get(screen,"modal").equals("replay"),"F2 did not open Rename in "+name);set(screen,"name","Renamed "+name);draw(screen,"rename-"+name);click(screen,"Save");check(rows(screen).get(0).displayName().equals("Renamed "+name),"Rename failed in "+name);
  click(screen,"Delete");check(get(screen,"modal").equals("trash"),"Delete skipped its confirmation in "+name);draw(screen,"delete-"+name);click(screen,"Move to Trash");check(rows(screen).isEmpty(),"Replay still in its folder in "+name);
  call(ReplayFolderScreen.class,screen,"go",new Class[]{String.class},ReplayFolderScreen.TRASH);check(rows(screen).size()==1,"Trash is empty in "+name);click(screen,"Renamed "+name);click(screen,"Restore");check(rows(screen).isEmpty(),"Restore failed in "+name);history(run,"Practice run 20");ReplayFolders.local().move(run.id,ReplayFolders.UNFILED);
  call(ReplayFolderScreen.class,screen,"go",new Class[]{String.class},"");call(ReplayFolderScreen.class,screen,"menu",new Class[]{String.class,int.class,int.class},"filter",16,46);draw(screen,"filter-"+name);click(screen,"Successes");check(rows(screen).size()==12,"Success filter failed in "+name);call(ReplayFolderScreen.class,screen,"clearFilters",new Class[]{});
  click(screen,"Sort: "+((String[])field(ReplayFolderScreen.class,"SORTS").get(null))[(Integer)get(screen,"sortKey")]);check(get(screen,"menu").equals("sort"),"Sort menu failed in "+name);draw(screen,"sort-"+name);call(ReplayFolderScreen.class,screen,"escapeModal",new Class[]{});
  call(ReplayFolderScreen.class,screen,"scrollTo",new Class[]{int.class},0);String first=(String)read(screen,"selected");call(ReplayFolderScreen.class,screen,"shortcut",new Class[]{int.class,boolean.class},208,false);check(!first.equals(read(screen,"selected")),"Down arrow did not move in "+name);
 }
 private static void history(RunHistory.Run run,String name)throws Exception{for(int i=0;;i++)try{BridgeTracker.history().rename(run,name);return;}catch(AccessDeniedException busy){if(i==6)throw busy;Thread.sleep(10L<<i);}}
 private static Object read(Object target,String name){try{return get(target,name);}catch(Exception ex){throw new AssertionError(ex);}}
 /** An import that is being written must finish before another menu opens. */
 private static void leaving()throws Exception{
  BridgeImportScreen screen=new BridgeImportScreen(new BridgeHistoryScreen(),null);check((Boolean)call(BridgeImportScreen.class,screen,"leaving",new Class[]{}),"An idle import blocks the bar");set(screen,"adding",new java.util.concurrent.CompletableFuture<RunHistory.Run>());check(!(Boolean)call(BridgeImportScreen.class,screen,"leaving",new Class[]{}),"The bar can interrupt an import");
  BridgeSettingsScreen settings=new BridgeSettingsScreen();style(ThemeManager.Appearance.FROST);set(settings,"search","yaw");check(shows(settings,"Show Yaw label")&&shows(settings,"Jump viewing angle (yaw)")&&!shows(settings,"Plate offset"),"Setting search shows the wrong rows");boolean before=BridgeConfig.showYawLabel;click(settings,"Show Yaw label");check(before!=BridgeConfig.showYawLabel,"A setting found by search cannot be changed");click(settings,"Show Yaw label");
 }
}
