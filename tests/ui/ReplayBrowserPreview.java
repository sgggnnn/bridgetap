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
 private static void draw(BridgeScreen screen,String name)throws Exception{UiPreview canvas=screen instanceof BridgeGlassScreen?new UiPreview(font,true,1120,640):screen instanceof MenuThemeScreen?new UiPreview(font,true,1120,640):new UiPreview(font,true);screen.drawPreview(canvas,-1,-1);java.lang.reflect.Method save=UiPreview.class.getDeclaredMethod("save",String.class);save.setAccessible(true);save.invoke(canvas,name);}
 private static void renameFixture(RunHistory history,RunHistory.Run run,String name)throws Exception{for(int i=0;;i++)try{history.rename(run,name);return;}catch(java.nio.file.AccessDeniedException busy){if(i==6)throw busy;Thread.sleep(10L<<i);}}
 public static void main(String[] args)throws Exception{
  UiPreview.textureArchive=args[0];try(ZipFile zip=new ZipFile(args[0])){font=ImageIO.read(zip.getInputStream(zip.getEntry("assets/minecraft/textures/font/ascii.png")));}
  if(ReplayFolders.local().autoServers())ReplayFolders.local().toggleAutoServers();String destination=ReplayFolders.local().create("Practice / custom");
  RunHistory history=BridgeTracker.history();ReplayData data=new ReplayData(Arrays.asList(new ReplayData.Frame(0,65,0),new ReplayData.Frame(1,65,0)),Collections.emptyList(),false);
  for(int i=0;i<23;i++){history.add(i%2==0?"SUCCESS":"FAILED",3.85+i*.05,8+i%4,i%2==0?"Z":"X",Collections.emptyList(),data,"mcplayhd.net");RunHistory.Run r=history.recent().get(0);r.observeMeasurement(new ServerMode.Measurement(true,i%3==0?51:i%3==1?28:83,0));renameFixture(history,r,i==22?"A long replay name that must remain available in a tooltip":"Practice "+i);}
  history.saved();ReplayFolderScreen screen=new ReplayFolderScreen(new BridgeHistoryScreen(),null);draw(screen,"replay-browser");
  screen.clickPreview(450,100,0);draw(screen,"status-options");screen.clickPreview(450,150,0);draw(screen,"success-filter");check(((List<?>)get(screen,"rows")).size()==12,"Success filter count is wrong");screen.clickPreview(720,140,0);draw(screen,"all-filter-reset");
  screen.clickPreview(550,100,0);draw(screen,"source-options");screen.clickPreview(550,150,0);draw(screen,"imported-filter");check(((List<?>)get(screen,"rows")).isEmpty(),"Imported filter showed local recordings");screen.clickPreview(720,140,0);draw(screen,"source-reset");
  screen.clickPreview(700,100,0);draw(screen,"mode-options");screen.clickPreview(700,194,0);draw(screen,"normal-filter");check(((List<?>)get(screen,"rows")).size()==8,"Normal mode filter count is wrong");screen.clickPreview(720,140,0);draw(screen,"mode-reset");
  screen.clickPreview(120,142,0);check(get(screen,"modal").equals(""),"Disabled Rename opened a modal");
  UiPreview hover=new UiPreview(font,true,1120,640);screen.drawPreview(hover,120,142);java.lang.reflect.Method save=UiPreview.class.getDeclaredMethod("save",String.class);save.setAccessible(true);save.invoke(hover,"disabled-folder-tooltip");
  screen.clickPreview(630,192,0);check((Integer)get(screen,"sortKey")==3,"Mode header is not sortable");draw(screen,"mode-sort");screen.clickPreview(630,192,0);check(!(Boolean)get(screen,"ascending"),"Mode sort did not reverse");draw(screen,"mode-sort-reversed");
  screen.clickPreview(350,230,0);screen.clickPreview(350,230,0);check(((String)get(screen,"message")).contains("Join a world"),"Double-click did not invoke playback: "+get(screen,"message"));call(screen,"releasePreview",new Class[]{});
  screen.clickPreview(570,594,0);draw(screen,"page-two");screen.clickPreview(570,594,0);draw(screen,"page-three");screen.clickPreview(570,594,0);check((Integer)get(screen,"page")==3,"Last page failed");draw(screen,"last-page");screen.clickPreview(474,594,0);draw(screen,"page-three-back");screen.clickPreview(474,594,0);draw(screen,"page-two-back");screen.clickPreview(474,594,0);check((Integer)get(screen,"page")==0,"First page failed");
  call(screen,"shortcut",new Class[]{int.class,boolean.class},208,false);check((Integer)get(screen,"page")==0,"Down arrow wrong page");
  call(screen,"shortcut",new Class[]{int.class,boolean.class},33,true);check(field(BridgeScreen.class,"focus").get(screen).equals("search"),"Ctrl+F did not focus search");field(BridgeScreen.class,"focus").set(screen,"");
  draw(screen,"before-drag");List<RunHistory.Run> runs=(List<RunHistory.Run>)get(screen,"rows");String moved=runs.get(0).id;
  screen.clickPreview(350,230,0);screen.dragPreview(85,374);UiPreview dragging=new UiPreview(font,true,1120,640);screen.drawPreview(dragging,85,374);save.invoke(dragging,"drag-target");screen.releasePreview();check(ReplayFolders.local().folderOf(moved).equals(destination),"Drag and drop lost its target");
  draw(screen,"after-drag");screen.clickPreview(85,374,0);draw(screen,"folder-selected");check(((List<?>)get(screen,"rows")).size()==1,"Folder contents wrong");
  screen.clickPreview(860,510,0);check(get(screen,"modal").equals("replay"),"Rename action failed");set(screen,"name","Renamed practice");draw(screen,"rename-modal");screen.clickPreview(680,386,0);draw(screen,"renamed");check(((List<RunHistory.Run>)get(screen,"rows")).get(0).displayName().equals("Renamed practice"),"Rename changed wrong replay");
  Path metadata=Paths.get("config/bridgetap/saved",moved+".properties"),recording=Paths.get("config/bridgetap/saved",moved+".btr");byte[] before=Files.readAllBytes(metadata),beforeData=Files.readAllBytes(recording);
  call(screen,"shortcut",new Class[]{int.class,boolean.class},211,false);draw(screen,"delete-confirmation");
  List<?> controls=(List<?>)field(BridgeScreen.class,"actions").get(screen);for(Object control:controls){java.lang.reflect.Field focusable=control.getClass().getDeclaredField("focusable");focusable.setAccessible(true);if(focusable.getBoolean(control)){java.lang.reflect.Field x=control.getClass().getDeclaredField("x");x.setAccessible(true);check(x.getInt(control)>=312&&x.getInt(control)<808,"Modal keyboard focus escaped into background actions");}}
  check(get(screen,"modal").equals("trash"),"Delete bypassed confirmation");screen.clickPreview(680,386,0);draw(screen,"trashed");check(((List<?>)get(screen,"rows")).isEmpty(),"Trashed replay remains in folder");
  check(Arrays.equals(before,Files.readAllBytes(metadata))&&Arrays.equals(beforeData,Files.readAllBytes(recording)),"Trash changed source files");
  screen.clickPreview(85,300,0);draw(screen,"trash");check(((List<?>)get(screen,"rows")).size()==1,"Trash contents missing");screen.clickPreview(900,450,0);draw(screen,"restored");check(((List<?>)get(screen,"rows")).isEmpty(),"Restore did not remove Trash entry");screen.clickPreview(85,374,0);draw(screen,"restored-folder");
  screen.clickPreview(350,230,1);draw(screen,"context-menu");check(!get(screen,"context").equals(""),"Right click did not open context");call(screen,"escapeModal",new Class[]{});
  set(screen,"search","impossible query");call(screen,"changed",new Class[]{});draw(screen,"empty-filters");screen.clickPreview(720,140,0);draw(screen,"filters-cleared");check(get(screen,"search").equals(""),"Clear filters did not clear search");
  call(screen,"persist",new Class[]{});ReplayFolderScreen reopened=new ReplayFolderScreen(new BridgeHistoryScreen(),null);check(get(reopened,"folder").equals(destination)&&(Integer)get(reopened,"sortKey")==3,"Folder/sort did not survive reopening");
  java.lang.reflect.Method scale=BridgeScreen.class.getDeclaredMethod("scale");scale.setAccessible(true);java.lang.reflect.Method ox=BridgeScreen.class.getDeclaredMethod("originX",float.class);ox.setAccessible(true);java.lang.reflect.Method oy=BridgeScreen.class.getDeclaredMethod("originY",float.class);oy.setAccessible(true);
  for(int gui=1;gui<=4;gui++){int width=1920/gui,height=1080/gui;java.lang.reflect.Field w=BridgeScreen.class.getSuperclass().getDeclaredField("f_05230747"),h=BridgeScreen.class.getSuperclass().getDeclaredField("f_07021018");w.setAccessible(true);h.setAccessible(true);w.setInt(screen,width);h.setInt(screen,height);float s=(Float)scale.invoke(screen);int x=(Integer)ox.invoke(screen,s),y=(Integer)oy.invoke(screen,s);check(x*s>=0&&y*s>=0&&(x+1120)*s<=width&&(y+640)*s<=height,"GUI scale clips screen: "+gui);}
  MenuThemeScreen theme=new MenuThemeScreen(null);draw(theme,"theme-picker");theme.clickPreview(170,352,0);draw(theme,"theme-cyan");check((UiTheme.accent()&0xFFFFFF)==0x8B5CF6,"Menu color did not change");set(theme,"hex","345678");draw(theme,"theme-custom-input");theme.clickPreview(560,404,0);check((UiTheme.accent()&0xFFFFFF)==0x345678,"Custom HEX did not apply");draw(theme,"theme-custom");theme.clickPreview(900,40,0);check(UiTheme.accent()==UiTheme.ACCENT,"Orange reset failed");
  theme.clickPreview(320,150,0);draw(theme,"theme-light");check(ThemeManager.local().current().appearance==ThemeManager.Appearance.LIGHT_GLASS,"Light Glass did not apply");
  theme.clickPreview(320,252,0);draw(theme,"theme-frosted");check(ThemeManager.local().current().surface==ThemeManager.Surface.FROSTED,"Frosted did not apply");
  theme.clickPreview(200,511,0);theme.dragPreview(630,511);theme.releasePreview();check(ThemeManager.local().current().blurRadius==30,"Blur slider did not drag to maximum");
  draw(theme,"theme-sliders");theme.clickPreview(200,555,0);theme.dragPreview(46,555);theme.releasePreview();check(ThemeManager.local().current().glassOpacity==10,"Opacity slider did not drag to minimum");
  draw(theme,"theme-low-opacity");theme.clickPreview(200,599,0);theme.dragPreview(630,599);theme.releasePreview();check(ThemeManager.local().current().cornerRadius==16,"Radius slider did not drag to maximum");
  draw(theme,"theme-rgb");theme.clickPreview(780,481,0);theme.dragPreview(1058,481);theme.releasePreview();check(((ThemeManager.local().current().accent>>16)&255)==255,"RGB red slider did not update");
  draw(theme,"theme-before-oled");theme.clickPreview(520,150,0);draw(theme,"theme-oled");check(!ThemeManager.local().current().blurEnabled(),"OLED did not bypass blur");
  int blur=ThemeManager.local().current().blurRadius;theme.clickPreview(46,511,0);theme.dragPreview(630,511);theme.releasePreview();check(ThemeManager.local().current().blurRadius==blur,"Disabled blur slider changed OLED settings");
  theme.m_47002234();ThemeManager persisted=new ThemeManager(Paths.get("config/bridgetap/bridgeglass-theme.json"));check(persisted.current().appearance==ThemeManager.Appearance.OLED&&persisted.current().cornerRadius==16,"Theme screen did not persist JSON");
  System.out.println("PASS: replay layout, disabled tooltip, four sorts, pagination, keys, drag/drop, rename, Trash/restore, context menu, filters, preferences, GUI scales and theme");
 }
}
