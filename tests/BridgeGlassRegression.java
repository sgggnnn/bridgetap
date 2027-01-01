import com.bridger.momentum.*;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
public final class BridgeGlassRegression {
 private static void check(boolean value,String message){if(!value)throw new AssertionError(message);}
 public static void main(String[] args)throws Exception{
  Path dir=Files.createTempDirectory("bridgeglass-config-");Path file=dir.resolve("bridgeglass-theme.json");ThemeManager manager=new ThemeManager(file);ThemeManager.Settings defaults=manager.current();check(defaults.accent==0&&defaults.appearance==ThemeManager.Appearance.EXPLORER&&defaults.tint==66,"Wrong defaults");
  for(ThemeManager.Appearance mode:ThemeManager.Appearance.values())for(int accent:new int[]{0,0x8B5CF6}){
   ThemeManager.Settings value=new ThemeManager.Settings(mode,accent,30,90);manager.set(value);manager.flush();ThemeManager.Settings read=new ThemeManager(file).current();check(read.appearance==mode&&read.accent==(accent==0?0:0xFF8B5CF6)&&read.blurRadius==30&&read.tint==90,"JSON did not round-trip");
   for(boolean light:new boolean[]{true,false}){manager.set(value.light(light));manager.flush();read=new ThemeManager(file).current();check(!mode.modes()||read.light(mode)==light,"Mode did not round-trip: "+mode);for(ThemeManager.Appearance other:ThemeManager.Appearance.values())if(other!=mode)check(read.light(other)==value.light(other),"Mode of another style changed: "+other);}
   check(read.blurEnabled()==(mode==ThemeManager.Appearance.FROST||mode==ThemeManager.Appearance.CLASSIC)&&!read.blur(0).blurEnabled(),"Wrong blur policy");
  }
  // The styles of earlier versions move to the closest new one, once, and the unused orange accent is dropped.
  String[][] moved={{"DARK_GLASS","FROST"},{"LIGHT_GLASS","PAPER"},{"OLED","NOIR"},{"VANILLA","CLASSIC"},{"EXPLORER","EXPLORER"},{"WAYPOINTS","WAYPOINTS"},{"UNKNOWN","EXPLORER"}};
  for(String[] style:moved){Files.write(file,("{\"version\":1,\"explorer\":true,\"appearance\":\""+style[0]+"\",\"surface\":\"FLAT\",\"accent\":\"#FF6B00\",\"glassOpacity\":72,\"cornerRadius\":4,\"blurRadius\":9}").getBytes(StandardCharsets.UTF_8));
   ThemeManager old=new ThemeManager(file);check(old.current().appearance.name().equals(style[1])&&old.current().accent==0&&old.current().blurRadius==9&&old.current().tint==66,"Wrong new style for "+style[0]);old.set(old.current());old.flush();check(new ThemeManager(file).current().appearance.name().equals(style[1]),"The new style did not stay for "+style[0]);}
  // Files from before Slate switch to it once, keep a chosen accent, and never switch again.
  Files.write(file,"{\"version\":1,\"appearance\":\"OLED\",\"surface\":\"FLAT\",\"accent\":\"#EC4899\",\"cornerRadius\":4}".getBytes(StandardCharsets.UTF_8));ThemeManager upgraded=new ThemeManager(file);
  check(upgraded.current().appearance==ThemeManager.Appearance.EXPLORER&&upgraded.current().accent==0xFFEC4899,"Older theme did not move to Slate");upgraded.flush();
  upgraded.set(upgraded.current().appearance(ThemeManager.Appearance.NOIR));upgraded.flush();check(new ThemeManager(file).current().appearance==ThemeManager.Appearance.NOIR&&new ThemeManager(file).current().accent==0xFFEC4899,"Going to another style did not stay");
  ThemeManager.Settings bounded=new ThemeManager.Settings(null,0,-999,500);check(bounded.appearance==ThemeManager.Appearance.EXPLORER&&bounded.blurRadius==0&&bounded.tint==95&&new ThemeManager.Settings(null,0,999,-5).tint==30,"Theme limits not enforced");
  Files.write(file,"{broken".getBytes(StandardCharsets.UTF_8));check(new ThemeManager(file).current().accent==0,"Corrupt JSON did not fall back");
  Files.write(file,new byte[16385]);check(new ThemeManager(file).current().blurRadius==14,"Oversized JSON was loaded");Files.delete(file);Files.write(dir.resolve("menu-theme.properties"),"accent=123ABC\n".getBytes(StandardCharsets.US_ASCII));ThemeManager migrated=new ThemeManager(file);check(migrated.current().accent==0xFF123ABC,"Legacy accent was lost");migrated.flush();check(Files.exists(file)&&Files.exists(dir.resolve("menu-theme.properties")),"Migration removed source preferences");
  check(MenuTypography.SMALL.getFamily(Locale.ROOT).toLowerCase(Locale.ROOT).contains("inter"),"Bundled Inter font not loaded");
  float logical=MenuTypography.advance('A');for(int scale=1;scale<=4;scale++){
   MenuTypography.Atlas atlas=MenuTypography.atlas(scale);check(atlas.density==scale,"Wrong DPI atlas");for(int i=0;i<256;i++){
    MenuTypography.Glyph g=atlas.glyphs[i];check(g.width<=atlas.cell&&g.height<=atlas.cell,"Glyph exceeds cell");
    if(g.empty)continue;
    for(int x=g.x;x<g.x+g.width;x++)for(int edge=0;edge<2;edge++){check((atlas.image.getRGB(x,g.y+edge)>>>24)==0,"Glyph top padding is contaminated");check((atlas.image.getRGB(x,g.y+g.height-1-edge)>>>24)==0,"Glyph bottom padding is contaminated");}
    for(int y=g.y;y<g.y+g.height;y++)for(int edge=0;edge<2;edge++){check((atlas.image.getRGB(g.x+edge,y)>>>24)==0,"Glyph left padding is contaminated");check((atlas.image.getRGB(g.x+g.width-1-edge,y)>>>24)==0,"Glyph right padding is contaminated");}
   }check(MenuTypography.advance('A')==logical,"DPI changed logical text metrics");
  }
  check(UiTheme.onAccent(0xFFFF6B00)!=0xFFFFFFFF&&UiTheme.onAccent(0xFF101010)==0xFFFFFFFF,"Accent contrast is wrong");
  System.out.println("PASS: JSON themes, migration, bounds, fallbacks, all styles, Inter atlas padding and stable 1x-4x metrics");
 }
}
