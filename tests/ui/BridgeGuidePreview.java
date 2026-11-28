import com.bridger.momentum.*;
import java.awt.image.BufferedImage;
import java.nio.file.*;
import java.util.*;
import java.util.zip.ZipFile;
import javax.imageio.ImageIO;

public final class BridgeGuidePreview {
 private static void check(boolean ok,String message){if(!ok)throw new AssertionError(message);}
 public static void main(String[] args)throws Exception{
  UiPreview.textureArchive=args[0];BufferedImage font;try(ZipFile z=new ZipFile(args[0])){font=ImageIO.read(z.getInputStream(z.getEntry("assets/minecraft/textures/font/ascii.png")));}
  java.lang.reflect.Method save=UiPreview.class.getDeclaredMethod("save",String.class);save.setAccessible(true);
  BridgeTutorialScreen guide=new BridgeTutorialScreen(null);
  UiPreview canvas=new UiPreview(font,true,860,620);guide.drawPreview(canvas,-1,-1);save.invoke(canvas,"guide-gallery");
  java.lang.reflect.Method select=BridgeTutorialScreen.class.getDeclaredMethod("select",int.class);select.setAccessible(true);
  java.lang.reflect.Field clock=BridgeTutorialScreen.class.getDeclaredField("playback");clock.setAccessible(true);
  java.lang.reflect.Field field=BridgeTutorialScreen.class.getDeclaredField("lesson");field.setAccessible(true);
  for(int i=0;i<23;i++){
   select.invoke(guide,i);TutorialPlayback timeline=(TutorialPlayback)clock.get(guide);timeline.toggle();
   for(int step=0;step<4;step++){timeline.seek(step*6+3);UiPreview ui=new UiPreview(font,true,860,620);guide.drawPreview(ui,-1,-1);check(field.getInt(guide)==i,"Wrong lesson");check(timeline.step()==step,"Wrong step");if(i==0||i==7||i==13||i==9)save.invoke(ui,"guide-scene-"+i+"-step-"+step);}
   guide.clickPreview(280,506,0);check(timeline.playing(),"Pause/play did not toggle");
  }
  BridgeSettingsScreen settings=new BridgeSettingsScreen();canvas=new UiPreview(font,true,1120,640);settings.drawPreview(canvas,-1,-1);save.invoke(canvas,"modern-settings-hud");settings.clickPreview(100,280,0);canvas=new UiPreview(font,true,1120,640);settings.drawPreview(canvas,-1,-1);save.invoke(canvas,"modern-settings-visuals");
  SkyOverlayScreen sky=new SkyOverlayScreen(null);Path root=Files.createDirectories(Paths.get("packs"));Files.createDirectories(root.resolve("PvP/Bedwars"));Files.write(root.resolve("PvP/Bedwars/Example.zip"),new byte[0]);Files.write(root.resolve("Root.zip"),new byte[0]);
  java.lang.reflect.Field tree=SkyOverlayScreen.class.getDeclaredField("rootFolder");tree.setAccessible(true);tree.set(sky,SkyOverlayCreator.buildFolderTree(root.toFile(),Collections.emptySet()));
  java.lang.reflect.Method update=SkyOverlayScreen.class.getDeclaredMethod("updateFolderView");update.setAccessible(true);update.invoke(sky);
  canvas=new UiPreview(font,true,860,720);sky.drawPreview(canvas,-1,-1);save.invoke(canvas,"sky-folder-browser");sky.clickPreview(80,190,0);sky.drawPreview(new UiPreview(font,true),-1,-1);
  java.lang.reflect.Field path=SkyOverlayScreen.class.getDeclaredField("currentPath");path.setAccessible(true);check(path.get(sky).equals("PvP"),"Folder navigation failed");
  SkyOverlayScreen recolor=new SkyOverlayScreen(null,true);recolor.drawPreview(new UiPreview(font,true,860,720),-1,-1);recolor.clickPreview(552,515,0);
  java.lang.reflect.Field enabled=SkyOverlayScreen.class.getDeclaredField("recolorEnabled"),color=SkyOverlayScreen.class.getDeclaredField("recolorColor");enabled.setAccessible(true);color.setAccessible(true);check(enabled.getBoolean(recolor)&&color.getInt(recolor)==0x3B82F6,"Single-click color selection failed");
  recolor.drawPreview(new UiPreview(font,true,860,720),-1,-1);recolor.clickPreview(680,630,0);check(!enabled.getBoolean(recolor),"Original colors did not disable recolor");
  System.out.println("PASS: 23 illustrated lessons / 92 steps, playback controls, modern settings and folder navigation");
 }
}
