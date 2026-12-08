import com.bridger.momentum.*;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
public final class BridgeGlassRegression {
 private static void check(boolean value,String message){if(!value)throw new AssertionError(message);}
 public static void main(String[] args)throws Exception{
  Path dir=Files.createTempDirectory("bridgeglass-config-");Path file=dir.resolve("bridgeglass-theme.json");ThemeManager manager=new ThemeManager(file);ThemeManager.Settings defaults=manager.current();check(defaults.accent==0xFFFF6B00&&defaults.appearance==ThemeManager.Appearance.DARK_GLASS,"Wrong defaults");
  for(ThemeManager.Appearance mode:ThemeManager.Appearance.values())for(ThemeManager.Surface surface:ThemeManager.Surface.values()){
   ThemeManager.Settings value=new ThemeManager.Settings(mode,surface,0x8B5CF6,30,95,16);manager.set(value);manager.flush();ThemeManager.Settings read=new ThemeManager(file).current();check(read.appearance==mode&&read.surface==surface&&read.accent==0xFF8B5CF6&&read.blurRadius==30&&read.glassOpacity==95&&read.cornerRadius==16,"JSON did not round-trip");check(read.blurEnabled()==(mode!=ThemeManager.Appearance.VANILLA&&mode!=ThemeManager.Appearance.OLED&&surface!=ThemeManager.Surface.FLAT),"Wrong blur policy");
  }
  ThemeManager.Settings bounded=new ThemeManager.Settings(null,null,0,-999,500,-10);check(bounded.blurRadius==0&&bounded.glassOpacity==95&&bounded.cornerRadius==4,"Theme limits not enforced");
  Files.write(file,"{broken".getBytes(StandardCharsets.UTF_8));check(new ThemeManager(file).current().accent==ThemeManager.DEFAULT_ACCENT,"Corrupt JSON did not fall back");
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
  System.out.println("PASS: JSON themes, migration, bounds, fallbacks, all appearance/surface combinations, Inter atlas padding and stable 1x-4x metrics");
 }
}
